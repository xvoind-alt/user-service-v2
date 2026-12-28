package ru.users_service.v2.service

import cats.effect.IO
import ru.users_service.v2.model.{CreateUser, UpdateUser, User}
import ru.users_service.v2.repository.UserRepository

import java.util.UUID

class NotFoundRepository extends UserRepository {
  def findById(id: UUID): IO[Option[User]] = IO.pure(None)

  def findAll(limit: Int, offset: Int): IO[List[User]] = ???

  def create(user: CreateUser): IO[User] = ???

  def delete(id: UUID): IO[Int] = IO.pure(0)

  def softDelete(id: UUID): IO[Int] = IO.pure(0)

  def patch(id: UUID, user: UpdateUser): IO[Option[User]] = IO.pure(None)
}  