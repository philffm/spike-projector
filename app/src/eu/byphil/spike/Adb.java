package eu.byphil.spike;
import android.util.Base64;
import java.io.*; import java.math.BigInteger; import java.net.*; import java.nio.*; import java.nio.file.*;
import java.security.*; import java.security.interfaces.RSAPublicKey; import java.security.spec.PKCS8EncodedKeySpec; import java.security.interfaces.RSAPrivateCrtKey; import java.security.spec.RSAPublicKeySpec;
/** Minimal ADB client for this device's own adbd. One connection per command. */
final class Adb {
  static final class NeedsApproval extends IOException { NeedsApproval() { super("approval needed"); } }
  static final class Unreachable extends IOException { Unreachable(Throwable t) { super("adbd not reachable", t); } }
  private static final int CNXN = 0x4e584e43, AUTH = 0x48545541, OPEN = 0x4e45504f, OKAY = 0x59414b4f, CLSE = 0x45534c43, WRTE = 0x45545257;
  private static final byte[] SHA1 = {0x30,0x21,0x30,0x09,0x06,0x05,0x2b,0x0e,0x03,0x02,0x1a,0x05,0x00,0x04,0x14};
  private volatile Socket asking;
  private final PrivateKey priv; private final RSAPublicKey pub;
  Adb(File dir) throws Exception {
    Path f = new File(dir, "adbkey").toPath(); KeyFactory kf = KeyFactory.getInstance("RSA");
    if (!Files.exists(f)) { KeyPairGenerator g = KeyPairGenerator.getInstance("RSA"); g.initialize(2048); Path t = new File(dir, "adbkey.tmp").toPath(); Files.write(t, g.generateKeyPair().getPrivate().getEncoded()); Files.move(t, f, StandardCopyOption.ATOMIC_MOVE); }
    priv = kf.generatePrivate(new PKCS8EncodedKeySpec(Files.readAllBytes(f))); RSAPrivateCrtKey c = (RSAPrivateCrtKey) priv;
    pub = (RSAPublicKey) kf.generatePublic(new RSAPublicKeySpec(c.getModulus(), c.getPublicExponent()));
  }
  /** Drops a request that is still waiting for the approval, so that only one is open at a time. */
  void cancel() { Socket s = asking; if (s != null) try { s.close(); } catch (IOException e) { } }
  /** ask=true may show the system approval dialog once and waits for the answer on the same connection. */
  String run(String cmd, boolean ask) throws Exception {
    try (Socket s = new Socket()) {
      try { s.connect(new InetSocketAddress("127.0.0.1", 5555), 3000); } catch (IOException e) { throw new Unreachable(e); }
      s.setSoTimeout(15000); DataInputStream in = new DataInputStream(new BufferedInputStream(s.getInputStream())); OutputStream out = s.getOutputStream();
      send(out, CNXN, 0x01000000, 256 * 1024, "host::spike\0".getBytes("UTF-8"));
      boolean signed = false;
      while (true) {
        Msg m = read(in);
        if (m.cmd == CNXN) { if (asking == s) asking = null; break; }
        if (m.cmd != AUTH || m.a0 != 1) throw new IOException("unexpected reply from adbd");
        if (!signed) { signed = true; Signature g = Signature.getInstance("NONEwithRSA"); g.initSign(priv); g.update(SHA1); g.update(m.data); send(out, AUTH, 2, 0, g.sign()); }
        else { if (!ask) throw new NeedsApproval(); ask = false; asking = s; s.setSoTimeout(600000); send(out, AUTH, 3, 0, publicKey()); }
      }
      s.setSoTimeout(60000); send(out, OPEN, 1, 0, ("shell:" + cmd + "\0").getBytes("UTF-8"));
      ByteArrayOutputStream b = new ByteArrayOutputStream();
      while (true) { Msg m = read(in); if (m.cmd == WRTE) { b.write(m.data); send(out, OKAY, 1, m.a0, new byte[0]); } else if (m.cmd == CLSE) return b.toString("UTF-8"); }
    }
  }
  private static final class Msg { int cmd, a0; byte[] data; }
  private static Msg read(DataInputStream in) throws IOException {
    byte[] h = new byte[24]; in.readFully(h); ByteBuffer b = ByteBuffer.wrap(h).order(ByteOrder.LITTLE_ENDIAN); Msg m = new Msg(); m.cmd = b.getInt(); m.a0 = b.getInt(); b.getInt(); int n = b.getInt();
    if (n < 0 || n > 1 << 20) throw new IOException("bad packet"); m.data = new byte[n]; in.readFully(m.data); return m;
  }
  private static void send(OutputStream o, int cmd, int a0, int a1, byte[] d) throws IOException {
    int sum = 0; for (byte x : d) sum += x & 255;
    ByteBuffer b = ByteBuffer.allocate(24 + d.length).order(ByteOrder.LITTLE_ENDIAN); b.putInt(cmd).putInt(a0).putInt(a1).putInt(d.length).putInt(sum).putInt(~cmd).put(d); o.write(b.array()); o.flush();
  }
  /** Android's RSAPublicKey struct: word count, n0inv, modulus, R^2 mod n, exponent, all little endian. */
  private byte[] publicKey() throws IOException {
    BigInteger n = pub.getModulus(), w = BigInteger.ONE.shiftLeft(32); ByteBuffer b = ByteBuffer.allocate(524).order(ByteOrder.LITTLE_ENDIAN);
    b.putInt(64).putInt(w.subtract(n.mod(w).modInverse(w)).intValue()); le(b, n); le(b, BigInteger.ONE.shiftLeft(4096).mod(n)); b.putInt(pub.getPublicExponent().intValue());
    return (Base64.encodeToString(b.array(), Base64.NO_WRAP) + " spike@projector\0").getBytes("UTF-8");
  }
  private static void le(ByteBuffer b, BigInteger v) { byte[] a = v.toByteArray(), o = new byte[256]; for (int i = 0; i < 256 && i < a.length; i++) o[i] = a[a.length - 1 - i]; b.put(o); }
}
