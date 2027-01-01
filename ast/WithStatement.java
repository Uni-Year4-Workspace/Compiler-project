package ast;

import org.antlr.v4.runtime.Token;

/**
 * بيان with: with (expression) statement
 */
public class WithStatement extends Statement {

    private final Expression object;
    private final Statement body;

    public WithStatement(Token token, Expression object, Statement body) {
        super(token);
        this.object = object;
        this.body = body;
    }

    public Expression getObject() {
        return object;
    }

    public Statement getBody() {
        return body;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "WithStatement", "object", object, "body", body);
    }
}
