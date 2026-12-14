package ru.users_service.v2.service

import cats.effect.IO
import doobie.syntax.connectionio.toConnectionIOOps
import doobie.util.transactor.Transactor
import ru.users_service.v2.model.{CreateUser, User, UserNotFound}
import ru.users_service.v2.repository.UserRepository

import java.util.UUID

class UserService(xa: Transactor[IO]) {

  def getById(id: UUID): IO[User] = UserRepository.findById(id)
    .transact(xa)
    .flatMap(maybeUser => IO.fromOption(maybeUser)(UserNotFound(id)))

  def getAll(limit: Int, offset: Int): IO[List[User]] = UserRepository.findAll(limit, offset)
    .transact(xa)

  def create(user: CreateUser): IO[User] = UserRepository.create(user)
    .transact(xa)
}