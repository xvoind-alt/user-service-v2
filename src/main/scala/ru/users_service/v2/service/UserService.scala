package ru.users_service.v2.service

import cats.effect.IO
import doobie.syntax.connectionio.toConnectionIOOps
import doobie.util.transactor.Transactor
import ru.users_service.v2.model.{CreateUser, UpdateUser, User, UserNotFound}
import ru.users_service.v2.repository.{DoobieUserRepository, UserRepository}

import java.util.UUID

class UserService(repository: UserRepository) {

  def getById(id: UUID): IO[User] = repository.findById(id)
    .flatMap(maybeUser => IO.fromOption(maybeUser)(UserNotFound(id)))

  def getAll(limit: Int, offset: Int): IO[List[User]] = 
    repository.findAll(limit, offset)
  
  def create(user: CreateUser): IO[User] = repository.create(user)
  
  def delete(id: UUID): IO[Unit] = repository.delete(id)
    .flatMap(rows => if (rows == 0) IO.raiseError(UserNotFound(id)) else IO.unit)

  def softDelete(id: UUID): IO[Unit] = repository.softDelete(id)
    .flatMap(rows => if (rows == 0) IO.raiseError(UserNotFound(id)) else IO.unit)
  
  def patch(id: UUID, user: UpdateUser): IO[User] = repository.patch(id, user)
    .flatMap(maybeUser => IO.fromOption(maybeUser)(UserNotFound(id)))
}