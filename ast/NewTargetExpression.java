package ast;

import org.antlr.v4.runtime.Token;

/**
 * new.target
 */
public class NewTargetExpression extends Expression {

    public NewTargetExpression(Token token) {
        super(token);
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "NewTargetExpression");
    }
}
