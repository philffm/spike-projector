package eu.byphil.spike;
import android.content.Context; import android.graphics.*; import android.graphics.drawable.Drawable;
/** A torn piece of coloured tape with a place's icon on it. */
final class Tape extends Drawable {
  private static final float[] EDGE = {0, .04f, .03f, 0, 1, 0, .97f, .34f, 1, .68f, .97f, 1, 0, 1, .03f, .66f, 0, .34f};
  private final Drawable icon; private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); private final Path path = new Path();
  Tape(Context c, String id, int color) { icon = c.getDrawable(res(c, "drawable", id)).mutate(); p.setColor(color); }
  static int name(Context c, String id) { return res(c, "string", id); }
  private static int res(Context c, String type, String id) { return c.getResources().getIdentifier("i_" + id, type, c.getPackageName()); }
  @Override protected void onBoundsChange(Rect b) {
    path.reset(); for (int i = 0; i < EDGE.length; i += 2) { float x = b.left + EDGE[i] * b.width(), y = b.top + EDGE[i + 1] * b.height(); if (i == 0) path.moveTo(x, y); else path.lineTo(x, y); } path.close();
    int m = Math.round(b.width() * .14f); icon.setBounds(b.left + m, b.top + m, b.right - m, b.bottom - m);
  }
  @Override public void draw(Canvas c) { c.drawPath(path, p); icon.draw(c); }
  @Override public void setAlpha(int a) { p.setAlpha(a); icon.setAlpha(a); }
  @Override public void setColorFilter(ColorFilter f) { p.setColorFilter(f); icon.setColorFilter(f); }
  @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
