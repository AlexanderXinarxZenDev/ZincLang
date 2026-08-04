package zinc;

import java.lang.reflect.Method;

public class JavaInstance {
    private final Object obj;
    public JavaInstance(Object obj) { this.obj = obj; }
    public Object get(Token name) {
        try {
            Method method = obj.getClass().getMethod(name.lexeme);
            return new JavaMethod(obj, method);
        } catch (NoSuchMethodException e) {
            throw new RuntimeError(name, "No such method: " + name.lexeme);
        }
    }
}