/*
 * Decompiled with CFR 0.152.
 */
package zinc;

import java.util.ArrayList;
import java.util.List;
import zinc.Expr;
import zinc.Stmt;
import zinc.Token;
import zinc.TokenType;
import zinc.ZincLang;

public class Parser {
    private final List<Token> tokens;
    private int current = 0;

    Parser(List<Token> list) {
        this.tokens = list;
    }

    List<Stmt> parse() {
        ArrayList<Stmt> arrayList = new ArrayList<Stmt>();
        while (!this.isAtEnd()) {
            arrayList.add(this.declaration());
        }
        return arrayList;
    }
    private Token peekNext() {
        if (current + 1 >= tokens.size()) return tokens.get(tokens.size() - 1);
        return tokens.get(current + 1);
    }
    private Stmt declaration() {
        try {
            // Check for function declaration: type identifier '('
            if (isTypeToken(peek()) && peekNext().type == TokenType.IDENTIFIER &&
                tokens.get(current + 2).type == TokenType.LEFT_PAREN) {
                return function("function");
            }
            if (match(TokenType.CLASS)) return classDeclaration();
            if (match(TokenType.FUNC)) return function("function"); // keep for compatibility
            if (match(TokenType.IMPORT)) return importStatement();
            if (match(TokenType.EXPORT)) return exportStatement();
            return statement();
        } catch (ParseError error) {
            synchronize();
            return null;
        }
    }
    private Stmt classDeclaration() {
        Token token = this.consume(TokenType.IDENTIFIER, "Expect class name.");
        Token token2 = null;
        if (this.match(TokenType.EXTENDS)) {
            token2 = this.consume(TokenType.IDENTIFIER, "Expect superclass name.");
        }
        this.consume(TokenType.LEFT_BRACE, "Expect '{' before class body.");
        ArrayList<Stmt.Function> arrayList = new ArrayList<Stmt.Function>();
        while (!this.check(TokenType.RIGHT_BRACE) && !this.isAtEnd()) {
            arrayList.add((Stmt.Function)this.function("method"));
        }
        this.consume(TokenType.RIGHT_BRACE, "Expect '}' after class body.");
        return new Stmt.Class(token, token2, arrayList);
    }

    private Stmt importStatement() {
        ArrayList<String> arrayList = new ArrayList<String>();
        do {
            arrayList.add(this.consume((TokenType)TokenType.IDENTIFIER, (String)"Expect module name.").lexeme);
        } while (this.match(TokenType.DOT));
        Token token = null;
        if (this.match(TokenType.AS)) {
            token = this.consume(TokenType.IDENTIFIER, "Expect alias name.");
        }
        this.consume(TokenType.SEMICOLON, "Expect ';' after import.");
        return new Stmt.Import(arrayList, token);
    }

    private Stmt exportStatement() {
        Token token = this.consume(TokenType.IDENTIFIER, "Expect exported name.");
        Token token2 = null;
        if (this.match(TokenType.AS)) {
            token2 = this.consume(TokenType.IDENTIFIER, "Expect alias name.");
        }
        this.consume(TokenType.SEMICOLON, "Expect ';' after export.");
        return new Stmt.Export(token, token2);
    }

    private Stmt function(String string) {
        Token token = null;
        if (this.match(TokenType.INT, TokenType.FLOAT, TokenType.STRING_TYPE, TokenType.CHAR_TYPE, TokenType.BOOL, TokenType.VOID, TokenType.STAR_TYPE)) {
            token = this.previous();
        }
        Token token2 = this.consume(TokenType.IDENTIFIER, "Expect " + string + " name.");
        this.consume(TokenType.LEFT_PAREN, "Expect '(' after " + string + " name.");
        ArrayList<Token> arrayList = new ArrayList<Token>();
        if (!this.check(TokenType.RIGHT_PAREN)) {
            do {
                if (arrayList.size() >= 255) {
                    this.error(this.peek(), "Can't have more than 255 parameters.");
                }
                arrayList.add(this.consume(TokenType.IDENTIFIER, "Expect parameter name."));
            } while (this.match(TokenType.COMMA));
        }
        this.consume(TokenType.RIGHT_PAREN, "Expect ')' after parameters.");
        this.consume(TokenType.LEFT_BRACE, "Expect '{' before " + string + " body.");
        List<Stmt> list = this.block();
        return new Stmt.Function(token, token2, arrayList, list);
    }

