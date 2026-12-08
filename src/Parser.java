// Chapter - 6 - Parsing Expressions (Parser)
// the parser takes the tokens produced by Scanner.java and builds AST (Abstract Syntax Tree) from them. 

import java.util.List;
import java.util.ArrayList;

public class Parser{
    private final List<Token> tokens;

    //keep track of the tokens we are currently looking at
    //ex: tokens: [RIVER, IDENTIFIER, SEMICOLON, EOF]
    //current: 0
    private int current = 0;
    
    //syntax error occurs when the parser encounters a token that does not match the expected grammar
    private static class ParseError extends RuntimeException {}

    Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    // ==
    //cha-6 - iSAtEnd()
    //check if the parser reached the eof
    // ==
    private boolean isAtEnd() {
        return peek().type == TokenType.EOF;    
    }

    // ==
    //cha-6 - peek()
    //return the current token without consuming it
    // ==
    private Token peek() {
        return tokens.get(current); 
    }

    // ==
    //cha-6 - advance()
    //consume the current token and moves to the next token
    // ==
    private Token advance() {
        if (!isAtEnd()) {
            current++;
        }
        return previous();
    }

    // ==
    //cha-6 - previous()
    //return the most recently consumed token
    // ==
    private Token previous() {
        return tokens.get(current - 1);
    }

    // ==
    //cha-6 - check()
    //check if the current token  is the particul;ar type
    // ==
    private boolean check(TokenType type) {
        if (isAtEnd()) {
            return false;   
        }
        return peek().type == type;
    }

    // ==
    //cha-6 - match()
    //check if the current token is one of the given types, if so consume it and return true, otherwise return false
    // ==
    private boolean match(TokenType... types) {
        for (TokenType type : types) {
            if (check(type)) {
                advance();
                return true;
            }
        }
        return false;
    }
    
    // ==
    //cha-6 - consume()
    //needs the current token to be a specefic type
    //if it is, consume it and return it, otherwise throw a parse error
    // ==
    private Token consume(TokenType type, String message) {
        if (check(type)) {
            return advance();
        }
        throw error(peek(), message);
    }

    // ==
    //cha-6 - error()
    //reports synrtax error and creates a ParseError
    //token = where the parser found the problem
    //message = what the problem is
    // ==
    private ParseError error(Token token, String message) {
        System.err.println("[line " + token.line + "] Error at '" + token.lexeme + "': " + message);
        return new ParseError();
    }

    //parse the entire program
    List<Stmt> parse() {
    List<Stmt> statements = new java.util.ArrayList<>();

    while (!isAtEnd()) {
        statements.add(declaration());
    }

    return statements;
    }

    //determines what kind of declaration we are parsing
    private Stmt declaration() {

    //if the next token is RIVER, parse a river declaration.
    if (match(TokenType.RIVER)) {
        return riverDeclaration();
    }

    //if the next token is SPLIT, parse a split declaration.
    if (match(TokenType.SPLIT)) {
        return splitDeclaration();
    }

    if (match(TokenType.CATCHMENT)) {
        return catchmentStatement();
    }

    if (match(TokenType.RAINFALL)) {
        return rainfallStatement();
    }

    if (match(TokenType.DAM)) {
    return damDeclaration();
    }

    if (match(TokenType.SIMULATE)) {
        Token days = consume(TokenType.NUMBER, "Expect number of simulation days.");
        consume(TokenType.DAYS, "Expect 'days' after simulation length.");
        consume(TokenType.SEMICOLON, "Expect ';' after simulation declaration.");
        return new Stmt.Simulate(days);
    }
    // if neither RIVER nor SPLIT was found,
    // the program does not follow our grammar.
    throw error(peek(), "Expect 'river', 'split', 'catchment', 'rainfall' or 'dam' at the beginning of a declaration.");
    }

    //parses a river declaration
    //ex: river blue;
    //or 
    //river main{
    //    add red;
    //    rainfall;
    //}
    private Stmt riverDeclaration() {
        Token name = consume(TokenType.IDENTIFIER, "Expect river name."); //every river must have name
        Token initialFlow = null;//initial flow is optional, so we set it to null by default

        if(match(TokenType.EQUAL)) {
            initialFlow = consume(TokenType.NUMBER, "Expect initial flow amount after '='.");
        }

        if (match(TokenType.SEMICOLON)) {
            return new Stmt.RiverDeclaration(name, initialFlow, new ArrayList<>()); //if the river declaration ends with a semicolon, it has no body
        }
    
    //if there wasn't a semicolon,the only valid alternative is an opening brace.
    consume(
        TokenType.LEFT_BRACE,
        "Expect '{' after river name."
    );

    //parse everything inside the river body.
    List<Stmt> body = riverBody(name);

    //the river declaration must end with '}'.
    consume(
        TokenType.RIGHT_BRACE,
        "Expect '}' after river body."
    );

    //create the AST node representing this river
    return new Stmt.RiverDeclaration(name, initialFlow, body);
    }

