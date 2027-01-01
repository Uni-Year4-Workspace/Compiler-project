package ast;

import java.util.List;
import org.antlr.v4.runtime.Token;

public class BlockStatement extends Statement {
    private final List<Statement> body;

    public BlockStatement(Token token, List<Statement> body) {
        super(token);
        this.body = body;
    }

    public List<Statement> getBody() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "BlockStatement", "body", body);
    }
}
