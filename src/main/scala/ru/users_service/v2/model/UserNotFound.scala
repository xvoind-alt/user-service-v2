package ru.users_service.v2.model

import java.util.UUID

case class UserNotFound(id: UUID) extends RuntimeException(s"The user was not found with this $id.")