package ast;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;
import gen.JavaScriptLexer;
import gen.JavaScriptParser;
import gen.JavaScriptParser.*;
import gen.JavaScriptParserBaseVisitor;
import java.util.ArrayList;
import java.util.List;

/**
 * AstBuildingVisitor يحول شجرة التحليل (Parse Tree) من ANTLR إلى شجرة مجردة للبناء (AST).
 *
 * كيف تستخدمه:
 *   JavaScriptLexer lexer = new JavaScriptLexer(CharStreams.fromPath(path));
 *   CommonTokenStream tokens = new CommonTokenStream(lexer);
 *   JavaScriptParser parser = new JavaScriptParser(tokens);
 *   ParseTree tree = child(parser, ProgContext.class);           // للسكريبت العادي
 *   // أو: ParseTree tree = child(parser, ModuleProgContext.class); للوحدات (modules)
 *   AstNode ast = AstBuildingVisitor.build(tree);
 */
public class AstBuildingVisitor extends JavaScriptParserBaseVisitor<AstNode> {

    /** نقطة الدخول: تبني شجرة AST كاملة من شجرة التحليل. */

    private static <T extends ParserRuleContext> T child(ParserRuleContext ctx, Class<T> cls) { if (ctx.children == null) return null; for (ParseTree ch : ctx.children) if (cls.isInstance(ch)) return cls.cast(ch); return null; }
    private static <T extends ParserRuleContext> List<T> children(ParserRuleContext ctx, Class<T> cls) { List<T> out = new ArrayList<>(); if (ctx.children != null) for (ParseTree ch : ctx.children) if (cls.isInstance(ch)) out.add(cls.cast(ch)); return out; }
    private static TerminalNode token(ParserRuleContext ctx, int type) { return ctx.getToken(type, 0); }
    private static List<TerminalNode> tokens(ParserRuleContext ctx, int type) { return ctx.getTokens(type); }

    public AstBuildingVisitor() {
    }

    /**
     * تحوّل أي عقدة من شجرة التحليل إلى عقدة AST مناسبة.
     * تستخدم اسم clase السياق لتحديد الدالة التي ستتعامل معه.
     */
    private String dispatchName(ParseTree node) {
        String name = node.getClass().getSimpleName();
        if (name.equals("ProgramContext")) return "ProgramContext";
        if (name.equals("ModuleProgramContext")) return "ModuleProgramContext";
        if (name.endsWith("RuleContext")) return name.replace("RuleContext", "Context");
        String parent = node.getClass().getSuperclass().getSimpleName();
        if (!parent.equals("ExpressionContext") && !parent.equals("ParserRuleContext") && name.startsWith(parent.replace("Context", ""))) return parent;
        return name;
    }

    private Program buildProgram(ProgramContext ctx) {
        List<Statement> statements = new ArrayList<>();
        for (StatementContext sCtx : children(ctx, StatementContext.class)) {
            Statement stmt = buildStatement(sCtx);
            if (stmt != null) statements.add(stmt);
        }
        return new Program(ctx.getStart(), statements);
    }

    private ModuleProgram buildModuleProgram(ModuleProgramContext ctx) {
        List<AstNode> items = new ArrayList<>();
        for (ModuleItemContext miCtx : children(ctx, ModuleItemContext.class)) {
            ModuleItem item = buildModuleItem(miCtx);
            if (item != null) items.add(item.getImportStatement() != null ? item.getImportStatement() : item.getExportStatement() != null ? item.getExportStatement() : item.getStatement());
        }
        return new ModuleProgram(ctx.getStart(), items);
    }

    private ModuleItem buildModuleItem(ModuleItemContext ctx) {
        Statement stmt = null;
        ImportStatement imp = null;
        ExportStatement exp = null;

        if (child(ctx, ImportStatementContext.class) != null) {
            imp = buildImportStatement(child(ctx, ImportStatementContext.class));
        } else if (child(ctx, ExportStatementContext.class) != null) {
            exp = buildExportStatement(child(ctx, ExportStatementContext.class));
        } else if (child(ctx, StatementContext.class) != null) {
            stmt = buildStatement(child(ctx, StatementContext.class));
        }

        return new ModuleItem(ctx.getStart(), stmt, imp, exp);
    }

    // ========================================================================
    // القسم الثاني: بناء الجمل (Statements)
    // ========================================================================

    private Statement buildStatement(StatementContext ctx) {
        if (ctx instanceof StatementBlockContext c) return buildBlockStatement(c.block());
        if (ctx instanceof StatementVariableStatementContext c) return buildVariableStatement(c.variableStatement());
        if (ctx instanceof StatementFunctionDeclarationContext c) return buildFunctionDeclaration(c.functionDeclaration());
        if (ctx instanceof StatementClassDeclarationContext c) return buildClassDeclaration(c.classDeclaration());
        if (ctx instanceof StatementIfStatementContext c) return buildIfStatement(c.ifStatement());
        if (child(ctx, WhileStatementContext.class) != null) return buildWhileStatement(child(ctx, WhileStatementContext.class));
        if (ctx instanceof StatementDoWhileStatementContext c) return buildDoWhileStatement(c.doWhileStatement());
        if (ctx instanceof StatementForStatementContext c) return buildForStatement(c.forStatement());
        if (ctx instanceof StatementSwitchStatementContext c) return buildSwitchStatement(c.switchStatement());
        if (ctx instanceof StatementBreakStatementContext c) return buildBreakStatement(c.breakStatement());
        if (ctx instanceof StatementContinueStatementContext c) return buildContinueStatement(c.continueStatement());
        if (ctx instanceof StatementReturnStatementContext c) return buildReturnStatement(c.returnStatement());
        if (ctx instanceof StatementThrowStatementContext c) return buildThrowStatement(c.throwStatement());
        if (ctx instanceof StatementTryStatementContext c) return buildTryStatement(c.tryStatement());
        if (ctx instanceof StatementWithStatementContext c) return buildWithStatement(c.withStatement());
        if (ctx instanceof StatementDebuggerStatementContext c) return buildDebuggerStatement(c.debuggerStatement());
        if (ctx instanceof StatementLabeledStatementContext c) return buildLabeledStatement(c.labeledStatement());
        if (ctx instanceof StatementEmptyStatementContext c) return buildEmptyStatement(c.emptyStatement());
        if (ctx instanceof StatementExpressionStatementContext c) return buildExpressionStatement(c.expressionStatement());
        return null;
    }

    private BlockStatement buildBlockStatement(BlockContext ctx) {
        BlockRuleContext c = (BlockRuleContext) ctx;
        List<Statement> statements = new ArrayList<>();
        for (StatementContext sCtx : c.statement()) {
            Statement stmt = buildStatement(sCtx);
            if (stmt != null) statements.add(stmt);
        }
        return new BlockStatement(c.getStart(), statements);
    }

    private EmptyStatement buildEmptyStatement(EmptyStatementContext ctx) {
        EmptyStatementRuleContext c = (EmptyStatementRuleContext) ctx;
        return new EmptyStatement(c.getStart());
    }

    private ExpressionStatement buildExpressionStatement(ExpressionStatementContext ctx) {
        ExpressionStatementRuleContext c = (ExpressionStatementRuleContext) ctx;
        Expression expr = buildExpressionSequence(c.expressionSequence());
        return new ExpressionStatement(c.getStart(), expr);
    }

    private VariableDeclaration buildVariableStatement(VariableStatementContext ctx) {
        VariableStatementRuleContext c = (VariableStatementRuleContext) ctx;
        VariableDeclarationContext vdCtx = c.variableDeclaration();
        String kind = "var";
        if (token(vdCtx, JavaScriptParser.LET) != null) kind = "let";
        else if (token(vdCtx, JavaScriptParser.CONST) != null) kind = "const";

        List<VariableDeclarator> declarations = new ArrayList<>();
        for (BindingTargetContext btCtx : children(vdCtx, BindingTargetContext.class)) {
            BindingParts bt = buildBindingParts(btCtx);
            declarations.add(new VariableDeclarator(btCtx.getStart(), idOf(bt), bt.init()));
        }
        for (LexicalBindingTargetContext targetCtx : children(vdCtx, LexicalBindingTargetContext.class)) {
            BindingParts target = buildLexicalBindingParts(targetCtx);
            declarations.add(new VariableDeclarator(targetCtx.getStart(), idOf(target), target.init()));
        }

        return new VariableDeclaration(c.getStart(), kind, declarations);
    }

    private VariableDeclarator buildVariableDeclaration(VariableDeclarationContext ctx) {
        BindingParts bt = children(ctx, BindingTargetContext.class).isEmpty()
                ? buildLexicalBindingParts(ctx.getRuleContext(LexicalBindingTargetContext.class, 0))
                : buildBindingParts(ctx.getRuleContext(BindingTargetContext.class, 0));
        AstNode id = bt.name() != null ? new Identifier(bt.token(), bt.name()) : bt.pattern();
        return new VariableDeclarator(ctx.getStart(), id, bt.init());
    }

    private BindingParts buildBindingParts(BindingTargetContext ctx) {
        BindingTargetRuleContext c = (BindingTargetRuleContext) ctx;
        String name = null;
        BindingPattern pattern = null;
        Expression init = null;

        if (c.bindingIdentifier() != null) {
            name = getIdentifierText(c.bindingIdentifier());
        } else if (c.bindingPattern() != null) {
            pattern = buildBindingPattern(c.bindingPattern());
        }

        if (c.expression() != null) {
            init = buildExpression(c.expression());
        }

        return new BindingParts(c.getStart(), name, pattern, init);
    }

    private BindingParts buildLexicalBindingParts(LexicalBindingTargetContext ctx) {
        LexicalBindingTargetRuleContext c = (LexicalBindingTargetRuleContext) ctx;
        String name = null;
        BindingPattern pattern = null;
        Expression init = null;

        if (c.lexicalBindingIdentifier() != null) {
            name = getIdentifierText(child(c.lexicalBindingIdentifier(), NonLetBindingIdentifierContext.class));
        } else if (c.lexicalBindingPattern() != null) {
            pattern = buildLexicalBindingPattern(c.lexicalBindingPattern());
        }

        if (c.expression() != null) {
            init = buildExpression(c.expression());
        }

        return new BindingParts(c.getStart(), name, pattern, init);
    }

    private BindingPattern buildBindingPattern(BindingPatternContext ctx) {
        if (child(ctx, ArrayBindingPatternContext.class) != null) return buildArrayPattern(child(ctx, ArrayBindingPatternContext.class));
        if (child(ctx, ObjectBindingPatternContext.class) != null) return buildObjectPattern(child(ctx, ObjectBindingPatternContext.class));
        return null;
    }

    private BindingPattern buildLexicalBindingPattern(LexicalBindingPatternContext ctx) {
        if (child(ctx, LexicalArrayBindingPatternContext.class) != null) {
            return buildLexicalArrayPattern(child(ctx, LexicalArrayBindingPatternContext.class));
        }
        if (child(ctx, LexicalObjectBindingPatternContext.class) != null) {
            return buildLexicalObjectPattern(child(ctx, LexicalObjectBindingPatternContext.class));
        }
        return null;
    }

    private ArrayPattern buildLexicalArrayPattern(
            LexicalArrayBindingPatternContext ctx) {
        List<BindingElement> elements = new ArrayList<>();
        for (LexicalBindingElementContext elementCtx : children(ctx, LexicalBindingElementContext.class)) {
            elements.add(buildLexicalBindingElement(elementCtx));
        }
        return new ArrayPattern(ctx.getStart(), elements);
    }

    private ObjectPattern buildLexicalObjectPattern(
            LexicalObjectBindingPatternContext ctx) {
        List<BindingProperty> properties = new ArrayList<>();
        for (LexicalBindingPropertyContext propertyCtx : children(ctx, LexicalBindingPropertyContext.class)) {
            properties.add(buildLexicalBindingProperty(propertyCtx));
        }
        return new ObjectPattern(ctx.getStart(), properties);
    }

