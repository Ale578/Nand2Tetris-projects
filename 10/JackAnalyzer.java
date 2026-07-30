import java.io.IOException;
import java.util.ArrayList;
import java.io.File;

import java.io.BufferedWriter;
import java.io.FileWriter;

/*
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
            writer = new BufferedWriter(new FileWriter("output.xml"));

            writer.write("<tokens>");
            writer.newLine();

            while (tokenizer.hasMoreTokens()) {

                tokenizer.advance();

                String token = tokenizer.getCurrentToken();

                writer.write("<" + tokenizer.tokenType(token) + "> ");
                writer.write(token);
                writer.write(" </" + tokenizer.tokenType(token) + ">");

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
