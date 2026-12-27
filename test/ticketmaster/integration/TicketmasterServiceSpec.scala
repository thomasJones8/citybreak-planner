package ticketmaster.integration

import com.sun.net.httpserver.HttpServer
import models.EventInfo
import org.scalatest.funsuite.AnyFunSuite
import play.api.inject.guice.GuiceApplicationBuilder
import services.{EventsService, TicketmasterService}

import java.net.{InetSocketAddress, URLDecoder}
import java.nio.charset.StandardCharsets.UTF_8
import scala.concurrent.Await
import scala.concurrent.duration.*

class TicketmasterServiceSpec extends AnyFunSuite {

  // Each test gets a fresh local server on a free port and a fake API key.
  private def withTicketmaster(status: Int, body: String, key: String = "test-key")(
      check: EventsService => Unit
  ): Unit = {
    val server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0)
    server.createContext("/events.json", exchange => {
      val query = URLDecoder.decode(exchange.getRequestURI.getRawQuery, UTF_8)
      val parameters = query.split("&").toSet
      val expected = Set(
        "apikey=test-key",
        "city=Łódź",
        "localStartDateTime=2026-12-30T00:00:00,2026-12-30T23:59:59",
        "sort=date,asc"
      )
      val validRequest = exchange.getRequestMethod == "GET" && parameters == expected
      val bytes = body.getBytes(UTF_8)
      exchange.getResponseHeaders.add("Content-Type", "application/json")
      exchange.sendResponseHeaders(if (validRequest) status else 400, bytes.length)
      try exchange.getResponseBody.write(bytes)
      finally exchange.close()
    })
    server.start()

    try {
      val app = new GuiceApplicationBuilder()
        .configure(
          "ticketmaster.eventsUrl" -> s"http://127.0.0.1:${server.getAddress.getPort}/events.json",
          "ticketmaster.apiKey" -> key
        )
        .build()

      try check(app.injector.instanceOf[EventsService])
      finally Await.result(app.stop(), 10.seconds)
    } finally server.stop(0)
  }

  private def search(service: EventsService) = {
    Await.result(service.getEvents(" Łódź ", "2026-12-30"), 12.seconds)
  }

  test("Guice provides TicketmasterService and Play WS sends a valid search") {
    val body = """
      {"_embedded":{"events":[{
        "id":"1","name":"Jazz",
        "_embedded":{"venues":[{"name":"Arena"}]},
        "dates":{"start":{"localDate":"2026-12-30"}}
      }]}}
    """
    withTicketmaster(200, body) { service =>
      assert(service.isInstanceOf[TicketmasterService])
      assert(search(service) == Right(List(EventInfo("1", "Jazz", "Arena", "2026-12-30"))))
    }
  }

  test("reports a missing API key") {
    withTicketmaster(200, "{}", key = "") { service =>
      assert(search(service) == Left("Ticketmaster API key is missing."))
    }
  }

  test("reports invalid JSON") {
    withTicketmaster(200, "invalid") { service =>
      assert(search(service) == Left("Ticketmaster returned invalid JSON."))
    }
  }

  test("reports denied access") {
    withTicketmaster(401, "{}") { service =>
      assert(search(service) == Left("Ticketmaster denied access. Check the API key."))
    }
  }

  test("reports the request limit") {
    withTicketmaster(429, "{}") { service =>
      assert(search(service) == Left("Ticketmaster request limit reached. Try again later."))
    }
  }
}
