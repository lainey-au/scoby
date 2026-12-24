package au.lainey.scoby;

import au.lainey.scoby.tree.RValue;
import au.lainey.scoby.tree.Tree;

public class Evaluate {

    public static void evalv(Tree tree) {

    }

    public static byte evalb(Tree tree) {
        return Byte.parseByte(((RValue) tree).rval());
    }

    public static int evali(Tree tree) {
        return Integer.parseInt(((RValue) tree).rval());
    }

    public static long evall(Tree tree) {
        return Long.parseLong(((RValue) tree).rval());
    }

    public static float evalf(Tree tree) {
        return Float.parseFloat(((RValue) tree).rval());
    }

    public static double evald(Tree tree) {
        return Double.parseDouble(((RValue) tree).rval());
    }

    public static String evals(Tree tree) {
        return ((RValue) tree).rval();
    }
}
