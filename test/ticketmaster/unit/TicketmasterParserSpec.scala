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
}
