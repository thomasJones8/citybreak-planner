ThisBuild / version := "0.1.0-SNAPSHOT"
ThisBuild / scalaVersion := "3.3.9"

lazy val root = (project in file("."))
  .settings(
    name := "citybreak-planner",
    libraryDependencies ++= Seq(
      "com.lihaoyi" %% "upickle" % "4.4.3",
      "org.scalameta" %% "munit" % "1.3.6" % Test
    )
  )
