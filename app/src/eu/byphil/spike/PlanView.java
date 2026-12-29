package eu.byphil.spike;
import android.content.Context; import android.graphics.*; import android.view.*; import java.util.*;
/** Optional room sketch: each place is a tape mark with a beam showing where the projector points. */
final class PlanView extends View {
  interface Pick { void apply(String[] p); void turning(); void placed(String[] p, String at); }
  static final int W = 24, H = 14;
  final List<String[]> on = new ArrayList<>(); final String[] edit; final Pick pick; final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); final Typeface face; final float d;
  int sel, x = 12, y = 7, dir = 0; boolean turn;
  PlanView(Context c, List<String[]> all, String[] edit, Typeface face, Pick pick) {
    super(c); this.edit = edit; this.face = face; this.pick = pick; d = getResources().getDisplayMetrics().density; setFocusable(true); setDefaultFocusHighlightEnabled(false);
    for (String[] q : all) if (!q[4].isEmpty() && q != edit) on.add(q);
    for (int i = 0; i < on.size(); i++) if (on.get(i)[2].equals("1")) sel = i;
    if (edit != null && !edit[4].isEmpty()) { int[] a = at(edit); x = a[0]; y = a[1]; dir = a[2]; }
  }
  static int[] at(String[] q) { String[] s = q[4].split(","); return new int[]{Integer.parseInt(s[0]), Integer.parseInt(s[1]), Integer.parseInt(s[2])}; }
  @Override public boolean onKeyDown(int k, KeyEvent e) {
    int dx = k == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : k == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : 0, dy = k == KeyEvent.KEYCODE_DPAD_UP ? -1 : k == KeyEvent.KEYCODE_DPAD_DOWN ? 1 : 0; boolean ok = k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER;
    if (dx == 0 && dy == 0 && !ok) return super.onKeyDown(k, e);
    if (ok) { if (e.getRepeatCount() > 0) return true; if (edit == null) { if (!on.isEmpty()) pick.apply(on.get(sel)); } else if (!turn) { turn = true; pick.turning(); } else pick.placed(edit, x + "," + y + "," + dir); }
    else if (edit == null) { if (!on.isEmpty()) sel = Math.floorMod(sel + dx + dy, on.size()); }
    else if (turn) dir = Math.floorMod(dir + 15 * (dx + dy), 360);
    else { x = Math.max(1, Math.min(W - 1, x + dx)); y = Math.max(1, Math.min(H - 1, y + dy)); }
    invalidate(); return true;
  }
  @Override protected void onDraw(Canvas c) {
    float u = Math.min((getWidth() - 8 * d) / W, (getHeight() - 8 * d) / H), ox = 4 * d, oy = 4 * d;
    p.setStyle(Paint.Style.FILL); p.setColor(0xFFC9C4B8); if (edit != null) for (int i = 1; i < W; i++) for (int j = 1; j < H; j++) c.drawCircle(ox + i * u, oy + j * u, 1.2f * d, p);
    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(4 * d); p.setColor(Main.FG); c.drawRect(ox, oy, ox + W * u, oy + H * u, p);
    c.save(); c.clipRect(ox, oy, ox + W * u, oy + H * u);
    for (int i = 0; i < on.size(); i++) if (i != sel || edit != null) { int[] a = at(on.get(i)); mark(c, on.get(i), ox + a[0] * u, oy + a[1] * u, a[2], u, false); }
    if (edit != null) mark(c, edit, ox + x * u, oy + y * u, dir, u, true); else if (!on.isEmpty()) { int[] a = at(on.get(sel)); mark(c, on.get(sel), ox + a[0] * u, oy + a[1] * u, a[2], u, true); }
    c.restore();
    String n = edit != null ? edit[1] : on.isEmpty() ? "" : on.get(sel)[1]; p.setStyle(Paint.Style.FILL); p.setTypeface(face); p.setTextSize(24 * d); p.setColor(Main.FG); float tx = ox + W * u + 22 * d, w = getWidth() - tx, ty = oy + 28 * d;
    StringBuilder line = new StringBuilder(); for (String s : n.split(" ")) { if (line.length() > 0 && p.measureText(line + " " + s) > w) { c.drawText(line.toString(), tx, ty, p); ty += 28 * d; line.setLength(0); } if (line.length() > 0) line.append(' '); line.append(s); } c.drawText(line.toString(), tx, ty, p);
  }
  /** dir 0 points up, clockwise. */
  void mark(Canvas c, String[] q, float cx, float cy, int a, float u, boolean strong) {
    int col = Main.TAPE[Main.col(q)]; c.save(); c.translate(cx, cy); c.rotate(a); p.setStyle(Paint.Style.FILL);
    Path b = new Path(); b.moveTo(0, 0); b.lineTo(-3.2f * u, -8 * u); b.lineTo(3.2f * u, -8 * u); b.close(); p.setColor(col); p.setAlpha(strong ? 150 : 50); c.drawPath(b, p); p.setAlpha(255);
    float r = .8f * u, l = .5f * u; p.setStyle(Paint.Style.STROKE); p.setStrokeWidth((strong ? 5 : 3) * d); p.setColor(col); for (int i = 0; i < 4; i++) { c.drawLine(-r, -r, -r + l, -r, p); c.drawLine(-r, -r, -r, -r + l, p); c.rotate(90); }
    p.setStyle(Paint.Style.FILL); p.setColor(Main.FG); c.drawRect(-.42f * u, -.42f * u, .42f * u, .42f * u, p); c.restore();
  }
}
