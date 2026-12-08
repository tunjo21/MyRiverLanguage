# A1 Rubric Explanation

This document is part of your first submission.  Complete it and include it in your submission zip, alongside your parser, example programs.

## How it works

The rubric explanation is the set of questions below.  The first set, the basic questions, is graded directly and is worth 10\% of your marks for this submission.  Answer them accurately to earn those marks.

The remaining sections ask one question for each of the other rubric items.  These are not graded directly, but your answers help your marker award you the marks for each rubric item, so write your answers below each question text in markdown format and point your marker to where the evidence lives in your submission.

## Basic questions (10)

1. Which chapter of the book did you use as the starting point for your solution?

### Your answer

_I used the Lox implementation from *Crafting Interpreters* as the foundation for my implementation, with Chapter 6, "Parsing Expressions", being the main starting point for my parser._

_However, I did not start by directly copying the Lox language and changing a few keywords. I first worked on the design of my own river language. I considered how rivers, rainfall, combinations, and splits should be represented and experimented with different grammar designs._

_My development process was:_

_1. Explore the river/water-flow problem and its assumptions._
_2. Design the syntax of my language._
_3. Develop a grammar for the syntax._
_4. Design the AST structures needed to represent the language._
_5. Define the tokens and token types._
_6. Adapt the Lox-style recursive-descent parser to my grammar._
_7. Create the main `RiverLanguage.java` program._
_8. Create and test the three example programs._

_The main implementation files are:_

- `Scanner.java`
- `Token.java`
- `TokenType.java`
- `Expr.java`
- `Stmt.java`
- `Parser.java`
- `AstPrinter.java`
- `RiverLanguage.java`


---


2. What is the "working folder", and what command(s) compile your parser?

### Your answer

_The marker should open the `MyRiverLanguage` folder as the working directory._
 
_The project is organised as:_
 
```text
MyRiverLanguage/
├── README.md
├── a1_rubric.md
├── src/
│   ├── AstPrinter.java
│   ├── Expr.java
│   ├── Parser.java
│   ├── RiverLanguage.java
│   ├── Scanner.java
│   ├── Stmt.java
│   ├── Token.java
│   └── TokenType.java
└── examples/
    ├── example1.txt
    ├── example2.txt
    └── example3.txt
```
 
_Using JDK 21, compile the program with:_
 
```bash
javac src/*.java
```
 
_Run the program with:_
 
```bash
java -cp src RiverLanguage
```
 
_When no filename is supplied, the program automatically processes all three example programs:_
 
```text
examples/example1.txt
examples/example2.txt
examples/example3.txt
```
 
_A single example can also be run by providing its filename as a command-line argument. For example:_

```bash
java -cp src RiverLanguage examples/example2.txt
```

_The `RiverLanguage.java` program reads the source file, scans it into tokens, parses the tokens into statements and expressions, and prints the tokens and resulting AST._


---

3. What literal in your language represents a river that gets 10L/s of flow on the first day after 1mm of rainfall?

### Your answer

_My final language does not have a literal that directly represents the complete behaviour described in the question: 10 L/s on the first day after 1 mm of rainfall._
 
_Instead, I added an explicit flow statement:_
 
```text
flow 10;
```
 
_This represents a flow amount of `10` in the river description, but the current Submission One parser does not calculate the relationship between rainfall, time, and flow rate._
 
_For example:_
 
```text
river main {
    flow 10;
}
```
 
_The parser recognises `flow 10;` and represents it in the AST as a `Stmt.Flow` node containing the numeric value._
 
_The language also supports rainfall statements:_
 
```text
rainfall;
```
 
_and:_
 
```text
rainfall 20;
```

_and also:_

```text
rainfall 20 for 3;
```

_These describe rainfall input, while the numerical simulation of water movement over time is intended for the interpreter stage of the project. The `rainfall 20 for 3;` form records both a rainfall amount and duration for the later interpreter stage._

---

1. What symbol in your language shows two rivers combine, and is it a "unary", "binary", or "literal"?

### Your answer

_The `+` symbol is used to combine rivers._
 
_For example:_
 
```text
river main {
    add north + south;
}
```
 
_The `+` symbol is a binary operator because it combines two expressions._
 
_In my AST, this is represented by the `Expr.Combine` class._
 
_Conceptually:_
 
```text
north + south
```
 
_is represented as:_
 
```text
Combine(
    RiverReference(north),
    +,
    RiverReference(south)
)
```
 
_The grammar allows multiple rivers to be combined:_
 
```text
riverExpression
    → IDENTIFIER ("+" IDENTIFIER)* ;
```
 
_Therefore, expressions such as the following are also valid:_
 
```text
add north + south + east + west;
```


5. Does your language include statements, or is it an expression language?

### Your answer

_My language is primarily a statements language._
 
_A program consists of declarations and statements such as:_
 
```text
river north;
```
 
_and:_
 
```text
river main {
    add north + south;
    rainfall 20;
    flow 10;
}
```
 
_The statement types are represented in `Stmt.java`._
 
_The language also contains expressions, but expressions occur inside statements. For example:_
 
```text
north + south
```
 
_is an expression used by the `add` statement._
 
_Therefore, the overall language is statement-based, with expressions being used where required inside statements._
 
---

6. In your language, how long does it take all the water to work through a river system after 1 day of rain?

### Your answer

_The language assumes a 10-day time window for water to work through the river system._
 
_However, the Submission One parser does not simulate the passage of time or calculate the movement of water. The current implementation is concerned with recognising and representing the river-system description._
 
_The time-based water-flow behaviour is intended to be implemented during the interpreter stage of the project._

---

## Log-book submissions (10)

