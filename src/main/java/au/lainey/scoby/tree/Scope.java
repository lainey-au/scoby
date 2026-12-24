package au.lainey.scoby.tree;

import au.lainey.scoby.Result;

import java.util.List;

public record Scope(List<Tree> list, Result<RValue> in_return) implements Tree {
}
