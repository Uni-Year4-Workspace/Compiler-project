parser grammar JavaScriptParser;

options { tokenVocab = JavaScriptLexer; }

@members {
    // ---- ASI helpers -------------------------------------------------------
    // The lexer skips whitespace (including newlines), but every token still
    // carries its line number, so automatic semicolon insertion is done by
    // comparing the lines of neighboring tokens. No lexer change is needed.

    /** A statement may end here: the next token is '}' / EOF, or it starts on
     *  a later line than the last consumed token (ASI). */
    private boolean lineGapAhead() {
        Token next = _input.LT(1);
        if (next.getType() == EOF || next.getType() == RBRACE) return true;
        Token prev = _input.LT(-1);
        return prev != null && next.getLine() > prev.getLine();
    }

    /** Restricted productions (return/throw/break/continue/yield and postfix
     *  ++/--) may only continue on the SAME line as the previous token. */
    private boolean sameLineAhead() {
        Token next = _input.LT(1);
        Token prev = _input.LT(-1);
        return next.getType() != EOF && prev != null && next.getLine() == prev.getLine();
    }

    private boolean asyncFunctionAhead() {
        Token async = _input.LT(1);
        Token function = _input.LT(2);
        return async.getType() == ASYNC
            && function.getType() == FUNCTION
            && async.getLine() == function.getLine();
    }

    /** Contextual word check for 'as' / 'from' / 'get' / 'set' (plain IDENTIFIERs). */
    private boolean isWord(String word) {
        return _input.LT(1).getText().equals(word);
    }

    private static final class FunctionContext {
        final boolean strict;
        final boolean async;
        final boolean generator;

        FunctionContext(boolean strict, boolean async, boolean generator) {
            this.strict = strict;
            this.async = async;
            this.generator = generator;
        }
    }

    private final java.util.Deque<FunctionContext> functionContexts =
        new java.util.ArrayDeque<FunctionContext>();
    private final java.util.Deque<Boolean> strictContexts =
        new java.util.ArrayDeque<Boolean>();
    private final java.util.Set<Integer> reportedStrictBindings =
        new java.util.HashSet<Integer>();
    private boolean strictMode;
    private boolean moduleGoal;
    private boolean asyncFunction;
    private boolean generatorFunction;
    private int functionDepth;

    private void beginScript() {
        functionContexts.clear();
        strictContexts.clear();
        reportedStrictBindings.clear();
        strictMode = false;
        moduleGoal = false;
        asyncFunction = false;
        generatorFunction = false;
        functionDepth = 0;
    }

    private void beginModule() {
        beginScript();
        moduleGoal = true;
        strictMode = true;
    }

    private void enableStrictDirective(String text) {
        if ("\"use strict\"".equals(text) || "'use strict'".equals(text)) {
            strictMode = true;
        }
    }

    private void enterFunctionContext(boolean async, boolean generator) {
        functionContexts.push(new FunctionContext(strictMode, asyncFunction, generatorFunction));
        functionDepth++;
        asyncFunction = async;
        generatorFunction = generator;
    }

    private void exitFunctionContext() {
        FunctionContext previous = functionContexts.pop();
        strictMode = previous.strict;
        asyncFunction = previous.async;
        generatorFunction = previous.generator;
        functionDepth--;
    }

    private void enterStrictContext() {
        strictContexts.push(strictMode);
        strictMode = true;
    }

    private void exitStrictContext() {
        strictMode = strictContexts.pop();
    }

    private boolean canUseLetIdentifier() {
        return !strictMode;
    }

    private boolean canUseYieldIdentifier() {
        return !strictMode && !generatorFunction;
    }

    private boolean canUseAwaitIdentifier() {
        return !moduleGoal && !asyncFunction;
    }

    private boolean awaitOperatorAllowed() {
        return moduleGoal || asyncFunction;
    }

    private boolean yieldOperatorAllowed() {
        return generatorFunction;
    }

    private boolean isAssignableExpression() {
        return !(_ctx instanceof YieldExpressionContext);
    }

    private void validateStrictBindings(org.antlr.v4.runtime.tree.ParseTree tree) {
        if (tree == null) return;
        Token binding = null;
        if (tree instanceof BindingIdentifierContext) {
            binding = ((BindingIdentifierContext) tree).getStart();
        } else if (tree instanceof LexicalBindingIdentifierContext) {
            binding = ((LexicalBindingIdentifierContext) tree).getStart();
        }
        if (strictMode && binding != null && isStrictRestrictedBinding(binding)
            && reportedStrictBindings.add(binding.getTokenIndex())) {
            notifyErrorListeners(binding,
                "Invalid binding identifier '" + binding.getText() + "' in strict mode",
                null);
        }
        for (int i = 0; i < tree.getChildCount(); i++) {
            validateStrictBindings(tree.getChild(i));
        }
    }

    private boolean isStrictRestrictedBinding(Token token) {
        if (token.getType() == LET || token.getType() == YIELD) return true;
        switch (token.getText()) {
            case "arguments":
            case "eval":
            case "implements":
            case "interface":
            case "package":
            case "private":
            case "protected":
            case "public":
                return true;
            default:
                return false;
        }
    }
}

