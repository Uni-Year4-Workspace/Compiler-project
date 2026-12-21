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

program : {beginScript();} directivePrologue statement* EOF {validateStrictBindings(_localctx);} ;
moduleProgram : {beginModule();} directivePrologue moduleItem* EOF {validateStrictBindings(_localctx);} ;
moduleItem : importStatement | exportStatement | statement ;
directivePrologue
    : (directive=stringLiteral eos {enableStrictDirective($directive.text);})*
    ;

statement
    : block
    | variableStatement
    | functionDeclaration
    | classDeclaration
    | ifStatement
    | whileStatement
    | doWhileStatement
    | forStatement
    | switchStatement
    | breakStatement
    | continueStatement
    | returnStatement
    | throwStatement
    | tryStatement
    | withStatement
    | debuggerStatement
    | labeledStatement
    | emptyStatement
    | expressionStatement
    ;

block : LBRACE statement* RBRACE ;
functionBody : LBRACE directivePrologue statement* RBRACE {validateStrictBindings(_localctx);} ;

variableStatement : variableDeclaration eos ;
variableDeclaration
    : VAR bindingTarget (COMMA bindingTarget)*
    | LET lexicalBindingTarget (COMMA lexicalBindingTarget)*
    | CONST lexicalBindingTarget (COMMA lexicalBindingTarget)*
    ;
bindingTarget : (bindingIdentifier | bindingPattern) (ASSIGN expression)? ;
lexicalBindingTarget
    : (lexicalBindingIdentifier | lexicalBindingPattern) (ASSIGN expression)?
    ;
lexicalBindingIdentifier
    : nonLetBindingIdentifier
    ;

bindingPattern : arrayBindingPattern | objectBindingPattern ;
arrayBindingPattern : LBRACKET bindingElement? (COMMA bindingElement?)* COMMA? RBRACKET ;
objectBindingPattern : LBRACE (bindingProperty (COMMA bindingProperty)* COMMA?)? RBRACE ;
bindingElement : bindingTarget | ELLIPSIS (bindingIdentifier | bindingPattern) ;
bindingProperty
    : propertyName COLON bindingElement
    | bindingIdentifier (ASSIGN expression)?
    | ELLIPSIS bindingIdentifier
    ;

lexicalBindingPattern : lexicalArrayBindingPattern | lexicalObjectBindingPattern ;
lexicalArrayBindingPattern
    : LBRACKET lexicalBindingElement? (COMMA lexicalBindingElement?)* COMMA? RBRACKET
    ;
lexicalObjectBindingPattern
    : LBRACE (lexicalBindingProperty (COMMA lexicalBindingProperty)* COMMA?)? RBRACE
    ;
lexicalBindingElement
    : lexicalBindingTarget
    | ELLIPSIS lexicalBindingIdentifier
    ;
lexicalBindingProperty
    : propertyName COLON lexicalBindingElement
    | lexicalBindingIdentifier (ASSIGN expression)?
    | ELLIPSIS lexicalBindingIdentifier
    ;

emptyStatement : SEMICOLON ;
labeledStatement : bindingIdentifier COLON statement ;
expressionStatement : expressionSequence eos ;

ifStatement : IF LPAREN expressionSequence RPAREN statement (ELSE statement)? ;
whileStatement : WHILE LPAREN expressionSequence RPAREN statement ;
doWhileStatement : DO statement WHILE LPAREN expressionSequence RPAREN eos ;
forStatement : FOR ({awaitOperatorAllowed()}? AWAIT)? LPAREN forControl RPAREN statement ;
forControl
    : forInit? SEMICOLON expressionSequence? SEMICOLON expressionSequence?
    | forVar IN expressionSequence
    | forVar OF expressionSequence
    ;
forInit : variableDeclaration | expressionSequence ;
forVar
    : variableDeclaration
    | {_input.LT(1).getType() != LET || _input.LT(2).getType() != OF}? expression
    ;

switchStatement : SWITCH LPAREN expressionSequence RPAREN LBRACE caseClause* RBRACE ;
caseClause : (CASE expressionSequence | DEFAULT) COLON statement* ;

breakStatement : BREAK ({sameLineAhead()}? identifier)? eos ;
continueStatement : CONTINUE ({sameLineAhead()}? identifier)? eos ;
returnStatement : RETURN ({sameLineAhead()}? expressionSequence)? eos ;
throwStatement : THROW {sameLineAhead()}? expressionSequence eos ;

tryStatement : TRY block (catchClause finallyClause? | finallyClause) ;
catchClause : CATCH (LPAREN bindingTarget RPAREN)? block ;
finallyClause : FINALLY block ;

withStatement : WITH LPAREN expressionSequence RPAREN statement ;
debuggerStatement : DEBUGGER eos ;

// ==========================================
// Functions (declarations, expressions, generators, async, arrows)
// ==========================================

functionDeclaration
    : ({asyncFunctionAhead()}? asyncToken=ASYNC)? FUNCTION generatorToken=MULT?
      {enterFunctionContext($asyncToken != null, $generatorToken != null);}
      name=bindingIdentifier parameters=formalParameters functionBody
      {validateStrictBindings($name.ctx); validateStrictBindings($parameters.ctx); exitFunctionContext();}
    ;
functionExpression
    : ({asyncFunctionAhead()}? asyncToken=ASYNC)? FUNCTION generatorToken=MULT?
      {enterFunctionContext($asyncToken != null, $generatorToken != null);}
      name=bindingIdentifier? parameters=formalParameters functionBody
      {validateStrictBindings($name.ctx); validateStrictBindings($parameters.ctx); exitFunctionContext();}
    ;
formalParameters : LPAREN (formalParameter (COMMA formalParameter)* COMMA?)? RPAREN ;
formalParameter : bindingElement ;
arrowBody : functionBody | expression ;