    private Stmt varDeclaration() {
        Token token = null;
        if (!this.match(TokenType.INT, TokenType.FLOAT, TokenType.STRING_TYPE, TokenType.CHAR_TYPE, TokenType.BOOL, TokenType.VOID, TokenType.STAR_TYPE)) {
            throw this.error(this.peek(), "Expected a type.");
        }
        token = this.previous();
        Token token2 = this.consume(TokenType.IDENTIFIER, "Expect variable name.");
        Expr expr = null;
        if (this.match(TokenType.EQUAL)) {
            expr = this.expression();
        }
        this.consume(TokenType.SEMICOLON, "Expect ';' after variable declaration.");
        return new Stmt.Var(token, token2, expr);
    }

    private Stmt statement() {
        if (this.match(TokenType.PRINT)) {
            return this.printStatement();
        }
        if (this.match(TokenType.INPUT)) {
            return this.inputStatement();
        }
        if (this.match(TokenType.IF)) {
            return this.ifStatement();
        }
        if (this.match(TokenType.WHILE)) {
            return this.whileStatement();
        }
        if (this.match(TokenType.FOR)) {
            return this.forStatement();
        }
        if (this.match(TokenType.BREAK)) {
            return this.breakStatement();
        }
        if (this.match(TokenType.CONTINUE)) {
            return this.continueStatement();
        }
        if (this.match(TokenType.RETURN)) {
            return this.returnStatement();
        }
        if (this.match(TokenType.LEFT_BRACE)) {
            return new Stmt.Block(this.block());
        }
        if (this.isTypeToken(this.peek())) {
            return this.varDeclaration();
        }
        return this.expressionStatement();
    }

    private boolean isTypeToken(Token token) {
        switch (token.type) {
            case INT: 
            case FLOAT: 
            case STRING_TYPE: 
            case CHAR_TYPE: 
            case BOOL: 
            case VOID: 
            case STAR_TYPE: {
                return true;
            }
        }
        return false;
    }

    private Stmt printStatement() {
        Expr expr = this.expression();
        this.consume(TokenType.SEMICOLON, "Expect ';' after value.");
        return new Stmt.Print(expr);
    }

    private Stmt inputStatement() {
        Expr expr = this.expression();
        this.consume(TokenType.SEMICOLON, "Expect ';' after input prompt.");
        Token token = new Token(TokenType.IDENTIFIER, "_input", null, this.previous().line);
        return new Stmt.Input(token, expr);
    }

    private Stmt ifStatement() {
        this.consume(TokenType.LEFT_PAREN, "Expect '(' after 'if'.");
        Expr expr = this.expression();
        this.consume(TokenType.RIGHT_PAREN, "Expect ')' after condition.");
        Stmt stmt = this.statement();
        Stmt stmt2 = null;
        if (this.match(TokenType.ELSE)) {
            stmt2 = this.statement();
        }
        return new Stmt.If(expr, stmt, stmt2);
    }

    private Stmt whileStatement() {
        this.consume(TokenType.LEFT_PAREN, "Expect '(' after 'while'.");
        Expr expr = this.expression();
        this.consume(TokenType.RIGHT_PAREN, "Expect ')' after condition.");
        Stmt stmt = this.statement();
        return new Stmt.While(expr, stmt);
    }

