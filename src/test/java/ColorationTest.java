import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Random;
import java.util.function.ToIntFunction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class ColorationTest {

    enum Algo {
        GLOUTON, DSATUR, DSATUR_OPTIMISE;

        int colorer(TestGraph g, int n, int b) {
            return switch (this) {
                case GLOUTON -> g.colorationParTons(n, b);
                case DSATUR -> g.dsaturParTons(n, b);
                case DSATUR_OPTIMISE -> g.dsaturParTonsOptimise(n, b);
            };
        }
    }

    private static TestGraph circulant(int n, int t) {
        TestGraph g = new TestGraph();
        g.genererGrapheCirculant(n, t);
        return g;
    }

    private static TestGraph aleatoire(int n, int p, long graine) {
        TestGraph g = new TestGraph();
        g.genererGraphe(n, p, new Random(graine));
        return g;
    }

    private static void verifier(TestGraph g, Algo algo, int n, int b, String cas) {
        int max = algo.colorer(g, n, b);
        assertTrue(g.estColorationValide(n, b), algo + " : coloration invalide sur " + cas);
        int maxReel = 0;
        for (int s = 0; s < n; s++) {
            maxReel = Math.max(maxReel, Arrays.stream(g.couleursDe(s, b)).max().orElse(0));
        }
        assertEquals(maxReel, max, algo + " : nombre de couleurs annoncé faux sur " + cas);
    }

    @ParameterizedTest
    @EnumSource(Algo.class)
    void colorationValideSurCirculants(Algo algo) {
        for (int n : new int[] {10, 20, 31}) {
            for (int t = 2; t < n / 2; t++) {
                for (int b = 1; b <= 4; b++) {
                    verifier(circulant(n, t), algo, n, b, "C_" + n + "(1," + t + "), b=" + b);
                }
            }
        }
    }

    @ParameterizedTest
    @EnumSource(Algo.class)
    void colorationValideSurGraphesAleatoires(Algo algo) {
        for (int p : new int[] {5, 20, 50, 90}) {
            for (int b = 1; b <= 4; b++) {
                for (long graine = 0; graine < 5; graine++) {
                    verifier(aleatoire(25, p, graine), algo, 25, b,
                            "G(25," + p + "%), graine " + graine + ", b=" + b);
                }
            }
        }
    }

    /** Dans K_n, tous les ensembles sont disjoints : il faut exactement n*b couleurs (ici 150 > 100). */
    @ParameterizedTest
    @EnumSource(Algo.class)
    void grapheCompletDemandeNFoisBCouleurs(Algo algo) {
        assertEquals(150, algo.colorer(aleatoire(50, 100, 0), 50, 3));
    }

    /** DSATUR est exact sur les graphes bipartis pour la coloration classique (Brélaz, 1979). */
    @Test
    void dsaturColoreLesBipartisAvecDeuxCouleurs() {
        // C_n(1,t) est biparti quand n est pair et t impair
        for (int t = 3; t < 15; t += 2) {
            assertEquals(2, circulant(30, t).dsaturParTons(30, 1), "C_30(1," + t + ")");
        }
    }

    /**
     * Graphe couronne : biparti, mais le glouton y utilise n/2 couleurs dans l'ordre u0,v0,u1,v1...
     * DSATUR doit trouver 2, ce qui échoue si la saturation ignore les voisins directs.
     */
    @Test
    void couronneSepareGloutonEtDsatur() {
        int k = 6;
        TestGraph couronne = new TestGraph();
        for (int i = 0; i < k; i++) {
            for (int j = 0; j < k; j++) {
                if (i != j) {
                    couronne.ajouterArete(2 * i, 2 * j + 1);
                }
            }
        }
        assertEquals(k, couronne.copie().colorationParTons(2 * k, 1));
        assertEquals(2, couronne.dsaturParTons(2 * k, 1));
    }

    @ParameterizedTest
    @CsvSource({"10,3,0,3,1", "10,3,0,5,3", "20,5,0,10,2", "20,5,0,0,0"})
    void distancesDansUnCirculant(int n, int t, int source, int cible, int attendu) {
        assertEquals(attendu, circulant(n, t).calculerDistanceBFS(source, cible, n));
    }

    @Test
    void sommetsNonReliesPartagentLeursCouleurs() {
        TestGraph sansArete = aleatoire(10, 0, 0);
        assertEquals(Integer.MAX_VALUE, sansArete.calculerDistanceBFS(0, 1, 10));
        for (Algo algo : Algo.values()) {
            assertEquals(3, algo.colorer(sansArete, 10, 3), algo.name());
        }
    }

    @Test
    void leVerificateurRejetteUneColorationInvalide() {
        TestGraph g = circulant(10, 3);
        assertFalse(g.estColorationValide(10, 2), "aucune couleur attribuée");
        g.colorationParTons(10, 1);
        assertTrue(g.estColorationValide(10, 1));
        assertFalse(g.estColorationValide(10, 2), "deuxième couleur manquante");
    }

    @Test
    void copieIdentiqueEtGraineReproductible() {
        ToIntFunction<TestGraph> aretes = g -> {
            int total = 0;
            for (int i = 0; i < 30; i++) {
                for (int j = i + 1; j < 30; j++) {
                    total += g.sontAdjacents(i, j) ? 1 : 0;
                }
            }
            return total;
        };
        TestGraph g = aleatoire(30, 50, 42);
        TestGraph copie = g.copie();
        for (int i = 0; i < 30; i++) {
            for (int j = 0; j < 30; j++) {
                assertEquals(g.sontAdjacents(i, j), copie.sontAdjacents(i, j));
            }
        }
        assertEquals(aretes.applyAsInt(g), aretes.applyAsInt(aleatoire(30, 50, 42)));
        g.colorationParTons(30, 2);
        assertArrayEquals(new int[] {0, 0}, copie.couleursDe(0, 2));
    }
}
