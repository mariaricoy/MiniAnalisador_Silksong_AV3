import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Uso: java Main arquivo.mini");
            System.exit(2);
        }

        try (Reader arquivo = Files.newBufferedReader(Paths.get(args[0]), StandardCharsets.UTF_8)) {
            // Primeiro o JFlex separa os tokens, depois o CUP monta a árvore.
            Lexer lexer = new Lexer(arquivo);
            parser analisador = new parser(lexer);
            analisador.parse();

            Node arvore = analisador.root;
            if (arvore == null) {
                throw new IllegalStateException("Nenhuma arvore foi gerada.");
            }

            System.out.println("ARVORE SINTATICA - SILKSONG");
            arvore.display("");

            // A parte semântica usa a árvore pronta para conferir tipos e variáveis.
            Semantic semantica = new Semantic();
            semantica.analyze(arvore);
            semantica.printTable();

            System.out.println("\nDIAGNOSTICO");
            if (semantica.errors.isEmpty()) {
                System.out.println("Analise concluida: nenhum erro lexico, sintatico ou semantico.");
            } else {
                for (String erro : semantica.errors) {
                    System.out.println(erro);
                }
                System.exit(1);
            }
        } catch (LexicalException | ParseError erro) {
            System.err.println(erro.getMessage());
            System.exit(1);
        } catch (Exception erro) {
            System.err.println("Falha ao processar arquivo: " + erro.getMessage());
            System.exit(2);
        }
    }
}
