import eu.byphil.spike.Icons; import java.io.*; import java.lang.reflect.*; import java.nio.file.*; import java.util.*; import java.util.regex.*;
import org.json.*;
/** Spike's preset tool. Runs with ADB shell rights through app_process; Projector holds what differs between brands. */
public class Kst {
  static final Path DIR = Paths.get(System.getenv("KST_DIR") != null ? System.getenv("KST_DIR") : "/data/local/tmp/kst/presets"), LAST = Paths.get("/data/local/tmp/kst/last.json");
  static final int CLEAR = 7, MARGIN = 4;  // dB
  static final double TILT = 1.0;         // degrees

  static int[] corners() throws Exception { return Projector.get().corners(); }
  static void plausible(int[] c) {
    if (c.length != 8) throw new IllegalArgumentException("need 8 corner values");
    for (int i = 0; i < 8; i++) if (c[i] < 0 || c[i] > (i % 2 == 0 ? 1919 : 1079)) throw new IllegalArgumentException("corner out of range: " + Arrays.toString(c));
    if (c[2]-c[0] < 200 || c[6]-c[4] < 200 || c[5]-c[1] < 150 || c[7]-c[3] < 150) throw new IllegalArgumentException("implausible corners: " + Arrays.toString(c));
  }
  /** Checks, writes and reads back. */
  static boolean write(int[] c) throws Exception {
    plausible(c); Projector.get().set(c);
    for (int i = 0; i < 15; i++) { Thread.sleep(200); if (Arrays.equals(c, corners())) return true; }
    return false;
  }
  static void change(int[] want) throws Exception {
    int[] old = corners();
    if (Arrays.equals(old, want)) { System.out.println("already in place " + Arrays.toString(want)); return; }
    Files.write(LAST, new JSONObject().put("corners", arr(old)).toString().getBytes("UTF-8"));
    if (write(want)) { System.out.println("applied and verified " + Arrays.toString(want)); return; }
    boolean back = write(old); throw new IllegalStateException("read-back mismatch; previous corners restored=" + back);
  }
  static JSONArray arr(int[] a) { JSONArray j = new JSONArray(); for (int v : a) j.put(v); return j; }
  static int[] ints(JSONArray j) throws Exception { int[] a = new int[j.length()]; for (int i = 0; i < a.length; i++) a[i] = j.getInt(i); return a; }

