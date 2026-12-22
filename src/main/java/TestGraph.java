import java.util.*;
import java.util.List;
import java.util.Queue;
import java.io.File;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import javax.imageio.ImageIO;

public class TestGraph {
    private static final int MAX_SOMMETS = 1000;
    private static final int MAX_COULEURS = 100;
    private int[][] matriceAdjacence = new int[MAX_SOMMETS][MAX_SOMMETS];
    private int[][] couleursParSommet = new int[MAX_SOMMETS][MAX_COULEURS];
    private int[][] distances; // Matrice des distances entre sommets



/**
 * Fonction TP3 : Génération de graphe 
 * Différence avec notre projet :
 * - Notre fonction est quasiment identique sur le plan algorithmique
 * - Nous avons gardé la même structure de génération aléatoire de graphes
 * - La seule différence est que nous avons utilisé des noms de variables plus explicites
 */
    public void genererGraphe(int nbSommets, int probabiliteArete) {
        genererGraphe(nbSommets, probabiliteArete, new Random());
    }

    /** Même génération, avec un générateur fourni : une graine fixe rend le graphe reproductible. */
    public void genererGraphe(int nbSommets, int probabiliteArete, Random aleatoire) {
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

    /** Copie le graphe (sans sa coloration), pour comparer les algorithmes sur la même instance. */
    public TestGraph copie() {
        TestGraph copie = new TestGraph();
        for (int i = 0; i < MAX_SOMMETS; i++) {
            copie.matriceAdjacence[i] = matriceAdjacence[i].clone();
        }
        return copie;
    }

    public void ajouterArete(int i, int j) {
        matriceAdjacence[i][j] = 1;
        matriceAdjacence[j][i] = 1;
    }

    public boolean sontAdjacents(int i, int j) {
        return matriceAdjacence[i][j] == 1;
    }

    /** Couleurs attribuées à un sommet par le dernier algorithme lancé. */
    public int[] couleursDe(int sommet, int b) {
        return Arrays.copyOf(couleursParSommet[sommet], b);
    }

    /**
     * Vérifie la définition complète d'une coloration par tons, sans réutiliser le code des
     * algorithmes : b couleurs distinctes par sommet, et moins de d(x,y) couleurs communes
     * pour toute paire de sommets reliés par un chemin.
     */
    public boolean estColorationValide(int nbSommets, int b) {
        List<Set<Integer>> tons = new ArrayList<>();
        for (int i = 0; i < nbSommets; i++) {
            Set<Integer> ton = new HashSet<>();
            for (int couleur : couleursDe(i, b)) {
                if (couleur < 1 || !ton.add(couleur)) {
                    return false;
                }
            }
            tons.add(ton);
        }
        for (int i = 0; i < nbSommets; i++) {
            for (int j = i + 1; j < nbSommets; j++) {
                Set<Integer> communes = new HashSet<>(tons.get(i));
                communes.retainAll(tons.get(j));
                if (communes.size() >= calculerDistanceBFS(i, j, nbSommets)) {
                    return false;
                }
            }
        }
        return true;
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
     * Pré-calcule toutes les distances entre les sommets (un seul BFS par source)
     * @param nbSommets Nombre de sommets dans le graphe
     */
    public void precalculerDistances(int nbSommets) {
        distances = new int[nbSommets][nbSommets];
        int[] file = new int[nbSommets];
        for (int source = 0; source < nbSommets; source++) {
            int[] d = distances[source];
            Arrays.fill(d, Integer.MAX_VALUE);
            d[source] = 0;
            int tete = 0;
            int queue = 0;
            file[queue++] = source;
            while (tete < queue) {
                int courant = file[tete++];
                for (int voisin = 0; voisin < nbSommets; voisin++) {
                    if (matriceAdjacence[courant][voisin] == 1 && d[voisin] == Integer.MAX_VALUE) {
                        d[voisin] = d[courant] + 1;
                        file[queue++] = voisin;
                    }
                }
            }
        }
    }




/* 
 * Version originale de notre TP3 en C++ :
 * 
 * void generegraphe(int n, int p) {
 *     srand(time(NULL));
 *     for (int i = 0; i < n; i++) {
 *         for (int j = i + 1; j < n; j++) {
 *             adj[i][j] = adj[j][i] = (rand() % 100 < p) ? 1 : 0;
 *         }
 *         adj[i][i] = 0;
 *     }
 * }
 */

/**
 * Fonction TP3 : Vérification de compatibilité des couleurs (version Java)
 * Différence avec notre projet :
 * - Cette fonction est beaucoup plus simple que celle de notre projet
 * - Elle vérifie simplement si une couleur est valide pour un sommet en regardant les adjacences directes
 * - Notre fonction de projet est plus sophistiquée car elle gère :
 *   - Les ensembles de couleurs (b couleurs par sommet)
 *   - Les distances entre sommets au lieu de juste l'adjacence
 *   - Le nombre de couleurs communes en relation avec la distance
 */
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
                    int couleurSommet = couleursParSommet[sommet][i];
                    if (couleurSommet == 0) continue; // Pas encore attribuée
    
                    for (int j = 0; j < b; j++) {
                        int couleurAutre = couleursParSommet[autreSommet][j];
                        if (couleurAutre == 0) continue; // Pas encore attribuée
    
                        if (couleurSommet == couleurAutre) {
                            nbCouleursCommunes++;
                        }
                    }
                }
    
                if (nbCouleursCommunes >= distance) {
                    return false;
                }
            }
        }
        return true;
    }
  
    /*
 * Version originale de notre TP3 en C++ :
 * 
 * bool convient(int s, int c, int couleur[]) {
 *     for (int i = 0; i < n; i++) {
 *         if (adj[s][i] && couleur[i] == c) 
 *             return false;
 *     }
 *     return true;
 * }
 */

