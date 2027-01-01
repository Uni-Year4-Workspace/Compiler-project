package ast;

import org.antlr.v4.runtime.Token;

public class ClassExpression extends Expression {
    private final Identifier id;
    private final Expression superClass;
    private final ClassBody body;

    public ClassExpression(Token token, Identifier id, Expression superClass, ClassBody body) {
        super(token);
        this.id = id;
        this.superClass = superClass;
        this.body = body;
    }

    public Identifier getId() {
        return id;
    }

    public Expression getSuperClass() {
        return superClass;
    }

    public ClassBody getBody() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "ClassExpression", "id", id, "superClass", superClass, "body", body);
    }
}