// ==========================================
// Classes
// ==========================================

classDeclaration : CLASS bindingIdentifier (EXTENDS expression)? classTail ;
classExpression : CLASS bindingIdentifier? (EXTENDS expression)? classTail ;
classTail : LBRACE {enterStrictContext();} classElement* RBRACE {exitStrictContext();} ;
classElement
    : STATIC? (getter | setter | methodDefinition)
    | STATIC? propertyName (ASSIGN expression)? eos
    | SEMICOLON
    ;

getter
    : {isWord("get")}? identifier propertyName LPAREN RPAREN
      {enterFunctionContext(false, false);} functionBody {exitFunctionContext();}
    ;
setter
    : {isWord("set")}? identifier propertyName LPAREN
      {enterFunctionContext(false, false);} formalParameter RPAREN functionBody {exitFunctionContext();}
    ;
methodDefinition
    : asyncToken=ASYNC? {$asyncToken == null || sameLineAhead()}? generatorToken=MULT?
      {enterFunctionContext($asyncToken != null, $generatorToken != null);}
      propertyName formalParameters functionBody {exitFunctionContext();}
    ;

// ==========================================
// Modules (basic import / export)
// ==========================================

importStatement
    : IMPORT stringLiteral eos
    | IMPORT importClause fromWord stringLiteral eos
    ;
importClause : identifier (COMMA importRest)? | importRest ;
importRest
    : MULT asWord identifier
    | LBRACE (importSpecifier (COMMA importSpecifier)* COMMA?)? RBRACE
    ;
importSpecifier : identifier (asWord identifier)? ;

exportStatement
    : EXPORT MULT (asWord identifier)? fromWord stringLiteral eos
    | EXPORT LBRACE (exportSpecifier (COMMA exportSpecifier)* COMMA?)? RBRACE (fromWord stringLiteral)? eos
    | EXPORT DEFAULT (functionExpression | classExpression | expression) eos
    | EXPORT (functionDeclaration | classDeclaration | variableStatement)
    ;
exportSpecifier : identifier (asWord identifier)? ;

asWord : {isWord("as")}? identifier ;
fromWord : {isWord("from")}? identifier ;

// ==========================================
// Expressions
// ONE direct left-recursive rule. Alternative order = precedence,
// strongest first: assignment-table levels 1..12, with the real-JS
// operators the table omits inserted at their true positions.
// ==========================================

expressionSequence : expression (COMMA expression)* ;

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
    : ASSIGN | PLUS_ASSIGN | MINUS_ASSIGN | MULT_ASSIGN | DIV_ASSIGN | MOD_ASSIGN
    | EXP_ASSIGN | LEFT_SHIFT_ASSIGN | RIGHT_SHIFT_ASSIGN | UNSIGNED_SHIFT_ASSIGN
    | BIT_AND_ASSIGN | BIT_OR_ASSIGN | BIT_XOR_ASSIGN
    | AND_ASSIGN | OR_ASSIGN | NULLISH_ASSIGN
    ;

arguments : LPAREN (argument (COMMA argument)* COMMA?)? RPAREN ;
argument : ELLIPSIS expression | expression ;

primary
    : THIS
    | SUPER
    | IMPORT DOT {moduleGoal && isWord("meta")}? identifierName
    | literal
    | templateLiteral
    | arrayLiteral
    | objectLiteral
    | functionExpression
    | classExpression
    | identifier
    | LPAREN expressionSequence RPAREN
    ;

literal : numericLiteral | stringLiteral | REGEX_LITERAL | TRUE | FALSE | NULL ;
numericLiteral : INTEGER | FLOAT | HEX_NUMBER | OCTAL_NUMBER | BINARY_NUMBER | BIGINT ;
stringLiteral : DQ_STRING | SQ_STRING ;

templateLiteral : TEMPLATE_START templatePart* TEMPLATE_END ;
templatePart : TEMPLATE_TEXT | TEMPLATE_EXPR_START expressionSequence TEMPLATE_EXPR_END ;

arrayLiteral
    : LBRACKET RBRACKET
    | LBRACKET arrayElement (COMMA arrayElement)* COMMA? RBRACKET
    ;
arrayElement : ELLIPSIS expression | LET | expression | ;

objectLiteral : LBRACE (propertyAssignment (COMMA propertyAssignment)* COMMA?)? RBRACE ;
propertyAssignment
    : propertyName COLON expression
    | getter
    | setter
    | methodDefinition
    | ELLIPSIS expression
    | identifier (ASSIGN expression)?
    ;
propertyName : identifierName | stringLiteral | numericLiteral | LBRACKET expression RBRACKET ;

identifier : nonLetBindingIdentifier ;
nonLetBindingIdentifier
    : IDENTIFIER
    | OF
    | ASYNC
    | STATIC
    | {canUseYieldIdentifier()}? YIELD
    | {canUseAwaitIdentifier()}? AWAIT
    ;
bindingIdentifier
    : nonLetBindingIdentifier
    | {canUseLetIdentifier()}? LET
    ;
identifierName
    : identifier
    | BREAK | CASE | CATCH | CLASS | CONST | CONTINUE | DEBUGGER | DEFAULT
    | DELETE | DO | ELSE | EXPORT | EXTENDS | FINALLY | FOR | FUNCTION
    | IF | IMPORT | IN | INSTANCEOF | NEW | RETURN | SUPER | SWITCH
    | THIS | THROW | TRY | TYPEOF | VAR | VOID | WHILE | WITH
    | LET | YIELD | AWAIT | ENUM | TRUE | FALSE | NULL
    ;

// ==========================================
// Statement terminator: ';' or ASI
// ==========================================

eos : SEMICOLON | {lineGapAhead()}? ;