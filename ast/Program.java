package ast;

import java.util.List;
import org.antlr.v4.runtime.Token;

public class Program extends AstNode {
    private final List<Statement> body;

    public Program(Token token, List<Statement> body) {
        super(token);
        this.body = body;
    }

    public List<Statement> getBody() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "Program", "body", body);
    }
}
