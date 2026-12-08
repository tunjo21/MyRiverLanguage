enum TokenType {
    //symbols
    LEFT_BRACE,
    RIGHT_BRACE,
    SEMICOLON,
    COMMA,
    PLUS,
    PERCENT,
    EQUAL,
    GREATER,
    LESS,

    //literals
    IDENTIFIER,
    NUMBER,

    //keywords
    RIVER,
    ADD,
    RAINFALL,
    SPLIT,
    FLOW,
    FOR,
    CATCHMENT,

    //dam keywords
    DAM,
    FROM,
    TO,
    CAPACITY,
    MAX_RELEASE,
    WHEN,
    LEVEL,
    INFLOW,
    RELEASE,
    DEFAULT,
    SIMULATE,
    DAYS,

    EOF //tells the interpreter that the file has ended

}