// ==========================================
// Program & statements
// Specific alternatives first, the general expressionStatement last.
// ==========================================

prog : {beginScript();} directivePrologue statement* EOF {validateStrictBindings(_localctx);} #Program ;
moduleProg : {beginModule();} directivePrologue moduleItem* EOF {validateStrictBindings(_localctx);} #ModuleProgram ;
moduleItem : importStatement #ModuleItemImportStatement | exportStatement #ModuleItemExportStatement | statement #ModuleItemStatement ;
directivePrologue
    : (directive=stringLiteral eos {enableStrictDirective($directive.text);})* #DirectivePrologueRule
    ;

statement
    : block #StatementBlock
    | variableStatement #StatementVariableStatement
    | functionDeclaration #StatementFunctionDeclaration
    | classDeclaration #StatementClassDeclaration
    | ifStatement #StatementIfStatement
    | whileStatement #StatementWhileStatement
    | doWhileStatement #StatementDoWhileStatement
    | forStatement #StatementForStatement
    | switchStatement #StatementSwitchStatement
    | breakStatement #StatementBreakStatement
    | continueStatement #StatementContinueStatement
    | returnStatement #StatementReturnStatement
    | throwStatement #StatementThrowStatement
    | tryStatement #StatementTryStatement
    | withStatement #StatementWithStatement
    | debuggerStatement #StatementDebuggerStatement
    | labeledStatement #StatementLabeledStatement
    | emptyStatement #StatementEmptyStatement
    | expressionStatement #StatementExpressionStatement
    ;

block : LBRACE statement* RBRACE #BlockRule ;
functionBody : LBRACE directivePrologue statement* RBRACE {validateStrictBindings(_localctx);} #FunctionBodyRule ;

variableStatement : variableDeclaration eos #VariableStatementRule ;
variableDeclaration
    : VAR bindingTarget (COMMA bindingTarget)* #VariableDeclarationVar
    | LET lexicalBindingTarget (COMMA lexicalBindingTarget)* #VariableDeclarationLet
    | CONST lexicalBindingTarget (COMMA lexicalBindingTarget)* #VariableDeclarationConst
    ;
bindingTarget : (bindingIdentifier | bindingPattern) (ASSIGN expression)? #BindingTargetRule ;
lexicalBindingTarget
    : (lexicalBindingIdentifier | lexicalBindingPattern) (ASSIGN expression)? #LexicalBindingTargetRule
    ;
lexicalBindingIdentifier
    : nonLetBindingIdentifier #LexicalBindingIdentifierRule
    ;

bindingPattern : arrayBindingPattern #BindingPatternArrayBindingPattern | objectBindingPattern #BindingPatternObjectBindingPattern ;
arrayBindingPattern : LBRACKET bindingElement? (COMMA bindingElement?)* COMMA? RBRACKET #ArrayBindingPatternRule ;
objectBindingPattern : LBRACE (bindingProperty (COMMA bindingProperty)* COMMA?)? RBRACE #ObjectBindingPatternRule ;
bindingElement : bindingTarget #BindingElementBindingTarget | ELLIPSIS (bindingIdentifier | bindingPattern) #BindingElementEllipsis ;
bindingProperty
    : propertyName COLON bindingElement #BindingPropertyPropertyName
    | bindingIdentifier (ASSIGN expression)? #BindingPropertyBindingIdentifier
    | ELLIPSIS bindingIdentifier #BindingPropertyEllipsis
    ;

lexicalBindingPattern : lexicalArrayBindingPattern #LexicalBindingPatternLexicalArrayBindingPattern | lexicalObjectBindingPattern #LexicalBindingPatternLexicalObjectBindingPattern ;
lexicalArrayBindingPattern
    : LBRACKET lexicalBindingElement? (COMMA lexicalBindingElement?)* COMMA? RBRACKET #LexicalArrayBindingPatternRule
    ;
