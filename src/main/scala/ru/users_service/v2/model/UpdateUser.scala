package ru.users_service.v2.model

import io.circe.Decoder

case class UpdateUser(name: Option[String], email: Option[String], gender: Option[Gender], phoneNumber: Option[String], surname: Option[String]) derives Decoder