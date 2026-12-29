package ru.users_service.v2.repository

import cats.effect.IO
import doobie.ConnectionIO
import doobie.implicits.*
import doobie.postgres.implicits.*
import doobie.util.transactor.Transactor
import ru.users_service.v2.model.{CreateUser, UpdateUser, User}

import java.util.UUID

class DoobieUserRepository(xa: Transactor[IO]) extends UserRepository {

  def findById(id: UUID): IO[Option[User]] =
    sql"""select name, email, gender, phone_number, surname, id from users where id = $id and deleted_at is null"""
      .query[User]
      .option
      .transact(xa)

  def findAll(limit: Int, offset: Int): IO[List[User]] =
    sql"""select name, email, gender, phone_number, surname, id
         from users
         where deleted_at is null
         order by id
         limit $limit
         offset $offset """
      .query[User]
      .to[List]
      .transact(xa)
      

  def create(user: CreateUser): IO[User] =
    sql"""insert into users (name, email, gender, phone_number, surname)
          values (${user.name}, ${user.email}, ${user.gender}, ${user.phoneNumber}, ${user.surname})
          returning name, email, gender, phone_number, surname, id"""
      .query[User]
      .unique
      .transact(xa)

  def delete(id: UUID): IO[Int] =
    sql"""delete from users where id = $id"""
      .update
      .run
      .transact(xa)

  def softDelete(id: UUID): IO[Int] =
    sql"""update users
         set deleted_at = now()
         where id = $id and deleted_at is null"""
      .update
      .run
      .transact(xa)

  def patch(id: UUID, user: UpdateUser): IO[Option[User]] =
    sql"""update users
           set name = coalesce(${user.name}, name),
            email = coalesce(${user.email}, email),
           gender = coalesce(${user.gender}, gender),
           phone_number = coalesce(${user.phoneNumber}, phone_number),
           surname = coalesce(${user.surname}, surname),
           updated_at = now()
           where id = $id and deleted_at is null
           returning name, email, gender, phone_number, surname, id"""
      .query[User]
      .option
      .transact(xa)
}