lexicalObjectBindingPattern
    : LBRACE (lexicalBindingProperty (COMMA lexicalBindingProperty)* COMMA?)? RBRACE #LexicalObjectBindingPatternRule
    ;
lexicalBindingElement
    : lexicalBindingTarget #LexicalBindingElementLexicalBindingTarget
    | ELLIPSIS lexicalBindingIdentifier #LexicalBindingElementEllipsis
    ;
lexicalBindingProperty
    : propertyName COLON lexicalBindingElement #LexicalBindingPropertyPropertyName
    | lexicalBindingIdentifier (ASSIGN expression)? #LexicalBindingPropertyLexicalBindingIdentifier
    | ELLIPSIS lexicalBindingIdentifier #LexicalBindingPropertyEllipsis
    ;

emptyStatement : SEMICOLON #EmptyStatementRule ;
labeledStatement : bindingIdentifier COLON statement #LabeledStatementRule ;
expressionStatement : expressionSequence eos #ExpressionStatementRule ;

ifStatement : IF LPAREN expressionSequence RPAREN statement (ELSE statement)? #IfStatementRule ;
whileStatement : WHILE LPAREN expressionSequence RPAREN statement #WhileStatementRule ;
doWhileStatement : DO statement WHILE LPAREN expressionSequence RPAREN eos #DoWhileStatementRule ;
forStatement : FOR ({awaitOperatorAllowed()}? AWAIT)? LPAREN forControl RPAREN statement #ForStatementRule ;
forControl
    : forInit? SEMICOLON expressionSequence? SEMICOLON expressionSequence? #ForControlForInit
    | forVar IN expressionSequence #ForControlForVar
    | forVar OF expressionSequence #ForControlForVar2
    ;
forInit : variableDeclaration #ForInitVariableDeclaration | expressionSequence #ForInitExpressionSequence ;
forVar
    : variableDeclaration #ForVarVariableDeclaration
    | {_input.LT(1).getType() != LET || _input.LT(2).getType() != OF}? expression #ForVarExpression
    ;

switchStatement : SWITCH LPAREN expressionSequence RPAREN LBRACE caseClause* RBRACE #SwitchStatementRule ;
caseClause : (CASE expressionSequence | DEFAULT) COLON statement* #CaseClauseRule ;

breakStatement : BREAK ({sameLineAhead()}? identifier)? eos #BreakStatementRule ;
continueStatement : CONTINUE ({sameLineAhead()}? identifier)? eos #ContinueStatementRule ;
returnStatement : RETURN ({sameLineAhead()}? expressionSequence)? eos #ReturnStatementRule ;
throwStatement : THROW {sameLineAhead()}? expressionSequence eos #ThrowStatementRule ;

tryStatement : TRY block (catchClause finallyClause? | finallyClause) #TryStatementRule ;
catchClause : CATCH (LPAREN bindingTarget RPAREN)? block #CatchClauseRule ;
finallyClause : FINALLY block #FinallyClauseRule ;

withStatement : WITH LPAREN expressionSequence RPAREN statement #WithStatementRule ;
debuggerStatement : DEBUGGER eos #DebuggerStatementRule ;

// ==========================================
// Functions (declarations, expressions, generators, async, arrows)
// ==========================================

functionDeclaration
    : ({asyncFunctionAhead()}? asyncToken=ASYNC)? FUNCTION generatorToken=MULT?
      {enterFunctionContext($asyncToken != null, $generatorToken != null);}
      name=bindingIdentifier parameters=formalParameters functionBody
      {validateStrictBindings($name.ctx); validateStrictBindings($parameters.ctx); exitFunctionContext();} #FunctionDeclarationRule
    ;
functionExpression
    : ({asyncFunctionAhead()}? asyncToken=ASYNC)? FUNCTION generatorToken=MULT?
      {enterFunctionContext($asyncToken != null, $generatorToken != null);}
      name=bindingIdentifier? parameters=formalParameters functionBody
      {validateStrictBindings($name.ctx); validateStrictBindings($parameters.ctx); exitFunctionContext();} #FunctionExpressionRule
    ;
formalParameters : LPAREN (formalParameter (COMMA formalParameter)* COMMA?)? RPAREN #FormalParametersRule ;
formalParameter : bindingElement #FormalParameterRule ;
arrowBody : functionBody #ArrowBodyFunctionBody | expression #ArrowBodyExpression ;

