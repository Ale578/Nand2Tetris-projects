import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class CodeWriter {
    BufferedWriter writer;
    static int labelCount = 0;

    CodeWriter(String outputFile) {
        try {
            writer = new BufferedWriter(new FileWriter(outputFile));
        } catch (IOException e) {
            System.out.println("Couldn't open " + outputFile);
        }
    }

    // public void setFileName(String filename) {
    // }


    public void writeArithmetic(String command) throws IOException {
        // Access top value
        writer.write("@SP" + " // " + command + "\n");
        writer.write("M=M-1\n");
        writer.write("A=M\n");
        writer.write("D=M\n");

        if (command.equals("neg")) {
            writer.write("M=-D\n");
            writer.write("@SP\n");
            writer.write("M=M+1\n");
            return;
        } else if (command.equals("not")) {
            writer.write("M=!D\n");
            writer.write("@SP\n");
            writer.write("M=M+1\n");
            return;
        }
        // Access next top value
        writer.write("@SP\n");
        writer.write("M=M-1\n");
        writer.write("A=M\n");
        
        if (command.equals("add")) {
            writer.write("M=D+M\n");

        } else if (command.equals("sub")) {
            writer.write("M=M-D\n");

        } else if (command.equals("eq") || command.equals("lt") || command.equals("gt")) {
            String jumpCommand = "D;J" + command.toUpperCase() + "\n";
            writer.write(
                "D=M-D\n" +
                "@TRUE_" + labelCount + "\n" +
                jumpCommand +
                "\n" +
                "// Not true\n" +
                "@SP\n" +
                "A=M\n" +
                "M=0\n" +
                "@SKIP_" + labelCount + "\n" +
                "0;JMP\n" +
                "\n" +
                "(TRUE_" + labelCount + ")\n" +
                "@SP\n" +
                "A=M\n" +
                "M=-1\n" +
                "(SKIP_" + labelCount + ")\n"
            );
            labelCount++;
        } else if (command.equals("and")) {
            writer.write("M=D&M\n");

        } else if (command.equals("or")) {
            writer.write("M=D|M\n");
        }

        writer.write("@SP\n");
        writer.write("M=M+1\n");
    }

    public void writePushPop(String command, String segment, int index) throws IOException {
        String asmSegment = "";

        if (segment.equals("local")) {
            asmSegment = "LCL";
        } else if (segment.equals("argument")) {
            asmSegment = "ARG";
        } else if (segment.equals("this")) {
            asmSegment = "THIS";
        } else if (segment.equals("that")) {
            asmSegment = "THAT";
        } else if (segment.equals("temp")) {
            asmSegment = "R5";
        } else if (segment.equals("constant")) {
            asmSegment = String.valueOf(index);
        } 
  
        if (command.equals("C_PUSH")) {
            if (segment.equals("constant")) {
                // Get value
                writer.write("@" + index + " // " + "Push " + segment + " " + index + "\n");
                writer.write("D=A\n");
            } else if (segment.equals("pointer")) {
                if (index == 0) {
                    writer.write("@THIS" + " // Push " + segment + " " + index + "\n");
                } else if (index == 1) {
                    writer.write("@THAT" + " // Push " + segment + " " + index + "\n");
                }
                writer.write("D=M\n");

            } else if (segment.equals("temp")) {
                writer.write(
                    // Determine where to push from
                    "@" + asmSegment + " // Push " + segment + " " + index + "\n" +
                    "D=A\n" +
                    "@" + index + "\n" +
                    "D=D+A\n" +

                    // Get value
                    "A=D\n" +
                    "D=M\n"
                );
            } else {
                writer.write(
                    // Determine where to push from
                    "@" + asmSegment + " // Push " + segment + " " + index + "\n" +
                    "D=M\n" +
                    "@" + index + "\n" +
                    "D=D+A\n" +

                    // Get value
                    "A=D\n" +
                    "D=M\n"
                );
            }
            // Push to stack
            writer.write(
                "@SP\n" +
                "A=M\n" +
                "M=D\n" +
                "@SP\n" +
                "M=M+1\n"
            );
        } else {
            if (segment.equals("pointer")) {
                writer.write(
                    // Get topmost value on the stack
                    "@SP" + " // Pop " + segment + " " + index + "\n" +
                    "M=M-1\n" +
                    "A=M\n" +
                    "D=M\n"
                ); 
                // Pop to segment
                if (index == 0) {
                    writer.write("@THIS\n");
                } else if (index == 1) {
                    writer.write("@THAT\n");
                }
                writer.write("M=D\n");

            } else if (segment.equals("temp")) {
                writer.write(
                    // Determine where to pop to
                    "@" + asmSegment + " // Pop " + segment + " " + index + "\n" +
                    "D=A\n" +
                    "@" + index + "\n" +
                    "D=D+A\n" +
                    "@R13\n" +
                    "M=D\n" +

                    // Get topmost value on the stack
                    "@SP\n" +
                    "M=M-1\n" +
                    "A=M\n" +
                    "D=M\n" +

                    // Pop to segment
                    "@R13\n" +
                    "A=M\n" +
                    "M=D\n"
                ); 
            } else {
                writer.write(
                    // Determine where to pop to
                    "@" + asmSegment + " // Pop " + segment + " " + index + "\n" +
                    "D=M\n" +
                    "@" + index + "\n" +
                    "D=D+A\n" +
                    "@R13\n" +
                    "M=D\n" +

                    // Get topmost value on the stack
                    "@SP\n" +
                    "M=M-1\n" +
                    "A=M\n" +
                    "D=M\n" +

                    // Pop to segment
                    "@R13\n" +
                    "A=M\n" +
                    "M=D\n"
                ); 
            }
        }
    }

    public void writeInit() throws IOException {
        writer.write(
            "@256" + " // Initialize" + "\n" +
            "D=A\n" +
            "@SP\n" +
            "M=D\n"
        );
    }

    public void writeLabel(String label) throws IOException {
        writer.write("(" + label + ")\n");
    }

    public void writeGoto(String label) throws IOException {
        writer.write("@" + label + " // Goto " + "\n");
        writer.write("0;JMP\n");
    }

    public void writeIf(String label) throws IOException {
        writer.write("@SP"  + " // Gotoif " + label + "\n");
        writer.write("M=M-1\n");
        writer.write("A=M\n");
        writer.write("D=M\n");
        writer.write("@" + label + "\n");
        writer.write("D;JNE\n");
    }

    public void writeCall(String functionName, int nArgs) throws IOException {

        // Generate label
        int periodIndex = functionName.indexOf(".");
        String className = functionName.substring(0, periodIndex);
        String label = className + "$ret." + labelCount; 
        labelCount++;

        writer.write(
            "@" + label + " // Call " + functionName + "\n" +
            "D=A\n" +
            "@SP\n" +
            "A=M\n" +
            "M=D\n" +
            "@SP\n" +
            "M=M+1\n"
        );

        // Push caller's local address
        writer.write(
            "@LCL\n" +
            "D=M\n" +
            "@SP\n" +
            "A=M\n" +
            "M=D\n" +
            "@SP\n" +
            "M=M+1\n"
        );

        // Push caller's argument address
        writer.write(
            "@ARG\n" +
            "D=M\n" +
            "@SP\n" +
            "A=M\n" +
            "M=D\n" +
            "@SP\n" +
            "M=M+1\n"
        );

        // Push caller's this address
        writer.write(
            "@THIS\n" +
            "D=M\n" +
            "@SP\n" +
            "A=M\n" +
            "M=D\n" +
            "@SP\n" +
            "M=M+1\n"
        );

        // Push caller's that address
        writer.write(
            "@THAT\n" +
            "D=M\n" +
            "@SP\n" +
            "A=M\n" +
            "M=D\n" +
            "@SP\n" +
            "M=M+1\n"
        );

        // ARG = SP - 5 - nArgs
        writer.write(
            // Push SP address to stack
            "@SP\n" + //" // ARG = SP - 5 - nArgs\n" +
            "D=M\n" +
            "A=M\n" +
            "M=D\n" +
            "@SP\n" +
            "M=M+1\n" +
            ""
        );
        writePushPop("C_PUSH", "constant", 7);
        writePushPop("C_PUSH", "constant", nArgs);
        writeArithmetic("sub");
        writeArithmetic("sub");

        writer.write(
            // Set result to ARG
            "@SP\n" +
            "A=M-1\n" +
            "D=M\n" +
            "@ARG\n" +
            "M=D\n" +
            "@SP\n" +
            "M=M-1\n" +
            ""
        );

        // LCL = SP
        writer.write(
            "@SP\n" +
            "D=M\n" +
            "@LCL\n" +
            "M=D\n"
        );

        writeGoto(functionName);

        writeLabel(label);
    }
 
    public void writeReturn() throws IOException {
        // endFrame = LCL
        writer.write(
            "@LCL"  + " // Return" + "\n" +
            "D=M\n" +
            "@R5\n" +
            "M=D\n"
        );

        // retAddr = *(endFrame - 5)
        writePushPop("C_PUSH", "temp", 0); // temp is R5
        writePushPop("C_PUSH", "constant", 5);
        writeArithmetic("sub");
        writer.write(
            // Get address
            "@SP\n" +
            "M=M-1\n" +
            "A=M\n" +
            "D=M\n" +
            // Access value
            "A=D\n" +
            "D=M\n" +

            // Store it
            "@R6\n" +
            "M=D\n"
        );

        writePushPop("C_POP", "argument", 0);

        // SP = ARG + 1
        writer.write(
            "@ARG" + " // SP = ARG + 1" + "\n" +
            "D=M+1\n" +
            "@SP\n" +
            "M=D\n" 
        );

        // THAT = *(endFrame - 1)
        writePushPop("C_PUSH", "temp", 0);
        writePushPop("C_PUSH", "constant", 1);
        writeArithmetic("sub");
        writer.write(
            // Get address
            "@SP\n" +
            "M=M-1\n" +
            "A=M\n" +
            "D=M\n" +
            // Access value
            "A=D\n" +
            "D=M\n" +
            // Store it
            "@THAT\n" +
            "M=D\n"
        );

        // THIS = *(endFrame - 2)
        writePushPop("C_PUSH", "temp", 0);
        writePushPop("C_PUSH", "constant", 2);
        writeArithmetic("sub");
        writer.write(
            // Get address
            "@SP\n" +
            "M=M-1\n" +
            "A=M\n" +
            "D=M\n" +
            // Access value
            "A=D\n" +
            "D=M\n" +
            // Store it
            "@THIS\n" +
            "M=D\n"
        );

        // ARG = *(endFrame - 3)
        writePushPop("C_PUSH", "temp", 0);
        writePushPop("C_PUSH", "constant", 3);
        writeArithmetic("sub");
        writer.write(
            // Get address
            "@SP\n" +
            "M=M-1\n" +
            "A=M\n" +
            "D=M\n" +
            // Access value
            "A=D\n" +
            "D=M\n" +
            // Store it
            "@ARG\n" +
            "M=D\n"
        );

        // LCL = *(endFrame - 4)
        writePushPop("C_PUSH", "temp", 0);
        writePushPop("C_PUSH", "constant", 4);
        writeArithmetic("sub");
        writer.write(
            // Get address
            "@SP\n" +
            "M=M-1\n" +

            "A=M\n" +
            "D=M\n" +
            // Access value
            "A=D\n" +
            "D=M\n" +
            // Store it
            "@LCL\n" +
            "M=D\n"
        );

        // goto retAddr
        writer.write(
            "@R6\n" +
            "A=M\n" +
            "0;JMP\n"
        );

    }

    public void writeFunction(String functionName, int numLocals) throws IOException {
        writeLabel(functionName);
        for (int i = 0; i < numLocals; i++) {
            writePushPop("C_PUSH", "constant", 0);
        }
    }

    public void close() throws IOException {
        writer.close();
    }
}