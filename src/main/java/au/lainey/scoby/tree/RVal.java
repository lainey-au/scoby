package au.lainey.scoby.tree;

public record RVal(int opcode, String rval) implements Comparable<RVal> {
    @Override
    public int compareTo(RVal o) {
        return 0;
    }
}
