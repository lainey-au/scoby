package au.lainey.scoby.tree;

import au.lainey.scoby.Result;
import au.lainey.scoby.ResultMap;

import java.util.List;

public class ScobyFile {
    private final List<Path> imports;
    private final ResultMap<String, Assign> map;

    public ScobyFile(List<Path> imports, ResultMap<String, Assign> map) {
        this.imports = imports;
        this.map = map;
    }

    public Result<Assign> get(String name) {
        return map.get(name);
    }
}
