import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//chapter 4 - scanning
//this class converts the source code into a list of tokens
class Scanner {
    private final String source;
    private final List<Token> tokens = new ArrayList<>();

    //scanner position tracking
    private int start = 0; //beginig of the current token
    private int current = 0;//current character being considered
    private int line = 1;//current line number

    //ch - 4 keywords
    private static final Map<String, TokenType> keywords;

    //keyword table
    static {
        keywords = new HashMap<>();

        keywords.put("river", TokenType.RIVER);
        keywords.put("add", TokenType.ADD);
        keywords.put("rainfall", TokenType.RAINFALL);
        keywords.put("split", TokenType.SPLIT);
        keywords.put("flow", TokenType.FLOW);
        keywords.put("for", TokenType.FOR);
        keywords.put("catchment", TokenType.CATCHMENT);
        keywords.put("dam", TokenType.DAM);
        keywords.put("from", TokenType.FROM);
        keywords.put("to", TokenType.TO);
        keywords.put("capacity", TokenType.CAPACITY);
        keywords.put("max_release", TokenType.MAX_RELEASE);
        keywords.put("when", TokenType.WHEN);
        keywords.put("level", TokenType.LEVEL);
        keywords.put("inflow", TokenType.INFLOW);
        keywords.put("release", TokenType.RELEASE);
        keywords.put("default", TokenType.DEFAULT);
        keywords.put("simulate", TokenType.SIMULATE);
        keywords.put("days", TokenType.DAYS);
    }

    //constructor
    Scanner(String source) {
        this.source = source;
    }

    List<Token> scanTokens() {
        while (!isAtEnd()) {//keep scanning while there are characters left in the source code
            start = current;
            scanToken();
        }

        //EOF token
        tokens.add(new Token(TokenType.EOF, "", null, line));
        return tokens; //return the token found
    }

    private boolean isAtEnd() {
        return current >= source.length();
    }

    private void scanToken() {
        char c = advance();

        switch (c) {
            case '{':
                addToken(TokenType.LEFT_BRACE);
                break;
            case '}':
                addToken(TokenType.RIGHT_BRACE);
                break;
            case ';':
                addToken(TokenType.SEMICOLON);
                break;
            case ',':
                addToken(TokenType.COMMA);
                break;
            case '+':
                addToken(TokenType.PLUS);
                break;
            case '%':
                addToken(TokenType.PERCENT);
                break;
            case '=':
                addToken(TokenType.EQUAL);
                break;
            case '>':
                addToken(TokenType.GREATER);
                break;
            case '<':
                addToken(TokenType.LESS);
                break;
            //ignore whitespace
            case ' ':
            case '\r':
            case '\t':
                break; //dont need whitespace as token

            case '\n':
                line++;
                break;
        }

        //identifier/keywords
        if (isAlpha(c)) {
            identifier();
            return;
        }

        //number (including negative numbers)
        if (isDigit(c) || (c == '-' && isDigit(peek()))) {
            number();
            return;
        }
    }

    //returns the current character and moves current forward.
    private char advance() {
        return source.charAt(current++);
    }

    //looks at the next character without consuming it
    private char peek() {
        if (isAtEnd()) return '\0';
        return source.charAt(current);
    }

    //looks two characters ahead without consuming them
    private char peekNext() {
        if (current + 1 >= source.length()) return '\0';
        return source.charAt(current + 1);
    }

    private void identifier() {
        while (isAlphaNumeric(peek())) {
            advance();
        }

        String text = source.substring(start, current);

        TokenType type = keywords.get(text);

        //if not keyword then identifier
        // "river" -> RIVER
        // "rainfall" -> RAINFALL
        // "blue" -> IDENTIFIER
        // "main" -> IDENTIFIER
        
        if (type == null) {
            type = TokenType.IDENTIFIER;
        }

        addToken(type);
    }

    //read a complete number
    private void number() {
        while (isDigit(peek())) {
            advance();
        }

        //check wether the number contains a decimal point
        if (peek() == '.' && isDigit(peekNext())) {
            advance(); //consume the decimal point

            while (isDigit(peek())) {
                advance();
            }
        }

        addToken(
            TokenType.NUMBER,
            Double.parseDouble(source.substring(start, current))
        );
    }

    private boolean isAlpha(char c) {
        return (c >= 'a' && c <= 'z') ||
               (c >= 'A' && c <= 'Z') ||
               c == '_';
    }

    private boolean isAlphaNumeric(char c) {
        return isAlpha(c) || isDigit(c);
    }

    private boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private void addToken(TokenType type) {
        addToken(type, null);
    }

    //creates the actual Token object
    private void addToken(TokenType type, Object literal) {
        String text = source.substring(start, current);
        tokens.add(new Token(type, text, literal, line));
    }
}