package services

import models.EventInfo
import play.api.libs.json.*

object TicketmasterParser {
  private case class Price(amount: BigDecimal, currency: Option[String])

  // Parses the Ticketmaster API response into a list of EventInfo objects
  def parse(response: JsValue): JsResult[List[EventInfo]] = {
    val events = response \ "_embedded" \ "events"
    // Ticketmaster can omit _embedded when a search has no results.
    val noResults = (response \ "page" \ "totalElements").asOpt[Int].contains(0)
    if (events.toOption.isEmpty && noResults) {
      JsSuccess(Nil)
    } else {
      events.validate[List[JsValue]].flatMap(parseEvents)
    }
  }

  private def parseEvents(events: List[JsValue]): JsResult[List[EventInfo]] = {
    val validEvents = events.flatMap(parseEvent)

    // A non-empty response with no usable events indicates invalid data.
    if (events.nonEmpty && validEvents.isEmpty) {
      JsError("No valid events in Ticketmaster response.")
    } else {
      JsSuccess(validEvents)
    }
  }

  private def parseEvent(event: JsValue): Option[EventInfo] = {
    val start = event \ "dates" \ "start"

    // Skip the event if any required field is missing.
    for {
      id <- (event \ "id").asOpt[String]
      name <- (event \ "name").asOpt[String]
      venue <- (event \ "_embedded" \ "venues" \ 0 \ "name").asOpt[String]
      date <- (start \ "localDate").asOpt[String]
    } yield {
      val price = lowestPrice(event)
      EventInfo(
        id = id,
        name = name,
        venue = venue,
        date = date,
        time = nonBlank(start \ "localTime"),
        category = nonBlank(event \ "classifications" \ 0 \ "segment" \ "name"),
        ticketUrl = nonBlank(event \ "url"),
        imageUrl = firstImageUrl(event),
        minPrice = price.map(_.amount),
        currency = price.flatMap(_.currency)
      )
    }
  }

  private def nonBlank(field: JsLookupResult): Option[String] =
    field.asOpt[String].map(_.trim).filter(_.nonEmpty)

  private def firstImageUrl(event: JsValue): Option[String] = {
    val images = (event \ "images").asOpt[List[JsValue]].getOrElse(Nil)
    val urls = images.flatMap(image => nonBlank(image \ "url"))
    urls.headOption
  }

  private def lowestPrice(event: JsValue): Option[Price] = {
    val ranges = (event \ "priceRanges").asOpt[List[JsValue]].getOrElse(Nil)
    val prices = ranges.flatMap { range =>
      val minimum = (range \ "min").asOpt[BigDecimal]
      val currency = nonBlank(range \ "currency")
      minimum.filter(_ >= 0).map(amount => Price(amount, currency))
    }

    // Only compare amounts in the same currency as the first valid price.
    prices.headOption.flatMap { first =>
      val sameCurrency = prices.filter(price => price.currency == first.currency)
      sameCurrency.minByOption(_.amount)
    }
  }
}
