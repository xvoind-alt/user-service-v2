package ru.users_service.v2

import cats.effect.{IO, IOApp}
import com.comcast.ip4s.{host, port}
import org.http4s.ember.server.EmberServerBuilder
import org.http4s.server.Router
import ru.users_service.v2.config.{Db, DbConfig, Migrations}
import ru.users_service.v2.route.UserRoutes
import ru.users_service.v2.service.UserService

object Application extends IOApp.Simple {

  def run: cats.effect.IO[Unit] =
    for {
      config <- DbConfig.load
      migrations <- Migrations.run(config)
      xa = Db.transactor(config)
      service = UserService(xa)
      route = UserRoutes.routes(service)
      _ <- EmberServerBuilder
        .default[IO]
        .withPort(port"8080")
        .withHost(host"localhost")
        .withHttpApp(Router("/" -> route).orNotFound)
        .build
        .useForever
    } yield ()
}