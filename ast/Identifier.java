package ast;

import org.antlr.v4.runtime.Token;

/**
 * معرف: اسم متغير أو دالة أو كلاس
 */
public class Identifier extends Expression {

    private final String name;

    public Identifier(Token token, String name) {
        super(token);
        this.name = name;
    }

    public String getName() {
        return name;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "Identifier" + (name != null ? " [name=" + name + "]" : "") + "");
    }
}
