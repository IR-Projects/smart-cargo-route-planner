# Smart Cargo and Courier Route Planner

A Java project for the Data Structures course. It finds the **shortest** or **cheapest** delivery route between locations in Istanbul, and dispatches urgent packages before standard ones.

Built by **Rania** (routing engine) and **Irem** (package queue and interface).

## Data structures and algorithms

| Concept | Where it is used |
|---|---|
| Graph (adjacency list) | The road map: locations are nodes, roads are weighted directed edges |
| Dijkstra's algorithm | Finds the best route between two locations |
| Priority queue (min-heap, built from scratch) | Dijkstra's frontier, and the package dispatch queue |

## Features

**Routing (Rania)**
- Directed graph with a `bidirectional` flag, so two-way and one-way roads are both supported
- Two weights per road, distance and cost, with a mode switch: `Mode.SHORTEST` or `Mode.CHEAPEST`
- Each result reports the path and **both** totals (distance and cost)
- Map loaded from a CSV file, so adding a district means adding a line
- Roads can be removed (road closures), and routes recomputed
- Clear handling of edge cases: unknown location (exception), unreachable location (empty route), start equals destination, negative weights (rejected)

**Packages and interface (Irem)**
- _To be completed by Irem: package queue, priority and tie-breaking rules, menu options._

## Project structure

```
src/
  Mode.java        SHORTEST or CHEAPEST
  Edge.java        one directed road with distance and cost
  Route.java       result of a query: path, total distance, total cost
  Graph.java       adjacency list, addRoad, removeRoad, Dijkstra (shortestPath)
  MinHeap.java     generic min-heap with a Comparator (Irem)
  MapLoader.java   loads the map from map.csv
  Main.java        demo that loads the map and prints sample routes
  Tests.java       self-checking tests
  map.csv          the Istanbul map
```

## How to build and run

Open a terminal in the `src` folder (the program reads `map.csv` from the folder it runs in).

```
javac -encoding UTF-8 *.java
java Main
java Tests
```

On Windows, Turkish letters such as ş, ğ and ı only display correctly in a UTF-8 terminal:

```
chcp 65001
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 Main
```

## Using the routing API

```java
Graph g = MapLoader.load("map.csv");

Route fast  = g.shortestPath("Kağıthane", "Kadıköy", Mode.SHORTEST);
Route cheap = g.shortestPath("Kağıthane", "Kadıköy", Mode.CHEAPEST);

System.out.println(fast);
System.out.println(cheap);
```

`shortestPath` never returns `null`. If there is no route, the returned `Route` is empty (`route.isEmpty()` is `true`). An unknown location name throws `IllegalArgumentException`.

### Example output

```
Kağıthane to Kadıköy
  shortest: Kağıthane -> Mecidiyeköy -> Beşiktaş -> Üsküdar -> Kadıköy  (distance 22.0 km, cost 112.0)
  cheapest: Kağıthane -> Beyoğlu -> Fatih -> Üsküdar -> Kadıköy  (distance 25.0 km, cost 67.0)
```

The two modes give different routes: the shortest route is 3 km shorter but costs 45 more.

## Map file format

`map.csv` has one road per line:

```
from,to,distance,cost,bidirectional
Mecidiyeköy,Şişli,2,5,true
Kağıthane,Beyoğlu,7,20,false
```

- Lines starting with `#` are comments.
- `bidirectional` is optional and defaults to `true`. Use `false` for a one-way road.
- **The distances and costs in the current file are rough placeholders** and should be replaced with real values.

## Tests

`java Tests` runs 17 checks, including:
- shortest and cheapest routes that differ
- unreachable locations, unknown names, one-way roads, road closures, equal-length paths, parallel roads and negative weights
- a comparison against Floyd-Warshall on 200 random graphs, in both modes

## Complexity (V locations, E roads)

- Graph storage: O(V + E) memory; `addRoad` is O(1) on average
- Dijkstra with a min-heap: O((V + E) log V) time, O(V + E) memory
- Array-scan Dijkstra (no heap) would be O(V^2)

## Team

| Person | Part |
|---|---|
| Rania | Graph, Dijkstra, route reconstruction, CSV map loader, routing tests, complexity analysis |
| Irem | MinHeap, package model and dispatch queue, menu interface |