/**
 * Fonction TP3 : Coloration Gloutonne (version Java)
 * Différence avec notre projet :
 * - Cette fonction est une implémentation simple de l'algorithme glouton
 * - Elle attribue une seule couleur par sommet
 * - Notre version du projet est plus complexe car elle :
 *   - Attribue b couleurs différentes par sommet
 *   - Vérifie la compatibilité en fonction des distances
 *   - Utilise une logique plus élaborée pour la vérification des contraintes
 */
    /**
     * Coloration gloutonne par tons
     * @param nbSommets Nombre de sommets
     * @param b Nombre de couleurs par sommet
     * @return Le nombre maximum de couleurs utilisées
     */
    public int colorationParTons(int nbSommets, int b) {
        // Initialiser les couleurs
        for (int i = 0; i < nbSommets; i++) {
            for (int j = 0; j < b; j++) {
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
            
                while (!couleurTrouvee) {
                    // Vérifie si la couleur est déjà utilisée dans les autres positions de ce sommet
                    boolean dejaUtilisee = false;
                    for (int k = 0; k < pos; k++) {
                        if (couleursParSommet[sommet][k] == couleur) {
                            dejaUtilisee = true;
                            break;
                        }
                    }
            
                    if (dejaUtilisee) {
                        couleur++;
                        continue;
                    }
            
                    // Assigner temporairement
                    couleursParSommet[sommet][pos] = couleur;
            
                    if (ensembleCouleurConvient(sommet, b, nbSommets)) {
                        couleurTrouvee = true;
                        maxCouleur = Math.max(maxCouleur, couleur);
                    } else {
                        couleur++;
                        // Déassigner la couleur qui ne convient pas
                        couleursParSommet[sommet][pos] = 0;
                    }
                }
            }
        }
        
        return maxCouleur;
    }


    /*
 * Version originale de notre TP3 en C++ :
 * 
 * int ColorGlouton() {
 *     for (int i = 0; i < n; i++) 
 *         couleur2[i] = 0;
 *     for (int i = 0; i < n; i++) {
 *         int c = 1;
 *         while (!convient(i, c, couleur2)) 
 *             c++;
 *         couleur2[i] = c;
 *     }
 *     int maxCouleur = 0;
 *     for (int i = 0; i < n; i++) 
 *         if (couleur2[i] > maxCouleur) 
 *             maxCouleur = couleur2[i];
 *     return maxCouleur;
 * }
 */

