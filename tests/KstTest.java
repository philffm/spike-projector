import eu.byphil.spike.Icons; import java.util.*;
/** Plain Java checks of the logic that needs no projector. Run with tests/run.sh. */
public class KstTest {
  static int n; static void ok(boolean b, String what) { if (!b) throw new AssertionError(what); n++; }
  static boolean bad(Runnable r) { try { r.run(); return false; } catch (IllegalArgumentException e) { return true; } }
  static List<Double> l(Double... v) { return new ArrayList<>(Arrays.asList(v)); }
  public static void main(String[] a) {
    ok(Math.abs(Kst.angle(new double[]{0, 0, 1}, new double[]{0, 1, 0}) - 90) < 1e-6, "angle 90");
    ok(Kst.angle(new double[]{3, 4, 5}, new double[]{6, 8, 10}) < 1e-3, "angle ignores length");
    ok(Kst.closest(l()) == -1, "nothing to compare"); ok(Kst.closest(l(4.0)) == 4, "one"); ok(Kst.closest(l(9.0, 1.0, 3.0)) == 2, "mean of the two closest");
    Kst.plausible(new int[]{0, 0, 1919, 0, 0, 1079, 1919, 1079}); ok(true, "full picture");
    ok(bad(() -> Kst.plausible(new int[]{0, 0, 1920, 0, 0, 1079, 1919, 1079})), "out of range");
    ok(bad(() -> Kst.plausible(new int[]{900, 0, 950, 0, 900, 1079, 950, 1079})), "too narrow");
    ok(bad(() -> Kst.plausible(new int[]{0, 0, 1919, 0})), "four values");
    ok(Kst.id("living-room").equals("living-room"), "id"); ok(bad(() -> Kst.id("../x")), "id must not leave the folder");
    double[][] b = {{1, 0, 0}, {2, 0, 0}, {3, 0, 0}, {4, 0, 0}}; ok(Kst.mean(b, 4, 0, 2)[0] == 3.5, "newest two"); ok(Kst.mean(b, 4, 2, 4)[0] == 1.5, "older two");
    String[][] names = {{"Nachttisch große Wand", "nightstand"}, {"Bett", "bed"}, {"Bedside table", "nightstand"}, {"Wohnzimmer / Tag", "sofa"}, {"KÜCHE", "kitchen"}, {"Nacht", "night"}, {"Esstisch", "dining"}, {"Bedroom / Ceiling", "bed"}, {"Tagebuch", "elsewhere"}, {"", "elsewhere"}};
    for (String[] x : names) ok(Icons.guess(x[0]).equals(x[1]), x[0] + " -> " + Icons.guess(x[0]));
    ok(Icons.known("sofa") && !Icons.known("../x"), "known icons only");
    System.out.println(n + " checks passed");
  }
}