    private BindingElement buildLexicalBindingElement(LexicalBindingElementContext ctx) {
        if (child(ctx, LexicalBindingTargetContext.class) != null) {
            return new BindingElement(ctx.getStart(),
                    idOf(buildLexicalBindingParts(child(ctx, LexicalBindingTargetContext.class))));
        }
        if (token(ctx, JavaScriptParser.ELLIPSIS) != null && child(ctx, LexicalBindingIdentifierContext.class) != null) {
            String name = getIdentifierText(
                    child(child(ctx, LexicalBindingIdentifierContext.class), NonLetBindingIdentifierContext.class));
            return new BindingElement(ctx.getStart(), true, name);
        }
        return new BindingElement(ctx.getStart(), (AstNode) null);
    }

    private BindingProperty buildLexicalBindingProperty(LexicalBindingPropertyContext ctx) {
        if (child(ctx, PropertyNameContext.class) != null && child(ctx, LexicalBindingElementContext.class) != null) {
            PropertyName propertyName = buildPropertyName(child(ctx, PropertyNameContext.class));
            return new BindingProperty(ctx.getStart(), propertyName.toString(),
                    buildLexicalBindingElement(child(ctx, LexicalBindingElementContext.class)));
        }
        if (token(ctx, JavaScriptParser.ELLIPSIS) != null && child(ctx, LexicalBindingIdentifierContext.class) != null) {
            String name = getIdentifierText(
                    child(child(ctx, LexicalBindingIdentifierContext.class), NonLetBindingIdentifierContext.class));
            return new BindingProperty(ctx.getStart(), true, name);
        }
        if (child(ctx, LexicalBindingIdentifierContext.class) != null) {
            String name = getIdentifierText(
                    child(child(ctx, LexicalBindingIdentifierContext.class), NonLetBindingIdentifierContext.class));
            Expression init = child(ctx, ExpressionContext.class) != null ? buildExpression(child(ctx, ExpressionContext.class)) : null;
            return new BindingProperty(ctx.getStart(), name, init);
        }
        return new BindingProperty(ctx.getStart(), "", (BindingElement) null);
    }

    private ArrayPattern buildArrayPattern(ArrayBindingPatternContext ctx) {
        ArrayBindingPatternRuleContext c = (ArrayBindingPatternRuleContext) ctx;
        List<BindingElement> elements = new ArrayList<>();
        for (BindingElementContext beCtx : c.bindingElement()) {
            elements.add(buildBindingElement(beCtx));
        }
        return new ArrayPattern(c.getStart(), elements);
    }

    private ObjectPattern buildObjectPattern(ObjectBindingPatternContext ctx) {
        ObjectBindingPatternRuleContext c = (ObjectBindingPatternRuleContext) ctx;
        List<BindingProperty> props = new ArrayList<>();
        for (BindingPropertyContext bpCtx : c.bindingProperty()) {
            props.add(buildBindingProperty(bpCtx));
        }
        return new ObjectPattern(c.getStart(), props);
    }

    private BindingElement buildBindingElement(BindingElementContext ctx) {
        if (child(ctx, BindingTargetContext.class) != null) {
            BindingParts bt = buildBindingParts(child(ctx, BindingTargetContext.class)); BindingElement be = new BindingElement(ctx.getStart(), idOf(bt)); be.setInit(bt.init()); return be;
        }
        if (token(ctx, JavaScriptParser.ELLIPSIS) != null) {
            if (child(ctx, BindingIdentifierContext.class) != null) {
                return new BindingElement(ctx.getStart(), true, getIdentifierText(child(ctx, BindingIdentifierContext.class)));
            }
            if (child(ctx, BindingPatternContext.class) != null) {
                return new BindingElement(ctx.getStart(), true, buildBindingPattern(child(ctx, BindingPatternContext.class)));
            }
        }
        return new BindingElement(ctx.getStart(), (AstNode) null);
    }

    private BindingProperty buildBindingProperty(BindingPropertyContext ctx) {
        if (child(ctx, PropertyNameContext.class) != null && child(ctx, BindingElementContext.class) != null) {
            PropertyName pn = buildPropertyName(child(ctx, PropertyNameContext.class));
            return new BindingProperty(ctx.getStart(), pn.toString(), buildBindingElement(child(ctx, BindingElementContext.class)));
        }
        if (child(ctx, BindingIdentifierContext.class) != null) {
            String id = getIdentifierText(child(ctx, BindingIdentifierContext.class));
            Expression init = null;
            if (child(ctx, ExpressionContext.class) != null) init = buildExpression(child(ctx, ExpressionContext.class));
            return new BindingProperty(ctx.getStart(), id, init);
        }
        if (token(ctx, JavaScriptParser.ELLIPSIS) != null && child(ctx, BindingIdentifierContext.class) != null) {
            return new BindingProperty(ctx.getStart(), true, getIdentifierText(child(ctx, BindingIdentifierContext.class)));
        }
        return new BindingProperty(ctx.getStart(), "", (BindingElement) null);
    }

    private IfStatement buildIfStatement(IfStatementContext ctx) {
        IfStatementRuleContext c = (IfStatementRuleContext) ctx;
        Expression cond = buildExpressionSequence(c.expressionSequence());
        Statement thenBranch = buildStatement(c.statement(0));
        Statement elseBranch = null;
        if (c.statement().size() > 1) {
            elseBranch = buildStatement(c.statement(1));
        }
        return new IfStatement(c.getStart(), cond, thenBranch, elseBranch);
    }

    private WhileStatement buildWhileStatement(WhileStatementContext ctx) {
        WhileStatementRuleContext c = (WhileStatementRuleContext) ctx;
        Expression cond = buildExpressionSequence(c.expressionSequence());
        Statement body = buildStatement(c.statement());
        return new WhileStatement(c.getStart(), cond, body);
    }

    private DoWhileStatement buildDoWhileStatement(DoWhileStatementContext ctx) {
        DoWhileStatementRuleContext c = (DoWhileStatementRuleContext) ctx;
        Statement body = buildStatement(c.statement());
        Expression cond = buildExpressionSequence(c.expressionSequence());
        return new DoWhileStatement(c.getStart(), body, cond);
    }

    private ForStatement buildForStatement(ForStatementContext ctx) {
        ForStatementRuleContext c = (ForStatementRuleContext) ctx;
        boolean awaitFor = c.AWAIT() != null;
        Object init = null;
        Expression condition = null;
        Expression update = null;
        String forVarKind = null;
        VariableDeclarator forVarDecl = null;
        Statement body = buildStatement(c.statement());

        if (c.forControl() != null) {
            ForControlContext fc = c.forControl();
            if (child(fc, ForInitContext.class) != null) {
                if (child(child(fc, ForInitContext.class), VariableDeclarationContext.class) != null) {
                    forVarDecl = buildVariableDeclaration(child(child(fc, ForInitContext.class), VariableDeclarationContext.class));
                    init = forVarDecl;
                } else if (child(child(fc, ForInitContext.class), ExpressionSequenceContext.class) != null) {
                    init = buildExpressionSequence(child(child(fc, ForInitContext.class), ExpressionSequenceContext.class));
                }
            }
            if (child(fc, ForVarContext.class) != null) {
                if (child(child(fc, ForVarContext.class), VariableDeclarationContext.class) != null) {
                    forVarDecl = buildVariableDeclaration(child(child(fc, ForVarContext.class), VariableDeclarationContext.class));
                } else if (child(child(fc, ForVarContext.class), ExpressionContext.class) != null) {
                    init = buildExpression(child(child(fc, ForVarContext.class), ExpressionContext.class));
                }
            }
            if (children(fc, ExpressionSequenceContext.class).size() > 0) condition = buildExpressionSequence(children(fc, ExpressionSequenceContext.class).get(0));
            if (children(fc, ExpressionSequenceContext.class).size() > 1) update = buildExpressionSequence(children(fc, ExpressionSequenceContext.class).get(1));
            if (token(fc, JavaScriptParser.IN) != null) forVarKind = "in";
            if (token(fc, JavaScriptParser.OF) != null) forVarKind = "of";
        }

        return new ForStatement(c.getStart(), (AstNode) init, condition, update, body, awaitFor, forVarKind, forVarDecl);
    }

    private SwitchStatement buildSwitchStatement(SwitchStatementContext ctx) {
        SwitchStatementRuleContext c = (SwitchStatementRuleContext) ctx;
        Expression disc = buildExpressionSequence(c.expressionSequence());
        List<CaseClause> clauses = new ArrayList<>();
        for (CaseClauseContext ccCtx : c.caseClause()) {
            Expression caseExpr = null;
            if (child(ccCtx, ExpressionSequenceContext.class) != null) caseExpr = buildExpressionSequence(child(ccCtx, ExpressionSequenceContext.class));
            List<Statement> stmts = new ArrayList<>();
            for (StatementContext sCtx : children(ccCtx, StatementContext.class)) {
                stmts.add(buildStatement(sCtx));
            }
            clauses.add(new CaseClause(ccCtx.getStart(), caseExpr, stmts));
        }
        return new SwitchStatement(c.getStart(), disc, clauses);
    }

    private BreakStatement buildBreakStatement(BreakStatementContext ctx) {
        BreakStatementRuleContext c = (BreakStatementRuleContext) ctx;
        String label = null;
        if (c.identifier() != null) label = getIdentifierText(c.identifier());
        return new BreakStatement(c.getStart(), label);
    }

    private ContinueStatement buildContinueStatement(ContinueStatementContext ctx) {
        ContinueStatementRuleContext c = (ContinueStatementRuleContext) ctx;
        String label = null;
        if (c.identifier() != null) label = getIdentifierText(c.identifier());
        return new ContinueStatement(c.getStart(), label);
    }

    private ReturnStatement buildReturnStatement(ReturnStatementContext ctx) {
        ReturnStatementRuleContext c = (ReturnStatementRuleContext) ctx;
        Expression expr = null;
        if (c.expressionSequence() != null) expr = buildExpressionSequence(c.expressionSequence());
        return new ReturnStatement(c.getStart(), expr);
    }

    private ThrowStatement buildThrowStatement(ThrowStatementContext ctx) {
        ThrowStatementRuleContext c = (ThrowStatementRuleContext) ctx;
        Expression expr = buildExpressionSequence(c.expressionSequence());
        return new ThrowStatement(c.getStart(), expr);
    }

    private TryStatement buildTryStatement(TryStatementContext ctx) {
        TryStatementRuleContext c = (TryStatementRuleContext) ctx;
        BlockStatement tryBlock = buildBlockStatement(c.block());
        CatchClause catchClause = null;
        BlockStatement finallyBlock = null;

        if (c.catchClause() != null) {
            CatchClauseContext ccCtx = c.catchClause();
            BindingParts bt = null;
            if (child(ccCtx, BindingTargetContext.class) != null) bt = buildBindingParts(child(ccCtx, BindingTargetContext.class));
            BlockStatement catchBlock = buildBlockStatement(child(ccCtx, BlockContext.class));
            catchClause = new CatchClause(ccCtx.getStart(), idOf(bt), catchBlock);
        }

        if (c.finallyClause() != null) {
            finallyBlock = buildBlockStatement(child(c.finallyClause(), BlockContext.class));
        }

        return new TryStatement(c.getStart(), tryBlock, catchClause, finallyBlock);
    }

    private WithStatement buildWithStatement(WithStatementContext ctx) {
        WithStatementRuleContext c = (WithStatementRuleContext) ctx;
        Expression obj = buildExpressionSequence(c.expressionSequence());
        Statement body = buildStatement(c.statement());
        return new WithStatement(c.getStart(), obj, body);
    }

    private DebuggerStatement buildDebuggerStatement(DebuggerStatementContext ctx) {
        DebuggerStatementRuleContext c = (DebuggerStatementRuleContext) ctx;
        return new DebuggerStatement(c.getStart());
    }

    private LabeledStatement buildLabeledStatement(LabeledStatementContext ctx) {
        LabeledStatementRuleContext c = (LabeledStatementRuleContext) ctx;
        String label = getIdentifierText(c.bindingIdentifier());
        Statement stmt = buildStatement(c.statement());
        return new LabeledStatement(c.getStart(), label, stmt);
    }

    // ========================================================================
    // القسم الثالث: بناء الدوال والكلاسات (Functions & Classes)
    // ========================================================================

    private FunctionDeclaration buildFunctionDeclaration(FunctionDeclarationContext ctx) {
        FunctionDeclarationRuleContext c = (FunctionDeclarationRuleContext) ctx;
        boolean async = c.asyncToken != null;
        boolean generator = c.generatorToken != null;
        String name = getIdentifierText(c.name);
        List<AstNode> params = paramsOf(buildFormalParameters(c.parameters));
        BlockStatement body = buildFunctionBody(child(ctx, FunctionBodyContext.class));
        return new FunctionDeclaration(c.getStart(), async, generator, name == null ? null : new Identifier(c.getStart(), name), params, body);
    }