/**
 * Fonction TP3 : Coloration DSATUR (version Java)
 * Différence avec notre projet :
 * - Les deux implémentent l'algorithme DSATUR mais avec des différences importantes
 * - Cette version du TP3 :
 *   - Attribue une seule couleur par sommet
 *   - Utilise un ensemble (Set) pour calculer le degré de saturation
 * - Notre version du projet :
 *   - Attribue b couleurs différentes par sommet
 *   - Prend en compte les distances entre sommets
 *   - Utilise une fonction plus complexe pour calculer le degré de saturation
 *   - Gère les contraintes de coloration par tons
 */
    /**
     * Coloration DSATUR par tons
     * @param nbSommets Nombre de sommets
     * @param b Nombre de couleurs par sommet
     * @return Le nombre maximum de couleurs utilisées
     */
    public int dsaturParTons(int nbSommets, int b) {
        // Initialisation
        for (int i = 0; i < nbSommets; i++) {
            for (int j = 0; j < b; j++) {
                couleursParSommet[i][j] = 0;
            }
        }
    
        precalculerDistances(nbSommets);
        boolean[] estColore = new boolean[nbSommets];
        int[] degreSaturation = new int[nbSommets];
        int[] degre = new int[nbSommets];
    
        // Calcul des degrés (nombre de voisins directs)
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
            int maxDSAT = -1, maxDegre = -1, sommetChoisi = -1;
    
            // Choisir le sommet avec la plus haute saturation ou plus grand degré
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
    
            // Colorer le sommet choisi avec b couleurs différentes
            for (int pos = 0; pos < b; pos++) {
                int couleur = 1;
                boolean couleurTrouvee = false;
        
                while (!couleurTrouvee) {
                    // Vérifier que cette couleur n'est pas déjà utilisée dans ce sommet
                    boolean dejaUtilisee = false;
                    for (int k = 0; k < pos; k++) {
                        if (couleursParSommet[sommetChoisi][k] == couleur) {
                            dejaUtilisee = true;
                            break;
                        }
                    }
        
                    if (!dejaUtilisee) {
                        // Assigner temporairement la couleur
                        couleursParSommet[sommetChoisi][pos] = couleur;
        
                        if (ensembleCouleurConvient(sommetChoisi, b, nbSommets)) {
                            couleurTrouvee = true;
                            maxCouleur = Math.max(maxCouleur, couleur);
                        } else {
                            // Déassigner la couleur qui ne convient pas
                            couleursParSommet[sommetChoisi][pos] = 0;
                        }
                    }
        
                    if (!couleurTrouvee) {
                        couleur++;
                    }
                }
            }
    
            estColore[sommetChoisi] = true;
            nbSommetsColores++;
    
            // Mise à jour des degrés de saturation
            for (int i = 0; i < nbSommets; i++) {
                if (!estColore[i]) {
                    degreSaturation[i] = calculerDegreSaturation(i, b, nbSommets, estColore);
                }
            }
        }
    
        return maxCouleur;
    }

    private int calculerDegreSaturation(int sommet, int b, int nbSommets, boolean[] estColore) {
        // La contrainte |ton(x) ∩ ton(y)| < d(x,y) peut être violée tant que d(x,y) <= b
        Set<Integer> couleursVoisines = new HashSet<>();
        for (int i = 0; i < nbSommets; i++) {
            if (estColore[i] && distances[sommet][i] <= b && i != sommet) {
                for (int j = 0; j < b; j++) {
                    int couleur = couleursParSommet[i][j];
                    if (couleur != 0) {
                        couleursVoisines.add(couleur);
                    }
                }
            }
        }
        return couleursVoisines.size();
    }
