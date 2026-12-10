package ru.users_service.v2.model

import doobie.Meta
import doobie.postgres.implicits.pgEnumString

import java.util.UUID

enum Gender:
  case male, female, unknown

object Gender:
  given genderMeta: Meta[Gender] = pgEnumString(
  "users_gender",
  Gender.valueOf,
  _.toString
  )

case class User(name: String,
                email: String,
                gender: Gender,
                phoneNumber: Option[String],
                surname: Option[String],
                id: UUID)