    // Parses: catchment north 5;
private Stmt catchmentStatement() {

    Token riverName = consume(
        TokenType.IDENTIFIER,
        "Expect river name after 'catchment'."
    );

    Token area = consume(
        TokenType.NUMBER,
        "Expect catchment area."
    );

    consume(
        TokenType.SEMICOLON,
        "Expect ';' after catchment declaration."
    );

    return new Stmt.Catchment(riverName, area);
}

    //==
    //parses the statements inside a river body.
    //according to the grammar: 
    //riverBody -> riverStatement* ;
    // This means a river can contain zero or more statements
    //==
    //this means a river can contain zero or more statements
    private List<Stmt> riverBody(Token riverName) {
        List<Stmt> statements = new ArrayList<>(); //store all statements found inside the river body
        //keep parsing untill we reach the closing brace of the river body or the end of the file
        while (!check(TokenType.RIGHT_BRACE) && !isAtEnd()) {
            statements.add(riverStatement(riverName)); //parse the next statement inside the river body
        }

        return statements;
    }

    // Determines which instruction appears inside a river body.
private Stmt riverStatement(Token riverName) {

    // Parse an add instruction.
    if (match(TokenType.ADD)) {
        return addStatement();
    }

    // Parse a flow instruction.
    if (match(TokenType.FLOW)) {
        return flowStatement();
    }

    if (match(TokenType.RAINFALL)) {
        return riverRainfallStatement(riverName);
    }

    // Reject instructions that are not allowed inside a river.
    throw error(
        peek(),
        "Expect 'add', 'flow' or 'rainfall' inside river body."
    );
}


    private Stmt riverRainfallStatement(Token riverName) {

    Token amount = consume(
        TokenType.NUMBER,
        "Expect rainfall amount."
    );

    Token duration = null;
    List<Token> dailyAmounts = new ArrayList<>();

    if (match(TokenType.COMMA)) {
        dailyAmounts.add(amount);
        do {
            dailyAmounts.add(consume(TokenType.NUMBER, "Expect rainfall amount after comma."));
        } while (match(TokenType.COMMA));
    } else if (match(TokenType.FOR)) {
        duration = consume(TokenType.NUMBER, "Expect duration after 'for'.");
    }

    consume(TokenType.SEMICOLON, "Expect ';' after rainfall statement.");
    return new Stmt.Rainfall(riverName, amount, duration, dailyAmounts);
}

    //==
    //determines which type of statement appears inside a river
    //a river body can contain `add` and `rainfall` statements
    //==
    // Parses: rainfall north 20 for 3;
private Stmt rainfallStatement() {

    Token riverName = consume(
        TokenType.IDENTIFIER,
        "Expect river name after 'rainfall'."
    );

    Token amount = consume(
        TokenType.NUMBER,
        "Expect rainfall amount."
    );

    Token duration = null;
    List<Token> dailyAmounts = new ArrayList<>();

    if (match(TokenType.COMMA)) {
        dailyAmounts.add(amount);
        do {
            dailyAmounts.add(consume(TokenType.NUMBER, "Expect rainfall amount after comma."));
        } while (match(TokenType.COMMA));
    } else if (match(TokenType.FOR)) {
        duration = consume(TokenType.NUMBER, "Expect duration after 'for'.");
    }

    consume(TokenType.SEMICOLON, "Expect ';' after rainfall statement.");
    return new Stmt.Rainfall(riverName, amount, duration, dailyAmounts);
}
    //parse the add statement
    //ex: add blue;
    //or add blue + green + yellow;
    private Stmt addStatement() {
        Expr riverExpression = riverExpression(); //parse the expression after the add keyword
        consume(TokenType.SEMICOLON, "Expect ';' after add statement.");
        return new Stmt.Add(riverExpression); //create the ast node for the add statement
    }

    //parses a river expression
    //ex: blue
    //or blue + green
    //or blue + green + yellow
    private Expr riverExpression() {
        //expression must begin with a river name
        Token name = consume(
            TokenType.IDENTIFIER,
            "Expect river name."
        );
        //start with a reference to the first river
        Expr expression = new Expr.RiverReference(name);

        //Keep checking for '+' followed by another river name.
        while (match(TokenType.PLUS)) {
            Token nextName = consume(
                TokenType.IDENTIFIER,
                "Expect river name after '+'."
            );
            //create a new Binary expression for the addition.
            expression = new Expr.Combine(
                expression, 
                previous(), 
                new Expr.RiverReference(nextName)
            );
        }
        return expression;
    }

    //parses a rainfall statement
    // ex: rainfall;
    // or rainfall 20;
    // or rainfall for 3;

