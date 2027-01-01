package ast;

import org.antlr.v4.runtime.Token;
import java.util.List;

/**
 * نمط ربط للمصفوفة: [ element? (, element?)* ,? ]
 */
public class ArrayPattern extends BindingPattern {

    private final List<BindingElement> elements;

    public ArrayPattern(Token token, List<BindingElement> elements) {
        super(token);
        this.elements = elements;
    }

    public List<BindingElement> getElements() {
        return elements;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "ArrayPattern", "elements", elements);
    }
}
