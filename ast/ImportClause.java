package ast;

import org.antlr.v4.runtime.Token;
import java.util.List;

/**
 * جملة استيراد: identifier | ... as identifier | { specifier (, specifier)* ,? }
 */
public class ImportClause extends AstNode {

    private final String defaultBinding; // للاستيراد الافتراضي
    private final boolean namespaceImport; // لـ ... as identifier
    private final String namespaceBinding;
    private final List<ImportSpecifier> namedSpecifiers;

    public ImportClause(Token token, String defaultBinding) {
        super(token);
        this.defaultBinding = defaultBinding;
        this.namespaceImport = false;
        this.namespaceBinding = null;
        this.namedSpecifiers = null;
    }

    public ImportClause(Token token, boolean namespaceImport, String namespaceBinding) {
        super(token);
        this.defaultBinding = null;
        this.namespaceImport = namespaceImport;
        this.namespaceBinding = namespaceBinding;
        this.namedSpecifiers = null;
    }

    public ImportClause(Token token, List<ImportSpecifier> namedSpecifiers) {
        super(token);
        this.defaultBinding = null;
        this.namespaceImport = false;
        this.namespaceBinding = null;
        this.namedSpecifiers = namedSpecifiers;
    }

    public String getDefaultBinding() {
        return defaultBinding;
    }

    public boolean isNamespaceImport() {
        return namespaceImport;
    }

    public String getNamespaceBinding() {
        return namespaceBinding;
    }

    public List<ImportSpecifier> getNamedSpecifiers() {
        return namedSpecifiers;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "ImportClause" + (defaultBinding != null ? " [defaultBinding=" + defaultBinding + "]" : "") + "" + (namespaceImport ? " [namespaceImport=true]" : "") + "" + (namespaceBinding != null ? " [namespaceBinding=" + namespaceBinding + "]" : "") + "", "namedSpecifiers", namedSpecifiers);
    }
}
