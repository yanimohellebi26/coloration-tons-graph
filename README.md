# Coloration & Tons de Graphes

Projet Java d'algorithmique des graphes implémentant plusieurs algorithmes de **coloration** et d'analyse de graphes.

## Algorithmes implémentés

| Algorithme | Description |
|-----------|-------------|
| **Glouton** | Coloration greedy séquentielle |
| **DSatur** | Coloration par degré de saturation |
| **Graphe circulant** | Génération et coloration de graphes circulants |

## Structure

```
├── GraphPerformanceTest.java   # Benchmarks de performance
├── GraphTestMain.java          # Point d'entrée principal
├── TestGraph.java              # Tests unitaires
├── graphe.png                  # Visualisation du graphe coloré
├── graphe_circulant.png
├── graphe_dsatur.png
├── graphe_glouton.png
└── performance_results.csv     # Résultats des mesures
```

## Lancer le projet

```bash
# Compiler
javac *.java

# Exécuter les tests principaux
java GraphTestMain

# Benchmarks de performance
java GraphPerformanceTest
```

## Résultats

Les résultats de performances sont exportés dans `performance_results.csv` et `normal_performance_results.csv`. Le rapport complet est disponible dans `rapport.pdf`.

## Technologies

`Java` · Algorithmes de graphes · Colorimétrie
