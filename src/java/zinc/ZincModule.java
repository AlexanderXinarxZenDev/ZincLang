package zinc;

import java.util.HashMap;
import java.util.Map;

public class ZincModule {
    public final String name;
    private final Map<String, Object> exports = new HashMap<>();

    public ZincModule(String name) { this.name = name; }
    public void define(String name, Object value) { exports.put(name, value); }
    public Object get(Token name) {
        if (!exports.containsKey(name.lexeme))
            throw new RuntimeError(name, "Undefined export '" + name.lexeme + "' in module '" + this.name + "'.");
        return exports.get(name.lexeme);
    }
}