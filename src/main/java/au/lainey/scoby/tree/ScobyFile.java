package au.lainey.scoby.tree;

import au.lainey.scoby.Result;
import au.lainey.scoby.ResultMap;

public class ScobyFile {
    private final ResultMap<String, Assign> map;

    public ScobyFile(ResultMap<String, Assign> map) {
        this.map = map;
    }

    public Result<Assign> get(String name) {
        return map.get(name);
    }
}
