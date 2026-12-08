import java.util.List;
import java.nio.file.Files;
import java.nio.file.Paths;

public class RiverLanguage {
    public static void main(String[] args) {

    
   //all examples

        if (args.length > 0) {
            runExample(args[0]);
        } else {
            runExample("examples/example1.txt");
            runExample("examples/example2.txt");
            runExample("examples/example3.txt");
            runExample("examples/example4.txt");
            runExample("examples/example5.txt");
            runExample("examples/example6.txt");
        }
    }

private static void runExample(String fileName) {
    try {
        //read the entire example file as a string
        String source = Files.readString(Paths.get(fileName));

        // Step 1: Scan the source code into tokens
        Scanner scanner = new Scanner(source);
        List<Token> tokens = scanner.scanTokens();

        // Step 2: Parse the tokens into an AST
        Parser parser = new Parser(tokens);
        List<Stmt> statements = parser.parse();


        System.out.println("=================");
        System.out.println("EXAMPLE: " + fileName);
        System.out.println("=================");

        //rint the tokens so we can see what the scanner produced
        System.out.println("TOKENS:");

        for (Token token : tokens) {
            System.out.println(token);
        }

        //print how many top-level statements were parsed.
        System.out.println();
        System.out.println(
            "Number of statements parsed: "
            + statements.size()
        );

        // Step 3: Print the AST produced by the parser
        AstPrinter printer = new AstPrinter();

        System.out.println();
        System.out.println("AST:");
        System.out.println(printer.print(statements));
        
        Interpreter interpreter = new Interpreter();//Execute the parsed river program
        interpreter.interpret(statements);

    } catch (Exception error) {

        //print an error if the example file cannot be read.
        System.out.println(
            "Could not read file: " + fileName
        );

        error.printStackTrace();
    }
    }
}