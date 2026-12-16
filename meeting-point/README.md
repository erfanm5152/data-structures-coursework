# Graph Meeting Point

This Java console program recommends meeting points in a weighted, undirected graph. It stores vertices in chained hash buckets, traverses the component reachable from the first vertex using DFS, and computes distances with Dijkstra's algorithm. For each available meeting point it sums the pairwise differences between participant distances. All points tied for the smallest score are reported in DFS order.

## Problem and solution

Choose a reachable location that balances the active participants' travel distances in a nonnegative weighted graph. Keep vertex lookup and graph traversal separate from route finding, then evaluate each candidate using the sum of absolute pairwise differences between the shortest-path distances. A score of zero means all participating distances are equal. This fairness objective can choose a point different from the one with the smallest total travel distance.

## Build and run

From the repository root with JDK 16 or later:

```powershell
javac -d build/graph meeting-point/Hash.java meeting-point/Main.java
Get-Content meeting-point/example.txt | java -cp build/graph Main
```

The input starts with the vertex and edge counts, followed by the vertex labels and then one `from to weight` triple per edge. Weights must be nonnegative. Labels can be any distinct integers. The subsequent commands are `test` for DFS order, `join <label>` and `left <label>` for participant updates, and `exit` to finish.

In the example, adding participants at vertices 1 and 3 makes vertex 2 the unique point with equal distances to both. Vertex 99 belongs to another component.

![Verified DFS and meeting-point output](sample.png)