// pour les deux méthodes de dessin on les a faite avec chatgpt juste pour avoir un visuel de quoi verifier la sureté de nos alogorithmes
    public void dessinerGrapheAvecAretes(int nbSommets, int b, int tailleImage, String nomFichierImage) {
        int rayon = tailleImage / 3;
        int centreX = tailleImage / 2;
        int centreY = tailleImage / 2;
        int rayonSommet = 15;
        int decalage = 25;
    
        Point[] positions = new Point[nbSommets];
        for (int i = 0; i < nbSommets; i++) {
            double angle = 2 * Math.PI * i / nbSommets;
            int x = (int) (centreX + rayon * Math.cos(angle));
            int y = (int) (centreY + rayon * Math.sin(angle));
            positions[i] = new Point(x, y);
        }
    
        BufferedImage image = new BufferedImage(tailleImage, tailleImage, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, tailleImage, tailleImage);
    
        // Dessiner les arêtes
        g2d.setColor(Color.LIGHT_GRAY);
        for (int i = 0; i < nbSommets; i++) {
            for (int j = i + 1; j < nbSommets; j++) {
                if (matriceAdjacence[i][j] == 1) {
                    Point pi = positions[i];
                    Point pj = positions[j];
                    g2d.drawLine(pi.x, pi.y, pj.x, pj.y);
                }
            }
        }
    
        // Dessiner les sommets avec les couleurs et leurs numéros
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        for (int i = 0; i < nbSommets; i++) {
            Point p = positions[i];
            for (int j = 0; j < b; j++) {
                int couleur = couleursParSommet[i][j];
                int xCircle = p.x - rayonSommet + (j - b / 2) * decalage;
                int yCircle = p.y - rayonSommet;
    
                // Couleur RGB pseudo-aléatoire
                Color c = new Color((couleur * 70) % 256, (couleur * 130) % 256, (couleur * 200) % 256);
                g2d.setColor(c);
                g2d.fillOval(xCircle, yCircle, 2 * rayonSommet, 2 * rayonSommet);
    
                // Bord noir
                g2d.setColor(Color.BLACK);
                g2d.drawOval(xCircle, yCircle, 2 * rayonSommet, 2 * rayonSommet);
    
                // Texte au centre du cercle, en blanc sur les couleurs sombres
                double luminance = 0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue();
                g2d.setColor(luminance < 128 ? Color.WHITE : Color.BLACK);
                String label = String.valueOf(couleur);
                FontMetrics fm = g2d.getFontMetrics();
                int labelWidth = fm.stringWidth(label);
                int labelHeight = fm.getAscent();
                g2d.drawString(label, xCircle + rayonSommet - labelWidth / 2, yCircle + rayonSommet + labelHeight / 2 - 2);
            }
        }
    
        g2d.dispose();
    
        try {
            ImageIO.write(image, "png", new File(nomFichierImage));
            System.out.println("Image enregistrée sous : " + new File(nomFichierImage).getAbsolutePath());
        } catch (Exception e) {
            e.printStackTrace();
        }
    
        afficher("Graphe avec arêtes et couleurs", image);
    }
    
    private static void afficher(String titre, BufferedImage image) {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
        JFrame frame = new JFrame(titre);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // fermer l'image ne quitte pas le menu
        frame.add(new JLabel(new ImageIcon(image)));
        frame.pack();
        frame.setVisible(true);
    }

    public void dessinerGrapheCirculant(int n, int t, int tailleImage, String nomFichierImage) {
        int rayon = tailleImage / 3;
        int centreX = tailleImage / 2;
        int centreY = tailleImage / 2;
        int rayonSommet = 15;
    
        Point[] positions = new Point[n];
        for (int i = 0; i < n; i++) {
            double angle = 2 * Math.PI * i / n;
            int x = (int) (centreX + rayon * Math.cos(angle));
            int y = (int) (centreY + rayon * Math.sin(angle));
            positions[i] = new Point(x, y);
        }
    
        BufferedImage image = new BufferedImage(tailleImage, tailleImage, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, tailleImage, tailleImage);
    
        // Dessiner les arêtes
        g2d.setColor(Color.LIGHT_GRAY);
        for (int i = 0; i < n; i++) {
            // Arêtes du cycle
            Point pi = positions[i];
            Point pj = positions[(i + 1) % n];
            g2d.drawLine(pi.x, pi.y, pj.x, pj.y);
    
            pj = positions[(i - 1 + n) % n];
            g2d.drawLine(pi.x, pi.y, pj.x, pj.y);
    
            // Arêtes à distance t
            pj = positions[(i + t) % n];
            g2d.drawLine(pi.x, pi.y, pj.x, pj.y);
    
            pj = positions[(i - t + n) % n];
            g2d.drawLine(pi.x, pi.y, pj.x, pj.y);
        }
    
        // Dessiner les sommets
        g2d.setColor(Color.BLUE);
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        for (int i = 0; i < n; i++) {
            Point p = positions[i];
            g2d.fillOval(p.x - rayonSommet, p.y - rayonSommet, 2 * rayonSommet, 2 * rayonSommet);
    
            g2d.setColor(Color.WHITE);
            String label = String.valueOf(i);
            FontMetrics fm = g2d.getFontMetrics();
            int labelWidth = fm.stringWidth(label);
            int labelHeight = fm.getAscent();
            g2d.drawString(label, p.x - labelWidth / 2, p.y + labelHeight / 2);
            
            g2d.setColor(Color.BLACK);
            g2d.drawOval(p.x - rayonSommet, p.y - rayonSommet, 2 * rayonSommet, 2 * rayonSommet);
        }
    
        g2d.dispose();
    
        try {
            ImageIO.write(image, "png", new File(nomFichierImage));
            System.out.println("Image enregistrée sous : " + new File(nomFichierImage).getAbsolutePath());
        } catch (Exception e) {
            e.printStackTrace();
        }
    
        afficher("Graphe Circulant", image);
    }
   /**
 * Version optimisée de l'algorithme DSatur pour la coloration par tons
 * Améliorations principales:
 * 1. Sélection initiale plus intelligente du premier sommet
 * 2. Calcul du degré de saturation optimisé pour les contraintes de distance
 * 3. Méthode de sélection des couleurs plus efficace 
 * 4. Post-optimisation pour réduire le nombre de couleurs
 * @param nbSommets Nombre de sommets
 * @param b Nombre de couleurs par sommet
 * @return Le nombre maximum de couleurs utilisées
 */