// ==========================================
// Classes
// ==========================================

classDeclaration : CLASS bindingIdentifier (EXTENDS expression)? classTail #ClassDeclarationRule ;
classExpression : CLASS bindingIdentifier? (EXTENDS expression)? classTail #ClassExpressionRule ;
classTail : LBRACE {enterStrictContext();} classElement* RBRACE {exitStrictContext();} #ClassTailRule ;
classElement
    : STATIC? (getter | setter | methodDefinition) #ClassElementStatic
    | STATIC? propertyName (ASSIGN expression)? eos #ClassElementStatic2
    | SEMICOLON #ClassElementSemicolon
    ;

getter
    : {isWord("get")}? identifier propertyName LPAREN RPAREN
      {enterFunctionContext(false, false);} functionBody {exitFunctionContext();} #GetterRule
    ;
setter
    : {isWord("set")}? identifier propertyName LPAREN
      {enterFunctionContext(false, false);} formalParameter RPAREN functionBody {exitFunctionContext();} #SetterRule
    ;
methodDefinition
    : asyncToken=ASYNC? {$asyncToken == null || sameLineAhead()}? generatorToken=MULT?
      {enterFunctionContext($asyncToken != null, $generatorToken != null);}
      propertyName formalParameters functionBody {exitFunctionContext();} #MethodDefinitionRule
    ;

// ==========================================
// Modules (basic import / export)
// ==========================================

importStatement
    : IMPORT stringLiteral eos #ImportStatementImport
    | IMPORT importClause fromWord stringLiteral eos #ImportStatementImport2
    ;
importClause : identifier (COMMA importRest)? #ImportClauseIdentifier | importRest #ImportClauseImportRest ;
importRest
    : MULT asWord identifier #ImportRestMult
    | LBRACE (importSpecifier (COMMA importSpecifier)* COMMA?)? RBRACE #ImportRestLbrace
    ;
importSpecifier : identifier (asWord identifier)? #ImportSpecifierRule ;

exportStatement
    : EXPORT MULT (asWord identifier)? fromWord stringLiteral eos #ExportStatementExport
    | EXPORT LBRACE (exportSpecifier (COMMA exportSpecifier)* COMMA?)? RBRACE (fromWord stringLiteral)? eos #ExportStatementExport2
    | EXPORT DEFAULT (functionExpression | classExpression | expression) eos #ExportStatementExport3
    | EXPORT (functionDeclaration | classDeclaration | variableStatement) #ExportStatementExport4
    ;
exportSpecifier : identifier (asWord identifier)? #ExportSpecifierRule ;

asWord : {isWord("as")}? identifier #AsWordRule ;
fromWord : {isWord("from")}? identifier #FromWordRule ;

// ==========================================
// Expressions
// ONE direct left-recursive rule. Alternative order = precedence,
// strongest first: assignment-table levels 1..12, with the real-JS
// operators the table omits inserted at their true positions.
// ==========================================

expressionSequence : expression (COMMA expression)* #ExpressionSequenceRule ;

