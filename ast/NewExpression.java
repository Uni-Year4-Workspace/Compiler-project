package ast;

import org.antlr.v4.runtime.Token;

/**
 * تعبير new: new Class(args)
 */
public class NewExpression extends Expression {

    private final Expression callee;
    private final java.util.List<AstNode> arguments;

    public NewExpression(Token token, Expression callee, java.util.List<AstNode> arguments) {
        super(token);
        this.callee = callee;
        this.arguments = arguments;
    }

    public Expression getCallee() {
        return callee;
    }

    public java.util.List<AstNode> getArguments() {
        return arguments;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "NewExpression", "callee", callee);
    }
}
