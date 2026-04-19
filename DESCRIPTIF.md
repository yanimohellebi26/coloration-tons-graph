# Graph Colouring Algorithms — Performance Comparison

## Description

A Java study of graph colouring algorithms, comparing a classic greedy approach with DSatur (a smarter algorithm that colours vertices in order of their saturation degree). The project measures performance across different graph types and sizes to understand when each strategy is preferable.

## What it brings

Graph colouring is a foundational combinatorial optimisation problem with applications in scheduling, register allocation, and network design. This project provides a hands-on, empirical comparison that goes beyond textbook theory, with visualisations and benchmarks that make the trade-offs immediately visible.

## How it works

Graphs are generated programmatically (including circulant graphs with known chromatic numbers), then coloured by both algorithms. DSatur selects the next vertex to colour based on how many distinct colours its neighbours already use, which typically reduces the total number of colours needed. Performance results are exported to CSV and visualised as annotated graph images.

## Status

✅ Complete — benchmarks run, results exported, full report available.

## Tech Stack

`Java` · Graph Theory · `DSatur` · Greedy Algorithms · CSV Benchmarking