public int dsaturParTonsOptimise(int nbSommets, int b) {
    // Initialisation
    for (int i = 0; i < nbSommets; i++) {
        for (int j = 0; j < b; j++) {
            couleursParSommet[i][j] = 0;
        }
    }

    // Pré-calcul des distances entre sommets
    precalculerDistances(nbSommets);
    
    boolean[] estColore = new boolean[nbSommets];
    int[] degreSaturation = new int[nbSommets];
    int[] degre = new int[nbSommets];
    
    // Structure pour suivre les couleurs les plus utilisées
    int[] frequenceCouleurs = new int[nbSommets * b + 1];

    // Calcul initial des degrés
    for (int i = 0; i < nbSommets; i++) {
        for (int j = 0; j < nbSommets; j++) {
            if (i != j && distances[i][j] <= b) {
                // Un poids plus élevé pour les sommets plus proches
                degre[i] += b - Math.min(b-1, distances[i][j]) + 1;
            }
        }
    }

    int nbSommetsColores = 0;
    int maxCouleur = 0;
    
    // Sélection du premier sommet - choisir celui avec le plus de contraintes
    int premierSommet = 0;
    int maxDegre = -1;
    for (int i = 0; i < nbSommets; i++) {
        if (degre[i] > maxDegre) {
            maxDegre = degre[i];
            premierSommet = i;
        }
    }
    
    // Colorer le premier sommet avec les premières couleurs
    for (int pos = 0; pos < b; pos++) {
        couleursParSommet[premierSommet][pos] = pos + 1;
        frequenceCouleurs[pos + 1]++;
        maxCouleur = Math.max(maxCouleur, pos + 1);
    }
    estColore[premierSommet] = true;
    nbSommetsColores++;
    
    // Mise à jour initiale des degrés de saturation
    for (int i = 0; i < nbSommets; i++) {
        if (!estColore[i]) {
            degreSaturation[i] = calculerDegreSaturationOptimise(i, b, nbSommets, estColore);
        }
    }

    // Boucle principale de l'algorithme DSatur
    while (nbSommetsColores < nbSommets) {
        // Trouver le sommet non coloré avec le plus grand degré de saturation
        int maxDSAT = -1;
        int maxDegreActuel = -1;
        int sommetChoisi = -1;

        for (int i = 0; i < nbSommets; i++) {
            if (!estColore[i]) {
                if (degreSaturation[i] > maxDSAT || 
                    (degreSaturation[i] == maxDSAT && degre[i] > maxDegreActuel)) {
                    maxDSAT = degreSaturation[i];
                    maxDegreActuel = degre[i];
                    sommetChoisi = i;
                }
            }
        }

        // Colorer le sommet choisi avec le meilleur ensemble de couleurs
        colorerSommetOptimal(sommetChoisi, b, nbSommets, frequenceCouleurs);
        
        // Mettre à jour la couleur maximale utilisée
        for (int pos = 0; pos < b; pos++) {
            int couleur = couleursParSommet[sommetChoisi][pos];
            frequenceCouleurs[couleur]++;
            maxCouleur = Math.max(maxCouleur, couleur);
        }

        estColore[sommetChoisi] = true;
        nbSommetsColores++;

        // Mise à jour des degrés de saturation
        for (int i = 0; i < nbSommets; i++) {
            if (!estColore[i]) {
                degreSaturation[i] = calculerDegreSaturationOptimise(i, b, nbSommets, estColore);
            }
        }
    }

    // Post-optimisation : essayer de réduire les couleurs
    if (maxCouleur > b) {
        postOptimisation(nbSommets, b, maxCouleur, frequenceCouleurs);
        
        // Recalculer maxCouleur après optimisation
        maxCouleur = 0;
        for (int i = 0; i < nbSommets; i++) {
            for (int j = 0; j < b; j++) {
                maxCouleur = Math.max(maxCouleur, couleursParSommet[i][j]);
            }
        }
    }

    return maxCouleur;
}

