# Coloration par tons de graphes

> **In English.** Tone colouring gives each vertex of a graph a set of b colours, and two vertices at distance d must share fewer than d of them. This two-person university project adapts the greedy and DSATUR algorithms to it, in Java. On 20 random graphs of 100 vertices (b = 2), DSATUR uses 38.50 colours on average against 42.35 for greedy, and an independent checker validates every colouring. Both are heuristics: they give an upper bound, not the optimum. [Draw a graph and watch them compete](https://coloration-tons.vercel.app/?lang=en).

**Démo en ligne : [coloration-tons.vercel.app](https://coloration-tons.vercel.app)**, sans compte, en français et en [anglais](https://coloration-tons.vercel.app/?lang=en).

[![CI](https://github.com/yanimohellebi26/coloration-tons-graph/actions/workflows/ci.yml/badge.svg)](https://github.com/yanimohellebi26/coloration-tons-graph/actions/workflows/ci.yml)

Adaptation en Java de deux algorithmes classiques, le glouton et DSATUR, à la **coloration par tons** : chaque sommet reçoit *b* couleurs au lieu d'une, et deux sommets peuvent en partager d'autant plus qu'ils sont éloignés. Projet universitaire de L3 réalisé à deux (auteurs dans le [rapport](docs/rapport.pdf)).

![La page web : le même graphe coloré par le glouton (8 couleurs) et par DSATUR (6 couleurs)](docs/page-web.webp)

*La page web du dossier `web/` : on dessine un graphe, les deux algorithmes le colorent côte à côte et chaque choix est expliqué.*

![Graphe circulant C12(1,3) coloré par DSATUR avec deux couleurs par sommet](resultats/circulant_dsatur.png)

*Graphe circulant C₁₂(1,3), b = 2, coloré par DSATUR avec 8 couleurs. Deux voisins n'ont aucune couleur commune ; deux sommets à distance 2 en partagent au plus une.*

## Le problème

Une coloration par tons donne à chaque sommet *x* un ensemble φ(x) de *b* couleurs tel que, pour toute paire de sommets distincts :

> |φ(x) ∩ φ(y)| < d(x, y)

où *d* est la distance dans le graphe. On cherche à utiliser le moins de couleurs possible. Avec b = 1, on retrouve la coloration classique.

## Algorithmes

| Algorithme | Principe |
|---|---|
| Glouton | Traite les sommets dans l'ordre et prend, pour chacun, les plus petites couleurs admissibles |
| DSATUR | Traite d'abord le sommet dont le voisinage (distance ≤ b) contient le plus de couleurs différentes |
| DSATUR, variante par fréquence | Réutilise d'abord les couleurs les plus fréquentes, puis tente d'éliminer les couleurs rares. Appelée « DSATUR optimisé » dans le rapport |

Ce sont des heuristiques : elles donnent une borne supérieure du nombre de couleurs, pas l'optimum.

## Installation et utilisation

Il faut Java 17 ou plus et Maven.

```bash
mvn package          # compile (avertissements refusés) et lance les tests
mvn -q exec:java     # menu interactif : choisir un graphe, un algorithme, comparer, dessiner

# benchmark reproductible : réécrit resultats/
mvn -q compile exec:java -Dexec.mainClass=Benchmark
```

## Page web

`web/` contient une version navigateur du glouton et de DSATUR, sans dépendance ni compilation. On y dessine un graphe à la souris, au doigt ou au clavier (Entrée relie, flèches déplacent, N ajoute, Suppr efface), on choisit b de 1 à 3, puis on avance pas à pas. Chaque étape dit pourquoi ce sommet passe et quelle paire interdit chaque couleur refusée. La page existe en français (`index.html`) et en anglais (`en.html`) ; le dessin suit quand on change de langue.

```bash
python3 -m http.server -d web    # puis ouvrir http://localhost:8000
```

## Tests

```bash
mvn test                                  # Java
node --test web/test/*.test.mjs           # page web (Node 20 ou plus)
```

Les 18 tests JUnit vérifient chaque coloration avec un contrôleur indépendant des algorithmes, sur des graphes circulants, aléatoires, complets et sans arête. Ils contrôlent aussi les distances et des cas dont l'optimum est connu : graphes bipartis, graphe couronne et graphe complet.

Les tests de la page comparent ses couleurs à celles de Java sur 146 graphes, pour b = 1, 2 et 3, et repassent un contrôleur de validité. D'autres vérifient que les versions française et anglaise gardent la même structure et les mêmes phrases. Les couleurs de référence viennent d'`ExportReference` ; la CI vérifie qu'elles sont à jour :

```bash
mvn -q compile exec:java -Dexec.mainClass=ExportReference
```

## Résultats

Nombre moyen de couleurs sur 20 graphes aléatoires G(n, 50 %) à graines fixes. Les trois algorithmes reçoivent les mêmes graphes et chaque coloration est vérifiée.

| n | b | Glouton | DSATUR | Variante par fréquence |
|--:|--:|--:|--:|--:|
| 20 | 1 | 6,95 | 6,20 | **6,05** |
| 20 | 2 | 14,20 | **12,85** | 14,75 |
| 20 | 3 | 22,30 | **20,95** | 23,05 |
| 50 | 1 | 12,80 | **10,95** | 11,05 |
| 50 | 2 | 25,35 | **23,65** | 30,15 |
| 50 | 3 | 39,50 | **36,15** | 53,80 |
| 100 | 1 | 21,05 | 18,55 | **18,40** |
| 100 | 2 | 42,35 | **38,50** | 57,40 |
| 100 | 3 | 63,75 | **58,75** | 102,00 |

- Sur ces graphes, DSATUR utilise en moyenne moins de couleurs que le glouton pour toutes les tailles testées.
- La variante par fréquence fait jeu égal avec DSATUR pour b = 1. Pour b ≥ 2, elle devient nettement moins bonne quand le graphe grandit, sans doute parce qu'elle interdit plus de couleurs que la contrainte ne l'exige.
- Sur les graphes circulants Cₙ(1, t), aucun algorithme ne domine : pour C₁₀₀(1,5) et b = 3, le glouton utilise 16 couleurs et DSATUR 19.

Données complètes, temps compris : [`aleatoires.csv`](resultats/aleatoires.csv) et [`circulants.csv`](resultats/circulants.csv).

### Écart avec le rapport

Le rapport est conservé tel qu'il a été rendu, mais **ses tableaux de résultats ne sont plus valables** ; ceux ci-dessus les remplacent.

- La variante « optimisée » produisait des colorations invalides, d'où ses bons scores. Elle est corrigée.
- Avec b = 1, DSATUR ignorait la saturation des voisins directs. C'est corrigé aussi.
- Le menu et le benchmark comparaient les algorithmes sur des graphes différents.
- Le tableau 2 annonce 4 ou 5 couleurs pour Cₙ(1,2) avec b = 2. C'est impossible : ce graphe contient des triangles, dont les trois sommets exigent à eux seuls 3 × 2 = 6 couleurs.

Les mesures d'origine sont dans [`resultats/anciens/`](resultats/anciens).

## Structure

```
src/main/java/
  TestGraph.java              graphe, algorithmes, contrôleur de validité, dessin
  GraphTestMain.java          menu interactif
  GraphPerformanceTest.java   mesures interactives, export CSV
  Benchmark.java              benchmark reproductible
  ExportReference.java        colorations de référence pour les tests de la page web
src/test/java/ColorationTest.java
web/                          page web, ses tests et la police Archivo (licence OFL)
resultats/                    CSV et image produits par Benchmark
docs/                         rapport et images d'origine
```

Le graphe est stocké en matrice d'adjacence (1000 sommets au plus) et les distances sont calculées par un parcours en largeur depuis chaque sommet.

## Licence

Code sous licence [MIT](LICENSE), avec l'accord des deux auteurs.
