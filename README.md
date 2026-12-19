# NASA Near-Earth Asteroid (NEO) Orbit Analyzer

A zero-dependency full-stack Java web application that fetches live telemetry from NASA's Near-Earth Object Web Service (NeoWs) API, computes orbital physics and impact metrics, and serves an interactive real-time dashboard using Java's built-in `HttpServer`.

## Features

* **Live NASA NeoWs Telemetry:** Queries NASA's REST API (`api.nasa.gov/neo/rest/v1/feed`) for any selected date using Java's standard `java.net.http.HttpClient`.
* **Orbital & Impact Physics Engine:** Calculates estimated asteroid mass, kinetic energy, equivalent TNT yield in megatons, and Earth's gravitational pull at closest approach.
* **Zero External Dependencies:** Built 100% with standard Java SE APIs (`com.sun.net.httpserver.HttpServer`, `java.net.http`, and custom JSON serialization/parsing)—no Maven, Gradle, or third-party libraries required.
* **Interactive Web Dashboard:**
  * Summary highlight cards for **Closest Approach**, **Fastest Velocity**, **Largest Diameter**, and **Highest Impact Energy**.
  * Dynamic sorting by miss distance, velocity, diameter, or impact energy.
  * One-click filtering to isolate **Potentially Hazardous Asteroids (PHAs)**.

## Physics Calculations

Using an assumed average rocky asteroid density of $\rho = 3,000\text{ kg/m}^3$ and spherical volume approximation ($r = d / 2$), `AsteroidMathPhysics` computes:

* **Estimated Mass ($\text{kg}$):**

  $$
  m = \frac{4}{3}\pi r^3 \cdot \rho
  $$
* **Kinetic Energy ($\text{J}$) & TNT Equivalent ($\text{Megatons}$):**

  $$
  KE = \frac{1}{2}mv^2, \qquad E_{\text{MT}} = \frac{KE}{4.184 \times 10^{15}}
  $$
* **Gravitational Force at Closest Approach ($\text{N}$):**

  $$
  F_g = \frac{G \cdot M_{\text{Earth}} \cdot m}{d^2}
  $$

## Project Structure

```text
├── Main.java                 # Embedded HttpServer, REST API (/api/asteroids), and frontend dashboard HTML/CSS/JS
├── NasaFetcher.java          # HTTP client and lightweight JSON parser for NASA's NeoWs API
├── Asteroid.java             # Data model with metric/imperial unit conversions (m/ft, km/s to mph, LD to km)
├── AsteroidMathPhysics.java  # Static physics engine for mass, kinetic energy, TNT yield, and gravitational force
└── README.md                 # Project documentation
```

## Quickstart

### Prerequisites

* **Java Development Kit (JDK) 17 or higher** (uses Java text blocks and `java.net.http.HttpClient`).

### Compile & Run

1. Clone the repository and navigate into the project directory:

   ```bash
   git clone https://github.com/dhruvmadhav/NASA-Near-Earth-Asteroid-Orbit-Analyzer.git
   cd NASA-Near-Earth-Asteroid-Orbit-Analyzer
   ```
2. Compile all Java source files:

   ```bash
   javac *.java
   ```
3. Start the local server:

   ```bash
   java Main
   ```
4. Open your browser and go to:

   ```text
   http://localhost:8080
   ```

## API Endpoint

* `GET /api/asteroids?date=YYYY-MM-DD` — Fetches and returns processed asteroid telemetry and physics metrics as JSON for the specified date (defaults to today's date if omitted).

> **Security Tip:** Before making your repository public, consider moving your `API_KEY` in `NasaFetcher.java` to an environment variable (e.g., `System.getenv("NASA_API_KEY")`) or replacing it with NASA's public `DEMO_KEY` so your personal API key isn't exposed on GitHub.
