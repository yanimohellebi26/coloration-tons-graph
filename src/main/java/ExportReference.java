import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Écrit les colorations de référence que les tests de la page web comparent aux siennes.
 * Une ligne « graphe » (nom, taille, arêtes), puis une ligne par algorithme et par b.
 */
public class ExportReference {

    public static void main(String[] args) throws IOException {
        Path sortie = Path.of(args.length > 0 ? args[0] : "web/test/reference-java.txt");
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(sortie, StandardCharsets.UTF_8))) {
            for (int n : new int[] {7, 12, 16, 21, 30}) {
                for (int t = 2; t < n / 2 && t <= 9; t++) {
                    circulant(out, n, t);
                }
            }
            circulant(out, 100, 5);

            for (int k = 3; k <= 8; k++) {
                TestGraph g = new TestGraph();
                for (int i = 0; i < k; i++) {
                    for (int j = 0; j < k; j++) {
                        if (i != j) {
                            g.ajouterArete(2 * i, 2 * j + 1);
                        }
                    }
                }
                ecrire(out, "couronne " + k, g, 2 * k);
            }

            for (int n : new int[] {1, 8, 14, 24}) {
                for (int p : new int[] {5, 22, 50, 90}) {
                    for (int graine = 0; graine < 7; graine++) {
                        TestGraph g = new TestGraph();
                        g.genererGraphe(n, p, new Random(graine));
                        ecrire(out, "aleatoire " + n + " " + p + " " + graine, g, n);
                    }
                }
            }
        }
    }

    private static void circulant(PrintWriter out, int n, int t) {
        TestGraph g = new TestGraph();
        g.genererGrapheCirculant(n, t);
        ecrire(out, "circulant " + n + " " + t, g, n);
    }

    private static void ecrire(PrintWriter out, String nom, TestGraph g, int n) {
        String aretes = IntStream.range(0, n).boxed()
                .flatMap(i -> IntStream.range(i + 1, n).filter(j -> g.sontAdjacents(i, j)).mapToObj(j -> i + "-" + j))
                .collect(Collectors.joining(" "));
        out.print("graphe|" + nom + "|" + n + "|" + aretes + "\n");
        for (int b = 1; b <= 3; b++) {
            g.colorationParTons(n, b);
            out.print("glouton|" + b + "|" + tons(g, n, b) + "\n");
            g.dsaturParTons(n, b);
            out.print("dsatur|" + b + "|" + tons(g, n, b) + "\n");
        }
    }

    private static String tons(TestGraph g, int n, int b) {
        return IntStream.range(0, n)
                .mapToObj(s -> Arrays.stream(g.couleursDe(s, b)).mapToObj(String::valueOf).collect(Collectors.joining(",")))
                .collect(Collectors.joining(" "));
    }
}
