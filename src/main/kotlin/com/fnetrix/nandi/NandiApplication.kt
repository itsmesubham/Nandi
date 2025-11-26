package com.fnetrix.nandi

import com.fnetrix.nandi.clickstream.ClickstreamProperties
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication

@SpringBootApplication
@EnableConfigurationProperties(ClickstreamProperties::class)
class NandiApplication

fun main(args: Array<String>) {
    runApplication<NandiApplication>(*args)
}
