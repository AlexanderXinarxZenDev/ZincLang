/*
 * Decompiled with CFR 0.152.
 */
package zinc;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import zinc.Interpreter;
import zinc.Parser;
import zinc.RuntimeError;
import zinc.Scanner;
import zinc.Stmt;
import zinc.Token;
import zinc.TokenType;

public class ZincLang {
    static boolean hadError = false;
    static boolean hadRuntimeError = false;
    private static final Interpreter interpreter = new Interpreter();
    public static final String VERSION = "1.4.5";
    public static final String CODENAME = "Grumpo";

    public static void main(String[] stringArray) throws IOException {
        if (stringArray.length > 1) {
            System.out.println("Usage: zinc [script]");
            System.exit(64);
        } else if (stringArray.length == 1) {
            ZincLang.runFile(stringArray[0]);
        } else {
            ZincLang.runPrompt();
        }
    }

    private static void runFile(String string) throws IOException {
        byte[] byArray = Files.readAllBytes(Paths.get(string, new String[0]));
        ZincLang.run(new String(byArray, Charset.defaultCharset()));
        if (hadError) {
            System.exit(65);
        }
        if (hadRuntimeError) {
            System.exit(70);
        }
    }

    private static void runPrompt() throws IOException {
        InputStreamReader inputStreamReader = new InputStreamReader(System.in);
        BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
        System.out.println("ZincLang v" + VERSION + " [" + CODENAME + "]");
        while (true) {
            System.out.print("Zinc > ");
            String string = bufferedReader.readLine();
            if (string == null) break;
            ZincLang.run(string);
            hadError = false;
        }
    }

    private static void run(String string) {
        Scanner scanner = new Scanner(string);
        List<Token> list = scanner.scanTokens();
        Parser parser = new Parser(list);
        List<Stmt> list2 = parser.parse();
        if (hadError) {
            return;
        }
        interpreter.interpret(list2);
    }

    static void error(int n, String string) {
        ZincLang.report(n, "", string);
    }

    static void error(Token token, String string) {
        if (token.type == TokenType.EOF) {
            ZincLang.report(token.line, " at end", string);
        } else {
            ZincLang.report(token.line, " at '" + token.lexeme + "'", string);
        }
    }

    static void runtimeError(RuntimeError runtimeError) {
        System.err.println(runtimeError.getMessage() + "\n[line " + runtimeError.token.line + "]");
        hadRuntimeError = true;
    }

    private static void report(int n, String string, String string2) {
        System.err.println("[line " + n + "] Error" + string + ": " + string2);
        hadError = true;
    }
}
