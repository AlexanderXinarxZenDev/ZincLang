/*
 * Decompiled with CFR 0.152.
 */
package zinc;

import java.util.HashMap;
import java.util.Map;
import zinc.RuntimeError;
import zinc.Token;
import zinc.ZincClass;
import zinc.ZincFunction;

public class ZincInstance {
    private final ZincClass klass;
    private final Map<String, Object> fields = new HashMap<String, Object>();

    public ZincInstance(ZincClass zincClass) {
        this.klass = zincClass;
    }

    public Object get(Token token) {
        if (this.fields.containsKey(token.lexeme)) {
            return this.fields.get(token.lexeme);
        }
        ZincFunction zincFunction = this.klass.findMethod(token.lexeme);
        if (zincFunction != null) {
            return zincFunction;
        }
        throw new RuntimeError(token, "Undefined property '" + token.lexeme + "'.");
    }

    public void set(Token token, Object object) {
        this.fields.put(token.lexeme, object);
    }

    public String toString() {
        return this.klass.name + " instance";
    }
}
