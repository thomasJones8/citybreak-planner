package services

import com.google.inject.ImplementedBy
import models.EventInfo
import scala.concurrent.Future

@ImplementedBy(classOf[TicketmasterService])
trait EventsService {
  def getEvents(city: String, date: String): Future[Either[String, List[EventInfo]]]
}
