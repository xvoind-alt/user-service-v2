package ru.users_service.v2.model

import doobie.Meta
import doobie.postgres.implicits.pgEnumString
import io.circe.{Decoder, Encoder}

import java.util.UUID

enum Gender:
  case male, female, unknown

object Gender:
  given genderMeta: Meta[Gender] = pgEnumString(
  "users_gender",
  Gender.valueOf,
  _.toString
  )

  given genderEncoder: Encoder[Gender] = Encoder.encodeString.contramap(_.toString)

  given genderDecoder: Decoder[Gender] = Decoder.decodeString.emap(value => Gender.values.find(g => g.toString == value).toRight(s"Unknown gender: $value"))

case class User(name: String,
                email: String,
                gender: Gender,
                phoneNumber: Option[String],
                surname: Option[String],
                id: UUID) derives Encoder.AsObject