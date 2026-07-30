import java.io.IOException;
import java.util.ArrayList;
import java.io.File;

import java.io.BufferedWriter;
import java.io.FileWriter;

/**
Orchestrates JackTokenizer and CompilationEngine to output an xml parse tree from the input files, as specified by the Jack grammar.
*/
public class JackAnalyzer {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Usage: java JackAnalyzer <program>");
            return;
        }

        String f = args[0];

        JackTokenizer tokenizer = null;

        BufferedWriter writer = null;
        
        try {
            tokenizer = new JackTokenizer(f);
            writer = new BufferedWriter(new FileWriter("../../tools/output.xml"));

            writer.write("<tokens>");
            writer.newLine();

            while (tokenizer.hasMoreTokens()) {

                tokenizer.advance();

                String tokenType = tokenizer.tokenType().name();

                if (tokenType.equals("KEYWORD")) {
                    writer.write("<" + tokenType.toLowerCase() + "> ");
                    writer.write(tokenizer.keyWord().toLowerCase());
                    writer.write(" </" + tokenType.toLowerCase() + ">");

                } else if (tokenType.equals("SYMBOL")) {

                    writer.write("<" + tokenType.toLowerCase() + "> ");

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

                    writer.write(" </" + tokenType.toLowerCase() + ">");

                } else if (tokenType.equals("IDENTIFIER")) {
                    writer.write("<" + tokenType.toLowerCase() + "> ");
                    writer.write(tokenizer.identifier());
                    writer.write(" </" + tokenType.toLowerCase() + ">");

                } else if (tokenType.equals("INT_CONST")) {
                    writer.write("<integerConstant> ");
                    writer.write(String.valueOf(tokenizer.intVal()));
                    writer.write(" </integerConstant>");

                } else if (tokenType.equals("STRING_CONST")) {
                    writer.write("<stringConstant> ");
                    writer.write(tokenizer.stringVal());
                    writer.write(" </stringConstant>");
                }
                writer.newLine();
            }
            writer.write("</tokens>");
        } catch (IOException e) {
                System.err.println("Unable to open " + f);
        }

        try {
            writer.close();
        } catch (IOException e) {
                System.err.println("Unable to close");
        }

    }
}
