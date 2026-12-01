# Smart Traffic Management System

**Subject:** Introduction to Analysis and Algorithms (IAA)  
**Project type:** Browser-based educational simulation  
**Technologies:** HTML, CSS, JavaScript

## 1. Problem statement
Traffic congestion at road intersections can cause unnecessary waiting. This project demonstrates how basic algorithmic techniques can be used to model traffic-lane priority and shortest routes.

## 2. Objectives
- Simulate a four-way traffic intersection.
- Select a lane based on the largest waiting vehicle queue.
- Demonstrate a shortest-route calculation using Dijkstra's algorithm.
- Display basic time-complexity information.

## 3. Algorithms used

### Greedy lane selection
At each signal round, the simulator selects the lane with the highest vehicle count.

- Time complexity: **O(n)** for `n` lanes.
- Extra space: **O(1)**.

This is a simplified greedy policy for demonstration; it is not a complete real-world traffic-control strategy.

### Dijkstra's shortest path
The road network is represented as a weighted, undirected graph. Dijkstra's algorithm finds a minimum-distance path between the selected locations.

- This implementation uses a simple scan to select the next unvisited vertex.
- Time complexity: **O(V² + E)** for this implementation.
- Space complexity: **O(V + E)** for the graph and supporting structures.

## 4. Features
- Four-way intersection simulation.
- Vehicle counts and signal-state display.
- Greedy lane-priority selection.
- Add-vehicles and reset controls.
- Shortest-route finder for a sample road network.
- Responsive dashboard.

## 5. How to run
1. Download or clone this repository.
2. Open `index.html` in a modern web browser.
3. Use **Run next signal** to simulate the next signal round.
4. Use **Add random vehicles** to change lane queues.
5. Select start and destination locations and click **Find shortest route**.

No server, database, or external package is required.

## 6. Limitations
- All traffic counts and road distances are sample data.
- This is a learning prototype, not a live traffic monitoring system.
- It does not connect to or control real traffic lights.
- The greedy lane policy does not account for pedestrian crossings, emergency-vehicle protocols, or fairness constraints.

## 7. Future scope
- Use real traffic-count data from authorized sources.
- Add emergency-vehicle and pedestrian-crossing rules.
- Compare multiple signal-allocation strategies.
- Add a map interface and more road nodes.

## 8. Conclusion
The project illustrates practical applications of greedy selection, graph representation, Dijkstra's shortest-path algorithm, and complexity analysis in a simplified traffic-management scenario.
