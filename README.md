# CityBreak Planner

Full-stack web application for planning weekend trips by combining weather forecasts with local event listings. Built as a 4-person university team project with a Scala (Play Framework) backend and a lightweight web frontend.

## How It Works

1. The user enters a target city and date in the web interface.
2. The frontend sends the search parameters to the Play Framework REST API.
3. The backend logs the search in SQLite and calls the planner service to fetch weather and event data.
4. Events are filtered based on the weather forecast (for example, excluding outdoor events when heavy rain is expected).
5. The API returns a unified JSON response with the weather summary and matching events, which the frontend displays to the user.

## System Components

- **Weather Service:** Fetches and normalizes forecast data from OpenWeatherMap for the requested location and dates, handling API errors and timeouts.
- **Events Service:** Queries the Ticketmaster Discovery API and extracts structured event metadata (dates, venues, categories).
- **Aggregation & Filtering Engine (`PlannerService`):** Orchestrates external API calls and applies weather-to-event matching rules. *(Currently mocked via `MockPlannerService` for local development and testing.)*
- **REST API, Storage & Web UI:** Exposes HTTP endpoints via Play Framework (`CityBreakController`), persists search history and saved favorite events in SQLite (`EventRepository`), and provides the web interface.

## Tech Stack

- **Backend:** Scala 3 (`3.3.4`), Play Framework `3.0.5`, `sbt` `1.10.2`
- **Database:** SQLite (`sqlite-jdbc`, auto-initialized local `citybreak.db` file)
- **JSON Serialization:** Play JSON (`play.api.libs.json`)
- **External APIs (planned integration):** OpenWeatherMap API (weather), Ticketmaster Discovery API (events)
- **Frontend:** Lightweight web client (HTML/JS or React)

## Current Progress (Backend Setup)

- [x] Play Framework 3.0 + Scala 3 project structure (`app/`, `conf/`, `project/`, `build.sbt`)
- [x] CORS enabled and CSRF disabled in `conf/application.conf` for REST API access
- [x] JSON data models (`WeatherInfo`, `EventInfo`, `TripReport`, `SaveEventRequest`, `SearchHistoryEntry`)
- [x] SQLite persistence layer (`saved_events` and `search_history` tables auto-created on startup)
- [x] `PlannerService` interface and `MockPlannerService` for testing without external API keys
- [x] `CityBreakController` exposing all core REST endpoints
- [ ] Integration of real OpenWeatherMap & Ticketmaster services
- [ ] Frontend web interface

## API Endpoints

Base URL: `http://localhost:9000`

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/plan?city={city}&date={YYYY-MM-DD}` | Logs the search in SQLite and returns weather & events JSON |
| `POST` | `/api/favorites` | Saves an event to favorites |
| `GET` | `/api/favorites` | Lists all saved favorite events |
| `DELETE` | `/api/favorites/:id` | Removes a saved event by `eventId` |
| `GET` | `/api/history` | Returns the latest search history entries (default limit: 20) |

### Example Usage

**Get trip plan:**
```text
GET http://localhost:9000/api/plan?city=Warsaw&date=2026-12-20
```

**Save a favorite event (`POST /api/favorites`):**
```json
{
  "eventId": "ev-1",
  "name": "Jazz Concert",
  "city": "Warsaw",
  "date": "2026-12-20"
}
```

## Setup & Running Locally

### Prerequisites
- IntelliJ IDEA (with the **Scala** plugin)
- Java 11, 17, or 21 *(recommended by Play Framework 3.0)*

### Run Instructions
1. Clone the repository and open `build.sbt` in IntelliJ IDEA (**Open as Project**).
2. Wait for `sbt` to download dependencies and index the project (or click **Reload All sbt Projects** in the `sbt` tool window).
3. Open the **sbt shell** tool window at the bottom of IntelliJ and run:
   ```text
   run
   ```
4. The server will start at `http://localhost:9000` with auto-reloading enabled.
5. Test it in your browser: `http://localhost:9000/api/plan?city=Warsaw&date=2026-12-20`

*(To stop the server, press `Enter` inside the sbt shell. If you ever run into compilation issues after pulling changes, run `clean` followed by `run` in the sbt shell.)*

## Team

- **Antoni** ([@thomasJones8](https://github.com/thomasJones8)) - *TBA*
- **Mateusz** ([@romateusz](https://github.com/romateusz)) - REST API & Database (Play Framework, SQLite)
- **Mateusz** (*TBA*) - *TBA*
- **Kacper** ([@chox7](https://github.com/chox7)) - *TBA*
