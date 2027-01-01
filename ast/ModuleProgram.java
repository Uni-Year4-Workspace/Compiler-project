package ast;

import java.util.List;
import org.antlr.v4.runtime.Token;

public class ModuleProgram extends AstNode {
    private final List<AstNode> body;

    public ModuleProgram(Token token, List<AstNode> body) {
        super(token);
        this.body = body;
    }

    public List<AstNode> getBody() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "ModuleProgram", "body", body);
    }
}
