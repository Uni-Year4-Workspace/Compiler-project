package ast;

import org.antlr.v4.runtime.Token;

/**
* تعبير التعيين: left = right أو left += right, إلخ
 */
public class AssignmentExpression extends Expression {

    private final Expression left;
    private final String operator; // "=", "+=", "-=", "*=", "/=", "%=", "**=", إلخ
    private final Expression right;

    public AssignmentExpression(Token token, Expression left, String operator, Expression right) {
        super(token);
        this.left = left;
        this.operator = operator;
        this.right = right;
    }

    public Expression getLeft() {
        return left;
    }

    public String getOperator() {
        return operator;
    }

    public Expression getRight() {
        return right;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "AssignmentExpression" + (operator != null ? " [operator=" + operator + "]" : "") + "", "left", left, "right", right);
    }
}
