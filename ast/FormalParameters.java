package ast;

import org.antlr.v4.runtime.Token;
import java.util.List;

/**
 * معلمات الدالة formalParameters: (param (, param)* ,?)?
 */
public class FormalParameters extends AstNode {

    private final List<FormalParameter> parameters;

    public FormalParameters(Token token, List<FormalParameter> parameters) {
        super(token);
        this.parameters = parameters;
    }

    public List<FormalParameter> getParameters() {
        return parameters;
    }

    public int getParameterCount() {
        return parameters != null ? parameters.size() : 0;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "FormalParameters", "parameters", parameters);
    }
}
