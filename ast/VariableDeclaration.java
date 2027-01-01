package ast;

import java.util.List;
import org.antlr.v4.runtime.Token;

public class VariableDeclaration extends Statement {
    private final String kind;
    private final List<VariableDeclarator> declarations;

    public VariableDeclaration(Token token, String kind, List<VariableDeclarator> declarations) {
        super(token);
        this.kind = kind;
        this.declarations = declarations;
    }

    public String getKind() {
        return kind;
    }

    public List<VariableDeclarator> getDeclarations() {
        return declarations;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "VariableDeclaration" + (kind != null ? " [kind=" + kind + "]" : "") + "", "declarations", declarations);
    }
}
