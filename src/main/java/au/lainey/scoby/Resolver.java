package au.lainey.scoby;

import au.lainey.scoby.tree.ScobyFile;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;

public interface Resolver {

    ScobyFile resolve(String domain, String path) throws IOException, NoSuchAlgorithmException;
}
