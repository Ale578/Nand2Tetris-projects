import java.io.IOException;
import java.util.ArrayList;
import java.io.File;

/**
Orchestrates JackTokenizer and CompilationEngine to output xml parse trees from the input files, as specified by the Jack grammar.
*/
public class JackCompiler {
    public static void main(String[] args) {

        if (args.length == 0) {
            System.err.println("Usage: java JackCompiler <program>");
            return;
        }

        CompilationEngine compilationEngine;

        ArrayList<String> files = handleFileOrDirectory(new File(args[0]));

        for (String file : files) {

            try {
                
                JackTokenizer tokenizer = new JackTokenizer(file);
                
                if (tokenizer.hasMoreTokens()) {

                    tokenizer.advance();

                    if (tokenizer.getCurrentToken().equals("class")) {

                        compilationEngine = new CompilationEngine();

                        compilationEngine.compileFile(tokenizer, file.replace(".jack", ".xml"));

                    } else {
                        System.err.println("Syntax error on line " + tokenizer.getLineNumber() 
                        + ": expected class, got '" + tokenizer.getCurrentToken() + "' (" + tokenizer.tokenType() + ")");
                        return;
                    }
                }

            } catch (IOException e) {
                     System.err.println("Unable to open " + file);
            }
        }
    }

    private static ArrayList<String> handleFileOrDirectory(File f) {

        ArrayList<String> files = new ArrayList<>();

        if (f.isFile()) {

            files.add(f.getPath());

        } else if (f.isDirectory()) {

            for (File file : f.listFiles()) {

                if (file.getPath().endsWith(".jack")) {

                    files.add(file.getPath());
                }
            }
        }
        return files;
    }
}
