package ru.users_service.v2.config

import cats.effect.IO
import com.typesafe.config.ConfigFactory

case class DbConfig(url: String, user: String, password: String)

object DbConfig {


  def load: IO[DbConfig] =
    IO.blocking {
      val config = ConfigFactory.load()
      DbConfig(
        url = config.getString("db.url"),
        user = config.getString("db.user"),
        password = config.getString("db.password")
      )
    }
}

