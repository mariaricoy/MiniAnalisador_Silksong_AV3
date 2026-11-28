import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// Cada nó representa uma parte do código: declaração, operação, if etc.
public class Node {
    public final String kind, value;
    public final int line, col;
    public final List<Node> children;

    public Node(String kind, int line, int col, String value, List<Node> children) {
        this.kind = kind;
        this.line = line;
        this.col = col;
        this.value = value;
        this.children = children;
    }

    public static Node of(String kind, int line, int col, String value, Node... children) {
        return new Node(kind, line, col, value, new ArrayList<>(Arrays.asList(children)));
    }

    // Apresento os nomes dos nós em português para facilitar a leitura da árvore.
    private String nomeNo() {
        switch (kind) {
            case "program": return "programa";
            case "decl": return "declaracao";
            case "seda": return "sequencia de seda";
            case "assign": return "atribuicao";
            case "print": return "mostrar";
            case "if": return "se";
            case "block": return "bloco";
            case "number": return "numero";
            case "boolean": return "valor logico";
            case "variable": return "variavel";
            default: return kind;
        }
    }

    // A indentação ajuda a visualizar a árvore no terminal.
    public void display(String indent) {
        System.out.println(indent + nomeNo() + (value == null ? "" : " [" + value + "]")
                + " (" + line + ":" + col + ")");
        for (Node child : children) {
            child.display(indent + "  ");
        }
    }
}
