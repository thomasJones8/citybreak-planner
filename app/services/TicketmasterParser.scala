package services

import models.EventInfo
import play.api.libs.functional.syntax.*
import play.api.libs.json.*

object TicketmasterParser {
  private val eventReads: Reads[EventInfo] = (
    (__ \ "id").read[String] and
    (__ \ "name").read[String] and
    (__ \ "_embedded" \ "venues" \ 0 \ "name").read[String] and
    (__ \ "dates" \ "start" \ "localDate").read[String]
  )(EventInfo.apply)

  // Parses the Ticketmaster API response into a list of EventInfo objects
  def parse(response: JsValue): JsResult[List[EventInfo]] = {
    val events = response \ "_embedded" \ "events"
    // Ticketmaster can omit _embedded when a search has no results.
    if (events.toOption.isEmpty &&
        (response \ "page" \ "totalElements").asOpt[Int].contains(0))
      JsSuccess(Nil)
    else
      events.validate[List[EventInfo]](Reads.list(eventReads))
  }
}
