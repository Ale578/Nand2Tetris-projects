import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/*
Breaks down input file into tokens and determines their types according to the Jack grammar, ignoring comments.
 */
public class JackTokenizer {
    private BufferedReader reader;
    private int nextChar;
    private String currentToken;
    private static final String SYMBOLS = "{}()[].,;+-*/&|<>=~";
    private static final Set<String> KEYWORDS = new HashSet<>(Arrays.asList(
        "class", "method", "function",
        "constructor", "int",
        "boolean", "char", "void",
        "var", "static", "field", "let",
        "do", "if", "else", "while",
        "return", "true", "false",
        "null", "this"
    ));

    public JackTokenizer(String file) throws IOException {
        Charset charset = Charset.forName("US-ASCII");
        Path path = Paths.get(file);
        reader = Files.newBufferedReader(path, charset);
        nextChar = reader.read();
    }

    /*Makes tokenizer move ahead until it finds a valid token, sets it as the current token and returns true or there are no more chars to read and returns false.*/
    public boolean hasMoreTokens() throws IOException {
        while (nextChar != -1) { // null
            if (nextChar != 32 && nextChar != 10) { // skip spaces and new lines
                return true;
            }
            nextChar = reader.read();
        }
        return false;
    }

    public void advance() throws IOException {
        currentToken = "";
        char firstChar = (char) nextChar;
        currentToken += firstChar;
        nextChar = reader.read();

        // Handles symbols
        if (tokenType() == "SYMBOL") {
            return;
        }
        
        // Handles numbers
        if (Character.isDigit(firstChar)) {
            while (Character.isDigit((char) nextChar)) {
                currentToken += (char) nextChar;
                nextChar = reader.read();
            }
            return;
        }

        // Handles strings
        if (firstChar == '\"') {
            while (nextChar != 34) { // end quote
                currentToken += (char) nextChar;
                nextChar = reader.read();
            }
            currentToken += (char) nextChar;
            nextChar = reader.read();
            return;
        }
        
        // Handles keywords and identifiers
        if (Character.isLetter(firstChar) || firstChar == '_') {
            while (Character.isLetterOrDigit((char) nextChar) || (char) nextChar == '_') {
                currentToken += (char) nextChar;
                nextChar = reader.read();
            }
            return;
        }
    }

    public String tokenType() {
        if (SYMBOLS.indexOf(currentToken) != -1) {
            return "SYMBOL";
        }

        if (currentToken.matches("^\\d+$")) {
            int number = Integer.parseInt(currentToken);
            if (0 <= number && number <= 32767) {
                return "INT_CONST";
            }
        }

        if (currentToken.matches("^\".*\"$")) {
            return "STRING_CONST";
        }

        if (KEYWORDS.contains(currentToken)) {
            return "KEYWORD";
        }

        if (currentToken.matches("^[a-zA-Z_]([a-zA-Z\\d]|_)*")) {
            return "IDENTIFIER";
        }

        return "idk";
    }

    public String keyWord() {
        return currentToken.toUpperCase();
    }

    public char symbol() {
        return currentToken.charAt(0);
    }

    public String identifier() {
        return currentToken;
    }

    public int intVal() {
        return Integer.parseInt(currentToken);
    }

    public String stringVal() {
        return currentToken.substring(1, currentToken.length() - 1);
    }

}
