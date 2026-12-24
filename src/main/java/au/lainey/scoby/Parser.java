package au.lainey.scoby;

import au.lainey.scoby.tree.*;
import org.objectweb.asm.Opcodes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

public class Parser {

    public static ScobyFile parse(Tokenizer tokens, Resolver resolver) {
        var iter = tokens.iter();

        var assigns = new HashMap<String, Assign>();

        while (iter.hasNext()) {
            parseImport(iter, resolver);

            var result = parse(iter);
            if (result.isOk()) {
                var assign = result.get();
                assigns.put(assign.name(), assign);

                continue;
            }

            iter.next();
        }

        return new ScobyFile(ResultMap.resultMap(assigns));
    }

    public static Result<Assign> parse(Tokenizer.TokenIterator iter) {
        var access = 0;

        var token = iter.get();
        if (token.equals("pub")) {
            access = Opcodes.ACC_PUBLIC;
        } else if (token.equals("private")) {
            access = Opcodes.ACC_PRIVATE;
        }

        if (access > 0) {
            iter.next();

            var name = iter.get();
            iter.next();

            parseParams(iter);

            if (iter.get().equals(":")) {
                iter.next();
                var desc = iter.get();

                iter.next();
            }

            test(iter.get(), "=");
            iter.next();

            return Result.ok(new Assign(access, name, parseScopeOrRValue(iter).get()));
        }

        return Result.empty();
    }

    public static void parseParams(Tokenizer.TokenIterator iter) {
        if (iter.get().equals("(")) {

            while (iter.hasNext() && !iter.get().equals(")")) {
                iter.next();
            }
            iter.next();
        }
    }

    public static Result<Tree> parseScopeOrRValue(Tokenizer.TokenIterator iter) {
        if (iter.get().equals("stack")) {
            iter.next();

            test(iter.get(), "{");
            iter.next();

            return Result.ok(parseScope(Tokenizer.TokenIterator.wrap(iter, self -> self.hasNext() && !self.get().equals("}"))));
        }
        return parseRValue(iter);
    }

    public static Scope parseScope(Tokenizer.TokenIterator iter) {
        var list = new ArrayList<Tree>();

        Result<Tree> returnResult = Result.empty();
        while (iter.hasNext()) {
            var result = parse(iter);
            if (result.isOk()) list.add(result.get());

            if (iter.get().equals("return")) {
                iter.next();
                returnResult = parseRValue(iter);
            }

            iter.next();
        }

        return new Scope(Collections.unmodifiableList(list), returnResult);
    }

    public static Result<Tree> parseRValue(Tokenizer.TokenIterator iter) {
        var l = iter.get();
        iter.next();

        return Result.ok(new RValue(l));
    }

    public static void parseImport(Tokenizer.TokenIterator iter, Resolver resolver) {
        if (iter.get().equals("import")) {
            iter.next();

            var domain = iter.get();
            iter.next();

            test(iter.get(), ":");
            iter.next();

            var path = iter.get();
            iter.next();

            ThrowableRunnable.wrap(() -> resolver.resolve(domain, path));
        }
    }

    public static void test(String token, String expected) {
        if (!token.equals(expected)) throw new UnsupportedOperationException();
    }
}
