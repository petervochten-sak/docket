package app.docket

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class DocketApplication

fun main(args: Array<String>) {
    runApplication<DocketApplication>(*args)
}
