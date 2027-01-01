package ast;

import org.antlr.v4.runtime.Token;

public class DoWhileStatement extends Statement {
    private final Statement body;
    private final Expression test;

    public DoWhileStatement(Token token, Statement body, Expression test) {
        super(token);
        this.body = body;
        this.test = test;
    }

    public Statement getBody() {
        return body;
    }

    public Expression getTest() {
        return test;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "DoWhileStatement", "body", body, "test", test);
    }
}
