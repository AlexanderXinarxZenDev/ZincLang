package zinc;

import java.util.List;


public abstract class Stmt {
  public interface Visitor<R> {
    R visitExpressionStmt(Expression stmt);
    R visitPrintStmt(Print stmt);
    R visitInputStmt(Input stmt);
    R visitVarStmt(Var stmt);
    R visitBlockStmt(Block stmt);
    R visitIfStmt(If stmt);
    R visitWhileStmt(While stmt);
    R visitBreakStmt(Break stmt);
    R visitContinueStmt(Continue stmt);
    R visitForStmt(For stmt);
    R visitFunctionStmt(Function stmt);
    R visitReturnStmt(Return stmt);
    R visitClassStmt(Class stmt);
    R visitImportStmt(Import stmt);
    R visitExportStmt(Export stmt);
  }

  public abstract <R> R accept(Visitor<R> visitor);

  public static class Expression extends Stmt {
    public final Expr expression;

    public Expression(Expr expression) {
      this.expression = expression;
    }

    @Override
    public <R> R accept(Visitor<R> visitor) {
      return visitor.visitExpressionStmt(this);
    }
  }

  public static class Print extends Stmt {
    public final Expr expression;

    public Print(Expr expression) {
      this.expression = expression;
    }

    @Override
    public <R> R accept(Visitor<R> visitor) {
      return visitor.visitPrintStmt(this);
    }
  }

  public static class Input extends Stmt {
    public final Token variable;
    public final Expr prompt;

    public Input(Token variable, Expr prompt) {
      this.variable = variable;
      this.prompt = prompt;
    }

    @Override
    public <R> R accept(Visitor<R> visitor) {
      return visitor.visitInputStmt(this);
    }
  }

  public static class Var extends Stmt {
    public final Token typeToken;
    public final Token name;
    public final Expr initializer;

    public Var(Token typeToken, Token name, Expr initializer) {
      this.typeToken = typeToken;
      this.name = name;
      this.initializer = initializer;
    }

    @Override
    public <R> R accept(Visitor<R> visitor) {
      return visitor.visitVarStmt(this);
    }
  }

  public static class Block extends Stmt {
    public final List<Stmt> statements;

    public Block(List<Stmt> statements) {
      this.statements = statements;
    }

    @Override
    public <R> R accept(Visitor<R> visitor) {
      return visitor.visitBlockStmt(this);
    }
  }

  public static class If extends Stmt {
    public final Expr condition;
    public final Stmt thenBranch;
    public final Stmt elseBranch;

    public If(Expr condition, Stmt thenBranch, Stmt elseBranch) {
      this.condition = condition;
      this.thenBranch = thenBranch;
      this.elseBranch = elseBranch;
    }

    @Override
    public <R> R accept(Visitor<R> visitor) {
      return visitor.visitIfStmt(this);
    }
  }

  public static class While extends Stmt {
    public final Expr condition;
    public final Stmt body;

    public While(Expr condition, Stmt body) {
      this.condition = condition;
      this.body = body;
    }

    @Override
    public <R> R accept(Visitor<R> visitor) {
      return visitor.visitWhileStmt(this);
    }
  }

  public static class Break extends Stmt {
    public Break() {
    }

    @Override
    public <R> R accept(Visitor<R> visitor) {
      return visitor.visitBreakStmt(this);
    }
  }

  public static class Continue extends Stmt {
    public Continue() {
    }

    @Override
    public <R> R accept(Visitor<R> visitor) {
      return visitor.visitContinueStmt(this);
    }
  }

  public static class For extends Stmt {
    public final Stmt initializer;
    public final Expr condition;
    public final Expr increment;
    public final Stmt body;

    public For(Stmt initializer, Expr condition, Expr increment, Stmt body) {
      this.initializer = initializer;
      this.condition = condition;
      this.increment = increment;
      this.body = body;
    }

    @Override
    public <R> R accept(Visitor<R> visitor) {
      return visitor.visitForStmt(this);
    }
  }

  public static class Function extends Stmt {
    public final Token returnType;
    public final Token name;
    public final List<Token> params;
    public final List<Stmt> body;

    public Function(Token returnType, Token name, List<Token> params, List<Stmt> body) {
      this.returnType = returnType;
      this.name = name;
      this.params = params;
      this.body = body;
    }

    @Override
    public <R> R accept(Visitor<R> visitor) {
      return visitor.visitFunctionStmt(this);
    }
  }

  public static class Return extends Stmt {
    public final Token keyword;
    public final Expr value;

    public Return(Token keyword, Expr value) {
      this.keyword = keyword;
      this.value = value;
    }

    @Override
    public <R> R accept(Visitor<R> visitor) {
      return visitor.visitReturnStmt(this);
    }
  }

  public static class Class extends Stmt {
    public final Token name;
    public final Token superclass;
    public final List<Stmt.Function> methods;

    public Class(Token name, Token superclass, List<Stmt.Function> methods) {
      this.name = name;
      this.superclass = superclass;
      this.methods = methods;
    }

    @Override
    public <R> R accept(Visitor<R> visitor) {
      return visitor.visitClassStmt(this);
    }
  }

  public static class Import extends Stmt {
    public final List<String> path;
    public final Token alias;

    public Import(List<String> path, Token alias) {
      this.path = path;
      this.alias = alias;
    }

    @Override
    public <R> R accept(Visitor<R> visitor) {
      return visitor.visitImportStmt(this);
    }
  }

  public static class Export extends Stmt {
    public final Token name;
    public final Token alias;

    public Export(Token name, Token alias) {
      this.name = name;
      this.alias = alias;
    }

    @Override
    public <R> R accept(Visitor<R> visitor) {
      return visitor.visitExportStmt(this);
    }
  }
}
