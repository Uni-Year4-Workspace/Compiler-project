package ast;

import java.util.List;
import org.antlr.v4.runtime.Token;

public class ClassBody extends AstNode {
    private final List<ClassElement> body;

    public ClassBody(Token token, List<ClassElement> body) {
        super(token);
        this.body = body;
    }

    public List<ClassElement> getBody() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "ClassBody", "body", body);
    }
}
