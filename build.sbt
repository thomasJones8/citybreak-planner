name := "citybreak-planner"
version := "0.1.0"
scalaVersion := "3.3.4"

lazy val root = (project in file(".")).enablePlugins(PlayScala)

libraryDependencies ++= Seq(
  guice,
  ws,
  "org.xerial" % "sqlite-jdbc" % "3.46.1.0",
  "org.scalatest" %% "scalatest-funsuite" % "3.2.19" % Test
)