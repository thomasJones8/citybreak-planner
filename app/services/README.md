# Connecting Ticketmaster to the planner

The controller currently uses `MockPlannerService`. To show real events in `GET /api/plan`, connect the planner to [EventsService](EventsService.scala) and let the controller wait asynchronously for the result. The snippets below describe the changes to make.

## 1. Configure the API key

Set `TICKETMASTER_API_KEY` in the IntelliJ run configuration or in the shell that starts Play. Restart Play after setting it. Keep the key on the server and out of Git.

## 2. Fetch events in the planner

In [PlannerService.scala](PlannerService.scala), change the return type of `getPlan` to a `Future`. This example keeps the existing sample weather so you can test Ticketmaster independently. Replace the sample with the forecast when the weather service is ready.

```scala
package services

import javax.inject.Inject
import models.{TripReport, WeatherInfo}
import scala.concurrent.{ExecutionContext, Future}

trait PlannerService {
  def getPlan(city: String, date: String): Future[Either[String, TripReport]]
}

class CityBreakPlanner @Inject()(eventsService: EventsService)(using ExecutionContext)
    extends PlannerService {
  override def getPlan(city: String, date: String): Future[Either[String, TripReport]] = {
    val weather = WeatherInfo(18.5, "Sunny") // Temporary sample
    eventsService.getEvents(city, date).map {
      case Right(events) => Right(TripReport(city, weather, events))
      case Left(error)   => Left(error)
    }
  }
}
```

Guice already connects `EventsService` to `TicketmasterService`. The planner receives parsed `EventInfo` objects. An empty list is a successful search. If you keep `MockPlannerService`, update its return type too and wrap its existing result in `Future.successful(...)`.

## 3. Connect the controller

In [CityBreakController.scala](../controllers/CityBreakController.scala), replace the mock import with `import services.CityBreakPlanner`. Change the constructor parameter to `plannerService: CityBreakPlanner` and add `ec: scala.concurrent.ExecutionContext` after `repo` in the constructor. Replace only the `getPlan` action.

```scala
def getPlan(city: String, date: String): Action[AnyContent] = Action.async {
  repo.logSearch(city, date)
  plannerService.getPlan(city, date).map {
    case Right(report) => Ok(Json.toJson(report))
    case Left(error)   => BadRequest(Json.obj("error" -> error))
  }(ec)
}
```

This keeps the existing error response and search history. The route and JSON models already exist.

## 4. Check the result

Start Play and open `http://localhost:9000/api/plan?city=Warsaw&date=2026-12-30`. Pick a date in `YYYY-MM-DD` format. Check the `events` array in the response. Each event has `id`, `name`, `venue` and `date`. The UI should handle missing `time`, `category`, `ticketUrl`, `imageUrl`, `minPrice` and `currency`.

To test Ticketmaster separately without an API key, run `sbt "testOnly ticketmaster.integration.TicketmasterServiceSpec"` from the project root. This uses a local test server and does not exercise the planner or controller.