Which file in the zip are your log-book entries and when did you make them?  Your teacher needs to have seen them during the semester.

### Your answer

_My log-book material is included in:_
 
`[Comp3000 LogBook]`
 
_The log-book records my development throughout the semester, including:_
 
* Week 2: compilers and interpreters
* Week 3: Lox
* Week 4: scanning and early language design
* Week 5: representing code and experimenting with grammar/AST design
* Week 6: parsing and developing the final grammar
* Week 7: evaluating expressions and considering how the language could be interpreted
* Week 8: statements and assignment showcase presentations
_The log-book also records the development of my river-language design, including earlier grammar experiments and the later decision to use a more explicit river-system syntax._
 
_For Week 8, I also recorded notes from presentations by other teams and reflected on techniques that could be relevant to my own implementation._
 
---

## Grammar given in the document in Nystrom's notation (20)

Provide the grammar for your language, and how does each of your example programs parse according to it?

### Your answer

_My final grammar is:_
 
```text
program
    → declaration* EOF ;
 
declaration
    → riverDeclaration
    | splitDeclaration ;
 
riverDeclaration
    → "river" IDENTIFIER ";"
    | "river" IDENTIFIER "{" riverBody "}" ;
 
riverBody
    → riverStatement* ;
 
riverStatement
    → addStatement
    | rainfallStatement
    | flowStatement ;
 
addStatement
    → "add" riverExpression ";" ;
 
riverExpression
    → IDENTIFIER ("+" IDENTIFIER)* ;
 
rainfallStatement
    → "rainfall" NUMBER? ("for" NUMBER)? ";" ;
 
flowStatement
    → "flow" NUMBER ";" ;
 
splitDeclaration
    → "split" IDENTIFIER "{"
      splitRule*
      "}" ;
 
splitRule
    → IDENTIFIER NUMBER "%" ";" ;
```
---

## Three example programs (20)

Provide your three example programs here and identify which files in your zip contain them.

### Your answer

_The three example programs are included in the `examples/` directory of my submission._

### Example 1 — Basic river combination

**File:** `examples/example1.txt`

```text
river north;
river south;

river main {
    add north + south;
}
```

_This example demonstrates basic river declarations and combining two rivers using the "add" statement._ 

**File:** `examples/example2.txt`

```text
river north;
river south;

river main {
    add north + south;
    rainfall 20 for 3;
    flow 10;
}
```

_This example demonstrates river combination, a specified rainfall amount with a duration, and an explicit flow amount._

**File:** `examples/example3.txt`

```text
river north;
river south;

river main {
    add north + south;
    rainfall 20;
    flow 10;
}

split main {
    north 30%;
    south 70%;
}
```
_This example demonstrates river combination, rainfall, flow, and splitting a river into branches using percentages._

---

## Parser written in Java based on Lox codebase (20)

Which chapter of the book is your parser based on?  What did you add beyond the Chapter 6 code, and where is that explained?

### Your answer

_My parser is based primarily on Chapter 6, "Parsing Expressions", of *Crafting Interpreters*. I adapted the recursive-descent parsing approach from the Lox parser to the grammar of my own river language._

_The main additions and changes beyond the Chapter 6 code are:_

- River declarations, including rivers with and without bodies.
- River body statements.
- `add` statements for describing incoming rivers.
- River-reference expressions.
- River-combination expressions using the binary `+` operator.
- Rainfall statements, with optional rainfall amounts and durations using the `for` keyword.
- Flow statements using `flow NUMBER`.
- Split declarations and percentage-based split rules.
- AST classes specific to the river language in `Expr.java` and `Stmt.java`.
- An `AstPrinter.java` class to demonstrate the structure produced by the parser.
- `RiverLanguage.java` as the main driver program for scanning, parsing, and displaying the results.
- Command-line file selection, allowing individual examples to be run, while running all three examples when no file is specified.

_The parser itself is implemented in:_

`src/Parser.java`

_The language-specific AST structures are implemented in:_

- `src/Expr.java`
- `src/Stmt.java`

_The scanner and token definitions are implemented in:_

- `src/Scanner.java`
- `src/Token.java`
- `src/TokenType.java`

_The AST output is generated by:_

`src/AstPrinter.java`

_The development and design process is documented in my log-book, while the final grammar and examples are documented in the Grammar and Three Example Programs sections of this document._

---

## Uniqueness and Creativity (20)

What did you do beyond the in-class work?  Point your marker to where it lives in your submission.

### Your answer

_I developed a custom syntax for describing river systems rather than directly using the syntax of the Lox language or copying the exemplar language._

_During development, I experimented with different ways of representing river combinations, rainfall, and splitting. I then simplified and redesigned the syntax into an explicit river-based language._

_The final language includes constructs such as:_

```text
river north;

river main {
    add north + south;
    rainfall 20 for 3;
    flow 10;
}

split main {
    north 30%;
    south 70%;
}
```

_The language also includes an explicit rainfall-duration construct using the `for` keyword, such as `rainfall 20 for 3;`. This allows rainfall amount and duration to be represented directly in the language syntax._

_The custom language design is represented throughout:_
 
* `src/TokenType.java` — language-specific tokens
* `src/Scanner.java` — scanning of the language syntax
* `src/Expr.java` — river-reference and river-combination expressions
* `src/Stmt.java` — river, rainfall, flow, and split statements
* `src/Parser.java` — grammar-specific recursive-descent parser
* `src/AstPrinter.java` — representation of the parsed river system
* `examples/example1.txt`
* `examples/example2.txt`
* `examples/example3.txt`
_The development process and design changes are also documented in my log-book._
 
_The `flow` statement was added as part of the final language design to explicitly represent a flow amount while leaving the time-based numerical simulation for the interpreter stage._
 
