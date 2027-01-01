package ast;

import org.antlr.v4.runtime.Token;

/**
 * بيان استيراد: import ... from ... ;
 */
public class ImportStatement extends Declaration {

    private final String moduleSpecifier; // سلسلة الوحدة
    private final ImportClause importClause;

    public ImportStatement(Token token, String moduleSpecifier, ImportClause importClause) {
        super(token);
        this.moduleSpecifier = moduleSpecifier;
        this.importClause = importClause;
    }

    public String getModuleSpecifier() {
        return moduleSpecifier;
    }

    public ImportClause getImportClause() {
        return importClause;
    }

    public boolean isSideEffectImport() {
        return importClause == null;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "ImportStatement" + (moduleSpecifier != null ? " [moduleSpecifier=" + moduleSpecifier + "]" : "") + "", "importClause", importClause);
    }
}
