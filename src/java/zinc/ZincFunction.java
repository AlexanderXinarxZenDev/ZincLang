/*
 * Decompiled with CFR 0.152.
 */
package zinc;

import java.util.List;
import zinc.Environment;
import zinc.Interpreter;
import zinc.Stmt;
import zinc.ZincCallable;

public class ZincFunction
implements ZincCallable {
    private final Stmt.Function declaration;
    private final Environment closure;

    public ZincFunction(Stmt.Function function, Environment environment) {
        this.declaration = function;
        this.closure = environment;
    }

    @Override
    public int arity() {
        return this.declaration.params.size();
    }

    @Override
    public Object call(Interpreter interpreter, List<Object> list) {
        Environment environment = new Environment(this.closure);
        for (int i = 0; i < this.declaration.params.size(); ++i) {
            environment.define(this.declaration.params.get((int)i).lexeme, list.get(i));
        }
        try {
            interpreter.executeBlock(this.declaration.body, environment);
        }
        catch (Interpreter.ReturnException returnException) {
            return returnException.value;
        }
        return null;
    }

    public String toString() {
        return "<fn " + this.declaration.name.lexeme + ">";
    }
}
