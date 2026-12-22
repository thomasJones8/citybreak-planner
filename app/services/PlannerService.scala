package services

import models.*
import javax.inject.Singleton

// Contract for Kacper implementation
trait PlannerService {
  def getPlan(city: String, date: String): Either[String, TripReport]
}

// Temporary mock implementation for local testing
@Singleton
class MockPlannerService extends PlannerService {
  override def getPlan(city: String, date: String): Either[String, TripReport] = {
    Right(
      TripReport(
        city = city,
        weather = WeatherInfo(18.5, "Sunny"),
        events = List(
          EventInfo("ev-1", "Jazz Concert", "Philharmonic", date),
          EventInfo("ev-2", "Photography Exhibition", "National Museum", date)
        )
      )
    )
  }
}