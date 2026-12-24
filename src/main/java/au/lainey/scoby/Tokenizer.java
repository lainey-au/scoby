package au.lainey.scoby;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

public class Tokenizer {
    private final List<String> tokens;

    public Tokenizer(List<String> tokens) {
        this.tokens = tokens;
    }

    public TokenIterator iter() {
        return new TokenIterator() {
            private int i;

            @Override
            public boolean hasNext() {
                return i < tokens.size();
            }

            @Override
            public void next() {
                i++;
            }

            @Override
            public void consume(int amount) {
                i += amount;
            }

            @Override
            public String get() {
                return tokens.get(i);
            }

            @Override
            public String peek(int amount) {
                return tokens.get(i + amount);
            }
        };
    }

    public static Tokenizer tokenize(BufferedReader reader) throws IOException {
        var pat = Pattern.compile("[a-zA-Z0-9]+|\\S");

        var tokens = new ArrayList<String>();

        String line;
        while ((line = reader.readLine()) != null) {
            var matcher = pat.matcher(line);

            while (matcher.find()) {
                var group = matcher.group();
                if (!group.isBlank()) {
                    tokens.add(group);
                }
            }
        }

        return new Tokenizer(Collections.unmodifiableList(tokens));
    }

    public interface TokenIterator {

        boolean hasNext();

        void next();

        void consume(int amount);

        String get();

        String peek(int amount);

        public static TokenIterator wrap(TokenIterator iter, ToBooleanFunction<TokenIterator> function) {
            return new TokenIterator() {
                @Override
                public boolean hasNext() {
                    return function.get(iter);
                }

                @Override
                public void next() {
                    iter.next();
                }

                @Override
                public void consume(int amount) {
                    iter.consume(amount);
                }

                @Override
                public String get() {
                    return iter.get();
                }

                @Override
                public String peek(int amount) {
                    return iter.peek(amount);
                }
            };
        }
    }
}
