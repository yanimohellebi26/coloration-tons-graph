import java.util.*;

public class ColorationGraphe {

    private static final int MAX_SOMMETS = 100;
    private static final int MAX_COULEURS = 100;
    private int[][] matriceAdjacence = new int[MAX_SOMMETS][MAX_SOMMETS];
    private int[][] couleursParSommet = new int[MAX_SOMMETS][MAX_COULEURS];
    private int[][] distances; // Matrice des distances entre sommets

    /**
     * Génère un graphe aléatoire G(n,p)
     * @param nbSommets Nombre de sommets
     * @param probabiliteArete Probabilité d'avoir une arête (0-100)
     */
    public void genererGraphe(int nbSommets, int probabiliteArete) {
        Random aleatoire = new Random();
        for (int i = 0; i < nbSommets; i++) {
            for (int j = i + 1; j < nbSommets; j++) {
                if (aleatoire.nextInt(100) < probabiliteArete) {
                    matriceAdjacence[i][j] = 1;
                    matriceAdjacence[j][i] = 1;
                } else {
                    matriceAdjacence[i][j] = 0;
                    matriceAdjacence[j][i] = 0;
                }
            }
            matriceAdjacence[i][i] = 0;
        }
    }

    /**
     * Génère un graphe circulant C_n(1,t)
     * @param n Nombre de sommets
     * @param t Distance pour les arêtes supplémentaires
     */
    public void genererGrapheCirculant(int n, int t) {
        // Réinitialiser la matrice d'adjacence
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                matriceAdjacence[i][j] = 0;
            }
        }

        // Ajouter les arêtes du cycle
        for (int i = 0; i < n; i++) {
            matriceAdjacence[i][(i + 1) % n] = 1;
            matriceAdjacence[i][(i - 1 + n) % n] = 1;
        }

        // Ajouter les arêtes à distance t
        for (int i = 0; i < n; i++) {
            matriceAdjacence[i][(i + t) % n] = 1;
            matriceAdjacence[i][(i - t + n) % n] = 1;
        }
    }

    /**
     * Calcule la distance BFS entre deux sommets
     * @param source Sommet source
     * @param cible Sommet cible
     * @param nbSommets Nombre total de sommets
     * @return Distance entre source et cible, Integer.MAX_VALUE si non connectés
     */
    public int calculerDistanceBFS(int source, int cible, int nbSommets) {
        int[] distances = new int[nbSommets];
        Arrays.fill(distances, -1);
        distances[source] = 0;
        Queue<Integer> queue = new LinkedList<>();
        queue.add(source);

        while (!queue.isEmpty()) {
            int courant = queue.poll();
            if (courant == cible) {
                return distances[courant];
            }
            for (int voisin = 0; voisin < nbSommets; voisin++) {
                if (matriceAdjacence[courant][voisin] == 1 && distances[voisin] == -1) {
                    distances[voisin] = distances[courant] + 1;
                    queue.add(voisin);
                }
            }
        }
        return Integer.MAX_VALUE;
    }

    /**
     * Pré-calcule toutes les distances entre les sommets
     * @param nbSommets Nombre de sommets dans le graphe
     */
    public void precalculerDistances(int nbSommets) {
        distances = new int[nbSommets][nbSommets];
        for (int i = 0; i < nbSommets; i++) {
            for (int j = 0; j < nbSommets; j++) {
                if (i == j) {
                    distances[i][j] = 0;
                } else {
                    distances[i][j] = calculerDistanceBFS(i, j, nbSommets);
                }
            }
        }
    }

    /**
     * Vérifie si l'ensemble de couleurs attribué à un sommet respecte les contraintes
     * @param sommet Sommet à vérifier
     * @param b Nombre de couleurs par sommet
     * @param nbSommets Nombre total de sommets
     * @return true si l'ensemble est valide, false sinon
     */
    private boolean ensembleCouleurConvient(int sommet, int b, int nbSommets) {
        for (int autreSommet = 0; autreSommet < nbSommets; autreSommet++) {
            if (autreSommet != sommet) {
                int distance = distances[sommet][autreSommet];
                if (distance == Integer.MAX_VALUE) {
                    continue; // Sommets non connectés
                }
                
                int nbCouleursCommunes = 0;
                for (int i = 0; i < b; i++) {
                    for (int j = 0; j < b; j++) {
                        if (couleursParSommet[sommet][i] > 0 && 
                            couleursParSommet[autreSommet][j] > 0 && 
                            couleursParSommet[sommet][i] == couleursParSommet[autreSommet][j]) {
                            nbCouleursCommunes++;
                        }
                    }
                }
                
                // La condition est que le nombre de couleurs partagées doit être
                // strictement inférieur à la distance entre les sommets
                if (nbCouleursCommunes >= distance) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Coloration glouton par tons
     * @param nbSommets Nombre de sommets
     * @param b Nombre de couleurs par sommet
     * @return Nombre minimum de couleurs nécessaires (a)
     */
    public int colorationParTons(int nbSommets, int b) {
        // Initialiser les couleurs
        for (int i = 0; i < nbSommets; i++) {
            for (int j = 0; j < MAX_COULEURS; j++) {
                couleursParSommet[i][j] = 0;
            }
        }

        // Pré-calculer toutes les distances
        precalculerDistances(nbSommets);

        int maxCouleur = 0;
        
        // Pour chaque sommet
        for (int sommet = 0; sommet < nbSommets; sommet++) {
            // Pour chaque position de couleur dans l'ensemble du sommet
            for (int pos = 0; pos < b; pos++) {
                int couleur = 1;
                boolean couleurTrouvee = false;
                
                // Essayer des couleurs jusqu'à en trouver une valide
                while (!couleurTrouvee) {
                    // Assigner temporairement cette couleur
                    couleursParSommet[sommet][pos] = couleur;
                    
                    // Vérifier si l'ensemble est valide
                    if (ensembleCouleurConvient(sommet, b, nbSommets)) {
                        couleurTrouvee = true;
                        maxCouleur = Math.max(maxCouleur, couleur);
                    } else {
                        // Essayer la couleur suivante
                        couleur++;
                    }
                }
            }
        }
        
        return maxCouleur;
    }

    /**
     * Algorithme DSATUR adapté pour la coloration par tons
     * @param nbSommets Nombre de sommets
     * @param b Nombre de couleurs par sommet
     * @return Nombre minimum de couleurs nécessaires (a)
     */
    public int dsaturParTons(int nbSommets, int b) {
        // Initialiser les couleurs
        for (int i = 0; i < nbSommets; i++) {
            for (int j = 0; j < MAX_COULEURS; j++) {
                couleursParSommet[i][j] = 0;
            }
        }

        // Pré-calculer toutes les distances
        precalculerDistances(nbSommets);
        
        // Tableau indiquant si un sommet est coloré
        boolean[] estColore = new boolean[nbSommets];
        // Degré de saturation de chaque sommet
        int[] degreSaturation = new int[nbSommets];
        // Degré (nombre de voisins) de chaque sommet
        int[] degre = new int[nbSommets];
        
        // Calculer le degré de chaque sommet
        for (int i = 0; i < nbSommets; i++) {
            for (int j = 0; j < nbSommets; j++) {
                if (matriceAdjacence[i][j] == 1) {
                    degre[i]++;
                }
            }
        }
        
        int nbSommetsColores = 0;
        int maxCouleur = 0;
        
        while (nbSommetsColores < nbSommets) {
            // Trouver le sommet non coloré avec le plus grand degré de saturation
            int maxDSAT = -1;
            int maxDegre = -1;
            int sommetChoisi = -1;
            
            for (int i = 0; i < nbSommets; i++) {
                if (!estColore[i]) {
                    if (degreSaturation[i] > maxDSAT || 
                        (degreSaturation[i] == maxDSAT && degre[i] > maxDegre)) {
                        maxDSAT = degreSaturation[i];
                        maxDegre = degre[i];
                        sommetChoisi = i;
                    }
                }
            }
            
            // Colorer le sommet choisi
            for (int pos = 0; pos < b; pos++) {
                int couleur = 1;
                boolean couleurTrouvee = false;
                
                while (!couleurTrouvee) {
                    // Assigner temporairement cette couleur
                    couleursParSommet[sommetChoisi][pos] = couleur;
                    
                    // Vérifier si l'ensemble est valide
                    if (ensembleCouleurConvient(sommetChoisi, b, nbSommets)) {
                        couleurTrouvee = true;
                        maxCouleur = Math.max(maxCouleur, couleur);
                    } else {
                        // Essayer la couleur suivante
                        couleur++;
                    }
                }
            }
            
            // Marquer le sommet comme coloré
            estColore[sommetChoisi] = true;
            nbSommetsColores++;
            
            // Mettre à jour les degrés de saturation des voisins
            for (int i = 0; i < nbSommets; i++) {
                if (!estColore[i] && distances[sommetChoisi][i] != Integer.MAX_VALUE) {
                    degreSaturation[i]++;
                }
            }
        }
        
        return maxCouleur;
    }

    /**
     * Coloration glouton classique (b=1)
     * @param nbSommets Nombre de sommets
     * @return Nombre minimum de couleurs nécessaires
     */
    public int colorationGloutonClassique(int nbSommets) {
        int[] couleursClassiques = new int[nbSommets];
        for (int i = 0; i < nbSommets; i++) {
            couleursClassiques[i] = 0;
        }

        int maxCouleur = 0;
        for (int sommet = 0; sommet < nbSommets; sommet++) {
            int couleurCandidate = 1;
            boolean couleurValide;
            do {
                couleurValide = true;
                for (int voisin = 0; voisin < nbSommets; voisin++) {
                    if (matriceAdjacence[sommet][voisin] == 1 && couleursClassiques[voisin] == couleurCandidate) {
                        couleurValide = false;
                        couleurCandidate++;
                        break;
                    }
                }
            } while (!couleurValide);

            couleursClassiques[sommet] = couleurCandidate;
            if (couleurCandidate > maxCouleur) {
                maxCouleur = couleurCandidate;
            }
        }

        return maxCouleur;
    }

    /**
     * Affiche la matrice d'adjacence du graphe
     * @param nbSommets Nombre de sommets
     */
    public void afficherGraphe(int nbSommets) {
        System.out.println("Matrice d'adjacence du graphe :");
        for (int i = 0; i < nbSommets; i++) {
            System.out.print("Sommet " + i + " : ");
            for (int j = 0; j < nbSommets; j++) {
                if (matriceAdjacence[i][j] == 1) {
                    System.out.print(j + " ");
                }
            }
            System.out.println();
        }
    }

    /**
     * Affiche les couleurs attribuées à chaque sommet
     * @param nbSommets Nombre de sommets
     * @param b Nombre de couleurs par sommet
     */
    public void afficherColoration(int nbSommets, int b) {
        System.out.println("Coloration par tons :");
        for (int i = 0; i < nbSommets; i++) {
            System.out.print("Sommet " + i + " : ");
            for (int j = 0; j < b; j++) {
                System.out.print(couleursParSommet[i][j] + " ");
            }
            System.out.println();
        }
    }

    /**
     * Exécute les tests sur les graphes aléatoires G(n,p)
     */
    public void executerTestsGraphesAleatoires() {
        System.out.println("\n=== TESTS SUR GRAPHES ALÉATOIRES G(n,p) ===");
        System.out.println("Probabilité d'arête: 50%");
        System.out.println("n\tb=1\tb=2\tb=3\tb=4");
        
        int[] taillesGraphes = {5, 10, 15, 20};
        for (int n : taillesGraphes) {
            System.out.print(n + "\t");
            for (int b = 1; b <= 4; b++) {
                genererGraphe(n, 50);
                long debut = System.currentTimeMillis();
                int a = colorationParTons(n, b);
                long fin = System.currentTimeMillis();
                System.out.print(a + " (" + (fin - debut) + "ms)\t");
            }
            System.out.println();
        }
    }

    /**
     * Exécute les tests sur les graphes circulants C_n(1,t)
     */
    public void executerTestsGraphesCirculants() {
        System.out.println("\n=== TESTS SUR GRAPHES CIRCULANTS C_n(1,t) ===");
        
        int[] taillesGraphes = {10, 15, 20, 25};
        int[] valeursT = {2, 3, 4};
        
        for (int n : taillesGraphes) {
            for (int t : valeursT) {
                if (t < n/2) {  // Condition pour éviter les doublons d'arêtes
                    System.out.println("C_" + n + "(1," + t + "):");
                    genererGrapheCirculant(n, t);
                    
                    for (int b = 1; b <= 3; b++) {
                        long debut = System.currentTimeMillis();
                        int aGlouton = colorationParTons(n, b);
                        long finGlouton = System.currentTimeMillis();
                        
                        long debutDSATUR = System.currentTimeMillis();
                        int aDSATUR = dsaturParTons(n, b);
                        long finDSATUR = System.currentTimeMillis();
                        
                        System.out.println("  b=" + b + ":");
                        System.out.println("    Glouton: a=" + aGlouton + " en " + (finGlouton - debut) + "ms");
                        System.out.println("    DSATUR: a=" + aDSATUR + " en " + (finDSATUR - debutDSATUR) + "ms");
                    }
                }
            }
        }
    }

    public static void main(String[] args) {
        Scanner entree = new Scanner(System.in);
        ColorationGraphe coloration = new ColorationGraphe();

        System.out.println("=== COLORATION PAR TONS ===");
        System.out.println("1. Tester sur un graphe aléatoire G(n,p)");
        System.out.println("2. Tester sur un graphe circulant C_n(1,t)");
        System.out.println("3. Exécuter les tests sur graphes aléatoires");
        System.out.println("4. Exécuter les tests sur graphes circulants");
        System.out.print("Votre choix: ");
        int choix = entree.nextInt();

        switch (choix) {
            case 1:
                System.out.print("Entrez le nombre de sommets: ");
                int nbSommets = entree.nextInt();
                System.out.print("Entrez la probabilité d'avoir une arête (0-100): ");
                int probabiliteArete = entree.nextInt();
                System.out.print("Entrez le nombre de couleurs par sommet (b): ");
                int b = entree.nextInt();

                coloration.genererGraphe(nbSommets, probabiliteArete);
                coloration.afficherGraphe(nbSommets);

                long debutGlouton = System.currentTimeMillis();
                int aGlouton = coloration.colorationParTons(nbSommets, b);
                long finGlouton = System.currentTimeMillis();
                
                System.out.println("Valeur minimale de a (glouton): " + aGlouton + " en " + (finGlouton - debutGlouton) + "ms");
                coloration.afficherColoration(nbSommets, b);
                
                long debutDSATUR = System.currentTimeMillis();
                int aDSATUR = coloration.dsaturParTons(nbSommets, b);
                long finDSATUR = System.currentTimeMillis();
                
                System.out.println("Valeur minimale de a (DSATUR): " + aDSATUR + " en " + (finDSATUR - debutDSATUR) + "ms");
                coloration.afficherColoration(nbSommets, b);
                break;
                
            case 2:
                System.out.print("Entrez le nombre de sommets (n): ");
                int n = entree.nextInt();
                System.out.print("Entrez la distance t: ");
                int t = entree.nextInt();
                System.out.print("Entrez le nombre de couleurs par sommet (b): ");
                int bCirculant = entree.nextInt();

                coloration.genererGrapheCirculant(n, t);
                coloration.afficherGraphe(n);

                long debutCirculant = System.currentTimeMillis();
                int aCirculant = coloration.colorationParTons(n, bCirculant);
                long finCirculant = System.currentTimeMillis();
                
                System.out.println("Valeur minimale de a (glouton): " + aCirculant + " en " + (finCirculant - debutCirculant) + "ms");
                coloration.afficherColoration(n, bCirculant);
                
                long debutDSATURCirculant = System.currentTimeMillis();
                int aDSATURCirculant = coloration.dsaturParTons(n, bCirculant);
                long finDSATURCirculant = System.currentTimeMillis();
                
                System.out.println("Valeur minimale de a (DSATUR): " + aDSATURCirculant + " en " + (finDSATURCirculant - debutDSATURCirculant) + "ms");
                coloration.afficherColoration(n, bCirculant);
                break;
                
            case 3:
                coloration.executerTestsGraphesAleatoires();
                break;
                
            case 4:
                coloration.executerTestsGraphesCirculants();
                break;
                
            default:
                System.out.println("Choix invalide.");
        }

        entree.close();
    }
}