    private BlockStatement buildFunctionBody(FunctionBodyContext ctx) {
        FunctionBodyRuleContext c = (FunctionBodyRuleContext) ctx;
        List<Statement> statements = new ArrayList<>();
        for (StatementContext sCtx : children(ctx, StatementContext.class)) {
            statements.add(buildStatement(sCtx));
        }
        return new BlockStatement(c.getStart(), statements);
    }

    private ClassDeclaration buildClassDeclaration(ClassDeclarationContext ctx) {
        ClassDeclarationRuleContext c = (ClassDeclarationRuleContext) ctx;
        String name = getIdentifierText(c.bindingIdentifier());
        Expression superClass = null;
        if (c.expression() != null) superClass = buildExpression(c.expression());
        ClassBody tail = buildClassBody(c.classTail());
        return new ClassDeclaration(c.getStart(), name == null ? null : new Identifier(c.getStart(), name), superClass, tail);
    }

    private FormalParameters buildFormalParameters(FormalParametersContext ctx) {
        FormalParametersRuleContext c = (FormalParametersRuleContext) ctx;
        List<FormalParameter> params = new ArrayList<>();
        for (FormalParameterContext fpCtx : c.formalParameter()) {
            params.add(buildFormalParameter(fpCtx));
        }
        return new FormalParameters(c.getStart(), params);
    }

    private FormalParameter buildFormalParameter(FormalParameterContext ctx) {
        FormalParameterRuleContext c = (FormalParameterRuleContext) ctx;
        BindingElement be = buildBindingElement(c.bindingElement());
        return new FormalParameter(c.getStart(), be);
    }

    private ClassBody buildClassBody(ClassTailContext ctx) {
        ClassTailRuleContext c = (ClassTailRuleContext) ctx;
        List<ClassElement> elements = new ArrayList<>();
        for (ClassElementContext ceCtx : children(ctx, ClassElementContext.class)) {
            ClassElement el = buildClassElement(ceCtx);
            if (el != null) elements.add(el);
        }
        return new ClassBody(c.getStart(), elements);
    }

    private ClassElement buildClassElement(ClassElementContext ctx) {
        if (child(ctx, GetterContext.class) != null) return buildGetter(child(ctx, GetterContext.class));
        if (child(ctx, SetterContext.class) != null) return buildSetter(child(ctx, SetterContext.class));
        if (child(ctx, MethodDefinitionContext.class) != null) return buildMethodDefinition(child(ctx, MethodDefinitionContext.class));
        if (token(ctx, JavaScriptParser.SEMICOLON) != null) return null;
        return null;
    }

    private Getter buildGetter(GetterContext ctx) {
        GetterRuleContext c = (GetterRuleContext) ctx;
        String propName = buildPropertyName(child(ctx, PropertyNameContext.class)).toString();
        BlockStatement body = buildFunctionBody(child(ctx, FunctionBodyContext.class));
        return new Getter(c.getStart(), propName, body);
    }

    private Setter buildSetter(SetterContext ctx) {
        SetterRuleContext c = (SetterRuleContext) ctx;
        String propName = buildPropertyName(child(ctx, PropertyNameContext.class)).toString();
        String paramName = getIdentifierText(child(ctx, IdentifierContext.class));
        BlockStatement body = buildFunctionBody(child(ctx, FunctionBodyContext.class));
        return new Setter(c.getStart(), propName, paramName, body);
    }

    private MethodDefinition buildMethodDefinition(MethodDefinitionContext ctx) {
        MethodDefinitionRuleContext c = (MethodDefinitionRuleContext) ctx;
        boolean async = c.asyncToken != null;
        boolean generator = c.generatorToken != null;
        String propName = buildPropertyName(child(ctx, PropertyNameContext.class)).toString();
        List<AstNode> params = paramsOf(buildFormalParameters(child(ctx, FormalParametersContext.class)));
        BlockStatement body = buildFunctionBody(child(ctx, FunctionBodyContext.class));
        return new MethodDefinition(c.getStart(), async, generator, propName, params, body);
    }

    // ========================================================================
    // القسم الرابع: بناء الوحدات (Modules)
    // ========================================================================

    private ImportStatement buildImportStatement(ImportStatementContext ctx) {
        String moduleSpecifier = null;
        ImportClause clause = null;

        if (child(ctx, LiteralContext.class) != null) {
            moduleSpecifier = buildLiteral(child(ctx, LiteralContext.class)).getRaw();
        }
        if (child(ctx, ImportClauseContext.class) != null) {
            clause = buildImportClause(child(ctx, ImportClauseContext.class));
        }

        return new ImportStatement(ctx.getStart(), moduleSpecifier, clause);
    }

    private ExportStatement buildExportStatement(ExportStatementContext ctx) {
        String kind = "named";
        String moduleSpecifier = null;
        ExportSpecifier[] specifiers = null;
        Statement declaration = null;
        Expression expression = null;

        if (token(ctx, JavaScriptParser.EXPORT) != null && token(ctx, JavaScriptParser.MULT) != null) {
            kind = "all";
            if (child(ctx, LiteralContext.class) != null) moduleSpecifier = buildLiteral(child(ctx, LiteralContext.class)).getRaw();
        } else if (token(ctx, JavaScriptParser.EXPORT) != null && token(ctx, JavaScriptParser.LBRACE) != null) {
            kind = "named";
            List<ExportSpecifier> specList = new ArrayList<>();
            for (ExportSpecifierContext esCtx : children(ctx, ExportSpecifierContext.class)) {
                specList.add(buildExportSpecifier(esCtx));
            }
            specifiers = specList.toArray(new ExportSpecifier[0]);
            if (child(ctx, LiteralContext.class) != null) moduleSpecifier = buildLiteral(child(ctx, LiteralContext.class)).getRaw();
        } else if (token(ctx, JavaScriptParser.EXPORT) != null && token(ctx, JavaScriptParser.DEFAULT) != null) {
            kind = "default";
            if (child(ctx, FunctionExpressionContext.class) != null) {
                expression = buildFunctionExpression(child(ctx, FunctionExpressionContext.class));
            } else if (child(ctx, ClassExpressionContext.class) != null) {
                expression = buildClassExpression(child(ctx, ClassExpressionContext.class));
            } else if (child(ctx, ExpressionContext.class) != null) {
                expression = buildExpression(child(ctx, ExpressionContext.class));
            }
        } else if (child(ctx, FunctionDeclarationContext.class) != null) {
            kind = "declaration";
            declaration = buildFunctionDeclaration(child(ctx, FunctionDeclarationContext.class));
        } else if (child(ctx, ClassDeclarationContext.class) != null) {
            kind = "declaration";
            declaration = buildClassDeclaration(child(ctx, ClassDeclarationContext.class));
        } else if (child(ctx, VariableStatementContext.class) != null) {
            kind = "declaration";
            declaration = buildVariableStatement(child(ctx, VariableStatementContext.class));
        }

        return new ExportStatement(ctx.getStart(), kind, moduleSpecifier, specifiers, declaration, expression);
    }

    private ImportClause buildImportClause(ImportClauseContext ctx) {
        if (child(ctx, ImportRestContext.class) != null) {
            ImportRestContext ir = child(ctx, ImportRestContext.class);
            if (token(ir, JavaScriptParser.MULT) != null) {
                return new ImportClause(ctx.getStart(), true, getIdentifierText(child(ir, IdentifierContext.class)));
            } else if (token(ir, JavaScriptParser.LBRACE) != null) {
                return new ImportClause(ctx.getStart(), new ArrayList<ImportSpecifier>());
            }
        }
        if (child(ctx, IdentifierContext.class) != null) {
            return new ImportClause(ctx.getStart(), getIdentifierText(child(ctx, IdentifierContext.class)));
        }
        return new ImportClause(ctx.getStart(), (String) null);
    }

    private ExportSpecifier buildExportSpecifier(ExportSpecifierContext ctx) {
        ExportSpecifierRuleContext c = (ExportSpecifierRuleContext) ctx;
        String local = getIdentifierText(c.identifier(0));
        String exported = local;
        if (c.identifier().size() > 1) {
            exported = getIdentifierText(c.identifier(1));
        }
        return new ExportSpecifier(c.getStart(), local, exported);
    }

    // ========================================================================
    // القسم الخامس: بناء التعبيرات (Expressions) - الجزء الأهم والأكثر تعقيدًا
    // ========================================================================

