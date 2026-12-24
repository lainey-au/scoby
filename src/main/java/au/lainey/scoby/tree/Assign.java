package au.lainey.scoby.tree;

public record Assign(int access, String name, Tree expss) implements Tree {

}
