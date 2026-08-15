import java.util.HashMap;

/**
 * Associates the identifier names found in the input with identifier 
 * properties needed for compilation: type, kind, and index 
 */
public class SymbolTable {
    private HashMap<String, Symbol> table;
    private int staticIndex, fieldIndex, argIndex, varIndex;

    public SymbolTable() {
        table = new HashMap<>();
        staticIndex = 0;
        fieldIndex = 0;
        argIndex = 0;
        varIndex = 0;
    }

    public void define(String name, String type, String kind) {

        int index = 0;

        switch (name) {
            case "static":
                index = staticIndex;
                staticIndex++;
                break;
            case "field":
                index = fieldIndex;
                fieldIndex++;
                break;
            case "arg":
                index = argIndex;
                argIndex++;
                break;
            case "var":
                index = varIndex;
                varIndex++;
                break;
        }

        table.put(name, new Symbol(type, kind, String.valueOf(index)));

    }

    public int varCount(String kind) { // MIGHT BE USELESS

        int count = 0;

        for (Symbol symbol: table.values()) {
            if (symbol.kind.equals(kind)) {
                count++;
            }
        }

        return count;
    }

    public String kindOf(String name) {
        if (table.containsKey(name)) {
            return table.get(name).kind;
        } else {
            return "none";
        }
    }

    public String typeOf(String name) {
        if (table.containsKey(name)) {
            return table.get(name).type;
        } else {
            return "none";
        }
    }

    public String indexOf(String name) {
        if (table.containsKey(name)) {
            return table.get(name).index;
        } else {
            return "none";
        }
    }
}
