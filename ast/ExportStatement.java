package ast;

import org.antlr.v4.runtime.Token;

/**
 * بيان تصدير: export ...
 */
public class ExportStatement extends Declaration {

    private final String kind; // "default" | "named" | "all" | "declaration"
    private final String moduleSpecifier; // للوحدات مع from
    private final ExportSpecifier[] specifiers;
    private final Statement declaration; // للوحدات التي تصدر إعلانًا
    private final Expression expression; // لـ export default expression

    public ExportStatement(Token token, String kind, String moduleSpecifier,
                           ExportSpecifier[] specifiers, Statement declaration, Expression expression) {
        super(token);
        this.kind = kind;
        this.moduleSpecifier = moduleSpecifier;
        this.specifiers = specifiers;
        this.declaration = declaration;
        this.expression = expression;
    }

    public String getKind() {
        return kind;
    }

    public String getModuleSpecifier() {
        return moduleSpecifier;
    }

    public ExportSpecifier[] getSpecifiers() {
        return specifiers;
    }

    public Statement getDeclaration() {
        return declaration;
    }

    public Expression getExpression() {
        return expression;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "ExportStatement" + (kind != null ? " [kind=" + kind + "]" : "") + "" + (moduleSpecifier != null ? " [moduleSpecifier=" + moduleSpecifier + "]" : "") + "", "declaration", declaration, "expression", expression);
    }
}