expression
    : {enterFunctionContext(false, false);} parameters=formalParameters ARROW arrowBody
      {validateStrictBindings($parameters.ctx); exitFunctionContext();}  #arrowFunctionExpression
    | {enterFunctionContext(false, false);} name=bindingIdentifier ARROW arrowBody
      {validateStrictBindings($name.ctx); exitFunctionContext();}         #singleParamArrowExpression
    | ASYNC {sameLineAhead()}? {enterFunctionContext(true, false);} parameters=formalParameters ARROW arrowBody
      {validateStrictBindings($parameters.ctx); exitFunctionContext();}  #asyncArrowExpression
    | ASYNC {sameLineAhead()}? {enterFunctionContext(true, false);} name=bindingIdentifier ARROW arrowBody
      {validateStrictBindings($name.ctx); exitFunctionContext();}         #asyncSingleParamArrowExpression
    | primary                                                            #primaryExpression
    | expression DOT identifierName                                      #memberExpression
    | expression LBRACKET expressionSequence RBRACKET                    #indexExpression
    | expression OPTIONAL_CHAIN identifierName                           #optionalMemberExpression
    | expression OPTIONAL_CHAIN LBRACKET expressionSequence RBRACKET     #optionalIndexExpression
    | expression templateLiteral                                         #taggedTemplateExpression
    | NEW DOT {functionDepth > 0 && isWord("target")}? identifierName    #newTargetExpression
    | NEW expression arguments?                                          #newExpression
    | IMPORT arguments                                                   #importCallExpression
    | expression arguments                                               #callExpression
    | expression OPTIONAL_CHAIN arguments                                #optionalCallExpression
    | expression {sameLineAhead()}? (INCREMENT | DECREMENT)              #postfixExpression
    | (PLUS | MINUS | NOT | BIT_NOT) expression                          #unaryExpression
    | (TYPEOF | VOID | DELETE) expression                                #unaryWordExpression
    | (INCREMENT | DECREMENT) expression                                 #prefixExpression
    | {awaitOperatorAllowed()}? AWAIT expression                         #awaitExpression
    | {yieldOperatorAllowed()}? YIELD ({sameLineAhead()}? MULT? expression)? #yieldExpression
    | <assoc=right> expression POWER expression                          #powerExpression
    | expression (MULT | DIV | MOD) expression                           #multiplicativeExpression
    | expression (PLUS | MINUS) expression                               #additiveExpression
    | expression (LEFT_SHIFT | RIGHT_SHIFT | UNSIGNED_SHIFT) expression  #shiftExpression
    | expression (LESS | GREATER | LESS_EQUAL | GREATER_EQUAL | IN | INSTANCEOF) expression #relationalExpression
    | expression (EQUAL | NOT_EQUAL | STRICT_EQUAL | STRICT_NOT_EQUAL) expression #equalityExpression
    | expression BIT_AND expression                                      #bitAndExpression
    | expression BIT_XOR expression                                      #bitXorExpression
    | expression BIT_OR expression                                       #bitOrExpression
    | expression LOGICAL_AND expression                                  #logicalAndExpression
    | expression (LOGICAL_OR | NULLISH) expression                       #logicalOrExpression
    | <assoc=right> expression QUESTION expression COLON expression      #ternaryExpression
    | <assoc=right> expression {isAssignableExpression()}?
      assignmentOperator expression                                      #assignmentExpression
    ;

assignmentOperator
    : ASSIGN #AssignmentOperatorAssign | PLUS_ASSIGN #AssignmentOperatorPlusAssign | MINUS_ASSIGN #AssignmentOperatorMinusAssign | MULT_ASSIGN #AssignmentOperatorMultAssign | DIV_ASSIGN #AssignmentOperatorDivAssign | MOD_ASSIGN #AssignmentOperatorModAssign
    | EXP_ASSIGN #AssignmentOperatorExpAssign | LEFT_SHIFT_ASSIGN #AssignmentOperatorLeftShiftAssign | RIGHT_SHIFT_ASSIGN #AssignmentOperatorRightShiftAssign | UNSIGNED_SHIFT_ASSIGN #AssignmentOperatorUnsignedShiftAssign
    | BIT_AND_ASSIGN #AssignmentOperatorBitAndAssign | BIT_OR_ASSIGN #AssignmentOperatorBitOrAssign | BIT_XOR_ASSIGN #AssignmentOperatorBitXorAssign
    | AND_ASSIGN #AssignmentOperatorAndAssign | OR_ASSIGN #AssignmentOperatorOrAssign | NULLISH_ASSIGN #AssignmentOperatorNullishAssign
    ;

arguments : LPAREN (argument (COMMA argument)* COMMA?)? RPAREN #ArgumentsRule ;
argument : ELLIPSIS expression #ArgumentEllipsis | expression #ArgumentExpression ;

primary
    : THIS #PrimaryThis
    | SUPER #PrimarySuper
    | IMPORT DOT {moduleGoal && isWord("meta")}? identifierName #PrimaryImport
    | literal #PrimaryLiteral
    | templateLiteral #PrimaryTemplateLiteral
    | arrayLiteral #PrimaryArrayLiteral
    | objectLiteral #PrimaryObjectLiteral
    | functionExpression #PrimaryFunctionExpression
    | classExpression #PrimaryClassExpression
    | identifier #PrimaryIdentifier
    | LPAREN expressionSequence RPAREN #PrimaryLparen
    ;

