package ast;

import org.antlr.v4.runtime.Token;

public class LogicalExpression extends Expression {
    private final String operator;
    private final Expression left;
    private final Expression right;

    public LogicalExpression(Token token, String operator, Expression left, Expression right) {
        super(token);
        this.operator = operator;
        this.left = left;
        this.right = right;
    }

    public String getOperator() {
        return operator;
    }

    public Expression getLeft() {
        return left;
    }

    public Expression getRight() {
        return right;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "LogicalExpression" + (operator != null ? " [operator=" + operator + "]" : "") + "", "left", left, "right", right);
    }
}
