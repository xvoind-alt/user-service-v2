package ru.users_service.v2.service

import java.util.UUID
import munit.CatsEffectSuite
import ru.users_service.v2.model.{Gender, UpdateUser, User, UserNotFound}

class UserServiceSuite extends CatsEffectSuite:

  test("getById: пользователя нет -> UserNotFound") {
    val service = UserService(NotFoundRepository())
    val id = UUID.randomUUID()
    service.getById(id).intercept[UserNotFound]
  }

  test("getById: пользователь есть -> возвращаем его") {
    val user = User("name", "email", Gender.male, None, None, UUID.randomUUID())
    val service = UserService(FoundRepository(user))
    val id = user.id
    assertIO(service.getById(id), user)
  }

  test("softDelete: пользователя нет -> UserNotFound") {
    val service = UserService(NotFoundRepository())
    val id = UUID.randomUUID()
    service.softDelete(id).intercept[UserNotFound]
  }

  test("softDelete: пользователь есть → удаляется без ошибки") {
    val user = User("name", "email", Gender.male, None, None, UUID.randomUUID())
    val service = UserService(FoundRepository(user))
    val id = user.id
    service.softDelete(id)
  }

  test("delete: пользователя нет -> UserNotFound") {
    val service = UserService(NotFoundRepository())
    val id = UUID.randomUUID()
    service.delete(id).intercept[UserNotFound]
  }

  test("delete: пользователь есть → удаляется без ошибки") {
    val user = User("name", "email", Gender.male, None, None, UUID.randomUUID())
    val service = UserService(FoundRepository(user))
    val id = user.id
    service.delete(id)
  }

  test("patch: пользователя нет -> UserNotFound") {
    val updateUser = UpdateUser(Some("name"), Some("email"), Some(Gender.male), None, None)
    val service = UserService(NotFoundRepository())
    val id = UUID.randomUUID()
    service.patch(id,updateUser).intercept[UserNotFound]
  }

  test("patch: пользователь есть -> возвращаем его") {
    val user = User("name", "email", Gender.male, None, None, UUID.randomUUID())
    val updateUser = UpdateUser(Some("name"), Some("email"), Some(Gender.male), None, None)
    val service = UserService(FoundRepository(user))
    val id = user.id
    assertIO(service.patch(id,updateUser), user)
  }
