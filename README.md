# CityBreak Planner

Full-stack web application for planning weekend trips by combining weather forecasts with local event listings. Built as a 4-person university team project with a Scala backend and a lightweight web frontend.

## How It Works

1. The user enters a target city and weekend dates in the web interface.
2. The frontend sends the search parameters to our Scala REST API.
3. The backend queries external weather and event APIs concurrently using Scala `Future`s.
4. Events are filtered based on the forecast (for example, excluding outdoor events when heavy rain is expected).
5. The API returns a unified JSON response with the weather summary and matching events, which the frontend displays to the user.

## System Components

- **Weather Service:** Fetches and normalizes forecast data from OpenWeatherMap for the requested location and dates, handling API errors and timeouts.
- **Events Service:** Queries the Ticketmaster Discovery API and extracts structured event metadata (dates, venues, categories).
- **Aggregation & Filtering Engine:** Orchestrates concurrent external API calls (`Future`) and applies weather-to-event matching rules.
- **REST API, Storage & Web UI:** Exposes internal HTTP endpoints, persists search history/saved trips, and provides the web interface.

## Planned Tech Stack

- **Backend:** Scala 3 (`sbt`), REST API (e.g., Tapir / Http4s)
- **Concurrency:** Scala `Future` / `ExecutionContext`
- **External APIs:** OpenWeatherMap API (weather), Ticketmaster Discovery API (events)
- **Database:** SQLite or PostgreSQL
- **Frontend:** Lightweight web client (HTML/JS or React)

## Team

@chox7
@matignat
@romateusz
@thomasJones8

## Setup (WIP)

Build and run instructions for both the Scala backend and the web frontend will be added once the base project structure is pushed. External API keys will be configured via environment variables.
