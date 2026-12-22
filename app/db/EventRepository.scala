package db

import models.{SaveEventRequest, SearchHistoryEntry}
import java.sql.DriverManager
import javax.inject.Singleton
import scala.collection.mutable.ListBuffer

@Singleton
class EventRepository {
  private val dbUrl = "jdbc:sqlite:citybreak.db"

  init()

  private def init(): Unit = {
    val conn = DriverManager.getConnection(dbUrl)
    try {
      val stmt = conn.createStatement()
      stmt.execute(
        """CREATE TABLE IF NOT EXISTS saved_events (
          |  id TEXT PRIMARY KEY,
          |  name TEXT NOT NULL,
          |  city TEXT NOT NULL,
          |  event_date TEXT NOT NULL
          |)""".stripMargin
      )
      stmt.execute(
        """CREATE TABLE IF NOT EXISTS search_history (
          |  id INTEGER PRIMARY KEY AUTOINCREMENT,
          |  city TEXT NOT NULL,
          |  target_date TEXT NOT NULL,
          |  searched_at TEXT NOT NULL DEFAULT (datetime('now'))
          |)""".stripMargin
      )
      stmt.close()
    } finally {
      conn.close()
    }
  }

  def saveEvent(req: SaveEventRequest): Unit = {
    val conn = DriverManager.getConnection(dbUrl)
    try {
      val sql = "INSERT OR REPLACE INTO saved_events (id, name, city, event_date) VALUES (?, ?, ?, ?)"
      val pstmt = conn.prepareStatement(sql)
      pstmt.setString(1, req.eventId)
      pstmt.setString(2, req.name)
      pstmt.setString(3, req.city)
      pstmt.setString(4, req.date)
      pstmt.executeUpdate()
      pstmt.close()
    } finally {
      conn.close()
    }
  }

  def getAllEvents(): List[SaveEventRequest] = {
    val conn = DriverManager.getConnection(dbUrl)
    try {
      val stmt = conn.createStatement()
      val rs = stmt.executeQuery("SELECT id, name, city, event_date FROM saved_events")
      val results = ListBuffer[SaveEventRequest]()
      while (rs.next()) {
        results += SaveEventRequest(
          eventId = rs.getString("id"),
          name = rs.getString("name"),
          city = rs.getString("city"),
          date = rs.getString("event_date")
        )
      }
      rs.close()
      stmt.close()
      results.toList
    } finally {
      conn.close()
    }
  }

  def deleteEvent(eventId: String): Boolean = {
    val conn = DriverManager.getConnection(dbUrl)
    try {
      val sql = "DELETE FROM saved_events WHERE id = ?"
      val pstmt = conn.prepareStatement(sql)
      pstmt.setString(1, eventId)
      val affectedRows = pstmt.executeUpdate()
      pstmt.close()
      affectedRows > 0
    } finally {
      conn.close()
    }
  }

  def logSearch(city: String, targetDate: String): Unit = {
    val conn = DriverManager.getConnection(dbUrl)
    try {
      val sql = "INSERT INTO search_history (city, target_date) VALUES (?, ?)"
      val pstmt = conn.prepareStatement(sql)
      pstmt.setString(1, city)
      pstmt.setString(2, targetDate)
      pstmt.executeUpdate()
      pstmt.close()
    } finally {
      conn.close()
    }
  }

  def getSearchHistory(limit: Int = 20): List[SearchHistoryEntry] = {
    val conn = DriverManager.getConnection(dbUrl)
    try {
      val sql = "SELECT id, city, target_date, searched_at FROM search_history ORDER BY id DESC LIMIT ?"
      val pstmt = conn.prepareStatement(sql)
      pstmt.setInt(1, limit)
      val rs = pstmt.executeQuery()
      val results = ListBuffer[SearchHistoryEntry]()
      while (rs.next()) {
        results += SearchHistoryEntry(
          id = rs.getInt("id"),
          city = rs.getString("city"),
          targetDate = rs.getString("target_date"),
          searchedAt = rs.getString("searched_at")
        )
      }
      rs.close()
      pstmt.close()
      results.toList
    } finally {
      conn.close()
    }
  }
}