/**
 * Calcul optimisé du degré de saturation pour DSatur 
 * avec prise en compte des distances et des contraintes de tons
 */
private int calculerDegreSaturationOptimise(int sommet, int b, int nbSommets, boolean[] estColore) {
    // Utiliser un tableau au lieu d'un HashSet pour les performances
    boolean[] couleursAdjacentes = new boolean[nbSommets * b + 1];
    int nbCouleursAdjacentes = 0;
    int contraintesTotales = 0;
    
    for (int i = 0; i < nbSommets; i++) {
        if (i != sommet && estColore[i]) {
            int distance = distances[sommet][i];
            
            if (distance != Integer.MAX_VALUE) {
                // Calculer les contraintes en fonction de la distance
                int contraintes = 0;
                
                if (distance <= b) {
                    // La contrainte est plus forte quand la distance est plus petite
                    contraintes = b - distance + 1;
                    
                    // Ajouter les couleurs à l'ensemble des couleurs adjacentes
                    for (int j = 0; j < b; j++) {
                        int couleur = couleursParSommet[i][j];
                        if (couleur > 0 && !couleursAdjacentes[couleur]) {
                            couleursAdjacentes[couleur] = true;
                            nbCouleursAdjacentes++;
                        }
                    }
                }
                
                contraintesTotales += contraintes;
            }
        }
    }
    
    // Le score DSatur est une combinaison du nombre de couleurs distinctes
    // adjacentes et du niveau total de contraintes
    return nbCouleursAdjacentes * 10 + contraintesTotales;
}

/**
 * Colore un sommet avec l'ensemble optimal de couleurs
 */
private void colorerSommetOptimal(int sommet, int b, int nbSommets, int[] frequenceCouleurs) {
    // Tableau pour suivre les couleurs interdites (à cause des contraintes de distance)
    int nbCouleurs = nbSommets * b;
    boolean[] couleurInterdite = new boolean[nbCouleurs + 1];
    int[] meilleuresCouleurs = new int[b];
    
    // Identifier les couleurs interdites
    for (int autreSommet = 0; autreSommet < nbSommets; autreSommet++) {
        if (autreSommet != sommet && couleursParSommet[autreSommet][0] > 0) { // Si coloré
            int distance = distances[sommet][autreSommet];
            if (distance <= b) {
                // Au plus distance - 1 couleurs communes : on interdit les b - distance + 1 autres
                int nbCouleursInterdites = b - distance + 1;
                
                // Marquer les couleurs les plus fréquemment utilisées par ce sommet
                int[] couleursAdjacentes = new int[b];
                for (int i = 0; i < b; i++) {
                    couleursAdjacentes[i] = couleursParSommet[autreSommet][i];
                }
                
                // Trier par fréquence
                for (int i = 0; i < nbCouleursInterdites; i++) {
                    int maxFreq = -1;
                    int idxMaxFreq = -1;
                    
                    for (int j = 0; j < b; j++) {
                        if (couleursAdjacentes[j] > 0 && frequenceCouleurs[couleursAdjacentes[j]] > maxFreq) {
                            maxFreq = frequenceCouleurs[couleursAdjacentes[j]];
                            idxMaxFreq = j;
                        }
                    }
                    
                    if (idxMaxFreq != -1) {
                        couleurInterdite[couleursAdjacentes[idxMaxFreq]] = true;
                        couleursAdjacentes[idxMaxFreq] = 0; // Marquer comme traité
                    }
                }
            }
        }
    }
    
    // Colorer le sommet en privilégiant les couleurs les plus fréquentes
    // qui ne sont pas interdites
    for (int pos = 0; pos < b; pos++) {
        // D'abord vérifier que la couleur n'est pas déjà utilisée dans ce sommet
        boolean[] dejaUtilise = new boolean[nbCouleurs + 1];
        for (int i = 0; i < pos; i++) {
            dejaUtilise[meilleuresCouleurs[i]] = true;
        }
        
        // Trouver la meilleure couleur disponible
        int meilleureCouleur = 0;
        int meilleureFrequence = -1;
        
        for (int c = 1; c <= nbCouleurs; c++) {
            if (!couleurInterdite[c] && !dejaUtilise[c]) {
                if (frequenceCouleurs[c] > meilleureFrequence) {
                    meilleureFrequence = frequenceCouleurs[c];
                    meilleureCouleur = c;
                }
            }
        }
        
        // Si aucune couleur existante ne convient, utiliser une nouvelle
        if (meilleureCouleur == 0) {
            // Trouver la plus petite nouvelle couleur
            for (int c = 1; c <= nbCouleurs; c++) {
                if (!dejaUtilise[c] && !couleurInterdite[c]) {
                    meilleureCouleur = c;
                    break;
                }
            }
        }
        
        meilleuresCouleurs[pos] = meilleureCouleur;
    }
    
    // Appliquer les couleurs choisies
    for (int pos = 0; pos < b; pos++) {
        couleursParSommet[sommet][pos] = meilleuresCouleurs[pos];
    }
}

