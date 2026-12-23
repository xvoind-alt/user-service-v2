package ru.users_service.v2.route

import cats.effect.IO
import doobie.WeakAsync.doobieWeakAsyncForAsync
import org.http4s.*
import org.http4s.dsl.Http4sDsl
import ru.users_service.v2.model.{CreateUser, UpdateUser, UserNotFound}
import ru.users_service.v2.service.UserService
import io.circe.syntax.*
import org.http4s.circe.*
import org.http4s.dsl.impl.*
import org.http4s.circe.CirceEntityCodec.*
import org.log4s.Logger
import org.typelevel.log4cats.slf4j.Slf4jLogger

object UserRoutes {

  object LimitParam extends OptionalQueryParamDecoderMatcher[Int]("limit")

  object OffsetParam extends OptionalQueryParamDecoderMatcher[Int]("offset")

  def routes(userService: UserService): HttpRoutes[IO] = {
    val dsl = new Http4sDsl[IO] {}
    import dsl.*
    val logger = Slf4jLogger.getLogger[IO]

    HttpRoutes.of[IO] {
      case GET -> Root / "users" / UUIDVar(userId) =>
        userService
          .getById(userId)
          .flatMap(user => Ok(user.asJson))
          .handleErrorWith {
            case _: UserNotFound => NotFound()
            case error => logger.error(error)(s"Сбой при получении пользователя $userId") *> InternalServerError()
          }

      case GET -> Root / "users" :? LimitParam(limit) +& OffsetParam(offset) =>
        userService
        .getAll(limit.getOrElse(50).min(100).max(1), offset.getOrElse(0).max(0))
        .flatMap(user => Ok(user.asJson))

      case req @ POST -> Root / "users" =>
        (for
          createUser <- req.as[CreateUser]
          user <- userService.create(createUser)
          response <- Created(user.asJson)
        yield response).handleErrorWith {
          case e: InvalidMessageBodyFailure => BadRequest(e.getCause.getMessage)
          case error => IO.println(s"[ERROR] $error") *> InternalServerError()
        }

      case DELETE -> Root / "users" / UUIDVar(userId) =>
        userService
        .softDelete(userId)
        .flatMap(_ => NoContent())
        .handleErrorWith {
          case _: UserNotFound => NotFound()
          case error => IO.println(s"[ERROR] $error") *> InternalServerError()
        }

      case DELETE -> Root / "users" / "permanent" / UUIDVar(userId) =>
        userService
          .delete(userId)
          .flatMap(_ => NoContent())
          .handleErrorWith {
            case _: UserNotFound => NotFound()
            case error => IO.println(s"[ERROR] $error") *> InternalServerError()
          }

      case req @ PATCH -> Root / "users" / UUIDVar(userId) =>
        (for
          user <- req.as[UpdateUser]
          updateUser <- userService.patch(userId, user)
          response <- Ok(updateUser)
        yield response).handleErrorWith{
            case _: UserNotFound => NotFound()
            case e: InvalidMessageBodyFailure => BadRequest(e.getCause.getMessage)
            case error => IO.println(s"[ERROR] $error") *> InternalServerError()
        }

    }
  }
}