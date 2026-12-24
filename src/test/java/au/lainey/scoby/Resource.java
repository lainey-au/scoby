package au.lainey.scoby;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class Resource {

    public static BufferedReader open(String path) throws IOException {
        return new BufferedReader(new InputStreamReader(Resource.class.getClassLoader().getResource(path).openStream()));
    }
}