private boolean possede(int sommet, int couleur, int b) {
    for (int i = 0; i < b; i++) {
        if (couleursParSommet[sommet][i] == couleur) {
            return true;
        }
    }
    return false;
}

/**
 * Post-optimisation pour essayer de réduire le nombre de couleurs utilisées
 */
private void postOptimisation(int nbSommets, int b, int maxCouleurActuelle, int[] frequenceCouleurs) {
    boolean optimisationPossible = true;
    int iterations = 0;
    final int MAX_ITERATIONS = 5; // Limite pour éviter une boucle trop longue
    
    while (optimisationPossible && iterations < MAX_ITERATIONS) {
        optimisationPossible = false;
        iterations++;
        
        // Essayer de réaffecter les couleurs les moins fréquentes
        for (int couleur = maxCouleurActuelle; couleur > 0; couleur--) {
            if (frequenceCouleurs[couleur] <= 2) { // Couleurs peu utilisées
                // Essayer de remplacer cette couleur
                for (int sommet = 0; sommet < nbSommets; sommet++) {
                    for (int pos = 0; pos < b; pos++) {
                        if (couleursParSommet[sommet][pos] == couleur) {
                            // Sauvegarder la couleur actuelle
                            int ancienneCouleur = couleursParSommet[sommet][pos];
                            
                            // Trouver une meilleure couleur alternative
                            for (int nouvelleCouleur = 1; nouvelleCouleur < couleur; nouvelleCouleur++) {
                                if (possede(sommet, nouvelleCouleur, b)) {
                                    continue; // les b couleurs d'un sommet sont distinctes
                                }
                                couleursParSommet[sommet][pos] = nouvelleCouleur;
                                
                                if (ensembleCouleurConvient(sommet, b, nbSommets)) {
                                    // Changement réussi
                                    frequenceCouleurs[ancienneCouleur]--;
                                    frequenceCouleurs[nouvelleCouleur]++;
                                    optimisationPossible = true;
                                    break;
                                } else {
                                    // Restaurer l'ancienne couleur
                                    couleursParSommet[sommet][pos] = ancienneCouleur;
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
    public static void main(String[] args) {
        TestGraph graphe = new TestGraph();
        int nbSommets = 20;
        int t = 5; // Paramètre pour le graphe circulant
        
        // Créer un graphe circulant C_n(1,t)
        graphe.genererGrapheCirculant(nbSommets, t);
        
        int b = 3; // Nombre de couleurs par sommet
        
        // Coloration avec l'algorithme simple
        int maxCouleur = graphe.colorationParTons(nbSommets, b);
        System.out.println("Couleurs utilisées par le glouton : " + maxCouleur);
        
        // Dessiner les graphes
        graphe.dessinerGrapheAvecAretes(nbSommets, b, 800, "graphe.png");
        graphe.dessinerGrapheCirculant(nbSommets, t, 800, "graphe_circulant.png");
        
        // Commenté pour l'instant, décommentez pour tester DSatur
        /*
        TestGraph graphe2 = new TestGraph();
        graphe2.genererGrapheCirculant(nbSommets, t);
        int maxCouleurDSatur = graphe2.dsaturParTons(nbSommets, b);
        System.out.println("Couleurs utilisées par DSATUR : " + maxCouleurDSatur);
        graphe2.dessinerGrapheAvecAretes(nbSommets, b, 800, "graphe_dsatur.png");
        */
    }
}