    private Expression buildExpression(ExpressionContext ctx) {
        if (ctx == null) return null;

        // دوال السهم (Arrow functions)
        if (ctx instanceof ArrowFunctionExpressionContext) {
            ArrowFunctionExpressionContext ac = (ArrowFunctionExpressionContext) ctx;
            return new ArrowFunctionExpression(ac.getStart(), false,
                paramsOf(buildFormalParameters(ac.parameters)), buildArrowBody(child(ac, ArrowBodyContext.class)));
        }
        if (ctx instanceof AsyncArrowExpressionContext) {
            AsyncArrowExpressionContext ac = (AsyncArrowExpressionContext) ctx;
            return new ArrowFunctionExpression(ac.getStart(), true,
                paramsOf(buildFormalParameters(ac.parameters)), buildArrowBody(child(ac, ArrowBodyContext.class)));
        }
        if (ctx instanceof SingleParamArrowExpressionContext) {
            return buildSingleParamArrow((SingleParamArrowExpressionContext) ctx);
        }
        if (ctx instanceof AsyncSingleParamArrowExpressionContext) {
            return buildAsyncSingleParamArrow((AsyncSingleParamArrowExpressionContext) ctx);
        }

        // التعبير الأساسي (Primary expression)
        if (ctx instanceof PrimaryExpressionContext) {
            PrimaryExpressionContext pc = (PrimaryExpressionContext) ctx;
            return buildPrimary(child(pc, PrimaryContext.class));
        }

        // عضو كلاسي: obj.prop
        if (ctx instanceof MemberExpressionContext) {
            MemberExpressionContext mc = (MemberExpressionContext) ctx;
            Expression obj = buildExpression(child(mc, ExpressionContext.class));
            String prop = getIdentifierNameText(child(mc, IdentifierNameContext.class));
            return new MemberExpression(ctx.getStart(), obj, new Identifier(ctx.getStart(), prop), false);
        }

        // فهرسة: obj[expr]
        if (ctx instanceof IndexExpressionContext) {
            IndexExpressionContext ic = (IndexExpressionContext) ctx;
            Expression obj = buildExpression(child(ic, ExpressionContext.class));
            List<Expression> indices = new ArrayList<>();
            indices.add(buildExpressionSequence(child(ic, ExpressionSequenceContext.class)));
            Expression result = obj; for (Expression idx : indices) result = new MemberExpression(ctx.getStart(), result, idx, true); return result;
        }

        // سلسلة اختيارية: obj?.prop
        if (ctx instanceof OptionalMemberExpressionContext) {
            OptionalMemberExpressionContext oc = (OptionalMemberExpressionContext) ctx;
            Expression obj = buildExpression(child(oc, ExpressionContext.class));
            String prop = getIdentifierNameText(child(oc, IdentifierNameContext.class));
            return new OptionalMemberExpression(ctx.getStart(), obj, prop);
        }

        // فهرسة اختيارية: obj?.[expr]
        if (ctx instanceof OptionalIndexExpressionContext) {
            OptionalIndexExpressionContext oic = (OptionalIndexExpressionContext) ctx;
            Expression obj = buildExpression(child(oic, ExpressionContext.class));
            List<Expression> indices = new ArrayList<>();
            indices.add(buildExpressionSequence(child(oic, ExpressionSequenceContext.class)));
            return new OptionalIndexExpression(ctx.getStart(), obj, indices);
        }

        // استدعاء اختياري: obj?.(args)
        if (ctx instanceof CallExpressionContext) {
            CallExpressionContext cc = (CallExpressionContext) ctx;
            Expression callee = buildExpression(child(cc, ExpressionContext.class));
            List<AstNode> args = buildArguments(child(cc, ArgumentsContext.class));
            return new CallExpression(ctx.getStart(), callee, args);
        }
        if (ctx instanceof TernaryExpressionContext) {
            TernaryExpressionContext tc = (TernaryExpressionContext) ctx;
            List<ExpressionContext> parts = children(tc, ExpressionContext.class);
            return new ConditionalExpression(ctx.getStart(), buildExpression(parts.get(0)), buildExpression(parts.get(1)), buildExpression(parts.get(2)));
        }
        if (ctx instanceof OptionalCallExpressionContext) {
            OptionalCallExpressionContext occ = (OptionalCallExpressionContext) ctx;
            Expression callee = buildExpression(child(occ, ExpressionContext.class));
            List<AstNode> args = buildArguments(child(occ, ArgumentsContext.class));
            return new OptionalCallExpression(ctx.getStart(), callee, args);
        }

        // تعبير new
        if (ctx instanceof NewExpressionContext) {
            NewExpressionContext nc = (NewExpressionContext) ctx;
            Expression callee = buildExpression(child(nc, ExpressionContext.class));
            List<AstNode> args = null;
            if (child(nc, ArgumentsContext.class) != null) args = buildArguments(child(nc, ArgumentsContext.class));
            List<AstNode> argList = args != null ? args : new ArrayList<>();
            return new NewExpression(ctx.getStart(), callee, argList);
        }

        // new.target
        if (ctx instanceof NewTargetExpressionContext) {
            return new NewTargetExpression(ctx.getStart());
        }

        // import() كدالة
        if (ctx instanceof ImportCallExpressionContext) {
            ImportCallExpressionContext icc = (ImportCallExpressionContext) ctx;
            List<AstNode> args = buildArguments(child(icc, ArgumentsContext.class));
            return new ImportCallExpression(ctx.getStart(), args);
        }

        // قالب موسوم: tag`...`
        if (ctx instanceof TaggedTemplateExpressionContext) {
            TaggedTemplateExpressionContext ttc = (TaggedTemplateExpressionContext) ctx;
            Expression tag = buildExpression(child(ttc, ExpressionContext.class));
            TemplateLiteral tmpl = buildTemplateLiteral(child(ttc, TemplateLiteralContext.class));
            return new TaggedTemplateExpression(ctx.getStart(), tag, tmpl);
        }

        // لاحق: x++ أو x--
        if (ctx instanceof PostfixExpressionContext) {
            PostfixExpressionContext pc = (PostfixExpressionContext) ctx;
            Expression operand = buildExpression(child(pc, ExpressionContext.class));
            String op = token(pc, JavaScriptParser.INCREMENT) != null ? "++" : "--";
        return new UpdateExpression(ctx.getStart(), op, operand, false);
        }

        // سابق: ++x أو --x
        if (ctx instanceof PrefixExpressionContext) {
            PrefixExpressionContext pc = (PrefixExpressionContext) ctx;
            Expression operand = buildExpression(child(pc, ExpressionContext.class));
            String op = token(pc, JavaScriptParser.INCREMENT) != null ? "++" : "--";
            return new UpdateExpression(ctx.getStart(), op, operand, true);
        }

        // حيد: !x, ~x, +x, -x
        if (ctx instanceof UnaryExpressionContext) {
            UnaryExpressionContext uc = (UnaryExpressionContext) ctx;
            Expression operand = buildExpression(child(uc, ExpressionContext.class));
            String op = getUnaryOp(uc);
            return op.equals("++") || op.equals("--") ? new UpdateExpression(ctx.getStart(), op, operand, true) : new UnaryExpression(ctx.getStart(), op, operand, true);
        }

        // حيد كلمات: typeof, void, delete
        if (ctx instanceof UnaryWordExpressionContext) {
            UnaryWordExpressionContext uwc = (UnaryWordExpressionContext) ctx;
            Expression operand = buildExpression(child(uwc, ExpressionContext.class));
            String op = getUnaryWordOp(uwc);
            return op.equals("++") || op.equals("--") ? new UpdateExpression(ctx.getStart(), op, operand, true) : new UnaryExpression(ctx.getStart(), op, operand, true);
        }

        // await
        if (ctx instanceof AwaitExpressionContext) {
            AwaitExpressionContext awc = (AwaitExpressionContext) ctx;
            Expression operand = buildExpression(child(awc, ExpressionContext.class));
            return new AwaitExpression(ctx.getStart(), operand);
        }

        // yield
        if (ctx instanceof YieldExpressionContext) {
            YieldExpressionContext yc = (YieldExpressionContext) ctx;
            boolean delegate = token(yc, JavaScriptParser.MULT) != null;
            Expression operand = null;
            if (child(yc, ExpressionContext.class) != null) operand = buildExpression(child(yc, ExpressionContext.class));
            return new YieldExpression(ctx.getStart(), delegate, operand);
        }

        // الأس: x ** y
        if (ctx instanceof PowerExpressionContext) {
            PowerExpressionContext pc = (PowerExpressionContext) ctx;
            List<ExpressionContext> exprs = children(pc, ExpressionContext.class);
            Expression left = buildExpression(exprs.get(0));
            Expression right = buildExpression(exprs.get(1));
            return new PowerExpression(ctx.getStart(), left, right);
        }

        // العمليات الثنائية: *, /, %, +, -, <, >, ==, &&, ||, إلخ
        if (ctx instanceof MultiplicativeExpressionContext
            || ctx instanceof AdditiveExpressionContext
            || ctx instanceof ShiftExpressionContext
            || ctx instanceof RelationalExpressionContext
            || ctx instanceof EqualityExpressionContext
            || ctx instanceof BitAndExpressionContext
            || ctx instanceof BitXorExpressionContext
            || ctx instanceof BitOrExpressionContext
            || ctx instanceof LogicalAndExpressionContext
            || ctx instanceof LogicalOrExpressionContext) {
            return buildBinary(ctx);
        }

        // التوصيل الثلاثي: cond ? a : b
        if (ctx instanceof TernaryExpressionContext) {
            TernaryExpressionContext tc = (TernaryExpressionContext) ctx;
            List<ExpressionContext> exprs = children(tc, ExpressionContext.class);
            if (exprs.size() >= 3) {
                Expression condition = buildExpression(exprs.get(0));
                Expression trueExpr = buildExpression(exprs.get(1));
                Expression falseExpr = buildExpression(exprs.get(2));
                return new ConditionalExpression(ctx.getStart(), condition, trueExpr, falseExpr);
            }
            return null;
        }

        // التعيين: =, +=, -=, إلخ
        if (ctx instanceof AssignmentExpressionContext) {
            return buildAssignment((AssignmentExpressionContext) ctx);
        }

        // احتياطي:ifel كان له طفل واحد فقط
        if (ctx.children.size() == 1) {
            ParseTree child = ctx.children.get(0);
            if (child instanceof ExpressionContext) return buildExpression((ExpressionContext) child);
            if (child instanceof PrimaryContext) return buildPrimary((PrimaryContext) child);
        }

        return null;
    }

    private Expression buildSingleParamArrow(SingleParamArrowExpressionContext ctx) {
        String name = getIdentifierText(ctx.name);
        ArrowBody body = buildArrowBody(child(ctx, ArrowBodyContext.class));
        Token token = ctx.getStart();

        BindingParts bt = new BindingParts(token, name, null, null);
        BindingElement be = new BindingElement(token, idOf(bt));
        FormalParameter fp = new FormalParameter(token, be);
        List<FormalParameter> paramList = new ArrayList<>();
        paramList.add(fp);
        FormalParameters params = new FormalParameters(token, paramList);

        return new ArrowFunctionExpression(token, false, paramsOf(params), body);
    }

    private Expression buildAsyncSingleParamArrow(AsyncSingleParamArrowExpressionContext ctx) {
        String name = getIdentifierText(ctx.name);
        ArrowBody body = buildArrowBody(child(ctx, ArrowBodyContext.class));
        Token token = ctx.getStart();

        BindingParts bt = new BindingParts(token, name, null, null);
        BindingElement be = new BindingElement(token, idOf(bt));
        FormalParameter fp = new FormalParameter(token, be);
        List<FormalParameter> paramList = new ArrayList<>();
        paramList.add(fp);
        FormalParameters params = new FormalParameters(token, paramList);

        return new ArrowFunctionExpression(token, true, paramsOf(params), body);
    }

    private Expression buildBinary(ExpressionContext ctx) {
        List<ExpressionContext> exprs = new ArrayList<>();
        for (ParseTree child : ctx.children) {
            
            if (child instanceof ExpressionContext) {
                exprs.add((ExpressionContext) child);
            }
        }
        if (exprs.size() < 2) return null;

        Expression left = buildExpression(exprs.get(0));
        Expression right = buildExpression(exprs.get(1));
        String op = getOperatorText(ctx);
        if (op == null) {
            System.err.println("AstBuildingVisitor: مشغل غير معروف في " + ctx.getClass().getSimpleName());
            return left;
        }
        return isLogicalOperator(op) ? new LogicalExpression(ctx.getStart(), op, left, right) : new BinaryExpression(ctx.getStart(), left, op, right);
    }

    private Expression buildAssignment(AssignmentExpressionContext ctx) {
        List<ExpressionContext> exprs = children(ctx, ExpressionContext.class);
        if (exprs.size() < 2) return null;

        Expression left = buildExpression(exprs.get(0));
        Expression right = buildExpression(exprs.get(1));
        String op = getAssignmentOperatorText(ctx);
        return new AssignmentExpression(ctx.getStart(), left, op, right);
    }

    private String getOperatorText(ExpressionContext ctx) {
        if (ctx instanceof AdditiveExpressionContext) {
            AdditiveExpressionContext ac = (AdditiveExpressionContext) ctx;
            if (token(ac, JavaScriptParser.PLUS) != null) return "+";
            if (token(ac, JavaScriptParser.MINUS) != null) return "-";
        }
        if (ctx instanceof MultiplicativeExpressionContext) {
            MultiplicativeExpressionContext mc = (MultiplicativeExpressionContext) ctx;
            if (token(mc, JavaScriptParser.MULT) != null) return "*";
            if (token(mc, JavaScriptParser.DIV) != null) return "/";
            if (token(mc, JavaScriptParser.MOD) != null) return "%";
        }
        if (ctx instanceof ShiftExpressionContext) {
            ShiftExpressionContext sc = (ShiftExpressionContext) ctx;
            if (token(sc, JavaScriptParser.LEFT_SHIFT) != null) return "<<";
            if (token(sc, JavaScriptParser.RIGHT_SHIFT) != null) return ">>";
            if (token(sc, JavaScriptParser.UNSIGNED_SHIFT) != null) return ">>>";
        }
        if (ctx instanceof RelationalExpressionContext) {
            RelationalExpressionContext rc = (RelationalExpressionContext) ctx;
            if (token(rc, JavaScriptParser.LESS) != null) return "<";
            if (token(rc, JavaScriptParser.GREATER) != null) return ">";
            if (token(rc, JavaScriptParser.LESS_EQUAL) != null) return "<=";
            if (token(rc, JavaScriptParser.GREATER_EQUAL) != null) return ">=";
            if (token(rc, JavaScriptParser.IN) != null) return "in";
            if (token(rc, JavaScriptParser.INSTANCEOF) != null) return "instanceof";
        }
        if (ctx instanceof EqualityExpressionContext) {
            EqualityExpressionContext ec = (EqualityExpressionContext) ctx;
            if (token(ec, JavaScriptParser.EQUAL) != null) return "==";
            if (token(ec, JavaScriptParser.NOT_EQUAL) != null) return "!=";
            if (token(ec, JavaScriptParser.STRICT_EQUAL) != null) return "===";
            if (token(ec, JavaScriptParser.STRICT_NOT_EQUAL) != null) return "!==";
        }
        if (ctx instanceof BitAndExpressionContext) return "&";
        if (ctx instanceof BitXorExpressionContext) return "^";
        if (ctx instanceof BitOrExpressionContext) return "|";
        if (ctx instanceof LogicalAndExpressionContext) return "&&";
        if (ctx instanceof LogicalOrExpressionContext) {
            LogicalOrExpressionContext loc = (LogicalOrExpressionContext) ctx;
            if (token(loc, JavaScriptParser.LOGICAL_OR) != null) return "||";
            if (token(loc, JavaScriptParser.NULLISH) != null) return "??";
        }
        if (ctx instanceof TernaryExpressionContext) return "?:";
        return null;
    }