    private Stmt forStatement() {
        this.consume(TokenType.LEFT_PAREN, "Expect '(' after 'for'.");
        Stmt stmt = this.match(TokenType.SEMICOLON) ? null : (this.isTypeToken(this.peek()) ? this.varDeclaration() : this.expressionStatement());
        Expr expr = null;
        if (!this.check(TokenType.SEMICOLON)) {
            expr = this.expression();
        }
        this.consume(TokenType.SEMICOLON, "Expect ';' after loop condition.");
        Expr expr2 = null;
        if (!this.check(TokenType.RIGHT_PAREN)) {
            expr2 = this.expression();
        }
        this.consume(TokenType.RIGHT_PAREN, "Expect ')' after for clauses.");
        Stmt stmt2 = this.statement();
        return new Stmt.For(stmt, expr, expr2, stmt2);
    }

    private Stmt breakStatement() {
        this.consume(TokenType.SEMICOLON, "Expect ';' after 'break'.");
        return new Stmt.Break();
    }

    private Stmt continueStatement() {
        this.consume(TokenType.SEMICOLON, "Expect ';' after 'continue'.");
        return new Stmt.Continue();
    }

    private Stmt returnStatement() {
        Token token = this.previous();
        Expr expr = null;
        if (!this.check(TokenType.SEMICOLON)) {
            expr = this.expression();
        }
        this.consume(TokenType.SEMICOLON, "Expect ';' after return value.");
        return new Stmt.Return(token, expr);
    }

    private List<Stmt> block() {
        ArrayList<Stmt> arrayList = new ArrayList<Stmt>();
        while (!this.check(TokenType.RIGHT_BRACE) && !this.isAtEnd()) {
            arrayList.add(this.declaration());
        }
        this.consume(TokenType.RIGHT_BRACE, "Expect '}' after block.");
        return arrayList;
    }

    private Stmt expressionStatement() {
        Expr expr = this.expression();
        this.consume(TokenType.SEMICOLON, "Expect ';' after expression.");
        return new Stmt.Expression(expr);
    }

    private Expr expression() {
        return this.assignment();
    }

    private Expr assignment() {
        Expr expr = this.logicalOr();
        if (this.match(TokenType.EQUAL)) {
            Token token = this.previous();
            Expr expr2 = this.assignment();
            if (expr instanceof Expr.Variable) {
                Token token2 = ((Expr.Variable)expr).name;
                return new Expr.Assign(token2, expr2);
            }
            this.error(token, "Invalid assignment target.");
        }
        return expr;
    }

    private Expr logicalOr() {
        Expr expr = this.logicalAnd();
        while (this.match(TokenType.OR)) {
            Token token = this.previous();
            Expr expr2 = this.logicalAnd();
            expr = new Expr.Logical(expr, token, expr2);
        }
        return expr;
    }

    private Expr logicalAnd() {
        Expr expr = this.equality();
        while (this.match(TokenType.AND)) {
            Token token = this.previous();
            Expr expr2 = this.equality();
            expr = new Expr.Logical(expr, token, expr2);
        }
        return expr;
    }

    private Expr equality() {
        Expr expr = this.comparison();
        while (this.match(TokenType.BANG_EQUAL, TokenType.EQUAL_EQUAL)) {
            Token token = this.previous();
            Expr expr2 = this.comparison();
            expr = new Expr.Binary(expr, token, expr2);
        }
        return expr;
    }

    private Expr comparison() {
        Expr expr = this.term();
        while (this.match(TokenType.GREATER, TokenType.GREATER_EQUAL, TokenType.LESS, TokenType.LESS_EQUAL)) {
            Token token = this.previous();
            Expr expr2 = this.term();
            expr = new Expr.Binary(expr, token, expr2);
        }
        return expr;
    }

    private Expr term() {
        Expr expr = this.factor();
        while (this.match(TokenType.MINUS, TokenType.PLUS)) {
            Token token = this.previous();
            Expr expr2 = this.factor();
            expr = new Expr.Binary(expr, token, expr2);
        }
        return expr;
    }

