package ast;

import org.antlr.v4.runtime.Token;

/**
 * عنصر ربط في نمط الربط: target | ... (identifier | pattern)
 */
public class BindingElement extends AstNode {

    private final AstNode target;
    private final boolean rest;
    private final String identifierName;
    private final BindingPattern pattern;
    private AstNode init;

    public BindingElement(Token token, AstNode target) {
        super(token);
        this.target = target;
        this.rest = false;
        this.identifierName = null;
        this.pattern = null;
    }

    public BindingElement(Token token, String identifierName) {
        super(token);
        this.target = null;
        this.rest = false;
        this.identifierName = identifierName;
        this.pattern = null;
    }

    public BindingElement(Token token, boolean rest, String identifierName) {
        super(token);
        this.target = null;
        this.rest = rest;
        this.identifierName = identifierName;
        this.pattern = null;
    }

    public BindingElement(Token token, boolean rest, BindingPattern pattern) {
        super(token);
        this.target = null;
        this.rest = rest;
        this.identifierName = null;
        this.pattern = pattern;
    }

    public AstNode getTarget() {
        return target;
    }

    public boolean isRest() {
        return rest;
    }

    public String getIdentifierName() {
        return identifierName;
    }

    public BindingPattern getPattern() {
        return pattern;
    }


    public AstNode getInit() { return init; }

    public void setInit(AstNode init) { this.init = init; }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "BindingElement" + (rest ? " [rest=true]" : "") + "" + (identifierName != null ? " [identifierName=" + identifierName + "]" : "") + "", "target", target, "pattern", pattern, "init", init);
    }
}
