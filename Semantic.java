import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Semantic {
    // Dados que precisamos guardar sobre cada variável declarada.
    static class Entry {
        final String name, type;
        final int line, col, scope;

        Entry(String name, String type, int line, int col, int scope) {
            this.name = name;
            this.type = type;
            this.line = line;
            this.col = col;
            this.scope = scope;
        }
    }

    private final Deque<Map<String, Entry>> scopes = new ArrayDeque<>();
    private final Deque<Integer> scopeIds = new ArrayDeque<>();
    private final List<Entry> declared = new ArrayList<>();
    public final List<String> errors = new ArrayList<>();
    private int nextScope = 0;

    private void enterScope() {
        scopes.push(new LinkedHashMap<>());
        scopeIds.push(nextScope++);
    }

    private void leaveScope() {
        scopes.pop();
        scopeIds.pop();
    }

    private void error(Node node, String message) {
        errors.add("Erro semantico na linha " + node.line + ", coluna " + node.col + ": " + message);
    }

    // Procura primeiro no bloco atual e depois nos blocos de fora.
    private Entry lookup(String name) {
        for (Map<String, Entry> scope : scopes) {
            if (scope.containsKey(name)) {
                return scope.get(name);
            }
        }
        return null;
    }

    public void analyze(Node root) {
        enterScope();
        for (Node statement : root.children) {
            visit(statement);
        }
        leaveScope();
    }

    private void visit(Node node) {
        switch (node.kind) {
            case "decl": {
                String[] parts = node.value.split(" ", 2);
                String type = parts[0];
                String name = parts[1];
                String expressionType = typeOf(node.children.get(0));

                if (scopes.peek().containsKey(name)) {
                    error(node, "variavel '" + name + "' ja declarada neste escopo");
                } else {
                    Entry entry = new Entry(name, type, node.line, node.col, scopeIds.peek());
                    scopes.peek().put(name, entry);
                    declared.add(entry);
                }

                if (!expressionType.equals("error") && !expressionType.equals(type)) {
                    error(node, "tipo incompativel: '" + name + "' e " + type
                            + ", expressao e " + expressionType);
                }
                break;
            }
            case "assign": {
                Entry entry = lookup(node.value);
                if (entry == null) {
                    error(node, "variavel '" + node.value + "' nao declarada");
                }
                String expressionType = typeOf(node.children.get(0));
                if (entry != null && !expressionType.equals("error")
                        && !entry.type.equals(expressionType)) {
                    error(node, "atribuicao de " + expressionType + " a variavel '"
                            + node.value + "' do tipo " + entry.type);
                }
                break;
            }
            case "print":
                typeOf(node.children.get(0));
                break;
            case "if": {
                Node condition = node.children.get(0);
                String conditionType = typeOf(condition);
                if (!conditionType.equals("logico") && !conditionType.equals("error")) {
                    error(condition, "condicao do se deve ser logico, recebeu " + conditionType);
                }
                visit(node.children.get(1));
                break;
            }
            case "seda": {
                // Reaproveita a ideia central do simulador de pilha da AV2.
                for (String erro : SedaPilha.validar(node)) {
                    errors.add(erro);
                }
                break;
            }
            case "block":
                enterScope();
                for (Node child : node.children) {
                    visit(child);
                }
                leaveScope();
                break;
            default:
                throw new IllegalStateException(node.kind);
        }
    }

    // Descobre o tipo de cada expressão e aponta combinações inválidas.
    private String typeOf(Node node) {
        switch (node.kind) {
            case "number":
                return "numero";
            case "boolean":
                return "logico";
            case "variable": {
                Entry entry = lookup(node.value);
                if (entry == null) {
                    error(node, "variavel '" + node.value + "' nao declarada");
                    return "error";
                }
                return entry.type;
            }
            default: {
                String left = typeOf(node.children.get(0));
                String right = typeOf(node.children.get(1));
                if (left.equals("error") || right.equals("error")) {
                    return "error";
                }
                if (node.kind.equals("==")) {
                    if (!left.equals(right)) {
                        error(node, "operador == exige operandos do mesmo tipo");
                        return "error";
                    }
                    return "logico";
                }
                if (!left.equals("numero") || !right.equals("numero")) {
                    error(node, "operador '" + node.kind + "' exige dois numeros");
                    return "error";
                }
                return node.kind.equals("<") || node.kind.equals(">") ? "logico" : "numero";
            }
        }
    }

    public void printTable() {
        System.out.println("\nTABELA DE SIMBOLOS");
        System.out.println("Nome\tTipo\tEscopo\tLinha:Coluna");
        if (declared.isEmpty()) {
            System.out.println("(nenhuma declaracao)");
        }
        for (Entry entry : declared) {
            System.out.println(entry.name + "\t" + entry.type + "\t" + entry.scope
                    + "\t" + entry.line + ":" + entry.col);
        }
    }
}
