package com.deeplink.trauma_journaling.common

import org.slf4j.LoggerFactory


inline fun <reified T> T.logger() = LoggerFactory.getLogger(T::class.java)!!