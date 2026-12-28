package models

import play.api.libs.json.{Json, OFormat}

case class WeatherInfo(temp: Double, description: String)
object WeatherInfo {
  given OFormat[WeatherInfo] = Json.format[WeatherInfo]
}

case class EventInfo(
  id: String,
  name: String,
  venue: String,
  date: String,
  time: Option[String] = None,
  category: Option[String] = None,
  ticketUrl: Option[String] = None,
  imageUrl: Option[String] = None,
  minPrice: Option[BigDecimal] = None,
  currency: Option[String] = None
)
object EventInfo {
  given OFormat[EventInfo] = Json.format[EventInfo]
}

case class TripReport(city: String, weather: WeatherInfo, events: List[EventInfo])
object TripReport {
  given OFormat[TripReport] = Json.format[TripReport]
}

case class SaveEventRequest(eventId: String, name: String, city: String, date: String)
object SaveEventRequest {
  given OFormat[SaveEventRequest] = Json.format[SaveEventRequest]
}

case class SearchHistoryEntry(id: Int, city: String, targetDate: String, searchedAt: String)
object SearchHistoryEntry {
  given OFormat[SearchHistoryEntry] = Json.format[SearchHistoryEntry]
}