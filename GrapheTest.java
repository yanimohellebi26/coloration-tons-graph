import java.util.*;

/**
 * Classe de test pour comparer les différentes méthodes de coloration sur une plus grande variété de graphes circulants
 */
public class GrapheTest {
    public static void main(String[] args) {
        ColorationGraphe coloration = new ColorationGraphe();
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("=== ANALYSE APPROFONDIE DES GRAPHES CIRCULANTS ===");
        System.out.println("Ce programme va générer des données pour aider à formuler des hypothèses sur χb(Cn(1,t))");
        
        System.out.print("Valeur maximale de n à tester: ");
        int maxN = scanner.nextInt();
        
        System.out.print("Valeur maximale de b à tester: ");
        int maxB = scanner.nextInt();
        
        // Tableau pour stocker les résultats
        int[][][] resultats = new int[maxN+1][maxN+1][maxB+1]; // [n][t][b]
        
        // Calcul pour différentes valeurs de n, t et b
        for (int n = 5; n <= maxN; n++) {
            System.out.println("Traitement pour n = " + n);
            
            for (int t = 2; t <= Math.min(n/2, 10); t++) { // Limitation de t pour éviter les doublons d'arêtes
                for (int b = 1; b <= maxB; b++) {
                    coloration.genererGrapheCirculant(n, t);
                    int a = coloration.dsaturParTons(n, b); // On utilise DSATUR pour une meilleure approximation
                    resultats[n][t][b] = a;
                }
            }
        }
        
        // Affichage des résultats sous forme de tableau
        System.out.println("\n=== RÉSULTATS: VALEUR DE a (χb) POUR DIFFÉRENTS GRAPHES CIRCULANTS ===");
        
        // Pour chaque valeur de b
        for (int b = 1; b <= maxB; b++) {
            System.out.println("\nPour b = " + b + ":");
            System.out.print("n\\t");
            
            // En-tête des colonnes (valeurs de t)
            for (int t = 2; t <= 10; t++) {
                System.out.printf("%4d", t);
            }
            System.out.println();
            
            // Lignes du tableau (valeurs de n)
            for (int n = 5; n <= maxN; n++) {
                System.out.printf("%2d:", n);
                
                for (int t = 2; t <= Math.min(n/2, 10); t++) {
                    System.out.printf("%4d", resultats[n][t][b]);
                }
                System.out.println();
            }
        }
        
        // Analyse des motifs pour formuler des hypothèses
        analyserMotifs(resultats, maxN, maxB);
        
        scanner.close();
    }
    
    /**
     * Analyse les motifs dans les résultats pour tenter de formuler des hypothèses
     */
    private static void analyserMotifs(int[][][] resultats, int maxN, int maxB) {
        System.out.println("\n=== ANALYSE DES MOTIFS ===");
        
        // Pour chaque valeur de b
        for (int b = 1; b <= maxB; b++) {
            System.out.println("\nPour b = " + b + ":");
            
            // Chercher des motifs selon n pour t fixé
            for (int t = 2; t <= 10; t++) {
                boolean motifIdentifie = false;
                
                // Regarder si χb est proportionnel à n
                for (int facteur = 1; facteur <= b; facteur++) {
                    boolean estProportionnel = true;
                    int reference = 0;
                    
                    for (int n = Math.max(5, 2*t+1); n <= Math.min(maxN, 20); n++) {
                        if (t >= n/2) continue;
                        
                        if (reference == 0) {
                            reference = resultats[n][t][b] / (facteur * n);
                        } else {
                            int ratio = resultats[n][t][b] / (facteur * n);
                            if (Math.abs(ratio - reference) > 1) {
                                estProportionnel = false;
                                break;
                            }
                        }
                    }
                    
                    if (estProportionnel && reference > 0) {
                        System.out.println("  Pour t = " + t + ": χ" + b + " semble être proche de " + facteur + " × n × " + reference);
                        motifIdentifie = true;
                        break;
                    }
                }
                
                // Si aucun rapport simple avec n n'est trouvé, chercher d'autres motifs
                if (!motifIdentifie && t <= 5) {
                    // Vérifier si χb est proportionnel à b pour t fixé
                    for (int n = Math.max(5, 2*t+1); n <= Math.min(maxN, 20); n += 5) {
                        if (t >= n/2) continue;
                        
                        System.out.print("  Pour t = " + t + ", n = " + n + ": χb augmente avec le facteur approximatif ");
                        
                        if (b >= 2) {
                            double ratio = (double)resultats[n][t][b] / resultats[n][t][1];
                            System.out.printf("%.2f", ratio/b);
                            System.out.println(" × b par rapport à χ1");
                        } else {
                            System.out.println("non calculable (besoin de b > 1)");
                        }
                    }
                }
            }
        }
    }
}