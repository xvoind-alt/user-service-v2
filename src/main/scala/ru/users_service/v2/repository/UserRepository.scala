package ru.users_service.v2.repository

import doobie.ConnectionIO
import doobie.implicits.*
import ru.users_service.v2.model.{CreateUser, User}
import doobie.postgres.implicits.*

import java.util.UUID

object UserRepository:
  
  def findById(id: UUID): ConnectionIO[Option[User]] =
    sql"""select name, email, gender, phone_number, surname, id from users where id = $id and deleted_at is null"""
      .query[User]
      .option

  def findAll(limit: Int, offset: Int): ConnectionIO[List[User]] =
    sql"""select name, email, gender, phone_number, surname, id 
         from users
         where deleted_at is null
         order by id
         limit $limit
         offset $offset """
      .query[User]
      .to[List]

  def create(user: CreateUser): ConnectionIO[User] =
    sql"""insert into users (name, email, gender, phone_number, surname)
          values (${user.name}, ${user.email}, ${user.gender}, ${user.phoneNumber}, ${user.surname})
          returning name, email, gender, phone_number, surname, id"""
      .query[User]
      .unique

  def delete(id: UUID): ConnectionIO[Int] =
    sql"""delete from users where id = $id"""
      .update
      .run

  def softDelete(id: UUID): ConnectionIO[Int] =
    sql"""update users
         set deleted_at = now()
         where id = $id and deleted_at is null"""
      .update
      .run

  def update(id: UUID, user: CreateUser): ConnectionIO[Option[User]] =
    sql"""update users
         set name = ${user.name},
         email = ${user.email},
         gender = ${user.gender},
         phone_number = ${user.phoneNumber},
         surname = ${user.surname}
         where id = $id and deleted_at is null
         returning name, email, gender, phone_number, surname, id"""
      .query[User]
      .option