    private String getAssignmentOperatorText(AssignmentExpressionContext ctx) {
        AssignmentOperatorContext ao = child(ctx, AssignmentOperatorContext.class);
        if (token(ao, JavaScriptParser.ASSIGN) != null) return "=";
        if (token(ao, JavaScriptParser.PLUS_ASSIGN) != null) return "+=";
        if (token(ao, JavaScriptParser.MINUS_ASSIGN) != null) return "-=";
        if (token(ao, JavaScriptParser.MULT_ASSIGN) != null) return "*=";
        if (token(ao, JavaScriptParser.DIV_ASSIGN) != null) return "/=";
        if (token(ao, JavaScriptParser.MOD_ASSIGN) != null) return "%=";
        if (token(ao, JavaScriptParser.EXP_ASSIGN) != null) return "**=";
        if (token(ao, JavaScriptParser.LEFT_SHIFT_ASSIGN) != null) return "<<=";
        if (token(ao, JavaScriptParser.RIGHT_SHIFT_ASSIGN) != null) return ">>=";
        if (token(ao, JavaScriptParser.UNSIGNED_SHIFT_ASSIGN) != null) return ">>>=";
        if (token(ao, JavaScriptParser.BIT_AND_ASSIGN) != null) return "&=";
        if (token(ao, JavaScriptParser.BIT_OR_ASSIGN) != null) return "|=";
        if (token(ao, JavaScriptParser.BIT_XOR_ASSIGN) != null) return "^=";
        if (token(ao, JavaScriptParser.AND_ASSIGN) != null) return "&&=";
        if (token(ao, JavaScriptParser.OR_ASSIGN) != null) return "||=";
        if (token(ao, JavaScriptParser.NULLISH_ASSIGN) != null) return "??=";
        return "=";
    }

    private String getUnaryOp(UnaryExpressionContext ctx) {
        if (token(ctx, JavaScriptParser.PLUS) != null) return "+";
        if (token(ctx, JavaScriptParser.MINUS) != null) return "-";
        if (token(ctx, JavaScriptParser.NOT) != null) return "!";
        if (token(ctx, JavaScriptParser.BIT_NOT) != null) return "~";
        return null;
    }

    private String getUnaryWordOp(UnaryWordExpressionContext ctx) {
        if (token(ctx, JavaScriptParser.TYPEOF) != null) return "typeof";
        if (token(ctx, JavaScriptParser.VOID) != null) return "void";
        if (token(ctx, JavaScriptParser.DELETE) != null) return "delete";
        return null;
    }

    private Expression buildExpressionSequence(ExpressionSequenceContext ctx) {
        ExpressionSequenceRuleContext c = (ExpressionSequenceRuleContext) ctx;
        List<Expression> exprs = new ArrayList<>();
        for (ExpressionContext eCtx : c.expression()) {
            exprs.add(buildExpression(eCtx));
        }
        return exprs.size() == 1 ? exprs.get(0) : new SequenceExpression(c.getStart(), exprs);
    }

    private Expression buildPrimary(PrimaryContext ctx) {
        if (token(ctx, JavaScriptParser.THIS) != null) return new Identifier(ctx.getStart(), "this");
        if (token(ctx, JavaScriptParser.SUPER) != null) return new Identifier(ctx.getStart(), "super");
        if (child(ctx, LiteralContext.class) != null) return buildLiteral(child(ctx, LiteralContext.class));
        if (ctx instanceof PrimaryTemplateLiteralContext c) return buildTemplateLiteral(c.templateLiteral());
        if (ctx instanceof PrimaryArrayLiteralContext c) return buildArrayExpression(c.arrayLiteral());
        if (ctx instanceof PrimaryObjectLiteralContext c) return buildObjectExpression(c.objectLiteral());
        if (child(ctx, FunctionExpressionContext.class) != null) return buildFunctionExpression(child(ctx, FunctionExpressionContext.class));
        if (ctx instanceof PrimaryClassExpressionContext c) return buildClassExpression(c.classExpression());
        if (child(ctx, IdentifierContext.class) != null) return new Identifier(ctx.getStart(), getIdentifierText(child(ctx, IdentifierContext.class)));
        if (token(ctx, JavaScriptParser.LPAREN) != null && token(ctx, JavaScriptParser.RPAREN) != null) {
            return buildExpressionSequence(child(ctx, ExpressionSequenceContext.class));
        }
        return null;
    }

    private Literal buildNumericLiteral(LiteralContext ctx) {
        if (child(ctx, LiteralContext.class) != null) return buildLiteral(child(ctx, LiteralContext.class));
        if (child(ctx, LiteralContext.class) != null) return buildLiteral(child(ctx, LiteralContext.class));
        if (token(ctx, JavaScriptParser.REGEX_LITERAL) != null) {
            return new Literal(ctx.getStart(), token(ctx, JavaScriptParser.REGEX_LITERAL).getText(), token(ctx, JavaScriptParser.REGEX_LITERAL).getText());
        }
        if (token(ctx, JavaScriptParser.TRUE) != null) return new Literal(ctx.getStart(), true, "true");
        if (token(ctx, JavaScriptParser.FALSE) != null) return new Literal(ctx.getStart(), false, "false");
        if (token(ctx, JavaScriptParser.NULL) != null) return new Literal(ctx.getStart(), null, "null");
        return null;
    }

    private Literal buildStringLiteral(LiteralContext ctx) {
        String text = ctx.getText();
        Object value = parseNumber(text);
        return new Literal(ctx.getStart(), value, text);
    }

    private Object parseNumber(String text) {
        try {
            if (text.endsWith("n") || text.endsWith("N")) {
                return Long.parseLong(text.substring(0, text.length() - 1));
            }
            if (text.contains(".") || text.toLowerCase().contains("e")) {
                return Double.parseDouble(text);
            }
            if (text.startsWith("0x") || text.startsWith("0X")) {
                return Long.decode(text);
            }
            if (text.startsWith("0o") || text.startsWith("0O")) {
                return Integer.parseInt(text.substring(2), 8);
            }
            if (text.startsWith("0b") || text.startsWith("0B")) {
                return Integer.parseInt(text.substring(2), 2);
            }
            return Long.parseLong(text);
        } catch (Exception e) {
            return text;
        }
    }

