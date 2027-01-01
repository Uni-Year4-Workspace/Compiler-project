package ast;

import java.util.List;
import org.antlr.v4.runtime.Token;

public class ArrayExpression extends Expression {
    private final List<AstNode> elements;

    public ArrayExpression(Token token, List<AstNode> elements) {
        super(token);
        this.elements = elements;
    }

    public List<AstNode> getElements() {
        return elements;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "ArrayExpression", "elements", elements);
    }
}
