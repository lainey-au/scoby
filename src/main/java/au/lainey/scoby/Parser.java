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

        parseExpss(iter);

        return Result.empty();
    }

    public static Scope parseScope(Tokenizer.TokenIterator iter) {
        var list = new ArrayList<Tree>();

        while (iter.hasNext()) {
            var result = parse(iter);
            if (result.isOk()) list.add(result.get());

            iter.next();
        }

        return new Scope(Collections.unmodifiableList(list));
    }

    public static Result<RVal> parseRVal(Tokenizer.TokenIterator iter) {
        var token = iter.peek(1);

        var op = switch (token) {
            case "+" -> 1 | Operator.PLUS << 8;
            case "-" -> 1 | Operator.MINUS << 8;
            case "*" -> 1 | Operator.MUL << 8;
            case "/" -> 1 | Operator.DIV << 8;
            case "|" -> 1 | Operator.BIT_OR << 8;
            case "<" -> {
                test(iter.peek(2), "<");
                yield 2 | Operator.BIT_LSHIFT << 8;
            }
            case ">" -> {
                test(iter.peek(2), ">");
                yield 2 | Operator.BIT_RSHIFT << 8;
            }
            case "=" -> {
                test(iter.peek(2), "=");
                yield 2 | Operator.EQUAL << 8;
            }
            case "!" -> {
                test(iter.peek(2), "=");
                yield 2 | Operator.NOT_EQUAL << 8;
            }
            default -> -1;
        };

        if (op > -1) {
            iter.consume(op & 0xFF);
            iter.next();

            parseExpss(iter);
        }

        return Result.empty();
    }

    public static void parseExpss(Tokenizer.TokenIterator iter) {
        var lval = iter.get();
        var rval = parseRVal(iter);
        if (rval.isOk()) {

        }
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
