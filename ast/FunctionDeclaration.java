package ast;

import java.util.List;
import org.antlr.v4.runtime.Token;

public class FunctionDeclaration extends Statement {
    private final boolean async;
    private final boolean generator;
    private final Identifier id;
    private final List<AstNode> params;
    private final BlockStatement body;

    public FunctionDeclaration(Token token, boolean async, boolean generator, Identifier id, List<AstNode> params, BlockStatement body) {
        super(token);
        this.async = async;
        this.generator = generator;
        this.id = id;
        this.params = params;
        this.body = body;
    }

    public boolean isAsync() {
        return async;
    }

    public boolean isGenerator() {
        return generator;
    }

    public Identifier getId() {
        return id;
    }

    public List<AstNode> getParams() {
        return params;
    }

    public BlockStatement getBody() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "FunctionDeclaration" + " [async=" + async + "]" + "" + (generator ? " [generator=true]" : "") + "", "id", id, "params", params, "body", body);
    }
}
