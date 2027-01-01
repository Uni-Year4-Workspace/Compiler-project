package ast;

import org.antlr.v4.runtime.Token;

/**
 * محدد التصدير: identifier (as identifier)?
 */
public class ImportSpecifier extends AstNode {

    private final String localName;
    private final String importedName;

    public ImportSpecifier(Token token, String localName, String importedName) {
        super(token);
        this.localName = localName;
        this.importedName = importedName;
    }

    public String getLocalName() {
        return localName;
    }

    public String getImportedName() {
        return importedName;
    }

    public boolean hasAlias() {
        return importedName != null && !importedName.equals(localName);
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "ImportSpecifier" + (localName != null ? " [localName=" + localName + "]" : "") + "" + (importedName != null ? " [importedName=" + importedName + "]" : "") + "");
    }
}
