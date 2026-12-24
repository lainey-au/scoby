package au.lainey.scoby;

import au.lainey.scoby.tree.*;
import org.objectweb.asm.Opcodes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

public class Parser {

    public static ScobyFile parse(Tokenizer tokens, Resolver resolver) {
        var iter = tokens.iter();

        var imports = new ArrayList<Path>();
        var assigns = new HashMap<String, Assign>();

        while (iter.hasNext()) {
            var importRes = parseImport(iter, resolver);
            if (importRes.isOk()) imports.add(importRes.get());

            var result = parse(iter);
            if (result.isOk()) {
                var assign = result.get();
                assigns.put(assign.name(), assign);
            }

            iter.next();
        }

        return new ScobyFile(Collections.unmodifiableList(imports), ResultMap.resultMap(assigns));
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

            var expss = parseStackOrExpss(iter);

            return Result.ok(new Assign(access, name, expss));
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

    public static Result<Tree> parseStackOrExpss(Tokenizer.TokenIterator iter) {
        if (iter.get().equals("stack")) {
            iter.next();

            test(iter.get(), "{");
            iter.next();

            var scope = parseScope(Tokenizer.TokenIterator.wrap(iter, self -> self.hasNext() && !self.get().equals("}")));
            return Result.ok(scope);
        }

        return Result.empty();
    }

    public static Scope parseScope(Tokenizer.TokenIterator iter) {
        var list = new ArrayList<Tree>();

        Result<RValue> in_return = Result.empty();
        while (iter.hasNext()) {
            var result = parse(iter);
            if (result.isOk()) list.add(result.get());

            if (iter.get().equals("return")) {
                iter.next();
                in_return = parseRValue(iter);
            }

            iter.next();
        }

        return new Scope(Collections.unmodifiableList(list), in_return);
    }

    public static Result<RValue> parseRValue(Tokenizer.TokenIterator iter) {
        var l = iter.get();
        iter.next();

        return Result.ok(new RValue(l));
    }

    public static Result<Path> parseImport(Tokenizer.TokenIterator iter, Resolver resolver) {
        if (iter.get().equals("import")) {
            iter.next();

            var domain = iter.get();
            iter.next();

            test(iter.get(), ":");
            iter.next();

            var path = iter.get();
            iter.next();

            return Result.ok(resolver.resolve(domain, path));
        }

        return Result.empty();
    }

    public static void test(String token, String expected) {
        if (!token.equals(expected)) throw new UnsupportedOperationException();
    }
}
