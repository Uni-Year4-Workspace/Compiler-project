package ast;

import java.util.List;
import org.antlr.v4.runtime.Token;

public class ArrowFunctionExpression extends Expression {
    private final boolean async;
    private final List<AstNode> params;
    private final AstNode body;

    public ArrowFunctionExpression(Token token, boolean async, List<AstNode> params, AstNode body) {
        super(token);
        this.async = async;
        this.params = params;
        this.body = body;
    }

    public boolean isAsync() {
        return async;
    }

    public List<AstNode> getParams() {
        return params;
    }

    public AstNode getBody() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "ArrowFunctionExpression" + " [async=" + async + "]" + "", "params", params, "body", body);
    }
}
