package eu.byphil.spike;
/** The free version from GitHub: an optional way to support the project, with a code for the phone. */
final class Extra {
  static final int LABEL = R.string.support;
  static void open(Main m) { m.support(R.string.support, R.string.support_h, R.drawable.donate_qr, "byphil.eu/donate"); }
  /** Once, after the first restored picture that you kept. */
  static void kept(Main m) { Main.prefs(m).edit().putBoolean("thanked", true).apply(); m.support(R.string.fits_t, R.string.support_h, R.drawable.donate_qr, "byphil.eu/donate"); }
}
