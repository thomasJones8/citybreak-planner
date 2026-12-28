package ticketmaster.unit

import models.EventInfo
import org.scalatest.funsuite.AnyFunSuite
import play.api.libs.json.{JsSuccess, Json}
import services.TicketmasterParser

class TicketmasterParserSpec extends AnyFunSuite {

  private def event(id: String, name: String) = Json.obj(
    "id" -> id,
    "name" -> name,
    "_embedded" -> Json.obj("venues" -> Json.arr(Json.obj("name" -> "Arena"))),
    "dates" -> Json.obj("start" -> Json.obj("localDate" -> "2026-12-30"))
  )

  test("reads all events in the order returned by Ticketmaster") {
    val events = Json.arr(event("1", "Jazz"), event("2", "Rock"))
    val response = Json.obj("_embedded" -> Json.obj("events" -> events))

    val expected = List(
      EventInfo("1", "Jazz", "Arena", "2026-12-30"),
      EventInfo("2", "Rock", "Arena", "2026-12-30")
    )

    assert(TicketmasterParser.parse(response) == JsSuccess(expected))
  }

  test("skips incomplete events and preserves the order of valid events") {
    val missingVenue = event("2", "Rock") - "_embedded"
    val events = Json.arr(event("1", "Jazz"), missingVenue, event("3", "Folk"))
    val response = Json.obj("_embedded" -> Json.obj("events" -> events))

    val expected = List(
      EventInfo("1", "Jazz", "Arena", "2026-12-30"),
      EventInfo("3", "Folk", "Arena", "2026-12-30")
    )
    assert(TicketmasterParser.parse(response) == JsSuccess(expected))
  }

  test("rejects a list when every event is incomplete") {
    val events = Json.arr(event("1", "Jazz") - "name", event("2", "Rock") - "dates")
    val response = Json.obj("_embedded" -> Json.obj("events" -> events))
    assert(TicketmasterParser.parse(response).isError)
  }

  test("returns an empty list for an empty events array") {
    val response = Json.obj("_embedded" -> Json.obj("events" -> Json.arr()))
    assert(TicketmasterParser.parse(response) == JsSuccess(Nil))
  }

  test("rejects events when the field is not an array") {
    val response = Json.obj("_embedded" -> Json.obj("events" -> "invalid"))
    assert(TicketmasterParser.parse(response).isError)
  }

  test("returns an empty list when Ticketmaster reports zero results") {
    val response = Json.obj("page" -> Json.obj("totalElements" -> 0))
    assert(TicketmasterParser.parse(response) == JsSuccess(Nil))
  }

  test("rejects a missing events list when results were expected") {
    val response = Json.obj("page" -> Json.obj("totalElements" -> 1))
    assert(TicketmasterParser.parse(response).isError)
  }

  test("rejects an event without a venue") {
    val incompleteEvent = event("1", "Jazz") - "_embedded"
    val response = Json.obj("_embedded" -> Json.obj("events" -> Json.arr(incompleteEvent)))
    assert(TicketmasterParser.parse(response).isError)
  }

  test("reads optional details and the lowest ticket price in the first currency") {
    val detailed = event("1", "Jazz").deepMerge(Json.obj(
      "dates" -> Json.obj("start" -> Json.obj("localTime" -> "19:30:00")),
      "classifications" -> Json.arr(Json.obj("segment" -> Json.obj("name" -> "Music"))),
      "url" -> "https://example.org/tickets",
      "images" -> Json.arr(Json.obj("url" -> " "), Json.obj("url" -> "https://example.org/photo.jpg")),
      "priceRanges" -> Json.arr(
        Json.obj("min" -> 100, "currency" -> "PLN"),
        Json.obj("min" -> 15, "currency" -> "EUR"),
        Json.obj("min" -> 49.99, "currency" -> "PLN")
      )
    ))
    val response = Json.obj("_embedded" -> Json.obj("events" -> Json.arr(detailed)))
    val expected = EventInfo("1", "Jazz", "Arena", "2026-12-30",
      Some("19:30:00"), Some("Music"), Some("https://example.org/tickets"),
      Some("https://example.org/photo.jpg"), Some(BigDecimal("49.99")), Some("PLN"))
    assert(TicketmasterParser.parse(response) == JsSuccess(List(expected)))
  }

  test("keeps an event with malformed optional fields") {
    val partial = event("1", "Jazz") ++ Json.obj(
      "url" -> false, "images" -> "invalid", "classifications" -> Json.arr(),
      "priceRanges" -> Json.arr(Json.obj("min" -> "unknown"), Json.obj("min" -> -1))
    )
    val response = Json.obj("_embedded" -> Json.obj("events" -> Json.arr(partial)))
    assert(TicketmasterParser.parse(response) ==
      JsSuccess(List(EventInfo("1", "Jazz", "Arena", "2026-12-30"))))
  }
}
