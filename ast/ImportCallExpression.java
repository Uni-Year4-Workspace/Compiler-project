package ast;

import org.antlr.v4.runtime.Token;

/**
 * import() كن دالة
 */
public class ImportCallExpression extends Expression {

    private final java.util.List<AstNode> arguments;

    public ImportCallExpression(Token token, java.util.List<AstNode> arguments) {
        super(token);
        this.arguments = arguments;
    }

    public java.util.List<AstNode> getArguments() {
        return arguments;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "ImportCallExpression");
    }
}
