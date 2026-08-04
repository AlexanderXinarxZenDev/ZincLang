package zinc;

import java.lang.reflect.Constructor;

public class JavaClass implements ZincCallable {
    private final Class<?> klass;
    public JavaClass(Class<?> klass) { this.klass = klass; }
    @Override public int arity() { return -1; }
    @Override public Object call(Interpreter interpreter, java.util.List<Object> arguments) {
        for (Constructor<?> ctor : klass.getConstructors()) {
            if (ctor.getParameterCount() == arguments.size()) {
                try {
                    return new JavaInstance(ctor.newInstance(arguments.toArray()));
                } catch (Exception e) {
                    throw new RuntimeError(null, "Java instantiation error: " + e.getMessage());
                }
            }
        }
        throw new RuntimeError(null, "No matching constructor for " + klass.getName());
    }
}