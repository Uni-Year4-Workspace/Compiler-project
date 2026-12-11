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

    /** Contextual word check for 'as' / 'from' / 'get' / 'set' (plain IDENTIFIERs). */
    private boolean isWord(String word) {
        return _input.LT(1).getText().equals(word);
    }
}

// ==========================================
// Program & statements
// Specific alternatives first, the general expressionStatement last.
// ==========================================

program : statement* EOF ;

statement
    : block
    | variableStatement
    | functionDeclaration
    | classDeclaration
    | importStatement
    | exportStatement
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

variableStatement : variableDeclaration eos ;
variableDeclaration : (VAR | LET | CONST) bindingTarget (COMMA bindingTarget)* ;
bindingTarget : (identifier | bindingPattern) (ASSIGN expression)? ;

bindingPattern : arrayBindingPattern | objectBindingPattern ;
arrayBindingPattern : LBRACKET bindingElement? (COMMA bindingElement?)* COMMA? RBRACKET ;
objectBindingPattern : LBRACE (bindingProperty (COMMA bindingProperty)* COMMA?)? RBRACE ;
bindingElement : bindingTarget | ELLIPSIS (identifier | bindingPattern) ;
bindingProperty
    : propertyName COLON bindingElement
    | identifier (ASSIGN expression)?
    | ELLIPSIS identifier
    ;

emptyStatement : SEMICOLON ;
labeledStatement : identifier COLON statement ;
expressionStatement : expressionSequence eos ;

ifStatement : IF LPAREN expressionSequence RPAREN statement (ELSE statement)? ;
whileStatement : WHILE LPAREN expressionSequence RPAREN statement ;
doWhileStatement : DO statement WHILE LPAREN expressionSequence RPAREN eos ;
forStatement : FOR AWAIT? LPAREN forControl RPAREN statement ;
forControl
    : forInit? SEMICOLON expressionSequence? SEMICOLON expressionSequence?
    | forVar IN expressionSequence
    | forVar OF expressionSequence
    ;
forInit : variableDeclaration | expressionSequence ;
forVar : variableDeclaration | expression ;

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

functionDeclaration : ASYNC? FUNCTION MULT? identifier formalParameters block ;
functionExpression : ASYNC? FUNCTION MULT? identifier? formalParameters block ;
formalParameters : LPAREN (formalParameter (COMMA formalParameter)* COMMA?)? RPAREN ;
formalParameter : bindingElement ;
arrowBody : block | expression ;

// ==========================================
// Classes
// ==========================================

classDeclaration : CLASS identifier (EXTENDS expression)? classTail ;
classExpression : CLASS identifier? (EXTENDS expression)? classTail ;
classTail : LBRACE classElement* RBRACE ;
classElement
    : STATIC? (getter | setter | methodDefinition)
    | STATIC? propertyName (ASSIGN expression)? eos
    | SEMICOLON
    ;

getter : {isWord("get")}? identifier propertyName LPAREN RPAREN block ;
setter : {isWord("set")}? identifier propertyName LPAREN formalParameter RPAREN block ;
methodDefinition : ASYNC? MULT? propertyName formalParameters block ;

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
    : formalParameters ARROW arrowBody                                   #arrowFunctionExpression
    | identifier ARROW arrowBody                                         #singleParamArrowExpression
    | ASYNC formalParameters ARROW arrowBody                             #asyncArrowExpression
    | ASYNC identifier ARROW arrowBody                                   #asyncSingleParamArrowExpression
    | primary                                                            #primaryExpression
    | expression DOT identifierName                                      #memberExpression
    | expression LBRACKET expressionSequence RBRACKET                    #indexExpression
    | expression OPTIONAL_CHAIN identifierName                           #optionalMemberExpression
    | expression OPTIONAL_CHAIN LBRACKET expressionSequence RBRACKET     #optionalIndexExpression
    | expression templateLiteral                                         #taggedTemplateExpression
    | NEW DOT identifierName                                             #newTargetExpression
    | NEW expression arguments?                                          #newExpression
    | IMPORT arguments                                                   #importCallExpression
    | expression arguments                                               #callExpression
    | expression OPTIONAL_CHAIN arguments                                #optionalCallExpression
    | expression {sameLineAhead()}? (INCREMENT | DECREMENT)              #postfixExpression
    | (PLUS | MINUS | NOT | BIT_NOT) expression                          #unaryExpression
    | (TYPEOF | VOID | DELETE) expression                                #unaryWordExpression
    | (INCREMENT | DECREMENT) expression                                 #prefixExpression
    | AWAIT expression                                                   #awaitExpression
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
    | <assoc=right> YIELD ({sameLineAhead()}? MULT? expression)?         #yieldExpression
    | <assoc=right> expression assignmentOperator expression             #assignmentExpression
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
arrayElement : ELLIPSIS expression | expression | ;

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

// 'let', 'enum', 'await' and 'yield' are treated as reserved words here, so
// "let = 5" is a syntax error (as required) and await/yield expressions are
// unambiguous. The remaining contextual keywords may be used as identifiers.
identifier : IDENTIFIER | OF | ASYNC | STATIC ;
identifierName
    : identifier
    | BREAK | CASE | CATCH | CLASS | CONST | CONTINUE | DEBUGGER | DEFAULT
    | DELETE | DO | ELSE | EXPORT | EXTENDS | FINALLY | FOR | FUNCTION
    | IF | IMPORT | IN | INSTANCEOF | NEW | RETURN | SUPER | SWITCH
    | THIS | THROW | TRY | TYPEOF | VAR | VOID | WHILE | WITH
    | LET | ENUM | AWAIT | YIELD | TRUE | FALSE | NULL
    ;

// ==========================================
// Statement terminator: ';' or ASI
// ==========================================

eos : SEMICOLON | {lineGapAhead()}? ;