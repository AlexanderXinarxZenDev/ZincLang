/*
 * Decompiled with CFR 0.152.
 */
package zinc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import zinc.Token;
import zinc.TokenType;
import zinc.ZincLang;

public class Scanner {
    private final String source;
    private final List<Token> tokens = new ArrayList<Token>();
    private int start = 0;
    private int current = 0;
    private int line = 1;
    private static final Map<String, TokenType> keywords = new HashMap<String, TokenType>();

    Scanner(String string) {
        this.source = string;
    }

    List<Token> scanTokens() {
        while (!this.isAtEnd()) {
            this.start = this.current;
            this.scanToken();
        }
        this.tokens.add(new Token(TokenType.EOF, "", null, this.line));
        return this.tokens;
    }

    private void scanToken() {
        char c = this.advance();
        switch (c) {
            case '(': {
                this.addToken(TokenType.LEFT_PAREN);
                break;
            }
            case ')': {
                this.addToken(TokenType.RIGHT_PAREN);
                break;
            }
            case '{': {
                this.addToken(TokenType.LEFT_BRACE);
                break;
            }
            case '}': {
                this.addToken(TokenType.RIGHT_BRACE);
                break;
            }
            case ',': {
                this.addToken(TokenType.COMMA);
                break;
            }
            case '.': {
                this.addToken(TokenType.DOT);
                break;
            }
            case '-': {
                this.addToken(TokenType.MINUS);
                break;
            }
            case '+': {
                this.addToken(TokenType.PLUS);
                break;
            }
            case ';': {
                this.addToken(TokenType.SEMICOLON);
                break;
            }
            case '*': {
                this.addToken(TokenType.STAR);
                break;
            }
            case '@': {
                this.addToken(TokenType.AT);
                break;
            }
            case '/': {
                this.addToken(TokenType.SLASH);
                break;
            }
            case '!': {
                this.addToken(this.match('=') ? TokenType.BANG_EQUAL : TokenType.BANG);
                break;
            }
            case '=': {
                this.addToken(this.match('=') ? TokenType.EQUAL_EQUAL : TokenType.EQUAL);
                break;
            }
            case '<': {
                this.addToken(this.match('=') ? TokenType.LESS_EQUAL : TokenType.LESS);
                break;
            }
            case '>': {
                this.addToken(this.match('=') ? TokenType.GREATER_EQUAL : TokenType.GREATER);
                break;
            }
            case '\t': 
            case '\r': 
            case ' ': {
                break;
            }
            case '\n': {
                ++this.line;
                break;
            }
            case '\"': {
                this.string();
                break;
            }
            case '#': {
                while (this.peek() != '\n' && !this.isAtEnd()) {
                    this.advance();
                }
                break;
            }
            default: {
                if (this.isDigit(c)) {
                    this.number();
                    break;
                }
                if (this.isAlpha(c)) {
                    this.identifier();
                    break;
                }
                ZincLang.error(this.line, "Unexpected character: " + c);
            }
        }
    }

    private void identifier() {
        while (this.isAlphaNumeric(this.peek())) {
            this.advance();
        }
        String string = this.source.substring(this.start, this.current);
        TokenType tokenType = keywords.getOrDefault(string, TokenType.IDENTIFIER);
        this.addToken(tokenType);
    }

    private void number() {
        while (this.isDigit(this.peek())) {
            this.advance();
        }
        if (this.peek() == '.' && this.isDigit(this.peekNext())) {
            this.advance();
            while (this.isDigit(this.peek())) {
                this.advance();
            }
        }
        double d = Double.parseDouble(this.source.substring(this.start, this.current));
        this.addToken(TokenType.NUMBER, d);
    }

    private void string() {
        while (this.peek() != '\"' && !this.isAtEnd()) {
            if (this.peek() == '\n') {
                ++this.line;
            }
            this.advance();
        }
        if (this.isAtEnd()) {
            ZincLang.error(this.line, "Unterminated string.");
            return;
        }
        this.advance();
        String string = this.source.substring(this.start + 1, this.current - 1);
        this.addToken(TokenType.STRING, string);
    }

    private boolean match(char c) {
        if (this.isAtEnd()) {
            return false;
        }
        if (this.source.charAt(this.current) != c) {
            return false;
        }
        ++this.current;
        return true;
    }

    private char peek() {
        if (this.isAtEnd()) {
            return '\u0000';
        }
        return this.source.charAt(this.current);
    }

    private char peekNext() {
        if (this.current + 1 >= this.source.length()) {
            return '\u0000';
        }
        return this.source.charAt(this.current + 1);
    }

    private boolean isAtEnd() {
        return this.current >= this.source.length();
    }

    private char advance() {
        return this.source.charAt(this.current++);
    }

    private void addToken(TokenType tokenType) {
        this.addToken(tokenType, null);
    }

    private void addToken(TokenType tokenType, Object object) {
        String string = this.source.substring(this.start, this.current);
        this.tokens.add(new Token(tokenType, string, object, this.line));
    }

    private boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private boolean isAlpha(char c) {
        return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c == '_';
    }

    private boolean isAlphaNumeric(char c) {
        return this.isAlpha(c) || this.isDigit(c);
    }

    static {
        keywords.put("int", TokenType.INT);
        keywords.put("float", TokenType.FLOAT);
        keywords.put("string", TokenType.STRING_TYPE);
        keywords.put("char", TokenType.CHAR_TYPE);
        keywords.put("bool", TokenType.BOOL);
        keywords.put("void", TokenType.VOID);
        keywords.put("null", TokenType.NULL_TYPE);
        keywords.put("star", TokenType.STAR_TYPE);
        keywords.put("Print", TokenType.PRINT);
        keywords.put("Input", TokenType.INPUT);
        keywords.put("if", TokenType.IF);
        keywords.put("else", TokenType.ELSE);
        keywords.put("while", TokenType.WHILE);
        keywords.put("for", TokenType.FOR);
        keywords.put("break", TokenType.BREAK);
        keywords.put("continue", TokenType.CONTINUE);
        keywords.put("return", TokenType.RETURN);
        keywords.put("func", TokenType.FUNC);
        keywords.put("class", TokenType.CLASS);
        keywords.put("extends", TokenType.EXTENDS);
        keywords.put("this", TokenType.THIS);
        keywords.put("import", TokenType.IMPORT);
        keywords.put("from", TokenType.FROM);
        keywords.put("as", TokenType.AS);
        keywords.put("export", TokenType.EXPORT);
        keywords.put("and", TokenType.AND);
        keywords.put("or", TokenType.OR);
        keywords.put("not", TokenType.NOT);
    }
}
