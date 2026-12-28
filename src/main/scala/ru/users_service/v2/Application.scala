package ru.users_service.v2

import cats.effect.{IO, IOApp}
import com.comcast.ip4s.{host, port}
import org.http4s.ember.server.EmberServerBuilder
import org.http4s.server.Router
import org.typelevel.log4cats.slf4j.Slf4jLogger
import ru.users_service.v2.config.{Db, DbConfig, Migrations}
import ru.users_service.v2.repository.DoobieUserRepository
import ru.users_service.v2.route.UserRoutes
import ru.users_service.v2.service.UserService

object Application extends IOApp.Simple {

  def run: cats.effect.IO[Unit] =
    for {
      config <- DbConfig.load
      migrationsCount <- Migrations.run(config)
      xa = Db.transactor(config)
      repository = DoobieUserRepository(xa)
      service = UserService(repository)
      route = UserRoutes.routes(service)
      logger <- Slf4jLogger.create[IO]
      _ <- logger.info(s"Applied $migrationsCount migrations.")
      _ <- EmberServerBuilder
        .default[IO]
        .withPort(port"8080")
        .withHost(host"localhost")
        .withHttpApp(Router("/" -> route).orNotFound)
        .build
        .use(server => logger.info(s"Server: ${server.address} launched.") *> IO.never)
    } yield ()
}