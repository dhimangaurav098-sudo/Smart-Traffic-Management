const lanes = { North: 12, South: 8, East: 15, West: 7 };
let activeLane = "North";
let seconds = 20;
let timerHandle;

const $ = (id) => document.getElementById(id);
const laneNames = Object.keys(lanes);

function render() {
  const total = laneNames.reduce((sum, lane) => sum + lanes[lane], 0);
  $("totalVehicles").textContent = total;
  $("activeLane").textContent = activeLane;
  $("waitingLanes").textContent = laneNames.filter(l => l !== activeLane && lanes[l] > 0).length;
  $("timer").textContent = seconds;
  laneNames.forEach(lane => {
    $("count" + lane).textContent = `${lanes[lane]} vehicles`;
    const signal = $("signal" + lane);
    signal.className = "signal " + (lane === activeLane ? "active" : "waiting");
    const count = Math.min(5, Math.max(1, Math.ceil(lanes[lane] / 4)));
    const emojis = ["🚗", "🚙", "🚕", "🚐", "🚗"];
    $("cars" + lane).textContent = emojis.slice(0, count).join(" ");
  });
  const max = Math.max(1, ...Object.values(lanes));
  $("laneList").innerHTML = laneNames
    .slice().sort((a,b) => lanes[b] - lanes[a])
    .map(lane => `<div class="lane-row"><strong>${lane}</strong><div class="bar-track"><div class="bar-fill" style="width:${(lanes[lane]/max)*100}%"></div></div><span class="number">${lanes[lane]}</span></div>`)
    .join("");
}

function chooseNextLane() {
  // Greedy strategy: select the lane with the maximum number of waiting vehicles.
  return laneNames.reduce((best, lane) => lanes[lane] > lanes[best] ? lane : best, laneNames[0]);
}

function nextSignal() {
  activeLane = chooseNextLane();
  // Simple simulation: vehicles pass through the active lane.
  lanes[activeLane] = Math.max(0, lanes[activeLane] - Math.min(4, lanes[activeLane]));
  seconds = 20;
  render();
}

$("nextBtn").addEventListener("click", nextSignal);
$("addBtn").addEventListener("click", () => {
  laneNames.forEach(lane => lanes[lane] += Math.floor(Math.random() * 4) + 1);
  render();
});
$("resetBtn").addEventListener("click", () => {
  Object.assign(lanes, {North:12, South:8, East:15, West:7});
  activeLane = "North"; seconds = 20; render();
});

// A small weighted, undirected road graph for Dijkstra's shortest path demonstration.
const graph = {
  A: {B:4, C:7, D:9},
  B: {A:4, C:2, E:6},
  C: {A:7, B:2, D:3, E:5},
  D: {A:9, C:3, E:2},
  E: {B:6, C:5, D:2}
};
const places = {A:"College", B:"Market", C:"Hospital", D:"Bus Stand", E:"Railway Station"};

function dijkstra(start, end) {
  const dist = {A:Infinity, B:Infinity, C:Infinity, D:Infinity, E:Infinity};
  const previous = {};
  const unvisited = new Set(Object.keys(graph));
  dist[start] = 0;
  while (unvisited.size) {
    let current = null;
    for (const node of unvisited) {
      if (current === null || dist[node] < dist[current]) current = node;
    }
    if (current === null || dist[current] === Infinity) break;
    if (current === end) break;
    unvisited.delete(current);
    for (const [neighbor, weight] of Object.entries(graph[current])) {
      if (!unvisited.has(neighbor)) continue;
      const candidate = dist[current] + weight;
      if (candidate < dist[neighbor]) {
        dist[neighbor] = candidate;
        previous[neighbor] = current;
      }
    }
  }
  if (start !== end && dist[end] === Infinity) return null;
  const path = [];
  let node = end;
  while (node) {
    path.unshift(node);
    if (node === start) break;
    node = previous[node];
  }
  return {path, distance:dist[end]};
}

$("findRouteBtn").addEventListener("click", () => {
  const start = $("routeStart").value;
  const end = $("routeEnd").value;
  const result = dijkstra(start, end);
  if (!result) {
    $("routeResult").textContent = "No route found.";
    return;
  }
  const route = result.path.map(n => `${n} (${places[n]})`).join(" → ");
  $("routeResult").innerHTML = `<strong>Shortest route:</strong><br>${route}<br><strong>Total distance:</strong> ${result.distance} km (sample network)`;
});

timerHandle = setInterval(() => {
  seconds -= 1;
  if (seconds <= 0) nextSignal();
  else $("timer").textContent = seconds;
}, 1000);

render();
