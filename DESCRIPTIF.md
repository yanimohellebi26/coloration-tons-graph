# Graph Tone Colouring — Greedy vs DSATUR

## Description

A Java study of graph *tone colouring*, a variant where every vertex gets *b* colours and two vertices at distance *d* must share fewer than *d* of them. It adapts the greedy algorithm and DSATUR to this constraint and compares them on random and circulant graphs. Two-person university project.

## How it works

Graphs are generated from fixed seeds, pairwise distances come from one BFS per vertex, and all algorithms run on the same instances. An independent checker validates every colouring. Results are exported to CSV, and coloured graphs can be drawn to PNG.

## Results

On random graphs G(n, 50%), DSATUR uses fewer colours than greedy on average at every size tested. On circulant graphs neither one dominates. See the README for figures, and for why they replace those of the original report.

## Tech Stack

`Java 17` · `Maven` · `JUnit 5` · `GitHub Actions`
