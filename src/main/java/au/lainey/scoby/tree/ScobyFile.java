package au.lainey.scoby.tree;

import au.lainey.scoby.ResultMap;

import java.util.List;

public class ScobyFile {
    private final List<Path> imports;
    private final ResultMap<String, Assign> map;

    public ScobyFile(List<Path> imports, ResultMap<String, Assign> map) {
        this.imports = imports;
        this.map = map;
    }

    public void invoke(String name, Object... incoming) {
        var result = map.get(name);
        if (result.isOk()) result.get().invoke(incoming);
    }
}
