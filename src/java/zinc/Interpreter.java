/*
 * Decompiled with CFR 0.152.
 */
package zinc;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import zinc.Environment;
import zinc.Expr;
import zinc.RuntimeError;
import zinc.Stmt;
import zinc.Token;
import zinc.TokenType;
import zinc.ZincCallable;
import zinc.ZincClass;
import zinc.ZincFunction;
import zinc.ZincLang;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;


public class Interpreter
implements Expr.Visitor<Object>,
Stmt.Visitor<Void> {
    public final Environment globals;
    private Environment environment;
    private final Map<String, ZincFunction> functions;
    private final Map<String, ZincClass> classes;
    private boolean breakFlag;
    private boolean continueFlag;
    private final Map<String, ZincModule> modules = new HashMap<>();
    private ZincModule currentModule = null;

    public Interpreter() {
        this.environment = this.globals = new Environment();
        this.functions = new HashMap<String, ZincFunction>();
        this.classes = new HashMap<String, ZincClass>();
        this.breakFlag = false;
        this.continueFlag = false;
        this.globals.define("Print", new PrintFunction());
        this.globals.define("Input", new InputFunction());
    }

    void interpret(List<Stmt> list) {
        try {
            for (Stmt stmt : list) {
                this.execute(stmt);
                if (!this.breakFlag && !this.continueFlag) continue;
                break;
            }
        }
        catch (RuntimeError runtimeError) {
            ZincLang.runtimeError(runtimeError);
        }
    }
    private Path findModuleFile(String fileName) {
        // Look in current directory first
        Path p = Paths.get(fileName);
        if (Files.exists(p)) return p;
        // Then look in ./lib/
        p = Paths.get("lib", fileName);
        if (Files.exists(p)) return p;
        // Then check ZINC_PATH environment variable
        String pathEnv = System.getenv("ZINC_PATH");
        if (pathEnv != null) {
            for (String dir : pathEnv.split(File.pathSeparator)) {
                p = Paths.get(dir, fileName);
                if (Files.exists(p)) return p;
            }
        }
        return null;
    }
    private void execute(Stmt stmt) {
        stmt.accept(this);
    }

    private Object evaluate(Expr expr) {
        return expr.accept(this);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void executeBlock(List<Stmt> list, Environment environment) {
        Environment environment2 = this.environment;
        try {
            this.environment = environment;
            for (Stmt stmt : list) {
                this.execute(stmt);
                if (!this.breakFlag) {
                    if (!this.continueFlag) continue;
                }
                break;
            }
        }
        finally {
            this.environment = environment2;
        }
    }

    @Override
    public Object visitLiteralExpr(Expr.Literal literal) {
        return literal.value;
    }

    @Override
    public Object visitGroupingExpr(Expr.Grouping grouping) {
        return this.evaluate(grouping.expression);
    }

    @Override
    public Object visitUnaryExpr(Expr.Unary unary) {
        Object object = this.evaluate(unary.right);
        switch (unary.operator.type) {
            case MINUS: {
                this.checkNumberOperand(unary.operator, object);
                return -((Double)object).doubleValue();
            }
            case BANG: {
                return !this.isTruthy(object);
            }
        }
        return null;
    }
    @Override
    public Object visitBinaryExpr(Expr.Binary binary) {
        Object object = this.evaluate(binary.left);
        Object object2 = this.evaluate(binary.right);
        switch (binary.operator.type) {
            case PLUS: {
                if (object instanceof Double && object2 instanceof Double) {
                    return (Double)object + (Double)object2;
                }
                if (object instanceof String && object2 instanceof String) {
                    return (String)object + (String)object2;
                }
                throw new RuntimeError(binary.operator, "Operands must be two numbers or two strings.");
            }
            case MINUS: {
                this.checkNumberOperands(binary.operator, object, object2);
                return (Double)object - (Double)object2;
            }
            case SLASH: {
                this.checkNumberOperands(binary.operator, object, object2);
                return (Double)object / (Double)object2;
            }
            case STAR: {
                this.checkNumberOperands(binary.operator, object, object2);
                return (Double)object * (Double)object2;
            }
            case GREATER: {
                this.checkNumberOperands(binary.operator, object, object2);
                return (Double)object > (Double)object2;
            }
            case GREATER_EQUAL: {
                this.checkNumberOperands(binary.operator, object, object2);
                return (Double)object >= (Double)object2;
            }
            case LESS: {
                this.checkNumberOperands(binary.operator, object, object2);
                return (Double)object < (Double)object2;
            }
            case LESS_EQUAL: {
                this.checkNumberOperands(binary.operator, object, object2);
                return (Double)object <= (Double)object2;
            }
            case BANG_EQUAL: {
                return !this.isEqual(object, object2);
            }
            case EQUAL_EQUAL: {
                return this.isEqual(object, object2);
            }
            case AND: {
                if (!this.isTruthy(object)) {
                    return object;
                }
                return this.evaluate(binary.right);
            }
            case OR: {
                if (this.isTruthy(object)) {
                    return object;
                }
                return this.evaluate(binary.right);
            }
        }
        return null;
    }

    @Override
    public Object visitVariableExpr(Expr.Variable variable) {
        return this.environment.get(variable.name);
    }

    @Override
    public Object visitAssignExpr(Expr.Assign assign) {
        Object object = this.evaluate(assign.value);
        this.environment.assign(assign.name, object);
        return object;
    }

    @Override
    public Object visitLogicalExpr(Expr.Logical logical) {
        Object object = this.evaluate(logical.left);
        if (logical.operator.type == TokenType.OR ? this.isTruthy(object) : !this.isTruthy(object)) {
            return object;
        }
        return this.evaluate(logical.right);
    }

    @Override
    public Object visitCallExpr(Expr.Call call) {
        Object object = this.evaluate(call.callee);
        ArrayList<Object> arrayList = new ArrayList<Object>();
        for (Expr expr : call.arguments) {
            arrayList.add(this.evaluate(expr));
        }
        if (!(object instanceof ZincCallable)) {
            throw new RuntimeError(call.paren, "Can only call functions and classes.");
        }
        ZincCallable zincCallable = (ZincCallable)object;
        if (arrayList.size() != zincCallable.arity()) {
            throw new RuntimeError(call.paren, "Expected " + zincCallable.arity() + " arguments but got " + arrayList.size() + ".");
        }
        return zincCallable.call(this, arrayList);
    }

    @Override
    public Void visitExpressionStmt(Stmt.Expression expression) {
        this.evaluate(expression.expression);
        return null;
    }

    @Override
    public Void visitPrintStmt(Stmt.Print print) {
        Object object = this.evaluate(print.expression);
        System.out.println(Interpreter.stringify(object));
        return null;
    }

    @Override
    public Void visitInputStmt(Stmt.Input input) {
        System.out.print(Interpreter.stringify(this.evaluate(input.prompt)));
        Scanner scanner = new Scanner(System.in);
        String string = scanner.nextLine();
        this.environment.define(input.variable.lexeme, string);
        return null;
    }

    @Override
    public Void visitVarStmt(Stmt.Var var) {
        Object object = null;
        if (var.initializer != null) {
            object = this.evaluate(var.initializer);
        }
        this.environment.define(var.name.lexeme, object);
        return null;
    }

    @Override
    public Void visitBlockStmt(Stmt.Block block) {
        this.executeBlock(block.statements, new Environment(this.environment));
        return null;
    }

    @Override
    public Void visitIfStmt(Stmt.If if_) {
        if (this.isTruthy(this.evaluate(if_.condition))) {
            this.execute(if_.thenBranch);
        } else if (if_.elseBranch != null) {
            this.execute(if_.elseBranch);
        }
        return null;
    }

    @Override
    public Void visitWhileStmt(Stmt.While while_) {
        try {
            while (this.isTruthy(this.evaluate(while_.condition))) {
                this.execute(while_.body);
                if (this.breakFlag) {
                    this.breakFlag = false;
                    break;
                }
                if (!this.continueFlag) continue;
                this.continueFlag = false;
            }
        }
        finally {
            this.breakFlag = false;
            this.continueFlag = false;
        }
        return null;
    }

    @Override
    public Void visitBreakStmt(Stmt.Break break_) {
        this.breakFlag = true;
        return null;
    }

    @Override
    public Void visitContinueStmt(Stmt.Continue continue_) {
        this.continueFlag = true;
        return null;
    }

    @Override
    public Void visitForStmt(Stmt.For for_) {
        Environment environment = this.environment;
        try {
            if (for_.initializer != null) {
                this.execute(for_.initializer);
            }
            while (this.isTruthy(this.evaluate(for_.condition))) {
                this.execute(for_.body);
                if (this.breakFlag) {
                    this.breakFlag = false;
                    break;
                }
                if (this.continueFlag) {
                    this.continueFlag = false;
                }
                if (for_.increment == null) continue;
                this.evaluate(for_.increment);
            }
        }
        finally {
            this.environment = environment;
            this.breakFlag = false;
            this.continueFlag = false;
        }
        return null;
    }

    @Override
    public Void visitFunctionStmt(Stmt.Function function) {
        ZincFunction zincFunction = new ZincFunction(function, this.environment);
        this.functions.put(function.name.lexeme, zincFunction);
        this.environment.define(function.name.lexeme, zincFunction);
        return null;
    }

    @Override
    public Void visitReturnStmt(Stmt.Return return_) {
        Object object = null;
        if (return_.value != null) {
            object = this.evaluate(return_.value);
        }
        throw new ReturnException(object);
    }

    @Override
    public Void visitClassStmt(Stmt.Class stmt) {
        ZincClass superclass = null;
        if (stmt.superclass != null) {
            Object sc = environment.get(stmt.superclass);
            if (!(sc instanceof ZincClass))
                throw new RuntimeError(stmt.superclass, "Superclass must be a class.");
            superclass = (ZincClass) sc;
        }
        environment.define(stmt.name.lexeme, null);
        Map<String, ZincFunction> methods = new HashMap<>();
        for (Stmt.Function method : stmt.methods) {
            ZincFunction function = new ZincFunction(method, environment);
            methods.put(method.name.lexeme, function);
        }
        ZincClass klass = new ZincClass(stmt.name.lexeme, superclass, methods);
        environment.assign(stmt.name, klass);
        return null;
    }
    @Override
    public Object visitGetExpr(Expr.Get expr) {
        Object obj = evaluate(expr.object);
        if (obj instanceof ZincModule) return ((ZincModule) obj).get(expr.name);
        if (obj instanceof ZincInstance) return ((ZincInstance) obj).get(expr.name);
        if (obj instanceof JavaInstance) return ((JavaInstance) obj).get(expr.name);
        throw new RuntimeError(expr.name, "Only modules and instances have properties.");
    }

    @Override
    public Object visitSetExpr(Expr.Set expr) {
        Object obj = evaluate(expr.object);
        if (!(obj instanceof ZincInstance))
            throw new RuntimeError(expr.name, "Only instances have fields.");
        Object value = evaluate(expr.value);
        ((ZincInstance) obj).set(expr.name, value);
        return value;
    }

    @Override
    public Void visitImportStmt(Stmt.Import stmt) {
        // Build the full dotted name from the path components (e.g., ["java", "util", "ArrayList"])
        String fullName = String.join(".", stmt.path);
        // Alias: either user‑specified or the last component
        String alias = (stmt.alias != null) ? stmt.alias.lexeme : stmt.path.get(stmt.path.size() - 1);

        // 1. If the full name contains a dot → treat it as a Java class import
        if (fullName.contains(".")) {
            try {
                Class<?> klass = Class.forName(fullName);
                environment.define(alias, new JavaClass(klass));
                return null;
            } catch (ClassNotFoundException e) {
                throw new RuntimeError(stmt.alias != null ? stmt.alias : new Token(TokenType.IDENTIFIER, fullName, null, 0),
                                    "Java class not found: " + fullName);
            }
        }

        // 2. Otherwise, it's a single‑identifier Zinc module (e.g., "math")
        String moduleName = stmt.path.get(0);
        if (modules.containsKey(moduleName)) {
            environment.define(alias, modules.get(moduleName));
            return null;
        }

        // Locate the .zc file
        Path modulePath = findModuleFile(moduleName + ".zc");
        if (modulePath == null)
            throw new RuntimeError(stmt.alias != null ? stmt.alias : new Token(TokenType.IDENTIFIER, moduleName, null, 0),
                                "Module not found: " + moduleName);

        // Read, parse, and execute the module source in a fresh environment
        String source;
        try {
            source = Files.readString(modulePath, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeError(null, "Cannot read module file: " + modulePath);
        }
        zinc.Scanner scanner = new zinc.Scanner(source);
        List<Token> tokens = scanner.scanTokens();
        Parser parser = new Parser(tokens);
        List<Stmt> statements = parser.parse();

        Environment moduleEnv = new Environment(globals);
        ZincModule module = new ZincModule(moduleName);
        ZincModule previous = currentModule;
        currentModule = module;
        executeBlock(statements, moduleEnv);
        currentModule = previous;

        modules.put(moduleName, module);
        environment.define(alias, module);
        return null;
    }
    @Override
    public Void visitExportStmt(Stmt.Export stmt) {
        if (currentModule == null)
            throw new RuntimeError(stmt.name, "Export outside a module.");
        Object value = environment.get(stmt.name);
        currentModule.define(stmt.name.lexeme, value);
        if (stmt.alias != null)
            currentModule.define(stmt.alias.lexeme, value);
        return null;
    }

    private boolean isTruthy(Object object) {
        if (object == null) {
            return false;
        }
        if (object instanceof Boolean) {
            return (Boolean)object;
        }
        return true;
    }

    private boolean isEqual(Object object, Object object2) {
        if (object == null && object2 == null) {
            return true;
        }
        if (object == null) {
            return false;
        }
        return object.equals(object2);
    }

    private void checkNumberOperand(Token token, Object object) {
        if (object instanceof Double) {
            return;
        }
        throw new RuntimeError(token, "Operand must be a number.");
    }

    private void checkNumberOperands(Token token, Object object, Object object2) {
        if (object instanceof Double && object2 instanceof Double) {
            return;
        }
        throw new RuntimeError(token, "Operands must be numbers.");
    }

    private static String stringify(Object object) {
        if (object == null) {
            return "null";
        }
        if (object instanceof Double) {
            String string = object.toString();
            if (string.endsWith(".0")) {
                string = string.substring(0, string.length() - 2);
            }
            return string;
        }
        return object.toString();
    }

    private static class PrintFunction
    implements ZincCallable {
        private PrintFunction() {
        }

        @Override
        public int arity() {
            return 1;
        }

        @Override
        public Object call(Interpreter interpreter, List<Object> list) {
            System.out.println(Interpreter.stringify(list.get(0)));
            return null;
        }

        public String toString() {
            return "<native fn>";
        }
    }

    private static class InputFunction
    implements ZincCallable {
        private InputFunction() {
        }

        @Override
        public int arity() {
            return 1;
        }

        @Override
        public Object call(Interpreter interpreter, List<Object> list) {
            System.out.print(Interpreter.stringify(list.get(0)));
            Scanner scanner = new Scanner(System.in);
            return scanner.nextLine();
        }

        public String toString() {
            return "<native fn>";
        }
    }

    static class ReturnException
    extends RuntimeException {
        final Object value;

        ReturnException(Object object) {
            super(null, null, false, false);
            this.value = object;
        }
    }
}