    private Literal buildLiteral(LiteralContext ctx) {
        if (token(ctx, JavaScriptParser.DQ_STRING) != null) {
            return new Literal(ctx.getStart(), token(ctx, JavaScriptParser.DQ_STRING).getText(), token(ctx, JavaScriptParser.DQ_STRING).getText());
        }
        if (token(ctx, JavaScriptParser.SQ_STRING) != null) {
            return new Literal(ctx.getStart(), token(ctx, JavaScriptParser.SQ_STRING).getText(), token(ctx, JavaScriptParser.SQ_STRING).getText());
        }
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    private TemplateLiteral buildTemplateLiteral(TemplateLiteralContext ctx) {
        TemplateLiteralRuleContext c = (TemplateLiteralRuleContext) ctx;
        List<TemplatePart> parts = new ArrayList<>();
        for (TemplatePartContext tpCtx : c.templatePart()) {
            parts.add(buildTemplatePart(tpCtx));
        }
        return new TemplateLiteral(c.getStart(), parts);
    }

    private TemplatePart buildTemplatePart(TemplatePartContext ctx) {
        if (token(ctx, JavaScriptParser.TEMPLATE_TEXT) != null) {
            return new TemplatePart(ctx.getStart(), token(ctx, JavaScriptParser.TEMPLATE_TEXT).getText());
        }
        if (child(ctx, ExpressionSequenceContext.class) != null) {
            return new TemplatePart(ctx.getStart(), expressionsOf(buildExpressionSequence(child(ctx, ExpressionSequenceContext.class))));
        }
        return new TemplatePart(ctx.getStart(), "");
    }

    private ArrayExpression buildArrayExpression(ArrayLiteralContext ctx) {
        List<AstNode> elements = new ArrayList<>();
        for (ArrayElementContext aeCtx : children(ctx, ArrayElementContext.class)) {
            AstNode el = buildArrayElement(aeCtx); if (el != null) elements.add(el);
        }
        return new ArrayExpression(ctx.getStart(), elements);
    }

    private AstNode buildArrayElement(ArrayElementContext ctx) {
        if (token(ctx, JavaScriptParser.ELLIPSIS) != null) {
            Expression expr = buildExpression(child(ctx, ExpressionContext.class));
            return new SpreadElement(ctx.getStart(), expr);
        }
        if (token(ctx, JavaScriptParser.LET) != null) {
            return null; // array hole: omitted from elements
        }
        if (child(ctx, ExpressionContext.class) != null) {
            return buildExpression(child(ctx, ExpressionContext.class));
        }
        return null; // array hole: omitted from elements
    }

    private ObjectExpression buildObjectExpression(ObjectLiteralContext ctx) {
        ObjectLiteralRuleContext c = (ObjectLiteralRuleContext) ctx;
        List<PropertyAssignment> props = new ArrayList<>();
        for (PropertyAssignmentContext paCtx : c.propertyAssignment()) {
            props.add(buildPropertyAssignment(paCtx));
        }
        return new ObjectExpression(c.getStart(), props);
    }

    private PropertyAssignment buildPropertyAssignment(PropertyAssignmentContext ctx) {
        if (child(ctx, GetterContext.class) != null) {
            Getter g = buildGetter(child(ctx, GetterContext.class));
            return new PropertyAssignment(ctx.getStart(), g);
        }
        if (child(ctx, SetterContext.class) != null) {
            Setter s = buildSetter(child(ctx, SetterContext.class));
            return new PropertyAssignment(ctx.getStart(), s);
        }
        if (child(ctx, MethodDefinitionContext.class) != null) {
            MethodDefinition m = buildMethodDefinition(child(ctx, MethodDefinitionContext.class));
            return new PropertyAssignment(ctx.getStart(), m);
        }
        if (token(ctx, JavaScriptParser.ELLIPSIS) != null) {
            Expression expr = buildExpression(child(ctx, ExpressionContext.class));
            return new PropertyAssignment(ctx.getStart(), true, expr);
        }
        if (child(ctx, PropertyNameContext.class) != null) {
            String propName = buildPropertyName(child(ctx, PropertyNameContext.class)).toString();
            Expression expr = null;
            Expression init = null;
            if (child(ctx, ExpressionContext.class) != null) {
                expr = buildExpression(child(ctx, ExpressionContext.class));
            }
            if (token(ctx, JavaScriptParser.ASSIGN) != null) {
                init = buildExpression(child(ctx, ExpressionContext.class));
            }
            return new PropertyAssignment(ctx.getStart(), propName, expr, init);
        }
        if (child(ctx, IdentifierContext.class) != null) {
            String id = getIdentifierText(child(ctx, IdentifierContext.class));
            Expression init = null;
            if (child(ctx, ExpressionContext.class) != null) init = buildExpression(child(ctx, ExpressionContext.class));
            return new PropertyAssignment(ctx.getStart(), id, init);
        }
        return new PropertyAssignment(ctx.getStart(), "", null);
    }

    private PropertyName buildPropertyName(PropertyNameContext ctx) {
        if (child(ctx, IdentifierNameContext.class) != null) {
            return new PropertyName(ctx.getStart(), getIdentifierNameText(child(ctx, IdentifierNameContext.class)));
        }
        if (child(ctx, LiteralContext.class) != null) {
            return new PropertyName(ctx.getStart(), buildLiteral(child(ctx, LiteralContext.class)).getRaw());
        }
        if (child(ctx, LiteralContext.class) != null) {
            return new PropertyName(ctx.getStart(), (Number) parseNumber(buildLiteral(child(ctx, LiteralContext.class)).getRaw()));
        }
        if (token(ctx, JavaScriptParser.LBRACKET) != null && child(ctx, ExpressionContext.class) != null) {
            return new PropertyName(ctx.getStart(), buildExpression(child(ctx, ExpressionContext.class)));
        }
        return new PropertyName(ctx.getStart(), "");
    }

    private String getIdentifierNameText(IdentifierNameContext ctx) {
        if (child(ctx, IdentifierContext.class) != null) return getIdentifierText(child(ctx, IdentifierContext.class));
        if (token(ctx, JavaScriptParser.BREAK) != null) return "break";
        if (token(ctx, JavaScriptParser.CASE) != null) return "case";
        if (token(ctx, JavaScriptParser.CATCH) != null) return "catch";
        if (token(ctx, JavaScriptParser.CLASS) != null) return "class";
        if (token(ctx, JavaScriptParser.CONST) != null) return "const";
        if (token(ctx, JavaScriptParser.CONTINUE) != null) return "continue";
        if (token(ctx, JavaScriptParser.DEBUGGER) != null) return "debugger";
        if (token(ctx, JavaScriptParser.DEFAULT) != null) return "default";
        if (token(ctx, JavaScriptParser.DELETE) != null) return "delete";
        if (token(ctx, JavaScriptParser.DO) != null) return "do";
        if (token(ctx, JavaScriptParser.ELSE) != null) return "else";
        if (token(ctx, JavaScriptParser.EXPORT) != null) return "export";
        if (token(ctx, JavaScriptParser.EXTENDS) != null) return "extends";
        if (token(ctx, JavaScriptParser.FINALLY) != null) return "finally";
        if (token(ctx, JavaScriptParser.FOR) != null) return "for";
        if (token(ctx, JavaScriptParser.FUNCTION) != null) return "function";
        if (token(ctx, JavaScriptParser.IF) != null) return "if";
        if (token(ctx, JavaScriptParser.IMPORT) != null) return "import";
        if (token(ctx, JavaScriptParser.IN) != null) return "in";
        if (token(ctx, JavaScriptParser.INSTANCEOF) != null) return "instanceof";
        if (token(ctx, JavaScriptParser.NEW) != null) return "new";
        if (token(ctx, JavaScriptParser.RETURN) != null) return "return";
        if (token(ctx, JavaScriptParser.SUPER) != null) return "super";
        if (token(ctx, JavaScriptParser.SWITCH) != null) return "switch";
        if (token(ctx, JavaScriptParser.THIS) != null) return "this";
        if (token(ctx, JavaScriptParser.THROW) != null) return "throw";
        if (token(ctx, JavaScriptParser.TRY) != null) return "try";
        if (token(ctx, JavaScriptParser.TYPEOF) != null) return "typeof";
        if (token(ctx, JavaScriptParser.VAR) != null) return "var";
        if (token(ctx, JavaScriptParser.VOID) != null) return "void";
        if (token(ctx, JavaScriptParser.WHILE) != null) return "while";
        if (token(ctx, JavaScriptParser.WITH) != null) return "with";
        if (token(ctx, JavaScriptParser.YIELD) != null) return "yield";
        if (token(ctx, JavaScriptParser.LET) != null) return "let";
        if (token(ctx, JavaScriptParser.AWAIT) != null) return "await";
        if (token(ctx, JavaScriptParser.ENUM) != null) return "enum";
        if (token(ctx, JavaScriptParser.TRUE) != null) return "true";
        if (token(ctx, JavaScriptParser.FALSE) != null) return "false";
        if (token(ctx, JavaScriptParser.NULL) != null) return "null";
        return "";
    }

    private String getIdentifierText(BindingIdentifierContext ctx) {
        if (token(ctx, JavaScriptParser.LET) != null) return "let";
        if (child(ctx, NonLetBindingIdentifierContext.class) != null) {
            return getIdentifierText(child(ctx, NonLetBindingIdentifierContext.class));
        }
        return "";
    }

    private String getIdentifierText(IdentifierContext ctx) {
        IdentifierRuleContext c = (IdentifierRuleContext) ctx;
        if (c.nonLetBindingIdentifier() != null) {
            return getIdentifierText(c.nonLetBindingIdentifier());
        }
        return "";
    }

    private String getIdentifierText(NonLetBindingIdentifierContext ctx) {
        if (token(ctx, JavaScriptParser.IDENTIFIER) != null) return token(ctx, JavaScriptParser.IDENTIFIER).getText();
        if (token(ctx, JavaScriptParser.OF) != null) return "of";
        if (token(ctx, JavaScriptParser.ASYNC) != null) return "async";
        if (token(ctx, JavaScriptParser.STATIC) != null) return "static";
        if (token(ctx, JavaScriptParser.YIELD) != null) return "yield";
        if (token(ctx, JavaScriptParser.AWAIT) != null) return "await";
        return "";
    }

    private Expression buildFunctionExpression(FunctionExpressionContext ctx) {
        FunctionExpressionRuleContext c = (FunctionExpressionRuleContext) ctx;
        boolean async = c.asyncToken != null;
        boolean generator = c.generatorToken != null;
        String name = c.name != null ? getIdentifierText(c.name) : null;
        List<AstNode> params = paramsOf(buildFormalParameters(c.parameters));
        BlockStatement body = buildFunctionBody(child(ctx, FunctionBodyContext.class));
        return new FunctionExpression(c.getStart(), async, generator, name == null ? null : new Identifier(c.getStart(), name), params, body);
    }

    private ArrowBody buildArrowBody(ArrowBodyContext ctx) {
        if (child(ctx, FunctionBodyContext.class) != null) {
            return new ArrowBody(ctx.getStart(), buildFunctionBody(child(ctx, FunctionBodyContext.class)));
        }
        if (child(ctx, ExpressionContext.class) != null) {
            return new ArrowBody(ctx.getStart(), buildExpression(child(ctx, ExpressionContext.class)));
        }
        return new ArrowBody(ctx.getStart(), (BlockStatement) null);
    }

    private ClassExpression buildClassExpression(ClassExpressionContext ctx) {
        ClassExpressionRuleContext c = (ClassExpressionRuleContext) ctx;
        String name = null;
        if (c.bindingIdentifier() != null) name = getIdentifierText(c.bindingIdentifier());
        Expression superClass = null;
        if (c.expression() != null) superClass = buildExpression(c.expression());
        ClassBody tail = buildClassBody(c.classTail());
        return new ClassExpression(c.getStart(), name == null ? null : new Identifier(c.getStart(), name), superClass, tail);
    }

    private List<AstNode> buildArguments(ArgumentsContext ctx) {
        ArgumentsRuleContext c = (ArgumentsRuleContext) ctx;
        List<AstNode> args = new ArrayList<>();
        for (ArgumentContext aCtx : c.argument()) {
            args.add(buildArgument(aCtx));
        }
        return args;
    }

    private AstNode buildArgument(ArgumentContext ctx) {
        if (token(ctx, JavaScriptParser.ELLIPSIS) != null) {
            Expression expr = buildExpression(child(ctx, ExpressionContext.class));
            return new SpreadElement(ctx.getStart(), expr);
        }
        Expression expr = buildExpression(child(ctx, ExpressionContext.class));
        return expr;
    }

    // ---- Visitor entry points: one override per labeled grammar alternative ----

    @Override
    public AstNode visitProgram(ProgramContext ctx) {
        return buildProgram(ctx);
    }

    @Override
    public AstNode visitModuleProgram(ModuleProgramContext ctx) {
        return buildModuleProgram(ctx);
    }

    @Override
    public AstNode visitModuleItemImportStatement(ModuleItemImportStatementContext ctx) {
        return visit(ctx.importStatement());
    }

    @Override
    public AstNode visitModuleItemExportStatement(ModuleItemExportStatementContext ctx) {
        return visit(ctx.exportStatement());
    }

    @Override
    public AstNode visitModuleItemStatement(ModuleItemStatementContext ctx) {
        return visit(ctx.statement());
    }

    @Override
    public AstNode visitDirectivePrologueRule(DirectivePrologueRuleContext ctx) {
        return null; // sub-clause: parent visit method builds the node from this context
    }

    @Override
    public AstNode visitStatementBlock(StatementBlockContext ctx) {
        return visit(ctx.block());
    }

    @Override
    public AstNode visitStatementVariableStatement(StatementVariableStatementContext ctx) {
        return visit(ctx.variableStatement());
    }

    @Override
    public AstNode visitStatementFunctionDeclaration(StatementFunctionDeclarationContext ctx) {
        return visit(ctx.functionDeclaration());
    }

    @Override
    public AstNode visitStatementClassDeclaration(StatementClassDeclarationContext ctx) {
        return visit(ctx.classDeclaration());
    }

    @Override
    public AstNode visitStatementIfStatement(StatementIfStatementContext ctx) {
        return visit(ctx.ifStatement());
    }

    @Override
    public AstNode visitStatementWhileStatement(StatementWhileStatementContext ctx) {
        return visit(ctx.whileStatement());
    }

    @Override
    public AstNode visitStatementDoWhileStatement(StatementDoWhileStatementContext ctx) {
        return visit(ctx.doWhileStatement());
    }

    @Override
    public AstNode visitStatementForStatement(StatementForStatementContext ctx) {
        return visit(ctx.forStatement());
    }

    @Override
    public AstNode visitStatementSwitchStatement(StatementSwitchStatementContext ctx) {
        return visit(ctx.switchStatement());
    }

    @Override
    public AstNode visitStatementBreakStatement(StatementBreakStatementContext ctx) {
        return visit(ctx.breakStatement());
    }

    @Override
    public AstNode visitStatementContinueStatement(StatementContinueStatementContext ctx) {
        return visit(ctx.continueStatement());
    }

    @Override
    public AstNode visitStatementReturnStatement(StatementReturnStatementContext ctx) {
        return visit(ctx.returnStatement());
    }

    @Override
    public AstNode visitStatementThrowStatement(StatementThrowStatementContext ctx) {
        return visit(ctx.throwStatement());
    }

    @Override
    public AstNode visitStatementTryStatement(StatementTryStatementContext ctx) {
        return visit(ctx.tryStatement());
    }

    @Override
    public AstNode visitStatementWithStatement(StatementWithStatementContext ctx) {
        return visit(ctx.withStatement());
    }

    @Override
    public AstNode visitStatementDebuggerStatement(StatementDebuggerStatementContext ctx) {
        return visit(ctx.debuggerStatement());
    }

    @Override
    public AstNode visitStatementLabeledStatement(StatementLabeledStatementContext ctx) {
        return visit(ctx.labeledStatement());
    }

    @Override
    public AstNode visitStatementEmptyStatement(StatementEmptyStatementContext ctx) {
        return visit(ctx.emptyStatement());
    }

    @Override
    public AstNode visitStatementExpressionStatement(StatementExpressionStatementContext ctx) {
        return visit(ctx.expressionStatement());
    }

    @Override
    public AstNode visitBlockRule(BlockRuleContext ctx) {
        return buildBlockStatement(ctx);
    }

    @Override
    public AstNode visitFunctionBodyRule(FunctionBodyRuleContext ctx) {
        return buildFunctionBody(ctx);
    }

    @Override
    public AstNode visitVariableStatementRule(VariableStatementRuleContext ctx) {
        return buildVariableStatement(ctx);
    }

    @Override
    public AstNode visitVariableDeclarationVar(VariableDeclarationVarContext ctx) {
        return buildVariableDeclaration(ctx);
    }

    @Override
    public AstNode visitVariableDeclarationLet(VariableDeclarationLetContext ctx) {
        return buildVariableDeclaration(ctx);
    }

    @Override
    public AstNode visitVariableDeclarationConst(VariableDeclarationConstContext ctx) {
        return buildVariableDeclaration(ctx);
    }

    @Override
    public AstNode visitBindingTargetRule(BindingTargetRuleContext ctx) {
        BindingParts bt = buildBindingParts(ctx); return bt.name() != null ? new Identifier(bt.token(), bt.name()) : bt.pattern();
    }

    @Override
    public AstNode visitLexicalBindingTargetRule(LexicalBindingTargetRuleContext ctx) {
        BindingParts bt = buildLexicalBindingParts(ctx); return bt.name() != null ? new Identifier(bt.token(), bt.name()) : bt.pattern();
    }

    @Override
    public AstNode visitLexicalBindingIdentifierRule(LexicalBindingIdentifierRuleContext ctx) {
        return visit(ctx.nonLetBindingIdentifier());
    }

    @Override
    public AstNode visitBindingPatternArrayBindingPattern(BindingPatternArrayBindingPatternContext ctx) {
        return visit(ctx.arrayBindingPattern());
    }

    @Override
    public AstNode visitBindingPatternObjectBindingPattern(BindingPatternObjectBindingPatternContext ctx) {
        return visit(ctx.objectBindingPattern());
    }

    @Override
    public AstNode visitArrayBindingPatternRule(ArrayBindingPatternRuleContext ctx) {
        return buildArrayPattern(ctx);
    }

    @Override
    public AstNode visitObjectBindingPatternRule(ObjectBindingPatternRuleContext ctx) {
        return buildObjectPattern(ctx);
    }

    @Override
    public AstNode visitBindingElementBindingTarget(BindingElementBindingTargetContext ctx) {
        return visit(ctx.bindingTarget());
    }

    @Override
    public AstNode visitBindingElementEllipsis(BindingElementEllipsisContext ctx) {
        return buildBindingElement(ctx);
    }

    @Override
    public AstNode visitBindingPropertyPropertyName(BindingPropertyPropertyNameContext ctx) {
        return buildBindingProperty(ctx);
    }

    @Override
    public AstNode visitBindingPropertyBindingIdentifier(BindingPropertyBindingIdentifierContext ctx) {
        return buildBindingProperty(ctx);
    }

    @Override
    public AstNode visitBindingPropertyEllipsis(BindingPropertyEllipsisContext ctx) {
        return buildBindingProperty(ctx);
    }

    @Override
    public AstNode visitLexicalBindingPatternLexicalArrayBindingPattern(LexicalBindingPatternLexicalArrayBindingPatternContext ctx) {
        return visit(ctx.lexicalArrayBindingPattern());
    }

    @Override
    public AstNode visitLexicalBindingPatternLexicalObjectBindingPattern(LexicalBindingPatternLexicalObjectBindingPatternContext ctx) {
        return visit(ctx.lexicalObjectBindingPattern());
    }

    @Override
    public AstNode visitLexicalArrayBindingPatternRule(LexicalArrayBindingPatternRuleContext ctx) {
        return buildLexicalArrayPattern(ctx);
    }

    @Override
    public AstNode visitLexicalObjectBindingPatternRule(LexicalObjectBindingPatternRuleContext ctx) {
        return buildLexicalObjectPattern(ctx);
    }

    @Override
    public AstNode visitLexicalBindingElementLexicalBindingTarget(LexicalBindingElementLexicalBindingTargetContext ctx) {
        return visit(ctx.lexicalBindingTarget());
    }

    @Override
    public AstNode visitLexicalBindingElementEllipsis(LexicalBindingElementEllipsisContext ctx) {
        return buildLexicalBindingElement(ctx);
    }

    @Override
    public AstNode visitLexicalBindingPropertyPropertyName(LexicalBindingPropertyPropertyNameContext ctx) {
        return buildLexicalBindingProperty(ctx);
    }

    @Override
    public AstNode visitLexicalBindingPropertyLexicalBindingIdentifier(LexicalBindingPropertyLexicalBindingIdentifierContext ctx) {
        return buildLexicalBindingProperty(ctx);
    }

    @Override
    public AstNode visitLexicalBindingPropertyEllipsis(LexicalBindingPropertyEllipsisContext ctx) {
        return buildLexicalBindingProperty(ctx);
    }

    @Override
    public AstNode visitEmptyStatementRule(EmptyStatementRuleContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitLabeledStatementRule(LabeledStatementRuleContext ctx) {
        return buildLabeledStatement(ctx);
    }

    @Override
    public AstNode visitExpressionStatementRule(ExpressionStatementRuleContext ctx) {
        return buildExpressionStatement(ctx);
    }

    @Override
    public AstNode visitIfStatementRule(IfStatementRuleContext ctx) {
        return buildIfStatement(ctx);
    }

    @Override
    public AstNode visitWhileStatementRule(WhileStatementRuleContext ctx) {
        return buildWhileStatement(ctx);
    }

    @Override
    public AstNode visitDoWhileStatementRule(DoWhileStatementRuleContext ctx) {
        return buildDoWhileStatement(ctx);
    }

    @Override
    public AstNode visitForStatementRule(ForStatementRuleContext ctx) {
        return buildForStatement(ctx);
    }

    @Override
    public AstNode visitForControlForInit(ForControlForInitContext ctx) {
        return null; // sub-clause: parent visit method builds the node from this context
    }

    @Override
    public AstNode visitForControlForVar(ForControlForVarContext ctx) {
        return null; // sub-clause: parent visit method builds the node from this context
    }

    @Override
    public AstNode visitForControlForVar2(ForControlForVar2Context ctx) {
        return null; // sub-clause: parent visit method builds the node from this context
    }

    @Override
    public AstNode visitForInitVariableDeclaration(ForInitVariableDeclarationContext ctx) {
        return visit(ctx.variableDeclaration());
    }

    @Override
    public AstNode visitForInitExpressionSequence(ForInitExpressionSequenceContext ctx) {
        return visit(ctx.expressionSequence());
    }

    @Override
    public AstNode visitForVarVariableDeclaration(ForVarVariableDeclarationContext ctx) {
        return visit(ctx.variableDeclaration());
    }

    @Override
    public AstNode visitForVarExpression(ForVarExpressionContext ctx) {
        return visit(ctx.expression());
    }

    @Override
    public AstNode visitSwitchStatementRule(SwitchStatementRuleContext ctx) {
        return buildSwitchStatement(ctx);
    }

    @Override
    public AstNode visitCaseClauseRule(CaseClauseRuleContext ctx) {
        return null; // sub-clause: parent visit method builds the node from this context
    }

    @Override
    public AstNode visitBreakStatementRule(BreakStatementRuleContext ctx) {
        return buildBreakStatement(ctx);
    }

    @Override
    public AstNode visitContinueStatementRule(ContinueStatementRuleContext ctx) {
        return buildContinueStatement(ctx);
    }

    @Override
    public AstNode visitReturnStatementRule(ReturnStatementRuleContext ctx) {
        return buildReturnStatement(ctx);
    }

    @Override
    public AstNode visitThrowStatementRule(ThrowStatementRuleContext ctx) {
        return buildThrowStatement(ctx);
    }

    @Override
    public AstNode visitTryStatementRule(TryStatementRuleContext ctx) {
        return buildTryStatement(ctx);
    }

    @Override
    public AstNode visitCatchClauseRule(CatchClauseRuleContext ctx) {
        return null; // sub-clause: parent visit method builds the node from this context
    }

    @Override
    public AstNode visitFinallyClauseRule(FinallyClauseRuleContext ctx) {
        return null; // sub-clause: parent visit method builds the node from this context
    }

    @Override
    public AstNode visitWithStatementRule(WithStatementRuleContext ctx) {
        return buildWithStatement(ctx);
    }

    @Override
    public AstNode visitDebuggerStatementRule(DebuggerStatementRuleContext ctx) {
        return buildDebuggerStatement(ctx);
    }

    @Override
    public AstNode visitFunctionDeclarationRule(FunctionDeclarationRuleContext ctx) {
        return buildFunctionDeclaration(ctx);
    }

    @Override
    public AstNode visitFunctionExpressionRule(FunctionExpressionRuleContext ctx) {
        return buildFunctionExpression(ctx);
    }

    @Override
    public AstNode visitFormalParametersRule(FormalParametersRuleContext ctx) {
        return buildFormalParameters(ctx);
    }

    @Override
    public AstNode visitFormalParameterRule(FormalParameterRuleContext ctx) {
        return visit(ctx.bindingElement());
    }

    @Override
    public AstNode visitArrowBodyFunctionBody(ArrowBodyFunctionBodyContext ctx) {
        return visit(ctx.functionBody());
    }

    @Override
    public AstNode visitArrowBodyExpression(ArrowBodyExpressionContext ctx) {
        return visit(ctx.expression());
    }

    @Override
    public AstNode visitClassDeclarationRule(ClassDeclarationRuleContext ctx) {
        return buildClassDeclaration(ctx);
    }

    @Override
    public AstNode visitClassExpressionRule(ClassExpressionRuleContext ctx) {
        return buildClassExpression(ctx);
    }

    @Override
    public AstNode visitClassTailRule(ClassTailRuleContext ctx) {
        return buildClassBody(ctx);
    }

    @Override
    public AstNode visitClassElementStatic(ClassElementStaticContext ctx) {
        return buildClassElement(ctx);
    }

    @Override
    public AstNode visitClassElementStatic2(ClassElementStatic2Context ctx) {
        return buildClassElement(ctx);
    }

    @Override
    public AstNode visitClassElementSemicolon(ClassElementSemicolonContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitGetterRule(GetterRuleContext ctx) {
        return buildGetter(ctx);
    }

    @Override
    public AstNode visitSetterRule(SetterRuleContext ctx) {
        return buildSetter(ctx);
    }

    @Override
    public AstNode visitMethodDefinitionRule(MethodDefinitionRuleContext ctx) {
        return buildMethodDefinition(ctx);
    }

    @Override
    public AstNode visitImportStatementImport(ImportStatementImportContext ctx) {
        return buildImportStatement(ctx);
    }

    @Override
    public AstNode visitImportStatementImport2(ImportStatementImport2Context ctx) {
        return buildImportStatement(ctx);
    }

    @Override
    public AstNode visitImportClauseIdentifier(ImportClauseIdentifierContext ctx) {
        return buildImportClause(ctx);
    }

    @Override
    public AstNode visitImportClauseImportRest(ImportClauseImportRestContext ctx) {
        return visit(ctx.importRest());
    }

    @Override
    public AstNode visitImportRestMult(ImportRestMultContext ctx) {
        return null; // sub-clause: parent visit method builds the node from this context
    }

    @Override
    public AstNode visitImportRestLbrace(ImportRestLbraceContext ctx) {
        return null; // sub-clause: parent visit method builds the node from this context
    }

    @Override
    public AstNode visitImportSpecifierRule(ImportSpecifierRuleContext ctx) {
        return null; // sub-clause: parent visit method builds the node from this context
    }

    @Override
    public AstNode visitExportStatementExport(ExportStatementExportContext ctx) {
        return buildExportStatement(ctx);
    }

    @Override
    public AstNode visitExportStatementExport2(ExportStatementExport2Context ctx) {
        return buildExportStatement(ctx);
    }

    @Override
    public AstNode visitExportStatementExport3(ExportStatementExport3Context ctx) {
        return buildExportStatement(ctx);
    }

    @Override
    public AstNode visitExportStatementExport4(ExportStatementExport4Context ctx) {
        return buildExportStatement(ctx);
    }

    @Override
    public AstNode visitExportSpecifierRule(ExportSpecifierRuleContext ctx) {
        return buildExportSpecifier(ctx);
    }

    @Override
    public AstNode visitAsWordRule(AsWordRuleContext ctx) {
        return visit(ctx.identifier());
    }

    @Override
    public AstNode visitFromWordRule(FromWordRuleContext ctx) {
        return visit(ctx.identifier());
    }

    @Override
    public AstNode visitExpressionSequenceRule(ExpressionSequenceRuleContext ctx) {
        return buildExpressionSequence(ctx);
    }

    @Override
    public AstNode visitArrowFunctionExpression(ArrowFunctionExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitSingleParamArrowExpression(SingleParamArrowExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitAsyncArrowExpression(AsyncArrowExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitAsyncSingleParamArrowExpression(AsyncSingleParamArrowExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitPrimaryExpression(PrimaryExpressionContext ctx) {
        return visit(ctx.primary());
    }

    @Override
    public AstNode visitMemberExpression(MemberExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitIndexExpression(IndexExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitOptionalMemberExpression(OptionalMemberExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitOptionalIndexExpression(OptionalIndexExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitTaggedTemplateExpression(TaggedTemplateExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitNewTargetExpression(NewTargetExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitNewExpression(NewExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitImportCallExpression(ImportCallExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitCallExpression(CallExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitOptionalCallExpression(OptionalCallExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitPostfixExpression(PostfixExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitUnaryExpression(UnaryExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitUnaryWordExpression(UnaryWordExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitPrefixExpression(PrefixExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitAwaitExpression(AwaitExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitYieldExpression(YieldExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitPowerExpression(PowerExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitMultiplicativeExpression(MultiplicativeExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitAdditiveExpression(AdditiveExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitShiftExpression(ShiftExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitRelationalExpression(RelationalExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitEqualityExpression(EqualityExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitBitAndExpression(BitAndExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitBitXorExpression(BitXorExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitBitOrExpression(BitOrExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitLogicalAndExpression(LogicalAndExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitLogicalOrExpression(LogicalOrExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitTernaryExpression(TernaryExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitAssignmentExpression(AssignmentExpressionContext ctx) {
        return buildExpression(ctx);
    }

    @Override
    public AstNode visitAssignmentOperatorAssign(AssignmentOperatorAssignContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitAssignmentOperatorPlusAssign(AssignmentOperatorPlusAssignContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitAssignmentOperatorMinusAssign(AssignmentOperatorMinusAssignContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitAssignmentOperatorMultAssign(AssignmentOperatorMultAssignContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitAssignmentOperatorDivAssign(AssignmentOperatorDivAssignContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitAssignmentOperatorModAssign(AssignmentOperatorModAssignContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitAssignmentOperatorExpAssign(AssignmentOperatorExpAssignContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitAssignmentOperatorLeftShiftAssign(AssignmentOperatorLeftShiftAssignContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitAssignmentOperatorRightShiftAssign(AssignmentOperatorRightShiftAssignContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitAssignmentOperatorUnsignedShiftAssign(AssignmentOperatorUnsignedShiftAssignContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitAssignmentOperatorBitAndAssign(AssignmentOperatorBitAndAssignContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitAssignmentOperatorBitOrAssign(AssignmentOperatorBitOrAssignContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitAssignmentOperatorBitXorAssign(AssignmentOperatorBitXorAssignContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitAssignmentOperatorAndAssign(AssignmentOperatorAndAssignContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitAssignmentOperatorOrAssign(AssignmentOperatorOrAssignContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitAssignmentOperatorNullishAssign(AssignmentOperatorNullishAssignContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitArgumentsRule(ArgumentsRuleContext ctx) {
        return null; // sub-clause: parent builds arguments list
    }

    @Override
    public AstNode visitArgumentEllipsis(ArgumentEllipsisContext ctx) {
        return buildArgument(ctx);
    }

    @Override
    public AstNode visitArgumentExpression(ArgumentExpressionContext ctx) {
        return visit(ctx.expression());
    }

    @Override
    public AstNode visitPrimaryThis(PrimaryThisContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitPrimarySuper(PrimarySuperContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitPrimaryImport(PrimaryImportContext ctx) {
        return buildPrimary(ctx);
    }

    @Override
    public AstNode visitPrimaryLiteral(PrimaryLiteralContext ctx) {
        return visit(ctx.literal());
    }

    @Override
    public AstNode visitPrimaryTemplateLiteral(PrimaryTemplateLiteralContext ctx) {
        return visit(ctx.templateLiteral());
    }

    @Override
    public AstNode visitPrimaryArrayLiteral(PrimaryArrayLiteralContext ctx) {
        return visit(ctx.arrayLiteral());
    }

    @Override
    public AstNode visitPrimaryObjectLiteral(PrimaryObjectLiteralContext ctx) {
        return visit(ctx.objectLiteral());
    }

    @Override
    public AstNode visitPrimaryFunctionExpression(PrimaryFunctionExpressionContext ctx) {
        return visit(ctx.functionExpression());
    }

    @Override
    public AstNode visitPrimaryClassExpression(PrimaryClassExpressionContext ctx) {
        return visit(ctx.classExpression());
    }

    @Override
    public AstNode visitPrimaryIdentifier(PrimaryIdentifierContext ctx) {
        return visit(ctx.identifier());
    }

    @Override
    public AstNode visitPrimaryLparen(PrimaryLparenContext ctx) {
        return buildPrimary(ctx);
    }

    @Override
    public AstNode visitLiteralNumericLiteral(LiteralNumericLiteralContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitLiteralStringLiteral(LiteralStringLiteralContext ctx) {
        return buildStringLiteral(ctx);
    }

    @Override
    public AstNode visitLiteralRegexLiteral(LiteralRegexLiteralContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitLiteralTrue(LiteralTrueContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitLiteralFalse(LiteralFalseContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitLiteralNull(LiteralNullContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitNumericLiteralInteger(NumericLiteralIntegerContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitNumericLiteralFloat(NumericLiteralFloatContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitNumericLiteralHexNumber(NumericLiteralHexNumberContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitNumericLiteralOctalNumber(NumericLiteralOctalNumberContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitNumericLiteralBinaryNumber(NumericLiteralBinaryNumberContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitNumericLiteralBigint(NumericLiteralBigintContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitStringLiteralDqString(StringLiteralDqStringContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitStringLiteralSqString(StringLiteralSqStringContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitTemplateLiteralRule(TemplateLiteralRuleContext ctx) {
        return buildTemplateLiteral(ctx);
    }

    @Override
    public AstNode visitTemplatePartTemplateText(TemplatePartTemplateTextContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitTemplatePartTemplateExprStart(TemplatePartTemplateExprStartContext ctx) {
        return buildTemplatePart(ctx);
    }

    @Override
    public AstNode visitArrayLiteralLbracket(ArrayLiteralLbracketContext ctx) {
        return buildArrayExpression(ctx);
    }

    @Override
    public AstNode visitArrayLiteralLbracket2(ArrayLiteralLbracket2Context ctx) {
        return buildArrayExpression(ctx);
    }

    @Override
    public AstNode visitArrayElementEllipsis(ArrayElementEllipsisContext ctx) {
        return buildArrayElement(ctx);
    }

    @Override
    public AstNode visitArrayElementLet(ArrayElementLetContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitArrayElementExpression(ArrayElementExpressionContext ctx) {
        return visit(ctx.expression());
    }

    @Override
    public AstNode visitArrayElementEmpty(ArrayElementEmptyContext ctx) {
        return null; // empty alternative, not a node
    }

    @Override
    public AstNode visitObjectLiteralRule(ObjectLiteralRuleContext ctx) {
        return buildObjectExpression(ctx);
    }

    @Override
    public AstNode visitPropertyAssignmentPropertyName(PropertyAssignmentPropertyNameContext ctx) {
        return buildPropertyAssignment(ctx);
    }

    @Override
    public AstNode visitPropertyAssignmentGetter(PropertyAssignmentGetterContext ctx) {
        return visit(ctx.getter());
    }

    @Override
    public AstNode visitPropertyAssignmentSetter(PropertyAssignmentSetterContext ctx) {
        return visit(ctx.setter());
    }

    @Override
    public AstNode visitPropertyAssignmentMethodDefinition(PropertyAssignmentMethodDefinitionContext ctx) {
        return visit(ctx.methodDefinition());
    }

    @Override
    public AstNode visitPropertyAssignmentEllipsis(PropertyAssignmentEllipsisContext ctx) {
        return buildPropertyAssignment(ctx);
    }

    @Override
    public AstNode visitPropertyAssignmentIdentifier(PropertyAssignmentIdentifierContext ctx) {
        return buildPropertyAssignment(ctx);
    }

    @Override
    public AstNode visitPropertyNameIdentifierName(PropertyNameIdentifierNameContext ctx) {
        return visit(ctx.identifierName());
    }

    @Override
    public AstNode visitPropertyNameStringLiteral(PropertyNameStringLiteralContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitPropertyNameNumericLiteral(PropertyNameNumericLiteralContext ctx) {
        return new Literal(ctx.getStart(), ctx.getText(), ctx.getText());
    }

    @Override
    public AstNode visitPropertyNameLbracket(PropertyNameLbracketContext ctx) {
        return buildPropertyName(ctx);
    }

    @Override
    public AstNode visitIdentifierRule(IdentifierRuleContext ctx) {
        return visit(ctx.nonLetBindingIdentifier());
    }

    @Override
    public AstNode visitNonLetBindingIdentifierIdentifier(NonLetBindingIdentifierIdentifierContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitNonLetBindingIdentifierOf(NonLetBindingIdentifierOfContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitNonLetBindingIdentifierAsync(NonLetBindingIdentifierAsyncContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitNonLetBindingIdentifierStatic(NonLetBindingIdentifierStaticContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitNonLetBindingIdentifierYield(NonLetBindingIdentifierYieldContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitNonLetBindingIdentifierAwait(NonLetBindingIdentifierAwaitContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitBindingIdentifierNonLetBindingIdentifier(BindingIdentifierNonLetBindingIdentifierContext ctx) {
        return visit(ctx.nonLetBindingIdentifier());
    }

    @Override
    public AstNode visitBindingIdentifierLet(BindingIdentifierLetContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameIdentifier(IdentifierNameIdentifierContext ctx) {
        return visit(ctx.identifier());
    }

    @Override
    public AstNode visitIdentifierNameBreak(IdentifierNameBreakContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameCase(IdentifierNameCaseContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameCatch(IdentifierNameCatchContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameClass(IdentifierNameClassContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameConst(IdentifierNameConstContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameContinue(IdentifierNameContinueContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameDebugger(IdentifierNameDebuggerContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameDefault(IdentifierNameDefaultContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameDelete(IdentifierNameDeleteContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameDo(IdentifierNameDoContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameElse(IdentifierNameElseContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameExport(IdentifierNameExportContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameExtends(IdentifierNameExtendsContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameFinally(IdentifierNameFinallyContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameFor(IdentifierNameForContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameFunction(IdentifierNameFunctionContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameIf(IdentifierNameIfContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameImport(IdentifierNameImportContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameIn(IdentifierNameInContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameInstanceof(IdentifierNameInstanceofContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameNew(IdentifierNameNewContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameReturn(IdentifierNameReturnContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameSuper(IdentifierNameSuperContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameSwitch(IdentifierNameSwitchContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameThis(IdentifierNameThisContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameThrow(IdentifierNameThrowContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameTry(IdentifierNameTryContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameTypeof(IdentifierNameTypeofContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameVar(IdentifierNameVarContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameVoid(IdentifierNameVoidContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameWhile(IdentifierNameWhileContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameWith(IdentifierNameWithContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameLet(IdentifierNameLetContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameYield(IdentifierNameYieldContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameAwait(IdentifierNameAwaitContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameEnum(IdentifierNameEnumContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameTrue(IdentifierNameTrueContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameFalse(IdentifierNameFalseContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitIdentifierNameNull(IdentifierNameNullContext ctx) {
        return new Identifier(ctx.getStart(), ctx.getText());
    }

    @Override
    public AstNode visitEosSemicolon(EosSemicolonContext ctx) {
        return null; // end-of-statement marker, not a node
    }

    @Override
    public AstNode visitEosEmpty(EosEmptyContext ctx) {
        return null; // empty alternative, not a node
    }

    private static AstNode idOf(BindingParts bt) { return bt == null ? null : bt.name() != null ? new Identifier(bt.token(), bt.name()) : bt.pattern(); }

    private static List<Expression> expressionsOf(Expression e) { return e instanceof SequenceExpression se ? se.getExpressions() : List.of(e); }

    private record BindingParts(Token token, String name, AstNode pattern, AstNode init) {}

    private static boolean isLogicalOperator(String op) {
        return op.equals("&&") || op.equals("||") || op.equals("??");
    }

    private static List<AstNode> paramsOf(FormalParameters params) {
        if (params == null) return List.of();
        List<AstNode> result = new ArrayList<>();
        for (AstNode p : params.getParameters()) result.add(unwrapParam(p));
        return result;
    }

    private static AstNode unwrapParam(AstNode p) {
        if (p instanceof FormalParameter fp) return unwrapParam(fp.getBindingElement());
        if (p instanceof BindingElement be) {
            AstNode inner = be.getTarget() != null ? be.getTarget() : be.getPattern() != null ? be.getPattern() : be.getIdentifierName() != null ? new Identifier(be.getToken(), be.getIdentifierName()) : null;
            if (be.isRest()) return new RestElement(be.getToken(), inner);
            if (be.getInit() != null) return new AssignmentPattern(be.getToken(), inner, be.getInit());
            if (inner instanceof AssignmentExpression ae && ae.getOperator().equals("=")) return new AssignmentPattern(ae.getToken(), ae.getLeft(), ae.getRight());
            return inner;
        }
        return p;
    }
}
