package eu.byphil.spike;
import android.content.res.ColorStateList; import android.graphics.Typeface; import android.graphics.drawable.GradientDrawable; import android.text.*; import android.text.style.ForegroundColorSpan; import android.view.*; import android.view.inputmethod.EditorInfo; import android.widget.*;
/** The free version from GitHub: a small support.byphil in the corner of the home screen, and byphil's page behind it. */
final class Extra {
  static final int LABEL = R.string.support;
  private static final int INK = 0xff08090c, PAPER = 0xfff5f5f7, DIM = 0xffa9a9b3, PINK = 0xffff8fc9, PINK_LIGHT = 0xffc81f63;
  private static Typeface face;
  private static Typeface face(Main m) { if (face == null) face = new Typeface.Builder(m.getAssets(), "SpaceGrotesk.ttf").setFontVariationSettings("'wght' 700").setWeight(700).build(); return face; }
  /** byphil's wordmark: lower case, bold and tight, with the dot in pink. */
  private static TextView mark(Main m, float size, int text, int dot) { TextView t = m.tv("", size, text); t.setTypeface(face(m)); t.setLetterSpacing(-.045f); paint(t, dot); return t; }
  private static void paint(TextView t, int dot) { SpannableString s = new SpannableString("support.byphil"); s.setSpan(new ForegroundColorSpan(dot), 7, 8, 0); t.setText(s); }

  static boolean hidden(Main m) { return Main.prefs(m).getString("payment", null) != null; }
  static void corner(Main m) {
    if (hidden(m)) return;
    TextView t = mark(m, 20, Main.FG, PINK_LIGHT); t.setTag("#support"); t.setPadding(m.dp(14), m.dp(8), m.dp(14), m.dp(9)); t.setFocusable(true); t.setClickable(true); t.setDefaultFocusHighlightEnabled(false); t.setContentDescription(m.getString(LABEL));
    t.setOnFocusChangeListener((v, on) -> { GradientDrawable b = new GradientDrawable(); b.setCornerRadius(m.dp(8)); b.setColor(on ? INK : 0); t.setBackground(b); t.setTextColor(on ? PAPER : Main.FG); paint(t, on ? PINK : PINK_LIGHT); });
    t.setOnClickListener(v -> open(m));
    FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.END); p.setMargins(0, 0, m.dp(36), m.dp(29)); m.addContentView(t, p);
  }
  static void kept(Main m) { }

  static void open(Main m) {
    m.gen++; m.home = false; m.blank(); LinearLayout root = m.root; root.setBackgroundColor(INK);
    root.addView(mark(m, 22, PAPER, PINK));
    LinearLayout cols = new LinearLayout(m); cols.setGravity(Gravity.CENTER_VERTICAL); root.addView(cols, new LinearLayout.LayoutParams(-1, 0, 1));
    LinearLayout l = new LinearLayout(m); l.setOrientation(LinearLayout.VERTICAL); LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1); lp.rightMargin = m.dp(56); cols.addView(l, lp);
    TextView h = m.tv(m.getString(R.string.support_t), 38, PAPER); h.setTypeface(face(m)); h.setLetterSpacing(-.045f); h.setLineSpacing(0, .95f); l.addView(h);
    TextView x = m.tv(m.getString(R.string.support_h), 18, DIM); x.setPadding(0, m.dp(12), 0, m.dp(22)); l.addView(x);
    TextView note = m.tv(m.getString(hidden(m) ? R.string.paid_h : R.string.pay_h), 16, PAPER); l.addView(note);
    LinearLayout a = new LinearLayout(m); a.setGravity(Gravity.CENTER_VERTICAL); a.setPadding(0, m.dp(8), 0, 0); l.addView(a);
    View first;
    if (hidden(m)) { a.addView(button(m, R.string.show_again, () -> { Main.prefs(m).edit().remove("payment").apply(); m.start(); })); }
    else {
      EditText e = new EditText(m); e.setHint(R.string.pay_hint); e.setTextColor(PAPER); e.setHintTextColor(DIM); e.setTextSize(20); e.setSingleLine(); e.setBackgroundTintList(new ColorStateList(new int[][]{{android.R.attr.state_focused}, {}}, new int[]{PINK, DIM}));
      e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS); e.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
      LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(0, -2, 1); ep.rightMargin = m.dp(12); a.addView(e, ep);
      Runnable go = () -> { String id = e.getText().toString().trim(); if (plausible(id)) { Main.prefs(m).edit().putString("payment", id).apply(); m.load(() -> m.show(m.getString(R.string.hidden_t), m.getString(R.string.hidden_h), null)); } else { note.setText(R.string.pay_bad); note.setTextColor(PINK); e.requestFocus(); } };
      e.setOnEditorActionListener((v, k, ev) -> { if (k != EditorInfo.IME_ACTION_DONE) return false; go.run(); return false; }); a.addView(button(m, R.string.hide, go));
    }
    ImageView q = new ImageView(m); q.setImageResource(R.drawable.donate_qr); q.setContentDescription("byphil.eu/donate"); cols.addView(q, new LinearLayout.LayoutParams(m.dp(280), m.dp(280)));
    LinearLayout r = m.row(); r.addView(first = button(m, R.string.done, m::start)); first.requestFocus();
  }
  /** TODO: ask byphil.eu whether this payment exists. Until then any ID that looks like one hides the corner. */
  static boolean plausible(String id) { return id.matches("[A-Za-z0-9_-]{6,80}"); }

  private static View button(Main m, int s, Runnable r) {
    TextView t = m.tv(m.getString(s), 18, PAPER); t.setPadding(m.dp(18), m.dp(10), m.dp(18), m.dp(10)); t.setFocusable(true); t.setClickable(true); t.setDefaultFocusHighlightEnabled(false);
    View.OnFocusChangeListener f = (v, on) -> { GradientDrawable b = new GradientDrawable(); b.setCornerRadius(m.dp(8)); b.setColor(on ? PAPER : 0); b.setStroke(m.dp(1), on ? PAPER : 0xff55565e); t.setBackground(b); t.setTextColor(on ? INK : PAPER); }; f.onFocusChange(t, false); t.setOnFocusChangeListener(f);
    t.setOnClickListener(v -> r.run()); return t;
  }
}
