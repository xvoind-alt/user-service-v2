package ru.users_service.v2.model

import io.circe.Decoder

case class CreateUser(name: String, email: String, gender: Gender, phoneNumber: Option[String], surname: Option[String]) derives Decoder