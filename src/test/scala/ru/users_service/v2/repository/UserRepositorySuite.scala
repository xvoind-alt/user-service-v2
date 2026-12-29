package ru.users_service.v2.repository

import cats.effect.{IO, Resource}
import com.dimafeng.testcontainers.PostgreSQLContainer
import munit.CatsEffectSuite
import org.testcontainers.utility.DockerImageName
import ru.users_service.v2.config.{DbConfig, Migrations}
import scala.concurrent.duration.*

class UserRepositorySuite extends CatsEffectSuite {

  override val munitIOTimeout: Duration = 3.minutes

  val postgres: Resource[IO, PostgreSQLContainer] =
    Resource.make(
      IO.blocking(PostgreSQLContainer.Def(DockerImageName.parse("postgres:16")).start())
    )(container => IO.blocking(container.stop()))

  test("Migrations are rolling in on a clean base.") {
    postgres.use { container =>
      val config = DbConfig(container.jdbcUrl, container.username, container.password)
      assertIO(Migrations.run(config), 5)
    }
  }
}
