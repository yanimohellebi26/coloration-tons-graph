# Graph Tone Colouring — Greedy vs DSatur

## Tagline
Java study adapting Greedy and DSatur to graph tone colouring, with reproducible, checked benchmarks.

## Description
An empirical comparison of Greedy and DSatur (saturation degree) adapted to tone colouring, where each vertex gets b colours and closer vertices may share fewer of them. Runs on random and circulant graphs, checks every colouring with an independent validator, exports CSV benchmarks, and offers an interactive CLI.

## Motivation
University algorithms course project providing hands-on understanding of graph colouring heuristics and their performance characteristics on different graph topologies.

## Tech Stack
- **Language**: Java 17, Maven, JUnit 5
- **Algorithms**: Greedy Colouring, DSatur (Saturation Degree)
- **Output**: CSV benchmarks, PNG visualizations

## Key Features
- Greedy sequential colouring implementation
- DSatur (saturation degree) colouring, fewer colours than greedy on average on random graphs
- Circulant and seeded random graph generation, independent validity checker
- Performance benchmarking across graph sizes with CSV export
- Interactive CLI menu for testing specific configurations

## Skills Demonstrated
- Graph theory algorithms implementation
- Algorithm analysis and benchmarking
- Data structure design (adjacency representation)
- Scientific experiment methodology

## Category
`Algorithm` · `Graph Theory` · `Academic`

## Status
Complete

## Complexity
⭐⭐⭐ Intermediate

## Links
- GitHub: https://github.com/yanimohellebi26/coloration-tons-graph