    private Stmt flowStatement() {
        Token amount = consume(TokenType.NUMBER, "Expect flow amount.");
        consume(TokenType.TO, 
                "Expect 'to' after flow amount.");  
        
        Token destination = consume(TokenType.IDENTIFIER,
                "Expect destination river name after 'to'.");
        
        consume(TokenType.SEMICOLON, 
                "Expect ';' after flow statement.");
        return new Stmt.Flow(amount, destination);
    }

    
// Parses a complete dam declaration.
private Stmt damDeclaration() {

    Token name = consume(
        TokenType.IDENTIFIER,
        "Expect dam name."
    );

    consume(TokenType.LEFT_BRACE, "Expect '{' after dam name.");

    // Read the source river.
    consume(TokenType.FROM, "Expect 'from' in dam declaration.");

    Token fromRiver = consume(
        TokenType.IDENTIFIER,
        "Expect source river name after 'from'."
    );

    consume(TokenType.SEMICOLON, "Expect ';' after source river.");

    // Read the destination river.
    consume(TokenType.TO, "Expect 'to' in dam declaration.");

    Token toRiver = consume(
        TokenType.IDENTIFIER,
        "Expect destination river name after 'to'."
    );

    consume(TokenType.SEMICOLON, "Expect ';' after destination river.");

    // Read dam capacity.
    consume(TokenType.CAPACITY, "Expect 'capacity' in dam declaration.");

    Token capacity = consume(
        TokenType.NUMBER,
        "Expect dam capacity."
    );

    consume(TokenType.SEMICOLON, "Expect ';' after capacity.");

    // Read maximum release rate.
    consume(TokenType.MAX_RELEASE, "Expect 'max_release' in dam declaration.");

    Token maxReleaseRate = consume(
        TokenType.NUMBER,
        "Expect maximum release rate."
    );

    consume(TokenType.SEMICOLON, "Expect ';' after maximum release rate.");

    // Read conditional release rules.
    List<Stmt.DamDeclaration.DamRule> rules = new ArrayList<>();

    while (match(TokenType.WHEN)) {

        Token condition;
        
        if (match(TokenType.LEVEL)) {
            condition = previous();
        } else if (match(TokenType.INFLOW)) {
            condition = previous();
        } else {
            throw error(peek(), "Expect 'level' or 'inflow' after 'when'.");
        }

        Token operator;

        if (match(TokenType.GREATER)) {
            operator = previous();
        } else if (match(TokenType.LESS)) {
            operator = previous();
        } else {
            throw error(peek(), "Expect '>' or '<' in dam condition.");
        }

        Token threshold = consume(
            TokenType.NUMBER,
            "Expect a threshold value."
        );

        consume(TokenType.LEFT_BRACE, "Expect '{' before release rule.");

        consume(TokenType.RELEASE, "Expect 'release' in dam rule.");

        Token releaseFraction = consume(
            TokenType.NUMBER,
            "Expect release fraction."
        );

        consume(TokenType.SEMICOLON, "Expect ';' after release fraction.");

        consume(TokenType.RIGHT_BRACE, "Expect '}' after dam rule.");

        rules.add(new Stmt.DamDeclaration.DamRule(
            condition,
            operator,
            threshold,
            releaseFraction
        ));
    }

    // Read the default release rule.
    consume(TokenType.DEFAULT, "Expect 'default' after dam rules.");

    consume(TokenType.LEFT_BRACE, "Expect '{' before default release.");

    consume(TokenType.RELEASE, "Expect 'release' in default rule.");

    Token defaultReleaseRate = consume(
        TokenType.NUMBER,
        "Expect default release fraction."
    );

    consume(TokenType.SEMICOLON, "Expect ';' after default release.");

    consume(TokenType.RIGHT_BRACE, "Expect '}' after default rule.");

    consume(TokenType.RIGHT_BRACE, "Expect '}' after dam declaration.");

    return new Stmt.DamDeclaration(
        name,
        fromRiver,
        toRiver,
        capacity,
        maxReleaseRate,
        rules,
        defaultReleaseRate
    );
}



    //parses a split declaration
    //ex: split main {
    //      blue 30%;
    //      green 70%;
    //  }
    private Stmt splitDeclaration() {
        Token source = consume(TokenType.IDENTIFIER, "Expect source river name after 'split'.");
        consume(TokenType.LEFT_BRACE, "Expect '{' after source river name.");
        List<Stmt.SplitBranch> branches = new ArrayList<>();
        while (!check(TokenType.RIGHT_BRACE) && !isAtEnd()) {
            branches.add(splitBranch());
        }

        //split ends with a closing brace
        consume(TokenType.RIGHT_BRACE, "Expect '}' after split branches.");

        //create the split ast node
        return new Stmt.SplitDeclaration(source, branches);
    }

    //parses one rule inside a split
    //ex: blue 30%;
    //means 30% of the source river goes to blue
    private Stmt.SplitBranch splitBranch() {
        Token name = consume(TokenType.IDENTIFIER, "Expect river name in split branch.");//name of the destination river
        Token percentage = consume(TokenType.NUMBER, "Expect percentage in split branch.");//prcentage number
        consume(TokenType.PERCENT, "Expect '%' after percentage in split branch.");//percentage sign
        consume(TokenType.SEMICOLON, "Expect ';' after split branch.");

        return new Stmt.SplitBranch(name, percentage); //create the split branch ast node


    }

}