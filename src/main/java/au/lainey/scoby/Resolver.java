package au.lainey.scoby;

import au.lainey.scoby.tree.Path;

public interface Resolver {

    Path resolve(String domain, String path);
}
