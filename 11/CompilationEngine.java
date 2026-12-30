import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Set;

/** Parses tokenized input to emit the structure of the program as xml files, according to the Jack grammar. */
public class CompilationEngine {

    public JackTokenizer tokenizer;
    public BufferedWriter writer;
    private static final String OPERATORS = "+-*/&|<>=";

    private SymbolTable classSymbolTable;
    private SymbolTable subroutineSymbolTable;

    private String currentClassName;

    public void compileFile(JackTokenizer input, String file) throws IOException {

        tokenizer = input;

        writer = new BufferedWriter(new FileWriter(file));

        compileClass();

        writer.close();

    }

    private void advance() throws IOException {
        if (tokenizer.hasMoreTokens()) {

            tokenizer.advance();

        } else {
            System.err.println("Syntax error on line " + tokenizer.getLineNumber() + ": expected to be able to advance");
            System.exit(1);
        }
    }

    public void compileClass() throws IOException {
        writer.write("<class>\n");

        eat("class");

        currentClassName = eatIdentifier();

        classSymbolTable = new SymbolTable();

        eat("{");

        while (isClassVarDec()) {
            
            compileClassVarDec();
        }

        while (isSubroutine()) {

            compileSubroutine();
        }

        eatWithoutAdvance("}");

        writer.write("</class>\n");
    }

    private void compileClassVarDec() throws IOException { 
        writer.write("<classVarDec>\n");

        eat(Set.of("static", "field"));
        
        eatType();

        eatIdentifier();

        while (tokenizer.getCurrentToken().equals(",")) {

            eat(",");

            eatIdentifier();
        }

        eat(";");

        writer.write("</classVarDec>\n");
    }

    private void compileSubroutine() throws IOException {
        writer.write("<subroutineDec>\n");

        eat(Set.of("constructor", "function", "method"));

        if (tokenizer.getCurrentToken().equals("void") || isType()) { 

                writeCurrentToken();

                advance();
        } else {
            System.err.println("Syntax error on line " + tokenizer.getLineNumber() 
            + ": expected type or void, got '" + tokenizer.getCurrentToken() + "' (" + tokenizer.tokenType() + ")");
            System.exit(1);
        }

        eatIdentifier();

        eat("(");

        compileParameterList();

        eat(")");

        writer.write("<subroutineBody>\n");
    
        eat("{");

        while (tokenizer.getCurrentToken().equals("var")) {

            compileVarDec();
        }

        compileStatements();

        eat("}");

        writer.write("</subroutineBody>\n");

        writer.write("</subroutineDec>\n");
    }

    private void compileParameterList() throws IOException {
        writer.write("<parameterList>\n");

        if (isType()) {
                
            eatType();

            eatIdentifier();

            while (tokenizer.getCurrentToken().equals(",")) {

                eat(",");

                eatType();

                eatIdentifier();
            }
        }

        writer.write("</parameterList>\n");

    }

    private void compileVarDec() throws IOException {
        writer.write("<varDec>\n");

        eat("var");

        eatType();

        eatIdentifier();

        while (tokenizer.getCurrentToken().equals(",")) {

            eat(",");

            eatIdentifier();
        }
        
        eat(";");

        writer.write("</varDec>\n");
    }

    private void compileStatements() throws IOException {
        writer.write("<statements>\n");

        while (isStatement()) {

            if (tokenizer.getCurrentToken().equals("if")) {
                compileIf();
                
            } else if (tokenizer.getCurrentToken().equals("while")) {
                compileWhile();

            } else if (tokenizer.getCurrentToken().equals("let")) {
                compileLet();

            } else if (tokenizer.getCurrentToken().equals("return")) {
                compileReturn();

            } else if (tokenizer.getCurrentToken().equals("do")) {
                compileDo();

            }
        }
        writer.write("</statements>\n");
    }

    private void compileDo() throws IOException {
        writer.write("<doStatement>\n");

        eat("do");

        // compile subroutine call
        eatIdentifier();

        if (tokenizer.getCurrentToken().equals(".")) {

            eat(".");

            eatIdentifier();
        }

        eat("(");

        compileExpressionList();

        eat(")");

        eat(";");

        writer.write("</doStatement>\n");

    }

