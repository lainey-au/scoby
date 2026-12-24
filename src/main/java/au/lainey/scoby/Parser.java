package au.lainey.scoby;

import au.lainey.scoby.tree.Assign;
import au.lainey.scoby.tree.ScobyFile;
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

            iter.skip();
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
            iter.skip();
            var name = iter.get();

            return Result.ok(new Assign(access, name));

        }

        return Result.empty();
    }
}
