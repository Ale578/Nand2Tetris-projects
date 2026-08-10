import java.io.PushbackReader;
import java.io.FileReader;
import java.io.IOException;


/*
Breaks down input file into tokens and determines their types according to the Jack grammar, ignoring comments.
 */
public class JackTokenizer {
    private PushbackReader reader;
    private int nextChar;
    private String currentToken;
    private String previousToken;
    private int lineNumber;
    private static final String SYMBOLS = "{}()[].,;+-*/&|<>=~";

    public JackTokenizer(String file) throws IOException {
        reader = new PushbackReader(new FileReader(file), 1024);
        nextChar = reader.read();
        lineNumber = 1;
    }

    /** Makes tokenizer move ahead until it finds the start of
     * a valid token and returns true or there are no more chars to read and returns false.
     * Also ignores comments.
     */
    public boolean hasMoreTokens() throws IOException {
        while (nextChar != -1) { // stop when end of file
            
            handleComments();

            if (nextChar != 32 && nextChar != 10 && nextChar != 13 && nextChar != 9) { // skip spaces, new lines and tabs
                return true;
            }

            if (nextChar == 10) {
                lineNumber++;
            }

            nextChar = reader.read();
        }
        return false;
    }

    private void handleComments() throws IOException {
        if (nextChar == 47) { // first forward slash suggests potential comment
            int previousChar = nextChar;
            nextChar = reader.read();

            // Handle single-line comment: //
            if (nextChar == 47) { // second forward slash
                while (nextChar != -1 && nextChar != 10 && nextChar != 13) { // line break
                    nextChar = reader.read();
                }
                return;
            }

            // Handle multi-line comment: /* */
            if (nextChar == 42) { // opening asterisk
                while (nextChar != -1) { 
                    nextChar = reader.read();
                    if (nextChar == 42) { // asterisk 
                        nextChar = reader.read();
                        if (nextChar == 47) { // closing forward slash
                            nextChar = reader.read();
                            return;
                        }
                    }
                }
            }

            reader.unread(nextChar);
            nextChar = previousChar;
            return;
        }
    }

    /** Builds the current token from the input stream based on the type of token.*/
    public void advance() throws IOException {

        previousToken = currentToken;
        currentToken = "";
        char firstChar = (char) nextChar;
        currentToken += firstChar;
        nextChar = reader.read();

        // Handles symbols
        if (tokenType() == TokenType.SYMBOL) {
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

    /** Determines the type of the current token.*/
    public TokenType tokenType() {
        if (SYMBOLS.indexOf(currentToken) != -1) {
            return TokenType.SYMBOL;
        }

        if (currentToken.matches("^\\d+$")) {
            int number = Integer.parseInt(currentToken);
            if (0 <= number && number <= 32767) {
                return TokenType.INT_CONST;
            }
        }

        if (currentToken.matches("^\".*\"$")) {
            return TokenType.STRING_CONST;
        }

        try {
        KeyWord.valueOf(currentToken.toUpperCase());
            return TokenType.KEYWORD;

        } catch (IllegalArgumentException e) {}


        if (currentToken.matches("^[a-zA-Z_]([a-zA-Z\\d]|_)*")) {
            return TokenType.IDENTIFIER;
        }

        return TokenType.idk;
    }

    /**Makes the tokenizer go back on token */
    public void rewind() throws IOException {

        reader.unread(nextChar);

        String reversed = new StringBuilder(currentToken).deleteCharAt(0).reverse().toString();

        for (int c : reversed.toCharArray()) {
            //System.out.println((char) c);
            reader.unread(c);
        }
        nextChar = currentToken.charAt(0);
        
        currentToken = previousToken;

        return;
    }

    public KeyWord keyWord() {
        return KeyWord.valueOf(currentToken.toUpperCase());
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

    public String getCurrentToken() {
        return currentToken;
    }

    public int getLineNumber() {
        return lineNumber;
    }

}
