package zinc;

import java.lang.reflect.Method;
import java.util.List;

public class JavaMethod implements ZincCallable {
    private final Object receiver;
    private final Method method;
    public JavaMethod(Object receiver, Method method) { this.receiver = receiver; this.method = method; }
    @Override public int arity() { return method.getParameterCount(); }
    @Override public Object call(Interpreter interpreter, List<Object> arguments) {
        try {
            return method.invoke(receiver, arguments.toArray());
        } catch (Exception e) {
            throw new RuntimeError(null, "Java method error: " + e.getMessage());
        }
    }
}