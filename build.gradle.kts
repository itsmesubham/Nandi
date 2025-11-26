plugins {
    kotlin("jvm") version "2.0.21"
    kotlin("plugin.spring") version "2.0.21"
    id("org.springframework.boot") version "3.3.4"
    id("io.spring.dependency-management") version "1.1.6"
    kotlin("plugin.jpa") version "2.0.21"
}

group = "com.fnetrix"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    //swagger
    implementation ("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.3.0")
    // Caching Libraries
    implementation("io.micrometer:micrometer-core")
    implementation("io.micrometer:micrometer-registry-prometheus")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("com.github.ben-manes.caffeine:caffeine:3.1.6")
    implementation("org.springframework.boot:spring-boot-starter-cache")
    // Ktor Client
    implementation("io.ktor:ktor-client-core:2.3.13")
    // Spring Framework Enhancements
    implementation("org.springframework.boot:spring-boot-starter-data-redis")
    implementation("org.springframework.boot:spring-boot-starter-websocket")
    implementation("org.springframework.retry:spring-retry")
    implementation("org.springframework:spring-aspects")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-devtools")
    // Spring Security
    implementation("org.springframework.boot:spring-boot-starter-security")
    // JWT Dependencies
    implementation("io.jsonwebtoken:jjwt-api:0.12.6")
    implementation("io.jsonwebtoken:jjwt-impl:0.12.6")
    implementation("io.jsonwebtoken:jjwt-jackson:0.12.6")
    implementation("io.jsonwebtoken:jjwt:0.12.6")
    // Web and Data JPA
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-thymeleaf")
    // PostgreSQL Driver
    implementation("org.postgresql:postgresql:42.7.2")
    // Kotlin Reflect
    implementation("org.jetbrains.kotlin:kotlin-reflect:2.0.21")
    // Jackson Kotlin Module for JSON Serialization/Deserialization
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    // Guava
    implementation("com.google.guava:guava:33.0.0-jre")
    // Lombok
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
    // AWS SDK for DynamoDB and S3
    implementation("software.amazon.awssdk:dynamodb-enhanced:2.27.18")
    implementation("software.amazon.awssdk:url-connection-client:2.27.18")
    implementation("software.amazon.awssdk:s3:2.27.18")
    implementation("software.amazon.awssdk:core:2.27.18")
    // Parquet storage for click logs
    implementation("org.apache.parquet:parquet-avro:1.13.1")
    implementation("org.apache.hadoop:hadoop-common:3.3.6")
    implementation("org.apache.hadoop:hadoop-aws:3.3.6")
    // Testing Dependencies
    testImplementation("org.springframework.boot:spring-boot-starter-test") {
        exclude(module = "junit-vintage-engine")
    }
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation(kotlin("test"))
    testImplementation("org.junit.jupiter:junit-jupiter-api:5.10.2")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.10.2")

    // Mockk for Kotlin mocking
    testImplementation("io.mockk:mockk:1.13.10")
}

tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(17)
}