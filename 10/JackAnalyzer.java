import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.io.File;


/**
Orchestrates JackTokenizer and CompilationEngine to output xml parse trees from the input files, as specified by the Jack grammar.
*/
public class JackAnalyzer {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Usage: java JackAnalyzer <program>");
            return;
        }

        // Handle single file or directory
        File f = new File(args[0]);
        ArrayList<String> files = new ArrayList<>();
        if (f.isFile()) {
            files.add(f.getPath());
        } else if (f.isDirectory()) {
            for (File file : f.listFiles()) {
                if (file.getPath().endsWith(".jack")) {
                    files.add(file.getPath());
                    System.out.println(file);
                }
            }
        }

        JackTokenizer tokenizer = null;

        BufferedWriter writer = null;

        CompilationEngine parser = null;

        for (String file : files) {

            try {
                
                tokenizer = new JackTokenizer(file);

                writer = new BufferedWriter(new FileWriter(file.replace(".jack", "7.xml"))); // CHANGE ONCE DONE WITH TESTING
                if (tokenizer.hasMoreTokens()) {
                    tokenizer.advance();

                    if (tokenizer.getCurrentToken().equals("class")) {
                        parser = new CompilationEngine(tokenizer, writer);
                        parser.compileClass();
                    } 
                }

                //String tokenType = tokenizer.tokenType().name();


            //     writer.write("<tokens>");
            //     writer.newLine();

            //     while (tokenizer.hasMoreTokens()) {

            //         tokenizer.advance();

            //         String tokenType = tokenizer.tokenType().name();

            //         if (tokenType.equals("KEYWORD")) {
            //             writer.write("<" + tokenType.toLowerCase() + "> ");
            //             writer.write(tokenizer.keyWord().name().toLowerCase());
            //             writer.write(" </" + tokenType.toLowerCase() + ">");

            //         } else if (tokenType.equals("SYMBOL")) {

            //             writer.write("<" + tokenType.toLowerCase() + "> ");

            //             char symbol = tokenizer.symbol();
                        
            //             if (symbol == '<') {
            //                 writer.write("&lt;");
            //             } else if (symbol == '>') {
            //                 writer.write("&gt;");
            //             } else if (symbol == '"') {
            //                 writer.write("&quot;");
            //             } else if (symbol == '&') {
            //                 writer.write("&amp;");
            //             } else {
            //                 writer.write(symbol);
            //             }

            //             writer.write(" </" + tokenType.toLowerCase() + ">");

            //         } else if (tokenType.equals("IDENTIFIER")) {
            //             writer.write("<" + tokenType.toLowerCase() + "> ");
            //             writer.write(tokenizer.identifier());
            //             writer.write(" </" + tokenType.toLowerCase() + ">");

            //         } else if (tokenType.equals("INT_CONST")) {
            //             writer.write("<integerConstant> ");
            //             writer.write(String.valueOf(tokenizer.intVal()));
            //             writer.write(" </integerConstant>");

            //         } else if (tokenType.equals("STRING_CONST")) {
            //             writer.write("<stringConstant> ");
            //             writer.write(tokenizer.stringVal());
            //             writer.write(" </stringConstant>");
            //         }
            //         writer.newLine();
            //     }
            //     writer.write("</tokens>");
            writer.close();
            } catch (IOException e) {
                     System.err.println("Unable to open " + f);
            }
        }
    }
}
