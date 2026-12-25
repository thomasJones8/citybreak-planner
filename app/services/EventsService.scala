package services

import models.EventInfo
import scala.concurrent.Future

trait EventsService {
  def getEvents(city: String, date: String): Future[Either[String, List[EventInfo]]]
}
