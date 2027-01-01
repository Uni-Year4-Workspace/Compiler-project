package ast;

import org.antlr.v4.runtime.Token;

/**
 * بيان debugger: debugger ;
 */
public class DebuggerStatement extends Statement {

    public DebuggerStatement(Token token) {
        super(token);
    }


    @Override
    public String prettyPrint(String indent) {
        return tree(indent, "DebuggerStatement");
    }
}
