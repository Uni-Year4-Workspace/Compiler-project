package ast;

import org.antlr.v4.runtime.Token;
import java.util.List;

/**
 * عنصر وحدة (module item): يمكن أن يكون بيانًا أو بيان استيراد/تصدير.
 */
public class ModuleItem extends AstNode {

    private final Statement statement;
    private final ImportStatement importStatement;
    private final ExportStatement exportStatement;

    public ModuleItem(Token token, Statement statement,
                      ImportStatement importStatement, ExportStatement exportStatement) {
        super(token);
        this.statement = statement;
        this.importStatement = importStatement;
        this.exportStatement = exportStatement;
    }

    public Statement getStatement() {
        return statement;
    }

    public ImportStatement getImportStatement() {
        return importStatement;
    }

    public ExportStatement getExportStatement() {
        return exportStatement;
    }

    public boolean isStatement() {
        return statement != null;
    }

    public boolean isImport() {
        return importStatement != null;
    }

    public boolean isExport() {
        return exportStatement != null;
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "ModuleItem", "statement", statement, "importStatement", importStatement, "exportStatement", exportStatement);
    }
}
