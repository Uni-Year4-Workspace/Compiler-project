package ast;

import org.antlr.v4.runtime.Token;
import java.util.List;

/**
 * بيان switch: switch (expr) { caseClause* }
 */
public class SwitchStatement extends Statement {

    private final Expression discriminant;
    private final List<CaseClause> caseClauses;

    public SwitchStatement(Token token, Expression discriminant,
                           List<CaseClause> caseClauses) {
        super(token);
        this.discriminant = discriminant;
        this.caseClauses = caseClauses;
    }

    public Expression getDiscriminant() {
        return discriminant;
    }

    public List<CaseClause> getCaseClauses() {
        return caseClauses;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "SwitchStatement", "discriminant", discriminant, "caseClauses", caseClauses);
    }
}
