package eu.byphil.spike;
import android.content.*; import android.util.Log;
/** After a restart or an app update: starts the movement watcher again. Never triggers an approval prompt. */
public class Boot extends BroadcastReceiver {
  @Override public void onReceive(Context c, Intent i) {
    if (!(Intent.ACTION_BOOT_COMPLETED.equals(i.getAction()) || Intent.ACTION_MY_PACKAGE_REPLACED.equals(i.getAction())) || !Main.prefs(c).getBoolean("watch", true)) return;
    PendingResult r = goAsync();
    new Thread(() -> { try { Adb a = new Adb(c.getFilesDir()); for (int n = 0; n < 8; n++) { try { Log.i("Spike", "boot: " + a.run(Main.cmd(c, "watch", "on"), false)); break; } catch (Adb.NeedsApproval e) { Log.w("Spike", "boot: approval needed"); break; } catch (Exception e) { Thread.sleep(4000); } } } catch (Exception e) { Log.w("Spike", "boot", e); } finally { r.finish(); } }).start();
  }
}
