package ast;

import org.antlr.v4.runtime.Token;
import java.util.List;

/**
 * قالب ليترالي: `... ${expr} ...`
 */
public class TemplateLiteral extends Expression {

    private final List<TemplatePart> parts;

    public TemplateLiteral(Token token, List<TemplatePart> parts) {
        super(token);
        this.parts = parts;
    }

    public List<TemplatePart> getParts() {
        return parts;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "TemplateLiteral", "parts", parts);
    }
}
