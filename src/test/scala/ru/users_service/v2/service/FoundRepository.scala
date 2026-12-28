package ru.users_service.v2.service

import cats.effect.IO
import ru.users_service.v2.model.Gender.male
import ru.users_service.v2.model.{CreateUser, UpdateUser, User}
import ru.users_service.v2.repository.UserRepository

import java.util.UUID

class FoundRepository(user: User) extends UserRepository {
  def findById(id: UUID): IO[Option[User]] = IO.pure(Some(user))

  def findAll(limit: Int, offset: Int): IO[List[User]] = ???

  def create(user: CreateUser): IO[User] = ???

  def delete(id: UUID): IO[Int] = IO.pure(1)

  def softDelete(id: UUID): IO[Int] = IO.pure(1)

  def patch(id: UUID, updateUser: UpdateUser): IO[Option[User]] = IO.pure(Some(user))
}
