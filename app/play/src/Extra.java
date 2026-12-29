package eu.byphil.spike;
import android.content.Intent; import android.net.Uri; import android.util.Log;
import com.google.android.play.core.review.*;
/** The Google Play version: a rating instead of a donation. Google decides whether its dialog really appears. */
final class Extra {
  static final int LABEL = R.string.rate;
  /** The button opens the store page: the dialog must not hang on a button, because it may stay away. */
  static void open(Main m) { m.open(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + m.getPackageName())).setPackage("com.android.vending")); }
  static void corner(Main m) { }
  static void kept(Main m) {
    try {
      ReviewManager r = ReviewManagerFactory.create(m);
      r.requestReviewFlow().addOnCompleteListener(t -> {
        if (!t.isSuccessful() || m.isDestroyed() || !m.hasWindowFocus()) { Log.i("Spike", "review: not now"); return; }
        Main.prefs(m).edit().putBoolean("thanked", true).apply(); r.launchReviewFlow(m, t.getResult());
      });
    } catch (RuntimeException e) { Log.w("Spike", "review", e); }
  }
}