literal : numericLiteral #LiteralNumericLiteral | stringLiteral #LiteralStringLiteral | REGEX_LITERAL #LiteralRegexLiteral | TRUE #LiteralTrue | FALSE #LiteralFalse | NULL #LiteralNull ;
numericLiteral : INTEGER #NumericLiteralInteger | FLOAT #NumericLiteralFloat | HEX_NUMBER #NumericLiteralHexNumber | OCTAL_NUMBER #NumericLiteralOctalNumber | BINARY_NUMBER #NumericLiteralBinaryNumber | BIGINT #NumericLiteralBigint ;
stringLiteral : DQ_STRING #StringLiteralDqString | SQ_STRING #StringLiteralSqString ;

templateLiteral : TEMPLATE_START templatePart* TEMPLATE_END #TemplateLiteralRule ;
templatePart : TEMPLATE_TEXT #TemplatePartTemplateText | TEMPLATE_EXPR_START expressionSequence TEMPLATE_EXPR_END #TemplatePartTemplateExprStart ;

arrayLiteral
    : LBRACKET RBRACKET #ArrayLiteralLbracket
    | LBRACKET arrayElement (COMMA arrayElement)* COMMA? RBRACKET #ArrayLiteralLbracket2
    ;
arrayElement : ELLIPSIS expression #ArrayElementEllipsis | LET #ArrayElementLet | expression #ArrayElementExpression | #ArrayElementEmpty ;

objectLiteral : LBRACE (propertyAssignment (COMMA propertyAssignment)* COMMA?)? RBRACE #ObjectLiteralRule ;
propertyAssignment
    : propertyName COLON expression #PropertyAssignmentPropertyName
    | getter #PropertyAssignmentGetter
    | setter #PropertyAssignmentSetter
    | methodDefinition #PropertyAssignmentMethodDefinition
    | ELLIPSIS expression #PropertyAssignmentEllipsis
    | identifier (ASSIGN expression)? #PropertyAssignmentIdentifier
    ;
propertyName : identifierName #PropertyNameIdentifierName | stringLiteral #PropertyNameStringLiteral | numericLiteral #PropertyNameNumericLiteral | LBRACKET expression RBRACKET #PropertyNameLbracket ;

identifier : nonLetBindingIdentifier #IdentifierRule ;
nonLetBindingIdentifier
    : IDENTIFIER #NonLetBindingIdentifierIdentifier
    | OF #NonLetBindingIdentifierOf
    | ASYNC #NonLetBindingIdentifierAsync
    | STATIC #NonLetBindingIdentifierStatic
    | {canUseYieldIdentifier()}? YIELD #NonLetBindingIdentifierYield
    | {canUseAwaitIdentifier()}? AWAIT #NonLetBindingIdentifierAwait
    ;
bindingIdentifier
    : nonLetBindingIdentifier #BindingIdentifierNonLetBindingIdentifier
    | {canUseLetIdentifier()}? LET #BindingIdentifierLet
    ;
identifierName
    : identifier #IdentifierNameIdentifier
    | BREAK #IdentifierNameBreak | CASE #IdentifierNameCase | CATCH #IdentifierNameCatch | CLASS #IdentifierNameClass | CONST #IdentifierNameConst | CONTINUE #IdentifierNameContinue | DEBUGGER #IdentifierNameDebugger | DEFAULT #IdentifierNameDefault
    | DELETE #IdentifierNameDelete | DO #IdentifierNameDo | ELSE #IdentifierNameElse | EXPORT #IdentifierNameExport | EXTENDS #IdentifierNameExtends | FINALLY #IdentifierNameFinally | FOR #IdentifierNameFor | FUNCTION #IdentifierNameFunction
    | IF #IdentifierNameIf | IMPORT #IdentifierNameImport | IN #IdentifierNameIn | INSTANCEOF #IdentifierNameInstanceof | NEW #IdentifierNameNew | RETURN #IdentifierNameReturn | SUPER #IdentifierNameSuper | SWITCH #IdentifierNameSwitch
    | THIS #IdentifierNameThis | THROW #IdentifierNameThrow | TRY #IdentifierNameTry | TYPEOF #IdentifierNameTypeof | VAR #IdentifierNameVar | VOID #IdentifierNameVoid | WHILE #IdentifierNameWhile | WITH #IdentifierNameWith
    | LET #IdentifierNameLet | YIELD #IdentifierNameYield | AWAIT #IdentifierNameAwait | ENUM #IdentifierNameEnum | TRUE #IdentifierNameTrue | FALSE #IdentifierNameFalse | NULL #IdentifierNameNull
    ;

// ==========================================
// Statement terminator: ';' or ASI
// ==========================================

eos : SEMICOLON #EosSemicolon | {lineGapAhead()}? #EosEmpty ;