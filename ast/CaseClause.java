package ast;

import org.antlr.v4.runtime.Token;
import java.util.List;

/**
 * بند case/default: case expr : statement* | default : statement*
 */
public class CaseClause extends AstNode {

    private final Expression caseExpression; // null للـ default
    private final List<Statement> statements;

    public CaseClause(Token token, Expression caseExpression, List<Statement> statements) {
        super(token);
        this.caseExpression = caseExpression;
        this.statements = statements;
    }

    public Expression getCaseExpression() {
        return caseExpression;
    }

    public List<Statement> getStatements() {
        return statements;
    }

    public boolean isDefault() {
        return caseExpression == null;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "CaseClause", "caseExpression", caseExpression, "statements", statements);
    }
}
