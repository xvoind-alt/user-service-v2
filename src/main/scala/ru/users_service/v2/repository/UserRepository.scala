package ru.users_service.v2.repository

import doobie.ConnectionIO
import doobie.implicits.*
import ru.users_service.v2.model.User
import doobie.postgres.implicits.*

import java.util.UUID

object UserRepository:
  
  def findById(id: UUID): ConnectionIO[Option[User]] =
    sql"""select name, email, gender, phone_number, surname, id from users where id = $id"""
      .query[User]
      .option

  def findAll(limit: Int, offset: Int): ConnectionIO[List[User]] =
    sql"""select name, email, gender, phone_number, surname, id 
         from users
         order by id
         limit $limit
         offset $offset """
      .query[User]
      .to[List]