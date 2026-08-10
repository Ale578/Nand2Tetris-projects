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
            writer.close();
            } catch (IOException e) {
                     System.err.println("Unable to open " + f);
            }
        }
    }
}