    private void compileLet() throws IOException {
        writer.write("<letStatement>\n");

        eat("let");

        eatIdentifier();

        if (tokenizer.getCurrentToken().equals("[")) {

            eat("[");

            compileExpression();

            eat("]");
        }

        eat("=");

        compileExpression();

        eat(";");

        writer.write("</letStatement>\n");
    }

    private void compileWhile() throws IOException {
        writer.write("<whileStatement>\n");

        eat("while");

        eat("(");

        compileExpression();

        eat(")");

        eat("{");

        compileStatements();

        eat("}");

        writer.write("</whileStatement>\n");
    }

    private void compileReturn() throws IOException {
        writer.write("<returnStatement>\n");

        eat("return");

        if (isTerm()) {

            compileExpression();
        }

        eat(";");

        writer.write("</returnStatement>\n");
    }

    private void compileIf() throws IOException {
        writer.write("<ifStatement>\n");

        eat("if");

        eat("(");

        compileExpression();

        eat(")");

        eat("{");

        compileStatements();

        eat("}");

        if (tokenizer.getCurrentToken().equals("else")) {

            eat("else");

            eat("{");

            compileStatements();

            eat("}");
        }

        writer.write("</ifStatement>\n");
    }

    private void compileExpression() throws IOException {
        writer.write("<expression>\n");

        compileTerm();

        if (OPERATORS.contains(tokenizer.getCurrentToken())) {

            writeCurrentToken();

            advance();

            compileTerm();
        }

        writer.write("</expression>\n");
    }

    public void compileTerm() throws IOException {
        writer.write("<term>\n");

        if (tokenizer.tokenType().equals("integerConstant")
        || tokenizer.tokenType().equals("stringConstant")
        || Set.of("true", "false", "null", "this").contains(tokenizer.getCurrentToken())) {
                
            writeCurrentToken();

            advance();

        } else if (tokenizer.tokenType().equals("identifier")) {

            // eatIdentifier();

            advance();

            if (tokenizer.getCurrentToken().equals("[")) { // array

                tokenizer.rewind();

                eatIdentifier();

                eat("[");

                compileExpression();

                eat("]");

            } else if (tokenizer.getCurrentToken().equals("(")) { // subroutine call 

                tokenizer.rewind();

                eatIdentifier();

                eat("(");

                compileExpression();

                eat(")");
            
            } else if (tokenizer.getCurrentToken().equals(".")) { // subroutine call with class name

                tokenizer.rewind();

                eatIdentifier();

                eat(".");

                eatIdentifier();

                eat("(");

                compileExpressionList();

                eat(")");
            }

        } else if (tokenizer.getCurrentToken().equals("(")) {

            eat("(");

            compileExpression();

            eat(")");

        } else if (Set.of("-", "~").contains(tokenizer.getCurrentToken())) {

            writeCurrentToken();

            advance();

            compileTerm();
    
        } else {
            System.err.println("Syntax error on line " + tokenizer.getLineNumber()
            + ": expected term, got '" + tokenizer.getCurrentToken() + "' (" + tokenizer.tokenType() + ")");
            System.exit(1);
        }

        writer.write("</term>\n");
    }

    private void compileExpressionList() throws IOException {
        writer.write("<expressionList>\n");

        if (isTerm()) {

            compileExpression();
            
            while (tokenizer.getCurrentToken().equals(",")) {
                
                eat(",");

                compileExpression();
            }

        }

        writer.write("</expressionList>\n");
    }

    private void writeCurrentToken() throws IOException {

        switch (tokenizer.tokenType()) {
            case "keyword":
            case "integerConstant":
            case "stringConstant":
                writer.write("<" + tokenizer.tokenType() + "> " + tokenizer.getCurrentToken() + " </" + tokenizer.tokenType() + ">\n");
                break;
            case "identifier":
                String kind = classSymbolTable.kindOf(tokenizer.getCurrentToken());
                writer.write("<" + kind + "> " + tokenizer.getCurrentToken() + " </" + kind + ">\n");

                break;
            case "symbol":
                writer.write("<" + tokenizer.tokenType() + "> ");

                char symbol = tokenizer.symbol();
                        
                if (symbol == '<') {
                    writer.write("&lt;");
                } else if (symbol == '>') {
                    writer.write("&gt;");
                } else if (symbol == '"') {
                    writer.write("&quot;");
                } else if (symbol == '&') {
                    writer.write("&amp;");
                } else {
                    writer.write(symbol);
                }
                writer.write(" </" + tokenizer.tokenType() + ">\n");
        }
    }

