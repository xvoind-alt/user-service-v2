package ru.users_service.v2.service

import java.util.UUID
import munit.CatsEffectSuite
import ru.users_service.v2.model.UserNotFound

class UserServiceSuite extends CatsEffectSuite:
  test("getById: пользователя нет -> UserNotFound") {
    val service = UserService(NotFoundRepository())
    val id = UUID.randomUUID()
    service.getById(id).intercept[UserNotFound]
  }
