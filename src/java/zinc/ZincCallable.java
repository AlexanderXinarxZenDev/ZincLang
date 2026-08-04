/*
 * Decompiled with CFR 0.152.
 */
package zinc;

import java.util.List;
import zinc.Interpreter;

public interface ZincCallable {
    public int arity();

    public Object call(Interpreter var1, List<Object> var2);
}
