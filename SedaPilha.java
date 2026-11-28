import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/** A mesma pilha de fios da AV2, agora aplicada aos nos do analisador. */
public class SedaPilha {
    public static List<String> validar(Node bloco) {
        List<String> erros = new ArrayList<>();
        Stack<String> pilha = new Stack<>();
        pilha.push("$"); // marca o fundo, como no trabalho anterior

        for (Node acao : bloco.children) {
            if (acao.kind.equals("tecer")) {
                pilha.push("F");
            } else if (pilha.size() > 1) {
                pilha.pop();
            } else {
                erros.add("Erro semantico na linha " + acao.line + ", coluna " + acao.col
                        + ": nao ha fio para desfazer");
            }
        }
        if (pilha.size() > 1) {
            int restantes = pilha.size() - 1;
            erros.add("Erro semantico na linha " + bloco.line + ", coluna " + bloco.col
                    + ": faltou desfazer " + restantes + (restantes == 1 ? " fio" : " fios"));
        }
        return erros;
    }
}
