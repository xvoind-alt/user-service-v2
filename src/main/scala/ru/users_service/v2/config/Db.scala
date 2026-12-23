package ru.users_service.v2.config

import cats.effect.IO
import doobie.util.log.{LogEvent, LogHandler}
import doobie.util.transactor.Transactor
import org.typelevel.log4cats.slf4j.Slf4jLogger
import doobie.util.log.{Success, ExecFailure, ProcessingFailure}

object Db {

  val logger = Slf4jLogger.getLogger[IO]

  private val printSqlLogHandler: LogHandler[IO] = new LogHandler[IO] {
    def run(logEvent: LogEvent): IO[Unit] =
      logEvent match
        case e: Success           => logger.debug(s"[SQL] ${e.sql}")
        case e: ExecFailure       => logger.warn(s"Query failed during execution: ${e.sql}")
        case e: ProcessingFailure => logger.warn(s"Query failed during result processing: ${e.sql}")
  }

  def transactor(config: DbConfig): Transactor[IO] = Transactor.fromDriverManager(
    driver = "org.postgresql.Driver",
    url = config.url,
    user = config.user,
    password = config.password,
    logHandler = Some(printSqlLogHandler)
  )
} 