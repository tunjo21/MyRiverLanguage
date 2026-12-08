import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class ScannerTest {

    public static void main(String[] args) {

        try {
            String source = Files.readString(
                Paths.get("examples/dam_test.txt")
            );

            // Scan the source code into tokens.
            Scanner scanner = new Scanner(source);
            List<Token> tokens = scanner.scanTokens();

            // Display the tokens.
            System.out.println("===== SCANNER TEST =====");

            for (Token token : tokens) {
                System.out.println(token);
            }

            System.out.println("\nScanner test completed!");

        } catch (Exception error) {
            System.out.println("Scanner test failed.");
            error.printStackTrace();
        }
    }
}