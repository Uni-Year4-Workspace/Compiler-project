package ast;

import org.antlr.v4.runtime.Token;

public class ForStatement extends Statement {
    private final AstNode init;
    private final Expression test;
    private final Expression update;
    private final Statement body;
    private final boolean awaitFor;
    private final String forVarKind;
    private final VariableDeclarator forVarDeclaration;

    public ForStatement(Token token, AstNode init, Expression test, Expression update, Statement body, boolean awaitFor, String forVarKind, VariableDeclarator forVarDeclaration) {
        super(token);
        this.init = init;
        this.test = test;
        this.update = update;
        this.body = body;
        this.awaitFor = awaitFor;
        this.forVarKind = forVarKind;
        this.forVarDeclaration = forVarDeclaration;
    }

    public AstNode getInit() {
        return init;
    }

    public Expression getTest() {
        return test;
    }

    public Expression getUpdate() {
        return update;
    }

    public Statement getBody() {
        return body;
    }

    public boolean isAwaitFor() {
        return awaitFor;
    }

    public String getForVarKind() {
        return forVarKind;
    }

    public VariableDeclarator getForVarDeclaration() {
        return forVarDeclaration;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "ForStatement" + (awaitFor ? " [awaitFor=true]" : "") + "" + (forVarKind != null ? " [forVarKind=" + forVarKind + "]" : "") + "", "init", init, "test", test, "update", update, "body", body, "forVarDeclaration", forVarDeclaration);
    }
}
