package services

import models.EventInfo
import play.api.Configuration
import play.api.libs.json.{JsError, JsSuccess}
import play.api.libs.ws.{WSClient, WSResponse}

import java.time.LocalDate
import java.util.concurrent.TimeoutException
import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}
import scala.concurrent.duration.*
import scala.util.Try
import scala.util.control.NonFatal

// One instance of the Ticketmaster service
@Singleton
class TicketmasterService @Inject()(
    client: WSClient,
    configuration: Configuration
)(using executionContext: ExecutionContext) extends EventsService {

  private val eventsUrl = configuration.get[String]("ticketmaster.eventsUrl")
  private val apiKey = configuration.getOptional[String]("ticketmaster.apiKey")
    .map(_.trim)
    .filter(_.nonEmpty)

  override def getEvents(city: String, date: String): Future[Either[String, List[EventInfo]]] = {
    if (city.trim.isEmpty) {
      return Future.successful(Left("City is required."))
    }

    if (Try(LocalDate.parse(date)).isFailure) {
      return Future.successful(Left("Use a valid date in YYYY-MM-DD format."))
    }

    apiKey match {
      case None =>
        Future.successful(Left("Ticketmaster API key is missing."))
      case Some(key) =>
        fetchEvents(city.trim, date, key)
    }
  }

  private def fetchEvents(city: String, date: String, key: String): Future[Either[String, List[EventInfo]]] = {
    // Use the venue's local day so late events stay on the correct date.
    val startOfDay = date + "T00:00:00"
    val endOfDay = date + "T23:59:59"

    // Build the request with the required parameters (based on https://developer.ticketmaster.com/products-and-docs/apis/discovery-api/v2/)
    val request = client.url(eventsUrl)
      .addQueryStringParameters(
        "apikey" -> key,
        "city" -> city,
        "localStartDateTime" -> s"$startOfDay,$endOfDay",
        "sort" -> "date,asc"
      )
      .withRequestTimeout(10.seconds)

    request.get().map(handleResponse).recover {
      case _: TimeoutException => Left("Ticketmaster request timed out.")
      case NonFatal(_) => Left("Could not retrieve events from Ticketmaster.")
    }
  }

  // Matches the response status and handles it accordingly
  private def handleResponse(response: WSResponse): Either[String, List[EventInfo]] = {
    response.status match {
      case 200 => parseEvents(response)
      case 401 | 403 => Left("Ticketmaster denied access. Check the API key.")
      case 429 => Left("Ticketmaster request limit reached. Try again later.")
      case status => Left(s"Ticketmaster returned HTTP $status.")
    }
  }


  // Parses the events from the Ticketmaster API response
  private def parseEvents(response: WSResponse): Either[String, List[EventInfo]] = {
    Try(response.json).toOption match {
      case None => Left("Ticketmaster returned invalid JSON.")
      case Some(json) =>
        TicketmasterParser.parse(json) match {
          case JsSuccess(events, _) => Right(events)
          case JsError(_) => Left("Unexpected Ticketmaster event data.")
        }
    }
  }
}
