import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class GraphPerformanceTest {
    
    static class TestResult {
        int nbSommets;
        int b;
        int t; // Pour graphe circulant ou probabilité pour graphe normal
        boolean isCirculant; // Indique si c'est un graphe circulant ou normal
        int couleursGlouton;
        int couleursDSatur;
        long tempsGlouton;
        long tempsDSatur;
        
        public TestResult(int nbSommets, int b, int t, boolean isCirculant, 
                         int couleursGlouton, long tempsGlouton, 
                         int couleursDSatur, long tempsDSatur) {
            this.nbSommets = nbSommets;
            this.b = b;
            this.t = t;
            this.isCirculant = isCirculant;
            this.couleursGlouton = couleursGlouton;
            this.couleursDSatur = couleursDSatur;
            this.tempsGlouton = tempsGlouton;
            this.tempsDSatur = tempsDSatur;
        }
        
        @Override
        public String toString() {
            String graphType = isCirculant ? "Circulant t=" + t : "Normal p=" + t + "%";
            return String.format("Sommets: %d, b: %d, %s | Glouton: %d couleurs, %d ms | DSatur: %d couleurs, %d ms | Amélioration: %.2f%%",
                nbSommets, b, graphType, couleursGlouton, tempsGlouton, couleursDSatur, tempsDSatur,
                100.0 * (couleursGlouton - couleursDSatur) / couleursGlouton);
        }
        
        public String toCsv() {
            String graphType = isCirculant ? "Circulant" : "Normal";
            return String.format(Locale.ROOT, "%d,%d,%d,%s,%d,%d,%d,%d,%.2f",
                nbSommets, b, t, graphType, couleursGlouton, tempsGlouton, couleursDSatur, tempsDSatur,
                100.0 * (couleursGlouton - couleursDSatur) / couleursGlouton);
        }
    }
    
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            lancer(scanner);
        }
    }

    /** Le scanner appartient à l'appelant : le menu principal continue de lire l'entrée ensuite. */
    static void lancer(Scanner scanner) {
        List<TestResult> results = new ArrayList<>();
        
        System.out.println("=== TEST DE PERFORMANCE DES GRAPHES ===");
        System.out.println("1. Tester un graphe normal (aléatoire)");
        System.out.println("2. Tester un graphe circulant");
        System.out.print("Votre choix: ");
        int choixType = scanner.nextInt();
        
        boolean isCirculant = (choixType == 2);
        
        // Paramètres pour les tests
        System.out.print("Nombre minimum de sommets pour commencer: ");
        int minSommets = scanner.nextInt();
        
        System.out.print("Incrément du nombre de sommets entre chaque test: ");
        int incrementSommets = scanner.nextInt();
        
        System.out.print("Nombre maximum de sommets (arrêt d'urgence): ");
        int maxSommets = scanner.nextInt();
        
        System.out.print("Nombre de couleurs par sommet (b): ");
        int b = scanner.nextInt();
        
        // Paramètre spécifique selon le type de graphe
        int parametreT = 0;
        if (isCirculant) {
            System.out.print("Paramètre t pour le graphe circulant: ");
            parametreT = scanner.nextInt();
        } else {
            System.out.print("Probabilité d'arête pour le graphe normal (0-100%): ");
            parametreT = scanner.nextInt();
        }
        
        System.out.print("Temps maximum d'exécution par test (ms) avant arrêt: ");
        int tempsMaxMs = scanner.nextInt();
        
        String filePrefix = isCirculant ? "circulant" : "normal";
        String csvFilename = filePrefix + "_performance_results.csv";
        
        System.out.println("\nDémarrage des tests de performance...");
        System.out.println("===============================================");
        System.out.println("Sommets | b | Paramètre | Glouton | Temps | DSatur | Temps | Amélioration");
        System.out.println("-----------------------------------------------");
        
        boolean continuer = true;
        int nbSommets = minSommets;
        
        while (continuer && nbSommets <= maxSommets) {
            // Pour les graphes circulants, ajuster t si nécessaire
            int tEffectif = parametreT;
            if (isCirculant && tEffectif >= nbSommets / 2) {
                tEffectif = nbSommets / 2 - 1;
                if (tEffectif < 1) tEffectif = 1;
                System.out.println("Note: t ajusté à " + tEffectif + " pour respecter t < n/2");
            }
            
            // Lancer le test pour cette taille
            TestResult result = runTest(nbSommets, b, tEffectif, isCirculant);
            results.add(result);
            System.out.println(result);
            
            // Vérifier si on doit arrêter à cause du temps d'exécution
            if (result.tempsGlouton > tempsMaxMs || result.tempsDSatur > tempsMaxMs) {
                System.out.println("Temps d'exécution trop long, arrêt des tests.");
                continuer = false;
            } else {
                // Passer à la taille suivante
                nbSommets += incrementSommets;
            }
            
            // Sauvegarder les résultats après chaque test (pour ne pas perdre les données en cas d'arrêt)
            saveResultsToCsv(results, csvFilename);
        }
        
        System.out.println("\nTests terminés. Résultats sauvegardés dans " + csvFilename);
    }
    
    private static TestResult runTest(int nbSommets, int b, int parametreT, boolean isCirculant) {
        // Test de l'algorithme glouton
        TestGraph grapheGlouton = new TestGraph();
        
        if (isCirculant) {
            grapheGlouton.genererGrapheCirculant(nbSommets, parametreT);
        } else {
            grapheGlouton.genererGraphe(nbSommets, parametreT);
        }
        
        long startTime = System.currentTimeMillis();
        int couleursGlouton = grapheGlouton.colorationParTons(nbSommets, b);
        long tempsGlouton = System.currentTimeMillis() - startTime;
        
        // Test de l'algorithme DSatur, sur le même graphe
        TestGraph grapheDSatur = grapheGlouton.copie();
        
        startTime = System.currentTimeMillis();
        int couleursDSatur = grapheDSatur.dsaturParTons(nbSommets, b);
        long tempsDSatur = System.currentTimeMillis() - startTime;
        
        return new TestResult(nbSommets, b, parametreT, isCirculant, 
                             couleursGlouton, tempsGlouton, couleursDSatur, tempsDSatur);
    }
    
    private static void saveResultsToCsv(List<TestResult> results, String filename) {
        try (FileWriter writer = new FileWriter(filename)) {
            // En-tête CSV
            writer.write("Sommets,b,Paramètre,TypeGraphe,CouleursGlouton,TempsGlouton(ms),CouleursDSatur,TempsDSatur(ms),Amélioration(%)\n");
            
            // Données
            for (TestResult result : results) {
                writer.write(result.toCsv() + "\n");
            }
        } catch (IOException e) {
            System.err.println("Erreur lors de l'écriture du fichier CSV: " + e.getMessage());
        }
    }
}