    private void eat(String expected) throws IOException {
        if (tokenizer.getCurrentToken().equals(expected)) {
            writeCurrentToken();

            advance();
        } else {
            System.err.println("Syntax error on line " + tokenizer.getLineNumber() 
            + ": expected '" + expected + "', got '" + tokenizer.getCurrentToken() + "' (" + tokenizer.tokenType() + ")");
            System.exit(1);
        }
    }

    private void eatWithoutAdvance(String expected) throws IOException {
        if (tokenizer.getCurrentToken().equals(expected)) {
            writeCurrentToken();

        } else {
            System.err.println("Syntax error on line " + tokenizer.getLineNumber() 
            + ": expected '" + expected + "', got '" + tokenizer.getCurrentToken() + "' (" + tokenizer.tokenType() + ")");
            System.exit(1);
        }
    }

    private void eat(Set<String> expected) throws IOException {
        if (expected.contains(tokenizer.getCurrentToken())) {
            writeCurrentToken();

            advance();
        } else {
            System.err.println("Syntax error on line " + tokenizer.getLineNumber() 
            + ": expected one of " + expected + ", got '" + tokenizer.getCurrentToken() + "' (" + tokenizer.tokenType() + ")");
            System.exit(1);
        }
    }

    private String eatIdentifier() throws IOException {

        String identifier = tokenizer.getCurrentToken();

        if (tokenizer.tokenType().equals("identifier")) {

            writeCurrentToken();

            advance();

        } else {
            System.err.println("Syntax error on line " + tokenizer.getLineNumber() 
            + ": expected identifier, got '" + tokenizer.getCurrentToken() + "' (" + tokenizer.tokenType() + ")");
            System.exit(1);
        }

        return identifier;
    }

    private void eatType() throws IOException {
        if (isType()) {

            writeCurrentToken();

            advance();
        } else {
            System.err.println("Syntax error on line " + tokenizer.getLineNumber() 
            + ": expected type, got '" + tokenizer.getCurrentToken() + "' (" + tokenizer.tokenType() + ")");
            System.exit(1);
        }
    }

    /** Returns true if tokens make up a term. Does not distinguish between variable, array, and subroutine call. */
    public boolean isTerm() throws IOException {
        if (Set.of("integerConstant", "stringConstant", "identifier").contains(tokenizer.getCurrentToken())
        || tokenizer.getCurrentToken().equals("(")
        || Set.of("true", "false", "null", "this").contains(tokenizer.getCurrentToken())) {

            return true;

        } else if (Set.of("-", "~").contains(tokenizer.getCurrentToken())) {

            advance();

                if (isTerm()) {

                    tokenizer.rewind();

                    return true;
                }
        } 
        return false;
    }

    private boolean isSubroutine() {
        return tokenizer.getCurrentToken().equals("constructor")
            || tokenizer.getCurrentToken().equals("function")
            || tokenizer.getCurrentToken().equals("method");
    }

    private boolean isClassVarDec() {
        return tokenizer.getCurrentToken().equals("static") 
            || tokenizer.getCurrentToken().equals("field"); 
    }

    private boolean isType() {
        return tokenizer.getCurrentToken().equals("int")
            || tokenizer.getCurrentToken().equals("char")
            || tokenizer.getCurrentToken().equals("boolean")
            || tokenizer.tokenType().equals("identifier");
    }

    private boolean isStatement() {
        return tokenizer.getCurrentToken().equals("if")
            || tokenizer.getCurrentToken().equals("while")
            || tokenizer.getCurrentToken().equals("let")
            || tokenizer.getCurrentToken().equals("return")
            || tokenizer.getCurrentToken().equals("do");
    }
}
