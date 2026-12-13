package ru.users_service.v2.route

import cats.effect.IO
import org.http4s.*
import org.http4s.dsl.Http4sDsl
import ru.users_service.v2.model.UserNotFound
import ru.users_service.v2.service.UserService
import io.circe.syntax.*
import org.http4s.circe.*
import org.http4s.dsl.impl.*

object UserRoutes {

  object LimitParam extends OptionalQueryParamDecoderMatcher[Int]("limit")

  object OffsetParam extends OptionalQueryParamDecoderMatcher[Int]("offset")

  def routes(userService: UserService): HttpRoutes[IO] = {
    val dsl = new Http4sDsl[IO] {}
    import dsl.*

    HttpRoutes.of[IO] {
      case GET -> Root / "users" / UUIDVar(userId) =>
        userService
          .getById(userId)
          .flatMap(user => Ok(user.asJson))
          .handleErrorWith {
            case _: UserNotFound => NotFound()
            case error => IO.println(s"[ERROR] $error") *> InternalServerError()
          }

      case GET -> Root / "users" :? LimitParam(limit) +& OffsetParam(offset) =>
        userService
        .getAll(limit.getOrElse(50).min(100).max(1), offset.getOrElse(0).max(0))
        .flatMap(user => Ok(user.asJson))
    }
  }
}