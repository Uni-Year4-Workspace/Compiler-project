package ast;

import org.antlr.v4.runtime.Token;
import java.util.List;

/**
 * جزء من قالب ليترالي: نص أو تعبير مدمج
 */
public class TemplatePart extends AstNode {

    private final String text; // للنص العادي
    private final List<Expression> expressions; // للتعبير المدمج ${...}

    public TemplatePart(Token token, String text) {
        super(token);
        this.text = text;
        this.expressions = null;
    }

    public TemplatePart(Token token, List<Expression> expressions) {
        super(token);
        this.text = null;
        this.expressions = expressions;
    }

    public String getText() {
        return text;
    }

    public List<Expression> getExpressions() {
        return expressions;
    }

    public boolean isText() {
        return text != null;
    }

    public boolean isExpression() {
        return expressions != null;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "TemplatePart" + (text != null ? " [text=" + text + "]" : "") + "", "expressions", expressions);
    }
}
