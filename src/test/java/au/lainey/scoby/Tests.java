package au.lainey.scoby;

import au.lainey.scoby.tree.Path;
import org.junit.jupiter.api.Test;

import java.io.IOException;

public class Tests {

    @Test
    public void tokenizerTest() throws IOException {
        try (var reader = Resource.open("test.scoby")) {
            var tokens = Tokenizer.tokenize(reader);

            System.out.println(tokens);
        }
    }

    @Test
    public void parserTest() throws IOException {
        var resolver = new Resolver() {

            @Override
            public Path resolve(String domain, String path) {
                return null;
            }
        };

        try (var reader = Resource.open("test.scoby")) {
            var scoby = Parser.parse(Tokenizer.tokenize(reader), resolver);

            System.out.println();
        }
    }

    @Test
    public void invokeTest() throws IOException {
        var resolver = new Resolver() {
            @Override
            public Path resolve(String domain, String path) {
                return null;
            }
        };
        try (var reader = Resource.open("main.scoby")) {
            var scoby = Parser.parse(Tokenizer.tokenize(reader), resolver);

            var args = new String[1];
            scoby.invoke("main", args);
        }
    }
}
