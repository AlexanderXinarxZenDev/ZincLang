/*
 * Decompiled with CFR 0.152.
 */
package zinc;

import java.util.List;
import java.util.Map;
import zinc.Interpreter;
import zinc.ZincCallable;
import zinc.ZincFunction;
import zinc.ZincInstance;

public class ZincClass
implements ZincCallable {
    public final String name;
    public final ZincClass superclass;
    private final Map<String, ZincFunction> methods;

    public ZincClass(String string, ZincClass zincClass, Map<String, ZincFunction> map) {
        this.name = string;
        this.superclass = zincClass;
        this.methods = map;
    }

    public ZincFunction findMethod(String string) {
        if (this.methods.containsKey(string)) {
            return this.methods.get(string);
        }
        if (this.superclass != null) {
            return this.superclass.findMethod(string);
        }
        return null;
    }

    @Override
    public int arity() {
        ZincFunction zincFunction = this.findMethod("init");
        if (zincFunction == null) {
            return 0;
        }
        return zincFunction.arity();
    }

    @Override
    public Object call(Interpreter interpreter, List<Object> list) {
        ZincInstance zincInstance = new ZincInstance(this);
        ZincFunction zincFunction = this.findMethod("init");
        if (zincFunction != null) {
            zincFunction.call(interpreter, list);
        }
        return zincInstance;
    }

    public String toString() {
        return this.name;
    }
}
