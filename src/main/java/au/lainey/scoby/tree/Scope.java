package au.lainey.scoby.tree;

import java.util.List;

public record Scope(List<Tree> list) implements Tree {
}
