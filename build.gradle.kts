plugins {
	kotlin("jvm") version "1.9.25"
	kotlin("plugin.spring") version "1.9.25"
	id("org.springframework.boot") version "3.5.5"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "com.deeplink"
version = "0.0.1-SNAPSHOT"
description = "trauma_journaling"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(17)
	}
}

repositories {
	mavenCentral()
}

dependencies {
	// Spring
	implementation("org.springframework.boot:spring-boot-starter-validation")
	implementation("org.springframework.boot:spring-boot-starter-web")
	implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
	implementation("org.jetbrains.kotlin:kotlin-reflect")
	implementation("org.springframework.boot:spring-boot-starter-aop")
	implementation("org.springframework.boot:spring-boot-starter-webflux")   // WebClient
	implementation("com.google.auth:google-auth-library-oauth2-http:1.26.0") // GoogleCredentials

	// DB
	implementation("org.springframework.boot:spring-boot-starter-data-jdbc")
	implementation("org.mybatis.spring.boot:mybatis-spring-boot-starter:3.0.5")
	implementation("org.springframework.boot:spring-boot-starter-jdbc")
	runtimeOnly("org.postgresql:postgresql:42.7.4")

	// GraphQL
	implementation("com.graphql-java-kickstart:graphiql-spring-boot-starter:11.1.0")
	implementation("org.springframework.boot:spring-boot-starter-graphql")

	// AMQP (RabbitMQ)
	implementation("org.springframework.boot:spring-boot-starter-amqp")

	// Health Check
	implementation("org.springframework.boot:spring-boot-starter-actuator")

	// Social Login
	implementation("org.springframework.boot:spring-boot-starter-oauth2-client")
	implementation("org.springframework.boot:spring-boot-starter-security")
	implementation("org.springframework.boot:spring-boot-starter-web")

	// LLM
	implementation("com.squareup.okhttp3:okhttp:4.12.0")
	implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.17.2")

	// CSV
	implementation("org.apache.commons:commons-csv:1.11.0")

	// Slack Web API
	implementation("com.slack.api:slack-api-client:1.42.0")

	// password encoding
	implementation("org.springframework.security:spring-security-crypto")

	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
	testImplementation("org.mybatis.spring.boot:mybatis-spring-boot-starter-test:3.0.5")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
	testImplementation("org.springframework.graphql:spring-graphql-test")
}

kotlin {
	compilerOptions {
		freeCompilerArgs.addAll("-Xjsr305=strict")
	}
}

tasks.withType<Test> {
	useJUnitPlatform()
}
tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
	archiveFileName.set("deeplink.jar")
}
tasks.named<Jar>("jar") {
	enabled = false
}
