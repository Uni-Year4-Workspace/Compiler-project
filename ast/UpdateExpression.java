package ast;

import org.antlr.v4.runtime.Token;

public class UpdateExpression extends Expression {
    private final String operator;
    private final Expression argument;
    private final boolean prefix;

    public UpdateExpression(Token token, String operator, Expression argument, boolean prefix) {
        super(token);
        this.operator = operator;
        this.argument = argument;
        this.prefix = prefix;
    }

    public String getOperator() {
        return operator;
    }

    public Expression getArgument() {
        return argument;
    }

    public boolean isPrefix() {
        return prefix;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "UpdateExpression" + (operator != null ? " [operator=" + operator + "]" : "") + "" + " [prefix=" + prefix + "]" + "", "argument", argument);
    }
}