    private Expr factor() {
        Expr expr = this.unary();
        while (this.match(TokenType.SLASH, TokenType.STAR)) {
            Token token = this.previous();
            Expr expr2 = this.unary();
            expr = new Expr.Binary(expr, token, expr2);
        }
        return expr;
    }

    private Expr unary() {
        if (this.match(TokenType.BANG, TokenType.MINUS)) {
            Token token = this.previous();
            Expr expr = this.unary();
            return new Expr.Unary(token, expr);
        }
        return this.call();
    }

    private Expr call() {
        Expr expr = primary();
        while (true) {
            if (match(TokenType.DOT)) {
                Token name = consume(TokenType.IDENTIFIER, "Expect property name after '.'.");
                expr = new Expr.Get(expr, name);
            } else if (match(TokenType.LEFT_PAREN)) {
                expr = finishCall(expr);
            } else {
                break;
            }
        }
        return expr;
    }

    private Expr finishCall(Expr expr) {
        ArrayList<Expr> arrayList = new ArrayList<Expr>();
        if (!this.check(TokenType.RIGHT_PAREN)) {
            do {
                if (arrayList.size() >= 255) {
                    this.error(this.peek(), "Can't have more than 255 arguments.");
                }
                arrayList.add(this.expression());
            } while (this.match(TokenType.COMMA));
        }
        Token token = this.consume(TokenType.RIGHT_PAREN, "Expect ')' after arguments.");
        return new Expr.Call(expr, token, arrayList);
    }

    private Expr primary() {
        if (this.match(TokenType.FALSE)) {
            return new Expr.Literal(false);
        }
        if (this.match(TokenType.TRUE)) {
            return new Expr.Literal(true);
        }
        if (this.match(TokenType.NULL_TYPE)) {
            return new Expr.Literal(null);
        }
        if (this.match(TokenType.NUMBER, TokenType.STRING)) {
            return new Expr.Literal(this.previous().literal);
        }
        if (this.match(TokenType.IDENTIFIER)) {
            return new Expr.Variable(this.previous());
        }
        if (this.match(TokenType.LEFT_PAREN)) {
            Expr expr = this.expression();
            this.consume(TokenType.RIGHT_PAREN, "Expect ')' after expression.");
            return new Expr.Grouping(expr);
        }
        throw this.error(this.peek(), "Expect expression.");
    }

    private boolean match(TokenType ... tokenTypeArray) {
        for (TokenType tokenType : tokenTypeArray) {
            if (!this.check(tokenType)) continue;
            this.advance();
            return true;
        }
        return false;
    }

    private boolean check(TokenType tokenType) {
        if (this.isAtEnd()) {
            return false;
        }
        return this.peek().type == tokenType;
    }

    private Token advance() {
        if (!this.isAtEnd()) {
            ++this.current;
        }
        return this.previous();
    }

    private boolean isAtEnd() {
        return this.peek().type == TokenType.EOF;
    }

    private Token peek() {
        return this.tokens.get(this.current);
    }

    private Token previous() {
        return this.tokens.get(this.current - 1);
    }

    private Token consume(TokenType tokenType, String string) {
        if (this.check(tokenType)) {
            return this.advance();
        }
        throw this.error(this.peek(), string);
    }

    private ParseError error(Token token, String string) {
        ZincLang.error(token, string);
        return new ParseError();
    }

    private void synchronize() {
        this.advance();
        while (!this.isAtEnd()) {
            if (this.previous().type == TokenType.SEMICOLON) {
                return;
            }
            switch (this.peek().type) {
                case CLASS: 
                case FUNC: 
                case IF: 
                case WHILE: 
                case FOR: 
                case BREAK: 
                case CONTINUE: 
                case RETURN: 
                case IMPORT: 
                case EXPORT: 
                case PRINT: 
                case INPUT: {
                    return;
                }
            }
            this.advance();
        }
    }

    private static class ParseError
    extends RuntimeException {
        private ParseError() {
        }
    }
}
