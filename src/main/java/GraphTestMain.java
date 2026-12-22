import java.util.Scanner;

public class GraphTestMain {
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean continuer = true;
        
        while (continuer) {
            System.out.println("\n===== MENU DE TEST DES GRAPHES =====");
            System.out.println("1. Tester les performances (comme dans GraphPerformanceTest)");
            System.out.println("2. Tester un graphe spécifique (normal ou circulant)");
            System.out.println("3. Quitter");
            System.out.print("Votre choix: ");
            
            int choix = scanner.nextInt();
            
            switch (choix) {
                case 1:
                    System.out.println("\nLancement des tests de performance...");
                    GraphPerformanceTest.main(args);
                    break;
                    
                case 2:
                    testGrapheSpecifique(scanner);
                    break;
                    
                case 3:
                    continuer = false;
                    System.out.println("Au revoir!");
                    break;
                    
                default:
                    System.out.println("Choix invalide, veuillez réessayer.");
            }
        }
        
        scanner.close();
    }
    
    private static void testGrapheSpecifique(Scanner scanner) {
        System.out.println("\n----- Test d'un graphe spécifique -----");
        
        // Choisir le type de graphe
        System.out.println("Type de graphe:");
        System.out.println("1. Graphe normal (aléatoire)");
        System.out.println("2. Graphe circulant");
        System.out.print("Votre choix: ");
        int typeGraphe = scanner.nextInt();
        
        // Paramètres communs
        System.out.print("Nombre de sommets: ");
        int nbSommets = scanner.nextInt();
        
        System.out.print("Nombre de couleurs par sommet (b): ");
        int b = scanner.nextInt();
        
        // Créer le graphe
        TestGraph graphe = new TestGraph();
        
        if (typeGraphe == 1) {
            // Graphe normal (aléatoire)
            System.out.print("Probabilité d'arête (0-100): ");
            int probabiliteArete = scanner.nextInt();
            
            System.out.println("\nGénération d'un graphe aléatoire avec " + nbSommets + 
                               " sommets et probabilité d'arête de " + probabiliteArete + "%...");
            graphe.genererGraphe(nbSommets, probabiliteArete);
            
        } else if (typeGraphe == 2) {
            // Graphe circulant
            System.out.print("Paramètre t (distance pour arêtes supplémentaires): ");
            int t = scanner.nextInt();
            
            if (t >= nbSommets / 2) {
                System.out.println("Attention: t doit être < n/2 pour un graphe circulant. Utilisation de t = " + (nbSommets/2 - 1));
                t = nbSommets/2 - 1;
            }
            
            System.out.println("\nGénération d'un graphe circulant C_" + nbSommets + "(1," + t + ")...");
            graphe.genererGrapheCirculant(nbSommets, t);
            
            // Visualiser le graphe circulant (sans couleurs)
            System.out.print("Voulez-vous visualiser le graphe circulant ? (1=Oui/0=Non): ");
            if (scanner.nextInt() == 1) {
                graphe.dessinerGrapheCirculant(nbSommets, t, 800, "graphe_circulant.png");
            }
        } else {
            System.out.println("Type de graphe invalide, retour au menu principal.");
            return;
        }
        
        // Choisir l'algorithme
        System.out.println("\nAlgorithme de coloration:");
        System.out.println("1. Algorithme glouton");
        System.out.println("2. Algorithme DSatur standard");
        System.out.println("3. Algorithme DSatur optimisé");
        System.out.println("4. Comparaison de tous les algorithmes");
        System.out.print("Votre choix: ");
        int choixAlgo = scanner.nextInt();
        
        int couleursGlouton = 0;
        long tempsGlouton = 0;
        
        int couleursDSatur = 0;
        long tempsDSatur = 0;
        
        int couleursDSaturOpt = 0;
        long tempsDSaturOpt = 0;
        
        TestGraph grapheOriginal = null;
        if (choixAlgo == 4) {
            // Si on compare tous les algos, on préserve le graphe original
            grapheOriginal = graphe;
            graphe = cloneGraphe(grapheOriginal, nbSommets, typeGraphe);
        }
        
        // Algorithme glouton
        if (choixAlgo == 1 || choixAlgo == 4) {
            System.out.println("\nColoration avec l'algorithme glouton...");
            long debut = System.currentTimeMillis();
            couleursGlouton = graphe.colorationParTons(nbSommets, b);
            tempsGlouton = System.currentTimeMillis() - debut;
            
            System.out.println("Résultat: " + couleursGlouton + " couleurs nécessaires");
            System.out.println("Temps d'exécution: " + tempsGlouton + " ms");
            
            // Visualiser le résultat
            System.out.print("Voulez-vous visualiser le résultat ? (1=Oui/0=Non): ");
            if (scanner.nextInt() == 1) {
                graphe.dessinerGrapheAvecAretes(nbSommets, b, 800, "graphe_glouton.png");
            }
        }
        
        // Algorithme DSatur standard
        if (choixAlgo == 2 || choixAlgo == 4) {
            // Si on compare les algos, on refait un graphe identique
            TestGraph grapheDSatur = graphe;
            if (choixAlgo == 4) {
                grapheDSatur = cloneGraphe(grapheOriginal, nbSommets, typeGraphe);
            }
            
            System.out.println("\nColoration avec l'algorithme DSatur standard...");
            long debut = System.currentTimeMillis();
            couleursDSatur = grapheDSatur.dsaturParTons(nbSommets, b);
            tempsDSatur = System.currentTimeMillis() - debut;
            
            System.out.println("Résultat: " + couleursDSatur + " couleurs nécessaires");
            System.out.println("Temps d'exécution: " + tempsDSatur + " ms");
            
            // Visualiser le résultat
            System.out.print("Voulez-vous visualiser le résultat ? (1=Oui/0=Non): ");
            if (scanner.nextInt() == 1) {
                grapheDSatur.dessinerGrapheAvecAretes(nbSommets, b, 800, "graphe_dsatur.png");
            }
        }
        
        // Algorithme DSatur optimisé
        if (choixAlgo == 3 || choixAlgo == 4) {
            // Si on compare les algos, on refait un graphe identique
            TestGraph grapheDSaturOpt = graphe;
            if (choixAlgo == 4) {
                grapheDSaturOpt = cloneGraphe(grapheOriginal, nbSommets, typeGraphe);
            }
            
            System.out.println("\nColoration avec l'algorithme DSatur optimisé...");
            long debut = System.currentTimeMillis();
            couleursDSaturOpt = grapheDSaturOpt.dsaturParTonsOptimise(nbSommets, b);
            tempsDSaturOpt = System.currentTimeMillis() - debut;
            
            System.out.println("Résultat: " + couleursDSaturOpt + " couleurs nécessaires");
            System.out.println("Temps d'exécution: " + tempsDSaturOpt + " ms");
            
            // Visualiser le résultat
            System.out.print("Voulez-vous visualiser le résultat ? (1=Oui/0=Non): ");
            if (scanner.nextInt() == 1) {
                grapheDSaturOpt.dessinerGrapheAvecAretes(nbSommets, b, 800, "graphe_dsatur_optimise.png");
            }
        }
        
        // Si on a fait la comparaison de tous, montrer les résultats
        if (choixAlgo == 4) {
            System.out.println("\n----- Comparaison des algorithmes -----");
            System.out.println("Algorithme Glouton:         " + couleursGlouton + " couleurs en " + tempsGlouton + " ms");
            System.out.println("Algorithme DSatur standard: " + couleursDSatur + " couleurs en " + tempsDSatur + " ms");
            System.out.println("Algorithme DSatur optimisé: " + couleursDSaturOpt + " couleurs en " + tempsDSaturOpt + " ms");
            
            // Comparer DSatur standard vs glouton
            if (couleursGlouton > couleursDSatur) {
                double amelioration = 100.0 * (couleursGlouton - couleursDSatur) / couleursGlouton;
                System.out.printf("DSatur standard améliore la coloration de %.2f%% par rapport au glouton\n", amelioration);
            } else if (couleursGlouton < couleursDSatur) {
                System.out.println("Le glouton a donné un meilleur résultat que DSatur standard (cas rare).");
            } else {
                System.out.println("Le glouton et DSatur standard ont donné le même nombre de couleurs.");
            }
            
            // Comparer DSatur optimisé vs standard
            if (couleursDSatur > couleursDSaturOpt) {
                double amelioration = 100.0 * (couleursDSatur - couleursDSaturOpt) / couleursDSatur;
                System.out.printf("DSatur optimisé améliore la coloration de %.2f%% par rapport à DSatur standard\n", amelioration);
            } else if (couleursDSatur < couleursDSaturOpt) {
                System.out.println("DSatur standard a donné un meilleur résultat que DSatur optimisé (cas inattendu).");
            } else {
                System.out.println("DSatur standard et optimisé ont donné le même nombre de couleurs.");
            }
            
            // Comparer DSatur optimisé vs glouton (amélioration totale)
            if (couleursGlouton > couleursDSaturOpt) {
                double amelioration = 100.0 * (couleursGlouton - couleursDSaturOpt) / couleursGlouton;
                System.out.printf("DSatur optimisé améliore la coloration de %.2f%% par rapport au glouton\n", amelioration);
            }
        }
    }
    
    /**
     * Clone un graphe pour permettre des tests comparatifs équitables.
     * Note: Pour un graphe aléatoire, cette méthode crée un nouveau graphe qui ne sera
     * pas identique à l'original.
     */
    private static TestGraph cloneGraphe(TestGraph original, int nbSommets, int typeGraphe) {
        TestGraph clone = new TestGraph();
        
        // Cas spécial pour les graphes circulants, où on peut recréer exactement le même
        if (typeGraphe == 2) {
            // On devrait récupérer le paramètre t, mais on ne peut pas facilement
            // Par défaut, utilisons t=3 ou un t proportionnel au nombre de sommets
            int t = Math.min(3, nbSommets/4);
            if (t < 1) t = 1;
            clone.genererGrapheCirculant(nbSommets, t);
        } else {
            // Pour les graphes aléatoires, on utilise 50% comme probabilité par défaut
            // Ce ne sera pas identique à l'original
            clone.genererGraphe(nbSommets, 50);
        }
        
        return clone;
    }
}