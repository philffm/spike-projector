/** One kind of projector. To support another brand, add a subclass and list it in ALL. See docs/drivers.md. */
abstract class Projector {
  static final Projector[] ALL = {new Xgimi()};
  private static Projector found;
  static Projector get() {
    if (found == null) for (Projector p : ALL) if (p.here()) { found = p; break; }
    if (found == null) throw new IllegalStateException("unsupported projector: " + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL);
    return found;
  }
  /** True only if this projector's interface is really there. Must not change anything. */
  abstract boolean here();
  /** x,y of top left, top right, bottom left, bottom right, on a 1920 x 1080 picture. */
  abstract int[] corners() throws Exception;
  /** Writes the corners. The caller reads them back and restores the old ones on a mismatch. */
  abstract void set(int[] c) throws Exception;
  /** Starts the projector's own automatic correction, or opens its manual one. */
  abstract void auto() throws Exception;
  abstract void manual() throws Exception;
  /** True if motion() works. Without it there is no tilt and no question after a move. */
  boolean senses() { return false; }
  /** {acceleration, rotation}, raw values of three axes each. */
  double[][] motion() throws Exception { throw new IllegalStateException("no motion sensor"); }
  /** Part of the package name of the correction menu, so that Spike does not open on top of it. */
  String menu() { return null; }
  /** Automatic correction at startup and after a move could overwrite a place. */
  String autoState() throws Exception { return "unknown"; }
  void autoSwitch(boolean on) throws Exception { throw new IllegalStateException("not available on this projector"); }
}
