package com.deeplink.trauma_journaling

import org.mybatis.spring.annotation.MapperScan
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@EnableScheduling
@MapperScan("com.deeplink.trauma_journaling.biz.dao")
@SpringBootApplication
class TraumaJournalingApplication

fun main(args: Array<String>) {
	runApplication<TraumaJournalingApplication>(*args)
}
