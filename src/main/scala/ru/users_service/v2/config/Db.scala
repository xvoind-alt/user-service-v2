package ru.users_service.v2.config

import cats.effect.IO
import doobie.util.log.{LogEvent, LogHandler}
import doobie.util.transactor.Transactor

object Db {

  private val printSqlLogHandler: LogHandler[IO] = new LogHandler[IO] {
    def run(logEvent: LogEvent): IO[Unit] =
      IO.println(s"[SQL] ${logEvent.sql}")
    
  }
  
  def transactor(config: DbConfig): Transactor[IO] = Transactor.fromDriverManager(
    driver = "org.postgresql.Driver",
    url = config.url,
    user = config.user,
    password = config.password,
    logHandler = Some(printSqlLogHandler)
  )
} 