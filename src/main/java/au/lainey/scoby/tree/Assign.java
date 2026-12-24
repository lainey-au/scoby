package au.lainey.scoby.tree;

import au.lainey.scoby.Result;

public record Assign(int access, String name, Result<Tree> expss) implements Tree {

    public void invoke(Object... incoming) {

    }
}
