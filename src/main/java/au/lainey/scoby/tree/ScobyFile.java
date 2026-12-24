package au.lainey.scoby.tree;

import java.util.List;

public class ScobyFile {
    private final List<Path> imports;
    private final List<Assign> assigns;

    public ScobyFile(List<Path> imports, List<Assign> assigns) {
        this.imports = imports;
        this.assigns = assigns;
    }

}
