package eu.byphil.spike;
import android.app.Activity; import android.content.res.ColorStateList; import android.graphics.*; import android.graphics.drawable.*; import android.os.Bundle; import android.text.InputType; import android.util.Log; import android.view.*; import android.view.inputmethod.EditorInfo; import android.widget.*;
import java.text.Normalizer; import java.util.*; import java.util.concurrent.*;
public class Main extends Activity {
  static final int BG = 0xFFECE8DF, FG = 0xFF17181A, DIM = 0xFF55534E;
  static final int[] TAPE = {0xFFFF6A4D, 0xFF6FA0FF, 0xFFF2C230, 0xFF5CC98A, 0xFFFF93C2, 0xFFB79CFF}, TAPE_NAME = {R.string.t0, R.string.t1, R.string.t2, R.string.t3, R.string.t4, R.string.t5};
  Typeface bold, semi;
  final ExecutorService pool = Executors.newFixedThreadPool(3);
  Adb adb; int gen; boolean home, moved, touched, manual; String question; TextView sub; LinearLayout sounds; final List<String[]> speakers = new ArrayList<>(); List<String[]> places = new ArrayList<>(); String guess;
  LinearLayout root;
  interface Done { void ok(String out); }

  @Override protected void onCreate(Bundle b) { super.onCreate(b); bold = Typeface.createFromAsset(getAssets(), "BarlowCondensed-Bold.ttf"); semi = Typeface.createFromAsset(getAssets(), "BarlowCondensed-SemiBold.ttf"); getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR); getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG); demo = getIntent().getStringExtra("demo"); if (demo != null) getWindow().getDecorView().post(this::demo); else start(); }
  @Override protected void onDestroy() { gen++; pool.shutdownNow(); super.onDestroy(); }
  @Override public void onBackPressed() { if (home) super.onBackPressed(); else start(); }

  @Override protected void onNewIntent(android.content.Intent i) { super.onNewIntent(i); setIntent(i); if (demo != null || i.hasExtra("demo")) { gen++; demo = null; recreate(); } else if (home) start(); }
  static android.content.SharedPreferences prefs(android.content.Context c) { return c.getSharedPreferences("spike", 0); }
  boolean watching() { return prefs(this).getBoolean("watch", true); }

  /** Back from XGIMI's manual correction: offer to keep the new picture. */
  @Override protected void onResume() { super.onResume(); if (manual) { manual = false; gen++; load(this::corrected); } }
  void corrected() { boolean known = active() != null; show(getString(known ? R.string.same_t : R.string.corrected), getString(known ? R.string.same_h : R.string.corrected_h), "#save"); }
  void auto() { gen++; home = false; blank(); title(getString(R.string.auto_wait)); text(getString(R.string.auto_h)); tool(false, o -> load(() -> { if (o.contains("CORRECT changed")) corrected(); else show(getString(R.string.auto_no), getString(R.string.auto_no_h), "#manual"); }), "correct", "auto"); }
  void manual() { gen++; tool(false, o -> manual = true, "correct", "manual"); }

  // ---- tool ----
  static String q(String s) { return "'" + s.replace("'", "'\\''") + "'"; }
  String cmd(String... a) { return cmd(this, a); }
  static String cmd(android.content.Context c, String... a) { StringBuilder s = new StringBuilder("CLASSPATH=" + q(c.getPackageCodePath()) + ":/system_ext/framework/com.xgimi.api.jar app_process / Kst"); for (String x : a) s.append(' ').append(q(x)); return s.toString(); }
  /** Store screenshots: am start ... --es demo home|moved|plan|place|fix|options|icon|setup|more|wipe|ask|noask|extra|kept. Sample data only; never touches the projector. */
  String demo, demoOn = "living";
  static String sample(String... a) {
    switch (a[0]) {
      case "rows": return "bedroom\tBedroom / Ceiling\t0\t1\t5,10,0\t\nliving\tLiving room\t1\t0\t19,11,315\tA\nkitchen\tKitchen\t0\t2\t18,3,90\t";
      case "speakers": return "builtin\t\t0\nA\tLiving room speaker\t1\nB\tKitchen radio\t0\nC\tHeadphones\t0";
      case "detect": return "RESULT match living 0.1";
      default: return "";
    }
  }
  void demo() {
    getWindow().setDecorFitsSystemWindows(false); getWindow().getInsetsController().hide(WindowInsets.Type.systemBars()); gen++; for (String l : sample("rows").split("\n")) places.add(Arrays.copyOf((l + "\t").split("\t", -1), 7)); for (String l : sample("speakers").split("\n")) speakers.add(l.split("\t", -1));
    if (demo.equals("setup")) setup(true); else if (demo.equals("ask")) waiting(false); else if (demo.equals("extra")) Extra.open(this); else if (demo.equals("kept")) apply(places.get(1)); else if (demo.equals("noask")) waiting(true); else if (demo.equals("more")) more(); else if (demo.equals("wipe")) wipe(); else if (demo.equals("options")) ask(places.get(1)); else if (demo.equals("icon")) icons(places.get(1)); else if (demo.equals("plan")) plan(null); else if (demo.equals("place")) plan(places.get(1)); else if (demo.equals("fix")) { places.get(1)[2] = "0"; corrected(); }
    else if (demo.equals("moved")) { places.get(1)[2] = "0"; show(getString(R.string.moved), getString(R.string.unsure, "Living room"), "living"); } else show(getString(R.string.like, "Living room").replace("\n", " "), getString(demo.equals("try") ? R.string.demo_h : R.string.restored), "living");
  }
  /** Lets anyone look around without a supported projector, for example a store reviewer. Back leaves it. */
  void tryDemo() { gen++; places.clear(); speakers.clear(); demo = "try"; demo(); }
  /** Runs the preset tool. Results of an older screen are dropped. */
  void tool(boolean ask, Done d, String... a) {
    if (demo != null) {
      if (a[0].equals("apply")) demoOn = a[1]; String o = sample(a);
      if (a[0].equals("rows")) o = o.replace("\t1\t0\t", "\t0\t0\t").replaceAll("(?m)^(" + demoOn + "\t[^\t]*)\t0\t", "$1\t1\t");
      d.ok(o); return;
    }
    final int g = gen;
    pool.execute(() -> {
      try { if (adb == null) synchronized (this) { if (adb == null) adb = new Adb(getFilesDir()); }
        String o = adb.run(cmd(a), ask).replace("\r", "").trim(); Log.i("Spike", a[0] + ": " + o);
        runOnUiThread(() -> { if (g == gen) { int e = o.indexOf("ERROR "); if (e >= 0 && o.contains("unsupported projector")) { demoButton(page(getString(R.string.unsup_t), getString(R.string.unsup, android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL), R.string.retry, this::start)); return; } if (e >= 0 && !a[0].equals("speakers") && !a[0].equals("sound") && !a[0].equals("learn")) message(getString(R.string.failed), o.substring(e + 6)); else d.ok(o); } });
      } catch (Adb.NeedsApproval e) { ui(g, this::approve); }
      catch (Adb.Unreachable e) { ui(g, () -> setup(true)); }
      catch (Throwable e) { Log.w("Spike", a[0], e); ui(g, () -> { if (ask) approve(); else message(getString(R.string.failed), String.valueOf(e.getMessage())); }); }
    });
  }
  void ui(int g, Runnable r) { runOnUiThread(() -> { if (g == gen) r.run(); }); }

  // ---- screens ----
  void start() { gen++; guess = null; touched = false; moved = getIntent().getBooleanExtra("moved", false); getIntent().removeExtra("moved"); String q = question = getString(moved ? R.string.moved : R.string.where); blank(); title(getString(R.string.connecting)); home = true; load(() -> { tool(false, w -> { }, "watch", watching() ? "on" : "off"); loadSounds(null); show(q, getString(R.string.looking), null); if (!places.isEmpty()) detect(); else show(getString(R.string.where), getString(R.string.none), null); }); }
  void load(Runnable then) { tool(false, o -> { places.clear(); for (String l : o.split("\n")) { String[] p = l.split("\t", -1); if (p.length >= 4) { String[] f = Arrays.copyOf(p, 7); for (int i = 0; i < 7; i++) if (f[i] == null) f[i] = ""; places.add(f); } } then.run(); }, "rows"); }
  void approve() { demoButton(page(getString(R.string.approve_t), getString(R.string.approve), R.string.ask, this::ask)); }
  void demoButton(LinearLayout a) { if (demo == null) act(a, "#demo", R.string.demo, this::tryDemo); }
  /** Android shows its own message on top of this screen. If it doesn't come up, or is closed unanswered, the screen says what to do. */
  void ask() {
    gen++; home = true; waiting(false);
    if (demo != null) return;
    final int g = gen; pool.execute(() -> { if (adb != null) adb.cancel(); runOnUiThread(() -> { if (g == gen) { tool(true, o -> start(), "rows"); getWindow().getDecorView().postDelayed(() -> missing(g), 6000); } }); });
  }
  void missing(int g) { if (g != gen || isDestroyed()) return; if (hasWindowFocus()) waiting(true); else getWindow().getDecorView().postDelayed(() -> missing(g), 2000); }
  void waiting(boolean none) {
    blank(); title(getString(none ? R.string.none_t : R.string.waiting)); text(getString(none ? R.string.none_h : R.string.waiting_h));
    LinearLayout a = row(); ((LinearLayout.LayoutParams) a.getLayoutParams()).topMargin = dp(20); act(a, "#ask", R.string.ask_again, this::ask); if (none) act(a, "#dev", R.string.open_dev, () -> open(android.provider.Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)); a.getChildAt(0).requestFocus();
  }
  /** The three switches a new user needs. off = debugging was not reachable just now. */
  void setup(boolean off) {
    gen++; home = off; blank(); title(getString(off ? R.string.off_t : R.string.setup)); text(getString(R.string.setup_h));
    LinearLayout cols = new LinearLayout(this); LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, 0, 1); cp.topMargin = dp(24); root.addView(cols, cp);
    int[][] st = {{R.string.s1, R.string.s1_h}, {R.string.s2, R.string.s2_h}, {R.string.s3, R.string.s3_h}};
    for (int i = 0; i < 3; i++) {
      LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); if (i > 0) p.leftMargin = dp(28); cols.addView(c, p);
      TextView n = tv(String.valueOf(i + 1), 34, FG); n.setTypeface(bold); n.setBackgroundColor(TAPE[i]); n.setPadding(dp(14), dp(2), 0, dp(2)); c.addView(n, new LinearLayout.LayoutParams(-1, -2));
      TextView h = tv(getString(st[i][0]), 24, FG); h.setTypeface(semi); h.setPadding(0, dp(12), 0, dp(4)); c.addView(h); c.addView(tv(getString(st[i][1]), 17, DIM));
    }
    LinearLayout a = row(); act(a, "#info", R.string.open_info, () -> open(android.provider.Settings.ACTION_DEVICE_INFO_SETTINGS)); act(a, "#dev", R.string.open_dev, () -> open(android.provider.Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)); act(a, "#go", off ? R.string.retry : R.string.back, this::start); demoButton(a); a.getChildAt(off ? 0 : 2).requestFocus();
  }
  void open(String action) { open(new android.content.Intent(action)); }
  void open(android.content.Intent i) { try { startActivity(i); } catch (RuntimeException e) { if (sub != null) sub.setText(R.string.no_settings); } }
  void more() {
    gen++; home = false; blank(); title(getString(R.string.more)); String v = ""; try { v = getPackageManager().getPackageInfo(getPackageName(), 0).versionName; } catch (Exception e) { } text(getString(R.string.more_h, v));
    LinearLayout a = row(); act(a, "#setup", R.string.setup, () -> setup(false)); act(a, "#extra", Extra.LABEL, () -> Extra.open(this)); act(a, "#wipe", R.string.wipe, this::wipe); act(a, "#back", R.string.back, this::start); a.getChildAt(0).requestFocus();
  }
  void wipe() {
    gen++; home = false; blank(); title(getString(R.string.wipe_t)); text(getString(R.string.wipe_h));
    LinearLayout a = row(); act(a, "#no", R.string.cancel, this::start); act(a, "#yes", R.string.wipe, () -> { gen++; tool(false, o -> page(getString(R.string.wiped), getString(R.string.wiped_h), R.string.begin, this::start), "reset"); }); a.getChildAt(0).requestFocus();
  }
  void message(String t, String s) { page(t, s, R.string.retry, this::start); }
  LinearLayout page(String t, String s, int btn, Runnable r) { gen++; home = true; blank(); title(t); text(s); LinearLayout a = row(); a.addView(pill(getString(btn), null, r)); a.getChildAt(0).requestFocus(); return a; }

  @Override public boolean dispatchKeyEvent(KeyEvent e) { if (e.getAction() == KeyEvent.ACTION_DOWN) touched = true; return super.dispatchKeyEvent(e); }
  /** Preselects the best guess, unless you have already moved the selection yourself. */
  void detect() {
    Done d = o -> {
      String[] r = o.substring(o.lastIndexOf("RESULT ") + 7).trim().split(" "); String keep = focused();
      if (r[0].equals("match")) { guess = r[1]; boolean on = false; for (String[] p : places) on |= p[0].equals(guess) && p[2].equals("1"); show(getString(R.string.like, name(guess)), tiltNote(r, on), touched && keep != null ? keep : guess); }
      else show(question, r[0].equals("ambiguous") ? getString(R.string.unsure, name(r[1])) : getString(R.string.unknown), touched && keep != null ? keep : r.length > 1 ? r[1] : keep);
    };
    if (moved) tool(false, d, "detect", "--moved"); else tool(false, d, "detect");
  }
  String tiltNote(String[] r, boolean on) { double d = -1; try { d = Double.parseDouble(r[2]); } catch (RuntimeException e) { } return d > 1 ? getString(R.string.tilted, d) : on ? getString(R.string.restored) : getString(R.string.okhint, tape(r[1])); }
  String tape(String id) { for (String[] p : places) if (p[0].equals(id)) return getString(TAPE_NAME[col(p)]); return ""; }
  static String icon(String[] p) { return Icons.known(p[6]) ? p[6] : Icons.guess(p[1]); }
  static int col(String[] p) { return Integer.parseInt(p[3]); }
  String name(String id) { for (String[] p : places) if (p[0].equals(id)) return p[1]; return id; }
  String focused() { View f = getCurrentFocus(); return f == null ? null : (String) f.getTag(); }

  /** Places on the left, sound on the right, so both can be chosen in one go. */
  void show(String t, String s, String focus) {
    home = true; blank(); title(t); text(s.isEmpty() ? " " : s);
    LinearLayout cols = new LinearLayout(this); LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, 0, 1); cp.topMargin = dp(12); root.addView(cols, cp);
    LinearLayout l = column(cols, R.string.col_place, 3), r = column(cols, R.string.col_sound, 2); sounds = r;
    for (String[] p : places) { View v = place(p); v.setTag(p[0]); v.setLayoutParams(new LinearLayout.LayoutParams(-1, -2)); v.setOnLongClickListener(x -> { ask(p); return true; }); l.addView(v); }
    fillSounds();
    if (!places.isEmpty()) small(getString(R.string.hold));
    LinearLayout x0 = row(); TextView h = tv(getString(R.string.picture), 18, DIM); h.setTypeface(semi); h.setPadding(0, dp(9), dp(12), 0); x0.addView(h); act(x0, "#auto", R.string.auto, this::auto); act(x0, "#manual", R.string.manual, this::manual); act(x0, "#undo", R.string.undo, () -> change(R.string.undone, "undo"));
    LinearLayout a = row(); ((LinearLayout.LayoutParams) a.getLayoutParams()).topMargin = dp(2); act(a, "#save", R.string.save, this::name); if (!places.isEmpty()) act(a, "#plan", R.string.plan, () -> plan(null)); if (!places.isEmpty()) act(a, "#detect", R.string.detect, this::start); act(a, "#watch", watching() ? R.string.ask_on : R.string.ask_off, this::toggle); act(a, "#more", R.string.more, this::more);
    View f = focus == null ? null : root.findViewWithTag(focus); if (f == null) f = l.getChildCount() > 0 ? l.getChildAt(0) : a.getChildAt(0); Extra.corner(this); f.requestFocus();
  }
  LinearLayout column(LinearLayout cols, int head, int weight) {
    LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, weight); if (cols.getChildCount() > 0) p.leftMargin = dp(36); cols.addView(c, p);
    TextView h = tv(getString(head), 18, DIM); h.setTypeface(semi); h.setPadding(0, 0, 0, dp(6)); c.addView(h);
    ScrollView sc = new ScrollView(this); sc.setFocusable(false); LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); sc.addView(l); c.addView(sc, new LinearLayout.LayoutParams(-1, 0, 1)); return l;
  }
  // ---- sound ----
  String active() { for (String[] p : places) if (p[2].equals("1")) return p[0]; return null; }
  String soundName(String a) { if (a.equals("builtin")) return getString(R.string.builtin); for (String[] s : speakers) if (s[0].equals(a)) return s[1]; return a; }
  void fillSounds() {
    if (sounds == null) return; String keep = focused(); sounds.removeAllViews();
    for (String[] s : speakers) { View v = pill(soundName(s[0]), s[2].equals("1") ? getString(R.string.on) : "", () -> sound(s[0], active())); v.setTag("#s" + s[0]); v.setLayoutParams(new LinearLayout.LayoutParams(-1, -2)); sounds.addView(v); }
    if (keep != null && keep.startsWith("#s")) { View f = sounds.findViewWithTag(keep); if (f != null) f.requestFocus(); }
  }
  void loadSounds(Runnable then) {
    tool(false, o -> { if (!o.contains("ERROR ")) { speakers.clear(); for (String l : o.split("\n")) { String[] s = l.split("\t", -1); if (s.length == 3) speakers.add(s); } speakers.sort((a, b) -> a[0].equals("builtin") ? -1 : b[0].equals("builtin") ? 1 : a[1].compareToIgnoreCase(b[1])); fillSounds(); } if (then != null) then.run(); }, "speakers");
  }
  /** place != null also remembers this speaker for that place. */
  void sound(String to, String place) {
    gen++; if (sub != null) sub.setText(getString(R.string.sound_wait, soundName(to)));
    if (place != null) for (String[] p : places) if (p[0].equals(place)) p[5] = to;
    Done d = o -> { boolean ok = o.contains("SOUND ok"); loadSounds(() -> { if (sub != null) sub.setText(getString(ok ? R.string.sound_ok : R.string.sound_no, soundName(to))); }); };
    if (place != null) tool(false, d, "sound", to, place); else tool(false, d, "sound", to);
  }
  void act(LinearLayout a, String tag, int s, Runnable r) { View v = pill(getString(s), null, r); v.setTag(tag); a.addView(v); }
  void apply(String[] p) { String f = focused(); gen++; tool(false, o -> load(() -> { show(getString(R.string.restored), getString(R.string.learns), f); tool(false, w -> { }, "learn", p[0], "--later"); kept(); if (!p[5].isEmpty()) { for (String[] s : speakers) if (s[0].equals(p[5]) && s[2].equals("1")) return; sound(p[5], null); } }), "apply", p[0]); }
  /** A restored picture that is left alone for ten seconds counts as a success. Then the version's own extra may show, once. */
  void kept() { if ("try".equals(demo) || prefs(this).getBoolean("thanked", false)) return; final int g = gen; touched = false; getWindow().getDecorView().postDelayed(() -> { if (g == gen && home && !touched && !isDestroyed() && hasWindowFocus()) Extra.kept(this); }, 10000); }
  void change(int msg, String... c) { String f = focused(); gen++; tool(false, o -> load(() -> show(getString(msg), "", f)), c); }
  void toggle() { boolean on = !watching(); prefs(this).edit().putBoolean("watch", on).apply(); gen++; tool(false, o -> show(getString(on ? R.string.ask_t1 : R.string.ask_t0), "", "#watch"), "watch", on ? "on" : "off"); }
  void ask(String[] p) { gen++; home = false; blank(); title(p[1]); text(getString(R.string.again_h)); LinearLayout a = row(); a.addView(pill(getString(R.string.cancel), null, this::start)); a.addView(pill(getString(R.string.icon), null, () -> icons(p))); a.addView(pill(getString(R.string.put), null, () -> plan(p))); a.addView(pill(getString(R.string.again), null, () -> store(p[0], p[1], true))); a.addView(pill(getString(R.string.delete), null, () -> change(R.string.deleted, "delete", p[0]))); a.getChildAt(0).requestFocus(); }
  /** All icons on this place's tape; the one in use is selected. */
  void icons(String[] p) {
    gen++; home = false; blank(); title(p[1]); text(getString(R.string.icon_h)); LinearLayout line = null; View now = null; final TextView label = sub;
    for (int i = 0; i < Icons.ID.length; i++) {
      if (i % 6 == 0) { line = new LinearLayout(this); LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2); lp.topMargin = dp(i == 0 ? 20 : 8); root.addView(line, lp); }
      String id = Icons.ID[i]; int n = Tape.name(this, id); FrameLayout f = new FrameLayout(this); f.setFocusable(true); f.setClickable(true); f.setDefaultFocusHighlightEnabled(false); f.setPadding(dp(6), dp(6), dp(6), dp(6)); f.setContentDescription(getString(n));
      GradientDrawable on = new GradientDrawable(); on.setStroke(dp(4), FG); StateListDrawable bg = new StateListDrawable(); bg.addState(new int[]{android.R.attr.state_focused}, on); bg.addState(new int[]{}, new ColorDrawable(0)); f.setBackground(bg);
      View t = new View(this); t.setBackground(new Tape(this, id, TAPE[col(p)])); f.addView(t, new FrameLayout.LayoutParams(dp(74), dp(74)));
      f.setOnFocusChangeListener((v, has) -> { if (has) label.setText(n); });
      f.setOnClickListener(v -> { gen++; tool(false, o -> load(() -> show(getString(R.string.icon_ok), p[1], p[0])), "meta", p[0], "icon=" + id); });
      LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(-2, -2); fp.rightMargin = dp(10); line.addView(f, fp); if (id.equals(icon(p))) now = f;
    }
    if (now != null) now.requestFocus();
  }
  void plan(String[] edit) {
    gen++; home = false; blank(); title(edit == null ? getString(R.string.plan) : edit[1]); text(getString(edit == null ? R.string.plan_h : R.string.move_h));
    PlanView v = new PlanView(this, places, edit, semi, new PlanView.Pick() {
      public void apply(String[] p) { Main.this.apply(p); }
      public void turning() { ((TextView) root.getChildAt(1)).setText(R.string.turn_h); }
      public void placed(String[] p, String at) { gen++; tool(false, o -> load(() -> plan(null)), "meta", p[0], "plan=" + at); }
    });
    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, 0, 1); lp.topMargin = dp(14); root.addView(v, lp); v.requestFocus();
  }
  void name() {
    gen++; home = false; blank(); title(getString(R.string.name_t)); text(getString(R.string.name_h));
    EditText e = new EditText(this); e.setHint(R.string.name_hint); e.setTextColor(FG); e.setHintTextColor(DIM); e.setBackgroundTintList(ColorStateList.valueOf(FG)); e.setTextSize(22); e.setSingleLine(); e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES); e.setImeOptions(EditorInfo.IME_ACTION_DONE);
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(20); root.addView(e, p);
    LinearLayout a = row(); a.addView(pill(getString(R.string.store), null, () -> save(e.getText().toString().trim(), e))); a.addView(pill(getString(R.string.cancel), null, this::start)); e.requestFocus();
  }
  void save(String n, View e) {
    if (n.isEmpty()) { e.requestFocus(); return; }
    String s = Normalizer.normalize(n.toLowerCase(Locale.ROOT).replace("ä", "ae").replace("ö", "oe").replace("ü", "ue").replace("ß", "ss"), Normalizer.Form.NFD).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", ""); if (s.length() > 50) s = s.substring(0, 50); if (s.isEmpty()) s = "ort";
    Set<String> used = new HashSet<>(); for (String[] p : places) used.add(p[0]); String id = s; for (int i = 2; used.contains(id); i++) id = s + "-" + i;
    store(id, n, false);
  }
  void store(String id, String n, boolean replace) { gen++; home = false; blank(); title(getString(R.string.saving)); Done d = o -> load(() -> show(getString(R.string.saved), n, id)); if (replace) tool(false, d, "save", id, n, "--replace"); else tool(false, d, "save", id, n); }

  // ---- views ----
  int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }
  void blank() { sounds = null; sub = null; root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(BG); root.setPadding(dp(90), dp(36), dp(90), dp(28)); setContentView(root); }
  TextView tv(String s, float sp, int c) { TextView t = new TextView(this); t.setText(s); t.setTextSize(sp); t.setTextColor(c); return t; }
  void title(String s) { TextView t = tv(s, 42, FG); t.setTypeface(bold); t.setLineSpacing(0, .9f); root.addView(t); }
  void text(String s) { if (s.isEmpty()) return; TextView t = tv(s, 18, DIM); t.setPadding(0, dp(8), 0, 0); t.setMaxWidth(dp(700)); root.addView(t); sub = t; }
  void small(String s) { TextView t = tv(s, 14, DIM); t.setPadding(0, dp(10), 0, 0); root.addView(t); }
  LinearLayout row() { LinearLayout a = new LinearLayout(this); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(8); root.addView(a, p); return a; }
  /** A place row: its strip of tape, which fills the row when focused. */
  View place(String[] p) {
    int c = TAPE[col(p)]; LinearLayout l = new LinearLayout(this); l.setGravity(Gravity.CENTER_VERTICAL); l.setFocusable(true); l.setClickable(true); l.setDefaultFocusHighlightEnabled(false); l.setPadding(0, 0, dp(20), 0); l.setMinimumHeight(dp(58));
    String end = p[2].equals("1") ? getString(R.string.here) : ""; l.setContentDescription(p[1] + ", " + getString(Tape.name(this, icon(p))) + ", " + getString(TAPE_NAME[col(p)]) + (end.isEmpty() ? "" : ", " + end));
    StateListDrawable bg = new StateListDrawable(); bg.addState(new int[]{android.R.attr.state_focused}, new ColorDrawable(c)); bg.addState(new int[]{}, new ColorDrawable(0)); l.setBackground(bg);
    View strip = new View(this); strip.setBackground(new Tape(this, icon(p), c)); LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(dp(54), dp(54)); sp.rightMargin = dp(16); l.addView(strip, sp);
    TextView t = tv(p[1], 28, FG); t.setTypeface(semi); l.addView(t, new LinearLayout.LayoutParams(0, -2, 1)); TextView x = tv(end, 18, FG); l.addView(x);
    l.setOnClickListener(v -> apply(p)); return l;
  }
  View pill(String s, String end, Runnable r) {
    LinearLayout l = new LinearLayout(this); l.setGravity(Gravity.CENTER_VERTICAL); l.setPadding(dp(16), dp(10), dp(16), dp(10)); l.setFocusable(true); l.setClickable(true); l.setFocusableInTouchMode(false); l.setDefaultFocusHighlightEnabled(false); l.setContentDescription(s + (end == null || end.isEmpty() ? "" : ", " + end));
    GradientDrawable on = new GradientDrawable(); on.setColor(FG); StateListDrawable bg = new StateListDrawable(); bg.addState(new int[]{android.R.attr.state_focused}, on); bg.addState(new int[]{}, new ColorDrawable(0)); l.setBackground(bg);
    ColorStateList c = new ColorStateList(new int[][]{{android.R.attr.state_focused}, {}}, new int[]{BG, FG});
    TextView t = tv(s, 18, FG); t.setTextColor(c); t.setDuplicateParentStateEnabled(true); l.addView(t, end == null ? new LinearLayout.LayoutParams(-2, -2) : new LinearLayout.LayoutParams(0, -2, 1));
    if (end != null) { TextView x = tv(end, 16, FG); x.setTextColor(c); x.setDuplicateParentStateEnabled(true); l.addView(x); }
    l.setOnClickListener(v -> r.run()); return l;
  }
}
