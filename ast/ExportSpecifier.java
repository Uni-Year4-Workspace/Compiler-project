package ast;

import org.antlr.v4.runtime.Token;

/**
 * محدد تصدير: identifier (as identifier)?
 */
public class ExportSpecifier extends AstNode {

    private final String localName;
    private final String exportedName;

    public ExportSpecifier(Token token, String localName, String exportedName) {
        super(token);
        this.localName = localName;
        this.exportedName = exportedName;
    }

    public String getLocalName() {
        return localName;
    }

    public String getExportedName() {
        return exportedName;
    }

    public boolean hasAlias() {
        return exportedName != null && !exportedName.equals(localName);
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "ExportSpecifier" + (localName != null ? " [localName=" + localName + "]" : "") + "" + (exportedName != null ? " [exportedName=" + exportedName + "]" : "") + "");
    }
}
