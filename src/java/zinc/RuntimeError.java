/*
 * Decompiled with CFR 0.152.
 */
package zinc;

import zinc.Token;

public class RuntimeError
extends RuntimeException {
    public final Token token;

    public RuntimeError(Token token, String string) {
        super(string);
        this.token = token;
    }
}
