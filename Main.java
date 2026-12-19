import com.sun.net.httpserver.HttpServer;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) throws Exception {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // Route 1: Serve the HTML/CSS/JS Frontend Dashboard
        server.createContext("/", exchange -> {
            byte[] htmlBytes = getDashboardHtml().getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, htmlBytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(htmlBytes);
            }
        });

        // Route 2: JSON API Endpoint powered by NasaFetcher + AsteroidMathPhysics
        server.createContext("/api/asteroids", exchange -> {
            String query = exchange.getRequestURI().getQuery();
            String date = LocalDate.now().toString();
            if (query != null && query.startsWith("date=")) {
                date = query.substring(5).trim();
            }

            String jsonResponse;
            int statusCode = 200;
            try {
                ArrayList<Asteroid> asteroids = NasaFetcher.fetchAsteroids(date);
                jsonResponse = buildJson(date, asteroids);
            } catch (Exception e) {
                statusCode = 500;
                String safeMsg = e.getMessage() == null ? "Unknown error" : e.getMessage().replace("\"", "'");
                jsonResponse = "{\"error\":\"" + safeMsg + "\"}";
            }

            byte[] responseBytes = jsonResponse.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
            exchange.sendResponseHeaders(statusCode, responseBytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(responseBytes);
            }
        });

        server.setExecutor(null);
        server.start();
        System.out.println("=== NASA NEO Orbit Analyzer Web Server Running ===");
        System.out.println("Open in your browser: http://localhost:" + port);
    }

    private static String buildJson(String date, ArrayList<Asteroid> list) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"date\":\"").append(date).append("\",\"asteroids\":[");
        for (int i = 0; i < list.size(); i++) {
            Asteroid a = list.get(i);
            double massKg = AsteroidMathPhysics.calculateMassKg(a);
            double megatons = AsteroidMathPhysics.calculateMegatonsTNT(a);
            double gravForce = AsteroidMathPhysics.calculateGravitationalForce(a);

            sb.append("{")
                    .append("\"name\":\"").append(a.getName().replace("\"", "\\\"")).append("\",")
                    .append("\"diameterMeters\":").append(a.getDiameterMeters()).append(",")
                    .append("\"diameterFeet\":").append(a.getDiameterFeet()).append(",")
                    .append("\"velocityKmPerSec\":").append(a.getVelocityKmPerSec()).append(",")
                    .append("\"speedMph\":").append(a.getSpeedMph()).append(",")
                    .append("\"missDistanceLunar\":").append(a.getMissDistanceLunar()).append(",")
                    .append("\"missDistanceKm\":").append(a.getMissDistanceKm()).append(",")
                    .append("\"hazardous\":").append(a.isHazardous()).append(",")
                    .append("\"massKg\":").append(massKg).append(",")
                    .append("\"megatons\":").append(megatons).append(",")
                    .append("\"gravForce\":").append(gravForce)
                    .append("}");
            if (i < list.size() - 1) sb.append(",");
        }
        sb.append("]}");
        return sb.toString();
    }

    private static String getDashboardHtml() {
        return """
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>NASA NEO Tracker & Orbit Analyzer</title>
  <style>
    * { box-sizing: border-box; font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif; }
    body { background: #0b0f19; color: #e2e8f0; margin: 0; padding: 24px; }
    .container { max-width: 1150px; margin: 0 auto; }
    header { display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 16px; border-bottom: 1px solid #1e293b; padding-bottom: 18px; margin-bottom: 24px; }
    h1 { margin: 0; font-size: 1.5rem; color: #38bdf8; }
    .subtitle { color: #94a3b8; font-size: 0.9rem; margin-top: 4px; }
    .controls { display: flex; gap: 10px; align-items: center; flex-wrap: wrap; }
    input[type="date"], select, button {
      background: #1e293b; color: #f8fafc; border: 1px solid #334155;
      padding: 9px 14px; border-radius: 8px; font-size: 0.9rem; cursor: pointer;
    }
    button { background: #0284c7; border-color: #0284c7; font-weight: 600; }
    button:hover { background: #0369a1; }
    .cards { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 16px; margin-bottom: 24px; }
    .card { background: #111827; border: 1px solid #1e293b; border-radius: 12px; padding: 16px; }
    .card-label { font-size: 0.78rem; text-transform: uppercase; color: #94a3b8; letter-spacing: 0.05em; }
    .card-value { font-size: 1.3rem; font-weight: 700; color: #f8fafc; margin: 6px 0 2px; }
    .card-sub { font-size: 0.85rem; color: #38bdf8; }
    table { width: 100%; border-collapse: collapse; background: #111827; border-radius: 12px; overflow: hidden; border: 1px solid #1e293b; }
    th, td { padding: 12px 14px; text-align: left; border-bottom: 1px solid #1e293b; font-size: 0.9rem; }
    th { background: #1e293b; color: #94a3b8; font-weight: 600; }
    tr:hover { background: #172033; }
    .badge-hazard { background: rgba(239, 68, 68, 0.18); color: #f87171; border: 1px solid #ef4444; padding: 3px 8px; border-radius: 999px; font-size: 0.78rem; font-weight: 600; }
    .badge-safe { background: rgba(34, 197, 94, 0.15); color: #4ade80; border: 1px solid #22c55e; padding: 3px 8px; border-radius: 999px; font-size: 0.78rem; }
    #status { margin-bottom: 14px; color: #94a3b8; font-size: 0.9rem; }
  </style>
</head>
<body>
  <div class="container">
    <header>
      <div>
        <h1>NASA Near-Earth Asteroid (NEO) Orbit Analyzer</h1>
        <div class="subtitle">Java HttpServer Backend &bull; Live NASA NeoWs Telemetry &bull; Kinetic Energy Physics Engine</div>
      </div>
      <div class="controls">
        <input type="date" id="datePicker" />
        <button onclick="loadData()">Fetch Telemetry</button>
        <select id="sortSelect" onchange="renderTable()">
          <option value="distance">Sort: Closest Approach</option>
          <option value="velocity">Sort: Fastest Velocity</option>
          <option value="diameter">Sort: Largest Diameter</option>
          <option value="energy">Sort: Highest Impact Energy</option>
        </select>
        <label style="font-size:0.88rem; display:flex; align-items:center; gap:6px; cursor:pointer;">
          <input type="checkbox" id="hazardOnly" onchange="renderTable()" /> Hazardous Only
        </label>
      </div>
    </header>

    <div id="status">Loading live asteroid data...</div>

    <div class="cards" id="summaryCards"></div>

    <table>
      <thead>
        <tr>
          <th>Asteroid Name</th>
          <th>Miss Distance</th>
          <th>Relative Velocity</th>
          <th>Est. Max Diameter</th>
          <th>Est. Mass (kg)</th>
          <th>Kinetic Energy</th>
          <th>Earth Grav. Pull</th>
          <th>Hazard Status</th>
        </tr>
      </thead>
      <tbody id="tableBody"></tbody>
    </table>
  </div>

  <script>
    let currentAsteroids = [];
    const dateInput = document.getElementById('datePicker');
    dateInput.value = new Date().toISOString().split('T')[0];

    async function loadData() {
      const statusEl = document.getElementById('status');
      statusEl.textContent = `Fetching live NASA telemetry for ${dateInput.value}...`;
      try {
        const res = await fetch(`/api/asteroids?date=${dateInput.value}`);
        const data = await res.json();
        if (data.error) {
          statusEl.textContent = 'Error: ' + data.error;
          return;
        }
        currentAsteroids = data.asteroids;
        statusEl.textContent = `Showing ${currentAsteroids.length} Near-Earth Objects detected on ${data.date}.`;
        renderCards();
        renderTable();
      } catch (err) {
        statusEl.textContent = 'Failed to connect to Java backend: ' + err;
      }
    }

    function renderCards() {
      const cardsEl = document.getElementById('summaryCards');
      if (!currentAsteroids.length) {
        cardsEl.innerHTML = '';
        return;
      }
      const closest = [...currentAsteroids].sort((a, b) => a.missDistanceLunar - b.missDistanceLunar)[0];
      const fastest = [...currentAsteroids].sort((a, b) => b.velocityKmPerSec - a.velocityKmPerSec)[0];
      const largest = [...currentAsteroids].sort((a, b) => b.diameterMeters - a.diameterMeters)[0];
      const highestE = [...currentAsteroids].sort((a, b) => b.megatons - a.megatons)[0];

      cardsEl.innerHTML = `
        <div class="card">
          <div class="card-label">Closest Approach</div>
          <div class="card-value">${closest.name}</div>
          <div class="card-sub">${closest.missDistanceLunar.toFixed(2)} LD (${Math.round(closest.missDistanceKm).toLocaleString()} km)</div>
        </div>
        <div class="card">
          <div class="card-label">Fastest Velocity</div>
          <div class="card-value">${fastest.name}</div>
          <div class="card-sub">${fastest.velocityKmPerSec.toFixed(2)} km/s (${Math.round(fastest.speedMph).toLocaleString()} mph)</div>
        </div>
        <div class="card">
          <div class="card-label">Largest Diameter</div>
          <div class="card-value">${largest.name}</div>
          <div class="card-sub">${largest.diameterMeters.toFixed(1)} m (${largest.diameterFeet.toFixed(0)} ft)</div>
        </div>
        <div class="card">
          <div class="card-label">Highest Impact Energy</div>
          <div class="card-value">${highestE.name}</div>
          <div class="card-sub">${highestE.megatons.toFixed(2)} Megatons TNT</div>
        </div>
      `;
    }

    function renderTable() {
      const sortBy = document.getElementById('sortSelect').value;
      const hazardOnly = document.getElementById('hazardOnly').checked;

      let list = [...currentAsteroids];
      if (hazardOnly) list = list.filter(a => a.hazardous);

      if (sortBy === 'distance') list.sort((a, b) => a.missDistanceLunar - b.missDistanceLunar);
      if (sortBy === 'velocity') list.sort((a, b) => b.velocityKmPerSec - a.velocityKmPerSec);
      if (sortBy === 'diameter') list.sort((a, b) => b.diameterMeters - a.diameterMeters);
      if (sortBy === 'energy') list.sort((a, b) => b.megatons - a.megatons);

      const tbody = document.getElementById('tableBody');
      tbody.innerHTML = list.map(a => `
        <tr>
          <td><strong>${a.name}</strong></td>
          <td>${a.missDistanceLunar.toFixed(2)} LD <span style="color:#64748b">(${Math.round(a.missDistanceKm).toLocaleString()} km)</span></td>
          <td>${a.velocityKmPerSec.toFixed(2)} km/s <span style="color:#64748b">(${Math.round(a.speedMph).toLocaleString()} mph)</span></td>
          <td>${a.diameterMeters.toFixed(1)} m <span style="color:#64748b">(${a.diameterFeet.toFixed(0)} ft)</span></td>
          <td>${a.massKg.toExponential(2)} kg</td>
          <td><strong>${a.megatons.toFixed(2)} MT</strong></td>
          <td>${a.gravForce.toExponential(2)} N</td>
          <td>${a.hazardous ? '<span class="badge-hazard">HAZARDOUS</span>' : '<span class="badge-safe">Safe</span>'}</td>
        </tr>
      `).join('');
    }

    loadData();
  </script>
</body>
</html>
""";
    }
}