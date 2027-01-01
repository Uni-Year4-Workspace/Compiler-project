package ast;

import org.antlr.v4.runtime.Token;

/**
 * تعبير قالب موسوم: tag`...`
 */
public class TaggedTemplateExpression extends Expression {

    private final Expression tag;
    private final TemplateLiteral template;

    public TaggedTemplateExpression(Token token, Expression tag, TemplateLiteral template) {
        super(token);
        this.tag = tag;
        this.template = template;
    }

    public Expression getTag() {
        return tag;
    }

    public TemplateLiteral getTemplate() {
        return template;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "TaggedTemplateExpression", "tag", tag, "template", template);
    }
}
