# TrafficFlow Java + MySQL Backend

This backend adds a small REST API to the Smart Traffic Management IAA project.

## Requirements
- JDK 17 or later
- MySQL Server running locally
- Apache Maven
- MySQL Workbench is optional (use it to run/check SQL)

## 1. Create the database
Open MySQL Workbench, connect to your local MySQL server, open `src/main/resources/schema.sql`, and click the lightning-bolt Execute button.

## 2. Configure database login
Set environment variables before running the backend:

**Windows Command Prompt (for the current terminal window):**
```bat
set DB_URL=jdbc:mysql://localhost:3306/traffic_management?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
set DB_USER=root
set DB_PASSWORD=YOUR_MYSQL_PASSWORD
```
Replace `YOUR_MYSQL_PASSWORD` with the password you use for your local MySQL account. Do not upload your real password to GitHub.

## 3. Build and start
Open a terminal in this `backend` folder and run:
```bash
mvn clean package
java -jar target/smart-traffic-backend-1.0.0-jar-with-dependencies.jar
```
The API runs at `http://localhost:8080`.

## 4. Test the API
Open this URL in a browser:
`http://localhost:8080/api/health`
A successful response looks like:
```json
{"status":"ok","database":"connected"}
```

## API endpoints
- `GET /api/health` — checks API and database connection.
- `POST /api/traffic/snapshot` — stores one lane snapshot. JSON example:
```json
{"lane":"North","vehicleCount":12,"signalStatus":"GREEN"}
```
- `GET /api/traffic/history` — returns the latest 100 traffic snapshots.
- `POST /api/routes` — stores a route. JSON example:
```json
{"start":"A","end":"C","path":"A -> B -> C","distanceKm":6}
```
- `GET /api/routes` — returns the latest 100 saved routes.

## Notes
This is a local educational backend, not a production traffic-control service. It stores sample/simulated traffic data only. Keep database credentials private.
