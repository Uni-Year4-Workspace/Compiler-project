package ast;

import java.util.List;
import org.antlr.v4.runtime.Token;

/**
* تعريف طريقة في 클래س: async? *? propertyName (params) { body }
 */
public class MethodDefinition extends ClassElement {

    private final boolean async;
    private final boolean generator;
    private final String propertyName;
    private final List<AstNode> params;
    private final BlockStatement body;

    public MethodDefinition(Token token, boolean async, boolean generator,
                            String propertyName, List<AstNode> params, BlockStatement body) {
        super(token);
        this.async = async;
        this.generator = generator;
        this.propertyName = propertyName;
        this.params = params;
        this.body = body;
    }

    public boolean isAsync() {
        return async;
    }

    public boolean isGenerator() {
        return generator;
    }

    public String getPropertyName() {
        return propertyName;
    }

    public List<AstNode> getParams() {
        return params;
    }

    public BlockStatement getBody() {
        return body;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "MethodDefinition" + " [async=" + async + "]" + "" + (generator ? " [generator=true]" : "") + "" + (propertyName != null ? " [propertyName=" + propertyName + "]" : "") + "", "params", params, "body", body);
    }
}
