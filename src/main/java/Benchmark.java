import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Benchmark reproductible, sans saisie : mêmes graphes (graines fixes) pour les trois algorithmes,
 * et validité de chaque coloration vérifiée. Écrit les CSV et les images du README.
 *
 * <p>Usage : {@code java -cp target/classes Benchmark [dossier]} (par défaut {@code resultats}).
 */
public class Benchmark {
    private static final int GRAINES = 20;

    private interface Algorithme {
        int colorer(TestGraph graphe, int n, int b);
    }

    private static final List<Algorithme> ALGORITHMES = List.of(
            TestGraph::colorationParTons, TestGraph::dsaturParTons, TestGraph::dsaturParTonsOptimise);

    public static void main(String[] args) throws IOException {
        Path dossier = Path.of(args.length > 0 ? args[0] : "resultats");
        Files.createDirectories(dossier);
        aleatoires(dossier.resolve("aleatoires.csv"));
        circulants(dossier.resolve("circulants.csv"));
        images(dossier);
    }

    /** Couleurs et temps moyens sur G(n, 50 %), 20 graphes par ligne. */
    private static void aleatoires(Path fichier) throws IOException {
        try (PrintWriter csv = new PrintWriter(Files.newBufferedWriter(fichier, StandardCharsets.UTF_8))) {
            ecrire(csv, "n,p,b,graphes,glouton,dsatur,dsatur_optimise,glouton_ms,dsatur_ms,dsatur_optimise_ms");
            mesurer(new TestGraph(), 0, 50, 2, false); // préchauffe la JVM, résultat ignoré
            for (int n : new int[] {10, 20, 50, 100}) {
                for (int b = 1; b <= 3; b++) {
                    double[] couleurs = new double[3];
                    double[] temps = new double[3];
                    for (int graine = 0; graine < GRAINES; graine++) {
                        TestGraph graphe = new TestGraph();
                        graphe.genererGraphe(n, 50, new Random(graine));
                        for (int a = 0; a < 3; a++) {
                            double[] mesure = mesurer(graphe.copie(), a, n, b, true);
                            couleurs[a] += mesure[0] / GRAINES;
                            temps[a] += mesure[1] / GRAINES;
                        }
                    }
                    ecrire(csv, String.format(Locale.ROOT, "%d,50,%d,%d,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f",
                            n, b, GRAINES, couleurs[0], couleurs[1], couleurs[2], temps[0], temps[1], temps[2]));
                }
            }
        }
    }

    private static void circulants(Path fichier) throws IOException {
        try (PrintWriter csv = new PrintWriter(Files.newBufferedWriter(fichier, StandardCharsets.UTF_8))) {
            ecrire(csv, "n,t,b,glouton,dsatur,dsatur_optimise");
            for (int b = 1; b <= 3; b++) {
                for (int n : new int[] {20, 30, 50, 100}) {
                    for (int t : new int[] {2, 3, 5, 7}) {
                        TestGraph graphe = new TestGraph();
                        graphe.genererGrapheCirculant(n, t);
                        StringBuilder ligne = new StringBuilder(n + "," + t + "," + b);
                        for (int a = 0; a < 3; a++) {
                            ligne.append(',').append((int) mesurer(graphe.copie(), a, n, b, true)[0]);
                        }
                        ecrire(csv, ligne.toString());
                    }
                }
            }
        }
    }

    private static void images(Path dossier) {
        System.setProperty("java.awt.headless", "true"); // écrit les PNG sans ouvrir de fenêtre
        int n = 12;
        int b = 2;
        TestGraph graphe = new TestGraph();
        graphe.genererGrapheCirculant(n, 3);
        graphe.dsaturParTons(n, b);
        graphe.dessinerGrapheAvecAretes(n, b, 800, dossier.resolve("circulant_dsatur.png").toString());
    }

    /** Renvoie {couleurs, millisecondes} ; échoue si la coloration produite est invalide. */
    private static double[] mesurer(TestGraph graphe, int algorithme, int n, int b, boolean verifier) {
        long debut = System.nanoTime();
        int couleurs = ALGORITHMES.get(algorithme).colorer(graphe, n, b);
        double ms = (System.nanoTime() - debut) / 1e6;
        if (verifier && !graphe.estColorationValide(n, b)) {
            throw new IllegalStateException("Coloration invalide : algorithme " + algorithme + ", n=" + n + ", b=" + b);
        }
        return new double[] {couleurs, ms};
    }

    private static void ecrire(PrintWriter csv, String ligne) {
        csv.println(ligne);
        System.out.println(ligne);
    }
}
