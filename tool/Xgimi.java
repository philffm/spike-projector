import java.lang.reflect.*; import java.util.Arrays;
/** XGIMI projectors, through the vendor's own services. Tested on model G0035 with Android 14. */
class Xgimi extends Projector {
  static final int[] IDX = {0, 1, 9, 10}; // TL TR BL BR in the 9x9 grid
  static Object one(String c) throws Exception { return Class.forName("xgimi.hardware.gmpf." + c).getMethod("getInstance").invoke(null); }
  static Object disp() throws Exception { return one("DisplayManagerService"); }
  static Object grid() throws Exception { Object s = disp(); return s.getClass().getMethod("getCorrectKeystoneFullPiont", byte.class).invoke(s, (byte) 0); }
  static Object pt(Object g, int i) throws Exception { return Array.get(g.getClass().getField("pointData").get(g), i); }
  static Object ask(String svc, String m, Object... v) throws Exception { Object s = one(svc); return v.length == 0 ? s.getClass().getMethod(m).invoke(s) : s.getClass().getMethod(m, boolean.class).invoke(s, v); }

  @Override boolean here() { try { Class.forName("xgimi.hardware.gmpf.DisplayManagerService"); return true; } catch (Throwable t) { return false; } }
  @Override int[] corners() throws Exception {
    Object g = grid(); int[] r = new int[8];
    for (int i = 0; i < 4; i++) { Object p = pt(g, IDX[i]); r[2*i] = p.getClass().getField("S16X").getInt(p); r[2*i+1] = p.getClass().getField("S16Y").getInt(p); }
    return r;
  }
  /** The service returns false even on success, so only the caller's read-back counts. */
  @Override void set(int[] c) throws Exception {
    Object s = disp(), g = grid();
    for (int i = 0; i < 4; i++) { Object p = pt(g, IDX[i]); p.getClass().getField("S16X").setInt(p, c[2*i]); p.getClass().getField("S16Y").setInt(p, c[2*i+1]); }
    if (!(Boolean) s.getClass().getMethod("checkTrapezoidCoordinate", g.getClass()).invoke(s, g)) throw new IllegalArgumentException("projector rejected corners " + Arrays.toString(c));
    s.getClass().getMethod("setCorrectKeystoneFullPiont", byte.class, g.getClass()).invoke(s, (byte) 0, g);
  }
  @Override void auto() throws Exception { ask("ProjectorFocusManagerService", "autoKst"); }
  @Override void manual() throws Exception { String o = Kst.sh("am start -n com.xgimi.misckey/com.xgimi.keystone.activity.KeystoneActivity"); if (o.contains("Error") || o.contains("Exception")) throw new IllegalStateException(o.trim()); }
  @Override boolean senses() { return true; }
  @Override double[][] motion() throws Exception {
    Object m = ask("MotionDetectionManagerService", "getMotionDetection"); if (m == null) throw new IllegalStateException("no reading");
    double[][] r = new double[2][3]; String[] n = {"accData", "angData"};
    for (int j = 0; j < 2; j++) { Field f = m.getClass().getDeclaredField(n[j]); f.setAccessible(true); for (int k = 0; k < 3; k++) r[j][k] = Array.getDouble(f.get(m), k); }
    if (Kst.len(r[0]) < 1000) throw new IllegalStateException("no reading"); return r;
  }
  @Override String menu() { return "com.xgimi.misckey"; }
  @Override String autoState() throws Exception { return "startup=" + ask("GmFactoryManagerService", "getPowerOnAKFlag") + " motion=" + ask("MotionDetectionManagerService", "getAccTriggerAK") + " switchMode=" + ask("MotionDetectionManagerService", "getSwitchModeTriggerAK"); }
  @Override void autoSwitch(boolean on) throws Exception { ask("GmFactoryManagerService", "savePowerOnAKFlag", on); ask("MotionDetectionManagerService", "setAccTriggerAK", on); }
}
