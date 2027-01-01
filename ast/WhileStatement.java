package ast;

import org.antlr.v4.runtime.Token;

public class WhileStatement extends Statement {
    private final Expression test;
    private final Statement body;

    public WhileStatement(Token token, Expression test, Statement body) {
        super(token);
        this.test = test;
        this.body = body;
    }

    public Expression getTest() {
        return test;
    }

    public Statement getBody() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "WhileStatement", "test", test, "body", body);
    }
}
