package au.lainey.scoby;

import au.lainey.scoby.tree.Assign;
import au.lainey.scoby.tree.ScobyFile;
import au.lainey.scoby.tree.Scope;
import au.lainey.scoby.tree.Tree;
import org.objectweb.asm.Opcodes;

import java.util.ArrayList;
import java.util.Collections;

public class Parser {

    public static ScobyFile parse(Tokenizer tokens) {
        var iter = tokens.iter();

        var assigns = new ArrayList<Assign>();

        while (iter.hasNext()) {
            var result = parse(iter);
            if (result.isOk()) assigns.add(result.get());

            iter.next();
        }

        return new ScobyFile(Collections.unmodifiableList(assigns));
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

            if (!iter.get().equals("=")) throw new UnsupportedOperationException();
            iter.next();

            var expss = parseExpss(iter);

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

    public static Result<Tree> parseExpss(Tokenizer.TokenIterator iter) {
        if (iter.get().equals("stack")) {
            iter.next();

            if (!iter.get().equals("{")) throw new UnsupportedOperationException();
            iter.next();

            var scope = parseScope(Tokenizer.TokenIterator.wrap(iter, self -> self.hasNext() && !self.get().equals("}")));
            return Result.ok(scope);
        }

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
}
