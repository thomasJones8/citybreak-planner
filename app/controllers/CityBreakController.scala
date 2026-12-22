package controllers

import db.EventRepository
import models.*
import services.MockPlannerService

import javax.inject.*
import play.api.libs.json.*
import play.api.mvc.*

@Singleton
class CityBreakController @Inject()(
                                     val controllerComponents: ControllerComponents,
                                     plannerService: MockPlannerService, // Replace with Kacper implementation later
                                     repo: EventRepository
                                   ) extends BaseController {

  // GET /api/plan?city=Warsaw&date=2026-12-20
  def getPlan(city: String, date: String): Action[AnyContent] = Action {
    repo.logSearch(city, date)
    plannerService.getPlan(city, date) match {
      case Right(report) => Ok(Json.toJson(report))
      case Left(error)   => BadRequest(Json.obj("error" -> error))
    }
  }

  // POST /api/favorites
  def saveFavorite(): Action[JsValue] = Action(parse.json) { request =>
    request.body.validate[SaveEventRequest] match {
      case JsSuccess(saveReq, _) =>
        repo.saveEvent(saveReq)
        Created(Json.obj("message" -> "Event saved"))
      case JsError(_) =>
        BadRequest(Json.obj("error" -> "Invalid JSON"))
    }
  }

  // GET /api/favorites
  def listFavorites(): Action[AnyContent] = Action {
    val events = repo.getAllEvents()
    Ok(Json.toJson(events))
  }

  // DELETE /api/favorites/:id
  def deleteFavorite(id: String): Action[AnyContent] = Action {
    if (repo.deleteEvent(id)) {
      Ok(Json.obj("message" -> s"Deleted event $id"))
    } else {
      NotFound(Json.obj("error" -> s"Event with id $id not found"))
    }
  }

  // GET /api/history
  def getHistory(): Action[AnyContent] = Action {
    val history = repo.getSearchHistory()
    Ok(Json.toJson(history))
  }
}