  /** Averaged gravity vector. Shows how the projector is tilted, not which way it faces. */
  static double[] tilt() throws Exception {
    Projector p = Projector.get(); if (!p.senses()) return null; double[] v = new double[3]; int n = 0;
    for (int i = 0; i < 12; i++) { try { double[][] m = p.motion(); for (int k = 0; k < 3; k++) v[k] += m[0][k]; n++; } catch (IllegalStateException e) { } Thread.sleep(80); }
    if (n == 0) return null; for (int k = 0; k < 3; k++) v[k] /= n; return v;
  }
  static double len(double[] v) { return Math.sqrt(v[0]*v[0] + v[1]*v[1] + v[2]*v[2]); }
  static double angle(double[] a, double[] b) { return Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, (a[0]*b[0] + a[1]*b[1] + a[2]*b[2]) / len(a) / len(b))))); }
  /** Degrees between now and the saved tilt, or -1 if either is missing. */
  static double off(double[] now, JSONObject p) throws Exception { JSONArray t = p.optJSONArray("tilt"); return now == null || t == null ? -1 : angle(now, new double[]{t.getDouble(0), t.getDouble(1), t.getDouble(2)}); }

  static String sh(String c) throws Exception {
    Process p = new ProcessBuilder("sh", "-c", c).redirectErrorStream(true).start();
    ByteArrayOutputStream o = new ByteArrayOutputStream(); byte[] b = new byte[8192]; int n;
    try (InputStream i = p.getInputStream()) { while ((n = i.read(b)) > 0) o.write(b, 0, n); }
    p.waitFor(); return o.toString("UTF-8");
  }
  static final Pattern AP = Pattern.compile("^\\s+((?:[0-9a-f]{2}:){5}[0-9a-f]{2})\\s+(\\d+)\\s+(-\\d+)\\s+\\S+\\s+(\\S.*?)\\s+\\[", Pattern.MULTILINE);
  /** bssid -> {median rssi, freq, ssid} over n scans. */
  static Map<String, Object[]> scan(int n) throws Exception {
    Map<String, List<Integer>> r = new HashMap<>(); Map<String, Object[]> meta = new HashMap<>();
    for (int i = 0; i < n; i++) {
      Matcher m = AP.matcher(sh("cmd wifi start-scan >/dev/null 2>&1; sleep 4; cmd wifi list-scan-results"));
      while (m.find()) { r.computeIfAbsent(m.group(1), k -> new ArrayList<>()).add(Integer.parseInt(m.group(3))); meta.put(m.group(1), new Object[]{0, Integer.parseInt(m.group(2)), m.group(4)}); }
    }
    for (Map.Entry<String, List<Integer>> e : r.entrySet()) { Collections.sort(e.getValue()); meta.get(e.getKey())[0] = e.getValue().get(e.getValue().size()/2); }
    return meta;
  }
  static String speaker() throws Exception {
    String d = sh("dumpsys bluetooth_manager"); int a = d.indexOf("Profile: A2dpService"); if (a < 0) return null;
    Matcher m = Pattern.compile("mActiveDevice: \\S*([0-9A-F]{2}:[0-9A-F]{2})\\b").matcher(d.substring(a, Math.min(d.length(), a + 600))); if (!m.find()) return null;
    Matcher b = Pattern.compile("(?m)^\\s+\\S*" + m.group(1) + " \\[[^\\]]*\\] (.+)$").matcher(d); return b.find() ? b.group(1).trim() : null;
  }
  static Map<String, JSONObject> presets() throws Exception {
    Map<String, JSONObject> r = new TreeMap<>(); File[] f = DIR.toFile().listFiles((d, n) -> n.endsWith(".json"));
    if (f != null) for (File x : f) r.put(x.getName().replace(".json", ""), new JSONObject(new String(Files.readAllBytes(x.toPath()), "UTF-8")));
    return r;
  }
  // ---- recognition: compares now with the saved position and with positions you confirmed later ----
  static JSONArray wifiJson(Map<String, Object[]> m) throws Exception { JSONArray w = new JSONArray(); for (Map.Entry<String, Object[]> e : m.entrySet()) if ((Integer) e.getValue()[0] >= -82) w.put(new JSONObject().put("bssid", e.getKey()).put("rssi", e.getValue()[0])); return w; }
  static double wifiOff(JSONArray w, Map<String, Object[]> now) throws Exception {
    double sum = 0, wt = 0; int seen = 0;
    for (int i = 0; i < w.length(); i++) { JSONObject a = w.getJSONObject(i); double was = a.getDouble("rssi"), k = Math.max(1, 90 + was); Object[] n = now.get(a.getString("bssid")); if (n != null) seen++; sum += k * Math.abs(was - (n == null ? -92 : (Integer) n[0])); wt += k; }
    return seen == 0 ? 99 : sum / wt;
  }
  /** Mean of the two closest, so one wrong confirmation cannot decide alone. */
  static double closest(List<Double> v) { if (v.isEmpty()) return -1; Collections.sort(v); return v.size() == 1 ? v.get(0) : (v.get(0) + v.get(1)) / 2; }
  static JSONArray seen(String id) throws Exception { Path f = DIR.resolve(id + ".seen"); return Files.exists(f) ? new JSONArray(text(f)) : new JSONArray(); }
  static final int KEEP = 12;
  static void learn(String id) throws Exception {
    JSONObject p = presets().get(id); if (p == null) throw new IllegalArgumentException("no preset " + id);
    String w = System.getenv("KST_WAIT"); Thread.sleep(w == null ? 20000 : Long.parseLong(w)); int[] c = ints(p.getJSONArray("corners"));
    if (!Arrays.equals(c, corners())) { System.out.println("not learned: picture changed"); return; }
    double[] before = tilt(); Map<String, Object[]> m = scan(1); JSONObject o = new JSONObject().put("at", System.currentTimeMillis()).put("wifi", wifiJson(m)); double[] t = tilt();
    if (m.isEmpty() || !Arrays.equals(c, corners()) || (t != null && before != null && angle(t, before) > .5)) { System.out.println("not learned: moved or no Wi-Fi"); return; }
    if (t != null) o.put("tilt", tiltJson());
    JSONArray old = seen(id), n = new JSONArray(); for (int i = Math.max(0, old.length() - KEEP + 1); i < old.length(); i++) n.put(old.get(i)); n.put(o);
    if (!presets().containsKey(id)) return; Path f = DIR.resolve(id + ".seen"), tmp = DIR.resolve(id + ".seen.tmp"); Files.write(tmp, n.toString().getBytes("UTF-8")); Files.move(tmp, f, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    System.out.println("learned " + id + " (" + n.length() + ")");
  }
  static void detect(boolean apply, boolean moved) throws Exception {
    Map<String, Object[]> now = scan(1); String sp = speaker(); if (now.isEmpty()) throw new IllegalStateException("no Wi-Fi scan results; picture left alone");
    double[] g = tilt(); int[] cur = corners(); List<Object[]> s = new ArrayList<>(); // wifi, tilt or -1, id, preset, order
    for (Map.Entry<String, JSONObject> e : presets().entrySet()) {
      JSONObject p = e.getValue(); JSONArray obs = seen(e.getKey()); List<Double> w = new ArrayList<>(), t = new ArrayList<>();
      if (p.optJSONArray("wifi") != null && p.getJSONArray("wifi").length() > 0) w.add(wifiOff(p.getJSONArray("wifi"), now)); double b = off(g, p); if (b >= 0) t.add(b);
      for (int i = 0; i < obs.length(); i++) { JSONObject o = obs.getJSONObject(i); w.add(wifiOff(o.getJSONArray("wifi"), now)); double x = off(g, o); if (x >= 0) t.add(x); }
      if (w.isEmpty()) continue; double ws = closest(w), ts = closest(t); if (sp != null && sp.equals(p.optString("speaker", null))) ws = Math.max(0, ws - 1);
      // Only for the order of guesses: tilt counts most, then habit; after a move, the place it just left is less likely.
      double order = ws + 3 * (ts < 0 ? 2 : Math.min(ts, 6)) - Math.min(1.5, .15 * obs.length()) + (moved && Arrays.equals(cur, ints(p.getJSONArray("corners"))) ? 2 : 0);
      s.add(new Object[]{ws, ts, e.getKey(), p, order}); System.out.printf(Locale.ROOT, "%s  wifi %.1f dB  tilt %s  confirmed %d%n", e.getKey(), ws, ts < 0 ? "not saved" : String.format(Locale.ROOT, "%.1f", ts), obs.length());
    }
    s.sort((a, b) -> Double.compare((Double) a[0], (Double) b[0]));
    if (s.isEmpty() || (Double) s.get(0)[0] > CLEAR) { System.out.println("RESULT none"); return; }
    double best = (Double) s.get(0)[0]; List<Object[]> near = new ArrayList<>(); boolean all = true; for (Object[] x : s) if ((Double) x[0] - best < MARGIN) { near.add(x); all &= (Double) x[1] >= 0; }
    near.sort((a, b) -> Double.compare((Double) a[4], (Double) b[4]));
    if (near.size() > 1) {
      List<Double> t = new ArrayList<>(); for (Object[] x : near) t.add((Double) x[1]); double top = t.remove(0);
      if (!(all && top <= TILT && Collections.min(t) - top >= TILT)) { StringBuilder b = new StringBuilder("RESULT ambiguous"); for (Object[] x : near) b.append(' ').append(x[2]); System.out.println(b); return; }
    }
    double o = (Double) near.get(0)[1]; System.out.println("RESULT match " + near.get(0)[2] + " " + (o < 0 ? "na" : String.format(Locale.ROOT, "%.1f", o)));
    if (apply && o > TILT) System.out.println("not applied: tilt differs from the saved position"); else if (apply) change(ints(((JSONObject) near.get(0)[3]).getJSONArray("corners")));
  }
  static void akShow() throws Exception { System.out.println("auto-keystone " + Projector.get().autoState()); }
  static final int COLORS = 6;
  static int color(String id, JSONObject p) { return p.optInt("color", Math.floorMod(id.hashCode(), COLORS)); }
  /** meta <id> color=0..5 | icon=<one of Icons.ID> | plan=x,y,dir | plan=none | tilt=now (only while this preset is the active picture) */
  static void meta(String i, String[] a) throws Exception {
    JSONObject p = presets().get(i); if (p == null) throw new IllegalArgumentException("no preset " + i);
    for (int n = 2; n < a.length; n++) {
      if (a[n].matches("color=[0-5]")) p.put("color", a[n].charAt(6) - '0');
      else if (a[n].startsWith("icon=") && Icons.known(a[n].substring(5))) p.put("icon", a[n].substring(5));
      else if (a[n].matches("sound=(builtin|" + MAC + ")")) p.put("sound", a[n].substring(6));
      else if (a[n].equals("plan=none")) p.remove("plan");
      else if (a[n].matches("plan=([0-9]|1[0-9]|2[0-4]),([0-9]|1[0-4]),([0-9]{1,2}|[12][0-9]{2}|3[0-5][0-9])")) p.put("plan", a[n].substring(5));
      else if (a[n].equals("tilt=now")) { if (!Arrays.equals(corners(), ints(p.getJSONArray("corners")))) throw new IllegalStateException("not the active picture"); p.put("tilt", tiltJson()); }
      else throw new IllegalArgumentException("bad value " + a[n]);
    }
    put(i, p); System.out.println("updated " + i);
  }
  static JSONArray tiltJson() throws Exception { double[] t = tilt(); if (t == null) throw new IllegalStateException("no tilt reading"); JSONArray j = new JSONArray(); for (double v : t) j.put(Math.round(v * 10) / 10.0); return j; }
  static void put(String i, JSONObject p) throws Exception { Path f = DIR.resolve(i + ".json"), t = DIR.resolve(i + ".tmp"); Files.write(t, p.toString(2).getBytes("UTF-8")); Files.move(t, f, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
  /** Starts the projector's own correction. The corners before it are kept, so undo brings them back. */
  static void correct(String how) throws Exception {
    int[] old = corners(); byte[] keep = new JSONObject().put("corners", arr(old)).toString().getBytes("UTF-8");
    if (how.equals("manual")) { Files.write(LAST, keep); Projector.get().manual(); System.out.println("CORRECT opened"); return; }
    if (!how.equals("auto")) throw new IllegalArgumentException("correct auto|manual");
    Files.write(LAST, keep); Projector.get().auto();
    int[] c = old; boolean changed = false; int same = 0; // done when the corners changed and then stayed put for 4 s
    for (int i = 0; i < 60; i++) { Thread.sleep(500); int[] n = corners(); if (Arrays.equals(n, c)) same++; else { same = 0; changed = true; c = n; } if (changed && same >= 8) break; }
    System.out.println("CORRECT " + (changed && !Arrays.equals(c, old) ? "changed " : "same ") + Arrays.toString(c));
  }

  // ---- Bluetooth sound ----
  static final String MAC = "([0-9A-F]{2}:){5}[0-9A-F]{2}";
  /** Presents this process as the shell package it really runs as; Bluetooth checks that. */
  static class Shell extends android.content.ContextWrapper {
    Shell(android.content.Context b) { super(b); }
    @Override public String getPackageName() { return "com.android.shell"; }
    @Override public String getOpPackageName() { return "com.android.shell"; }
    @Override public android.content.Context getApplicationContext() { return this; }
    @Override public android.content.AttributionSource getAttributionSource() { return new android.content.AttributionSource.Builder(android.os.Process.myUid()).setPackageName("com.android.shell").build(); }
  }
  interface Bt { void run(android.bluetooth.BluetoothAdapter ad, android.bluetooth.BluetoothProfile p) throws Exception; }
  /** Needs the main looper, so this ends the process when the work is done. */
  static void bt(Bt w) throws Exception {
    android.os.Looper.prepareMainLooper(); Class<?> at = Class.forName("android.app.ActivityThread"); at.getMethod("initializeMainlineModules").invoke(null);
    android.content.Context c = new Shell((android.content.Context) at.getMethod("getSystemContext").invoke(at.getMethod("systemMain").invoke(null)));
    Constructor<android.bluetooth.BluetoothManager> k = android.bluetooth.BluetoothManager.class.getDeclaredConstructor(android.content.Context.class); k.setAccessible(true); android.bluetooth.BluetoothAdapter ad = k.newInstance(c).getAdapter();
    if (ad == null || !ad.isEnabled()) throw new IllegalStateException("Bluetooth is off");
    ad.getProfileProxy(c, new android.bluetooth.BluetoothProfile.ServiceListener() {
      public void onServiceConnected(int n, android.bluetooth.BluetoothProfile p) { new Thread(() -> { int rc = 0; try { w.run(ad, p); } catch (Throwable t) { if (t instanceof InvocationTargetException) t = t.getCause(); System.out.println("ERROR " + t); rc = 1; } System.out.flush(); Runtime.getRuntime().halt(rc); }).start(); }
      public void onServiceDisconnected(int n) { }
    }, android.bluetooth.BluetoothProfile.A2DP);
    Thread t = new Thread(() -> { try { Thread.sleep(40000); } catch (InterruptedException e) { } System.out.println("ERROR Bluetooth did not answer"); System.out.flush(); Runtime.getRuntime().halt(1); }); t.setDaemon(true); t.start(); android.os.Looper.loop();
  }
  static boolean call(Object p, String m, android.bluetooth.BluetoothDevice d) throws Exception { return (Boolean) p.getClass().getMethod(m, android.bluetooth.BluetoothDevice.class).invoke(p, d); }
  static boolean reach(android.bluetooth.BluetoothProfile p, android.bluetooth.BluetoothDevice d) throws Exception {
    if (p.getConnectionState(d) == 2) return true;
    Object policy = p.getClass().getMethod("getConnectionPolicy", android.bluetooth.BluetoothDevice.class).invoke(p, d);
    if ((Integer) policy != 100) p.getClass().getMethod("setConnectionPolicy", android.bluetooth.BluetoothDevice.class, int.class).invoke(p, d, 100); else call(p, "connect", d);
    for (int i = 0, idle = 0; i < 50; i++) { Thread.sleep(250); int s = p.getConnectionState(d); if (s == 2) return true; idle = s == 0 ? idle + 1 : 0; if (idle > 12) return false; } return false;
  }
  static void speakers() throws Exception { bt((ad, p) -> { boolean any = !p.getConnectedDevices().isEmpty(); System.out.println("builtin\t\t" + (any ? 0 : 1)); for (android.bluetooth.BluetoothDevice d : ad.getBondedDevices()) if (d.getBluetoothClass() != null && d.getBluetoothClass().getMajorDeviceClass() == 0x400) System.out.println(d.getAddress() + "\t" + String.valueOf(d.getName()).replaceAll("\\s+", " ") + "\t" + (p.getConnectionState(d) == 2 ? 1 : 0)); }); }
  /** Switches the sound; if the new speaker cannot be reached, goes back to the one before. */
  static void sound(String to, String place) throws Exception {
    if (!to.matches("builtin|" + MAC)) throw new IllegalArgumentException("sound builtin|<address> [place]");
    if (place != null) meta(place, new String[]{"meta", place, "sound=" + to});
    bt((ad, p) -> {
      android.bluetooth.BluetoothDevice want = null, was = p.getConnectedDevices().isEmpty() ? null : p.getConnectedDevices().get(0);
      if (!to.equals("builtin")) { for (android.bluetooth.BluetoothDevice d : ad.getBondedDevices()) if (d.getAddress().equals(to)) want = d; if (want == null) throw new IllegalStateException("speaker is not paired"); }
      if (was != null && !was.equals(want)) { call(p, "disconnect", was); for (int i = 0; i < 20 && p.getConnectionState(was) != 0; i++) Thread.sleep(200); }
      boolean ok = want == null ? p.getConnectedDevices().isEmpty() : reach(p, want); if (!ok && was != null && want != null) reach(p, was);
      System.out.println("SOUND " + (ok ? "ok" : "unreachable"));
    });
  }

  // ---- movement watcher: asks for the place once the projector stands still again ----
  static final Path HOME = Paths.get("/data/local/tmp/kst"), PID = HOME.resolve("watch.pid"), STILL = HOME.resolve("still.json"), LOG = HOME.resolve("watch.log");
  static final double TURN = 120, CALM = 80; // raw rotation units above rest; tune with watch.log
  static String text(Path p) throws Exception { return Files.exists(p) ? new String(Files.readAllBytes(p), "UTF-8").trim() : ""; }
  /** Pid of the running watcher, or null. Checks the process really is ours. */
  static String watcher() throws Exception { String pid = text(PID).split(" ")[0]; if (!pid.matches("\\d+")) return null; Path c = Paths.get("/proc/" + pid + "/cmdline"); try { String l = new String(Files.readAllBytes(c), "UTF-8").replace('\0', ' '); return l.contains("Kst watch run") ? pid : null; } catch (IOException e) { return null; } }
  static void watch(String m) throws Exception {
    String pid = watcher(), cp = System.getenv("CLASSPATH");
    if (m.equals("run")) { watchRun(); return; }
    if (m.equals("off") || (m.equals("on") && pid != null && !text(PID).endsWith(" " + cp))) { if (pid != null) { sh("kill " + pid); Thread.sleep(300); } Files.deleteIfExists(PID); pid = null; }
    if (m.equals("on") && pid == null && Projector.get().senses()) { new ProcessBuilder("sh", "-c", "setsid app_process / Kst watch run </dev/null >/dev/null 2>&1 &").start().waitFor(); for (int i = 0; i < 20 && (pid = watcher()) == null; i++) Thread.sleep(200); if (pid == null) throw new IllegalStateException("watcher did not start"); }
    System.out.println("watch " + (pid == null ? "off" : "on " + pid));
  }
  static void log(String s) { try { if (Files.exists(LOG) && Files.size(LOG) > 100000) Files.delete(LOG); Files.write(LOG, (new Date() + "  " + s + "\n").getBytes("UTF-8"), StandardOpenOption.CREATE, StandardOpenOption.APPEND); } catch (IOException e) { } }
  static void keep(double[] a) throws Exception { JSONArray j = new JSONArray(); for (double v : a) j.put(v); Files.write(STILL, j.toString().getBytes("UTF-8")); }
  static boolean ask(String why) throws Exception {
    if (!sh("dumpsys power | grep mWakefulness=").contains("Awake")) return false;
    String menu = Projector.get().menu(); if (menu != null && sh("dumpsys activity activities 2>/dev/null | grep topResumed").contains(menu)) { log("keystone menu open, not asking: " + why); return true; }
    log("asking: " + why); sh("input keyevent KEYCODE_WAKEUP; am start -f 0x10000000 -n eu.byphil.spike/.Main --ez moved true"); return true;
  }
  static void watchRun() throws Exception {
    Files.write(PID, (android.os.Process.myPid() + " " + System.getenv("CLASSPATH")).getBytes("UTF-8")); log("watching");
    double[] rest = null, a = null, bias = null; String saved = text(STILL), due = null; if (!saved.isEmpty()) { JSONArray j = new JSONArray(saved); rest = new double[]{j.getDouble(0), j.getDouble(1), j.getDouble(2)}; }
    // Compares averages over 2 s, so fan or mattress vibration does not count as movement.
    final int N = 20; double[][] acc = new double[N][]; int n = 0, turning = 0, wait = 0, busy = 0; double peak = 0; long beat = 0;
    while (true) {
      Thread.sleep(100); double[][] m;
      try { m = Projector.get().motion(); } catch (Throwable t) { Thread.sleep(5000); continue; }
      if (bias == null) bias = m[1].clone();
      acc[n++ % N] = m[0]; double dev = 0; for (int k = 0; k < 3; k++) dev = Math.max(dev, Math.abs(m[1][k] - bias[k]));
      peak = Math.max(peak, dev); if (dev > TURN) turning++;
      busy = dev > CALM ? 0 : busy + 1; if (busy > N) for (int k = 0; k < 3; k++) bias[k] += .02 * (m[1][k] - bias[k]);
      // A wrong resting value would block everything, so relearn it if the rotation reading stays constant.
      if (busy == 0 && ++beat > 100 && turning == 0) { bias = m[1].clone(); beat = 0; } else if (busy > 0) beat = 0;
      if (n < N || busy < N) continue;
      double[] older = mean(acc, n, N / 2, N), newer = mean(acc, n, 0, N / 2); if (angle(older, newer) > .4) continue;
      a = mean(acc, n, 0, N); if (rest == null) { rest = a; keep(rest); }
      double off = angle(a, rest);
      if (off > TILT || turning >= 3) { due = String.format(Locale.ROOT, "tilt %.1f deg, turn samples %d, peak %.0f", off, turning, peak); rest = a; keep(rest); wait = 0; }
      else if (peak > TURN) log(String.format(Locale.ROOT, "ignored: tilt %.1f deg, turn samples %d, peak %.0f", off, turning, peak));
      turning = 0; peak = 0;
      if (due != null && --wait < 0) { if (ask(due)) due = null; else wait = 50; }
    }
  }
  /** Mean of the samples that are from..to steps old. */
  static double[] mean(double[][] b, int n, int from, int to) { double[] r = new double[3]; for (int i = from; i < to; i++) for (int k = 0; k < 3; k++) r[k] += b[Math.floorMod(n - 1 - i, b.length)][k] / (to - from); return r; }
  static String id(String s) { if (!s.matches("[a-z0-9-]{1,64}")) throw new IllegalArgumentException("id: a-z, 0-9 and - only"); return s; }

  public static void main(String[] a) {
    int rc = 0;
    try {
      Files.createDirectories(DIR); String c = a.length == 0 ? "status" : a[0];
      switch (c) {
        case "status": System.out.println("corners " + Arrays.toString(corners())); System.out.println("speaker " + speaker()); System.out.println("tilt " + Arrays.toString(tilt())); akShow(); break;
        case "list": for (Map.Entry<String, JSONObject> e : presets().entrySet()) System.out.println(e.getKey() + "  " + e.getValue().getString("name")); break;
        case "rows": { int[] k = corners(); for (Map.Entry<String, JSONObject> e : presets().entrySet()) System.out.println(e.getKey() + "\t" + e.getValue().getString("name").replaceAll("\\s+", " ") + "\t" + (Arrays.equals(k, ints(e.getValue().getJSONArray("corners"))) ? 1 : 0) + "\t" + color(e.getKey(), e.getValue()) + "\t" + e.getValue().optString("plan", "") + "\t" + e.getValue().optString("sound", "") + "\t" + e.getValue().optString("icon", "")); break; }
        case "meta": meta(id(a[1]), a); break;
        case "watch": watch(a[1]); break;
        case "correct": correct(a[1]); break;
        case "reset": { // deletes everything Spike stored; the picture stays as it is
          if (System.getenv("KST_DIR") == null) { watch("off"); for (Path f : new Path[]{LAST, STILL, LOG, PID}) Files.deleteIfExists(f); }
          try (DirectoryStream<Path> d = Files.newDirectoryStream(DIR, "*.{json,seen,bak,tmp}")) { for (Path f : d) Files.delete(f); } System.out.println("deleted everything"); break; }
        case "speakers": speakers(); break;
        case "sound": sound(a[1], a.length > 2 ? id(a[2]) : null); break;
        case "delete": Files.delete(DIR.resolve(id(a[1]) + ".json")); Files.deleteIfExists(DIR.resolve(a[1] + ".seen")); Files.deleteIfExists(DIR.resolve(a[1] + ".json.bak")); System.out.println("deleted " + a[1]); break;
        case "save": {
          String i = id(a[1]); Path f = DIR.resolve(i + ".json"); if (Files.exists(f) && !(a.length > 3 && a[3].equals("--replace"))) throw new IllegalStateException("exists; add --replace");
          JSONArray w = new JSONArray(); for (Map.Entry<String, Object[]> e : scan(3).entrySet()) if ((Integer) e.getValue()[0] >= -82) w.put(new JSONObject().put("bssid", e.getKey()).put("rssi", e.getValue()[0]).put("freq", e.getValue()[1]).put("ssid", e.getValue()[2]));
          int[] k = corners(); plausible(k); JSONObject j = new JSONObject().put("name", a[2]).put("device", android.os.Build.MODEL).put("kstMode", 0).put("corners", arr(k)).put("wifi", w); String sp = speaker(); if (sp != null) j.put("speaker", sp);
          double[] t = tilt(); if (t != null) { JSONArray ta = new JSONArray(); for (double v : t) ta.put(Math.round(v * 10) / 10.0); j.put("tilt", ta); }
          if (Files.exists(f)) Files.copy(f, DIR.resolve(i + ".json.bak"), StandardCopyOption.REPLACE_EXISTING);
          Map<String, JSONObject> had = presets(); JSONObject old = had.remove(i);
          if (old != null) { j.put("color", color(i, old)); if (old.has("plan")) j.put("plan", old.getString("plan")); if (old.has("sound")) j.put("sound", old.getString("sound")); if (old.has("icon")) j.put("icon", old.getString("icon")); }
          else { int c0 = 0; Set<Integer> used = new HashSet<>(); for (Map.Entry<String, JSONObject> e : had.entrySet()) used.add(color(e.getKey(), e.getValue())); while (c0 < COLORS - 1 && used.contains(c0)) c0++; j.put("color", c0); }
          put(i, j); Files.deleteIfExists(DIR.resolve(i + ".seen")); System.out.println("saved " + i + " " + Arrays.toString(k)); break; }
        case "apply": { JSONObject p = presets().get(id(a[1])); if (p == null) throw new IllegalArgumentException("no preset " + a[1]); change(ints(p.getJSONArray("corners"))); break; }
        case "undo": change(ints(new JSONObject(new String(Files.readAllBytes(LAST), "UTF-8")).getJSONArray("corners"))); break;
        case "detect": { List<String> o = Arrays.asList(a); detect(o.contains("--apply"), o.contains("--moved")); break; }
        case "learn": id(a[1]); if (a.length > 2 && a[2].equals("--later")) { new ProcessBuilder("sh", "-c", "setsid app_process / Kst learn " + a[1] + " </dev/null >/dev/null 2>&1 &").start().waitFor(); System.out.println("learning later"); } else learn(a[1]); break;
        case "ak": if (a.length > 1) { if (!a[1].matches("on|off")) throw new IllegalArgumentException("ak on|off"); boolean on = a[1].equals("on"); Projector.get().autoSwitch(on); Thread.sleep(500); } akShow(); break;
        default: throw new IllegalArgumentException("status | list | save <id> <name> [--replace] | apply <id> | delete <id> | meta <id> color=N icon=NAME plan=x,y,dir tilt=now | watch on/off/status | speakers | reset | correct auto/manual | sound builtin/<address> [place] | rows | undo | detect [--apply] [--moved] | learn <id> [--later] | ak [on|off]");
      }
    } catch (Throwable t) { if (t instanceof InvocationTargetException) t = t.getCause(); System.out.println("ERROR " + t); rc = 1; }
    System.out.flush(); Runtime.getRuntime().halt(rc);
  }
}
