plugins {
    java
    id("org.springframework.boot") version "3.2.1"
    id("io.spring.dependency-management") version "1.1.4"
}

group = "com.dunnhumby"
version = "0.0.1-SNAPSHOT"
description = "Event Analytics Application"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

val springBootVersion = "3.2.1"
val awsSdkVersion = "2.21.46"
val lombokVersion = "1.18.30"
val mockitoVersion = "5.8.0"
val junitVersion = "5.10.1"
val springDocVersion = "2.3.0"

dependencies {
    // Spring Boot
    implementation("org.springframework.boot:spring-boot-starter-web:$springBootVersion")
    implementation("org.springframework.boot:spring-boot-starter-validation:$springBootVersion")

    // OpenAPI / Swagger
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:${springDocVersion}")

    // Log4j2
    implementation("org.springframework.boot:spring-boot-starter-log4j2:$springBootVersion")
    modules {
        module("org.springframework.boot:spring-boot-starter-logging") {
            replacedBy("org.springframework.boot:spring-boot-starter-log4j2", "Use Log4j2 instead of Logback")
        }
    }

    // AWS DynamoDB
    implementation(platform("software.amazon.awssdk:bom:$awsSdkVersion"))
    implementation("software.amazon.awssdk:dynamodb")
    implementation("software.amazon.awssdk:dynamodb-enhanced")

    // Lombok
    compileOnly("org.projectlombok:lombok:$lombokVersion")
    annotationProcessor("org.projectlombok:lombok:$lombokVersion")
    testCompileOnly("org.projectlombok:lombok:$lombokVersion")
    testAnnotationProcessor("org.projectlombok:lombok:$lombokVersion")

    // Test dependencies
    testImplementation("org.springframework.boot:spring-boot-starter-test:$springBootVersion") {
        exclude(group = "org.junit.vintage", module = "junit-vintage-engine")
    }
    testImplementation("org.junit.jupiter:junit-jupiter:$junitVersion")
    testImplementation("org.mockito:mockito-core:$mockitoVersion")
    testImplementation("org.mockito:mockito-junit-jupiter:$mockitoVersion")
}

// ==================== TEST TASKS ====================

tasks.withType<Test> {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
        showStandardStreams = true
    }
}

tasks.register<Test>("unitTest") {
    description = "Run unit tests only"
    group = "verification"
    useJUnitPlatform()
    filter {
        excludeTestsMatching("*IntegrationTest")
    }
}

tasks.register<Test>("integrationTest") {
    description = "Run integration tests only"
    group = "verification"
    useJUnitPlatform()
    filter {
        includeTestsMatching("*IntegrationTest")
    }
}

tasks.register<Test>("controllerTest") {
    description = "Run controller tests only"
    group = "verification"
    useJUnitPlatform()
    filter {
        includeTestsMatching("*ControllerTest")
    }
}

tasks.register<Test>("serviceTest") {
    description = "Run service tests only"
    group = "verification"
    useJUnitPlatform()
    filter {
        includeTestsMatching("*ServiceTest")
    }
}

tasks.register<Test>("repositoryTest") {
    description = "Run repository tests only"
    group = "verification"
    useJUnitPlatform()
    filter {
        includeTestsMatching("*RepositoryTest")
    }
}

tasks.register("testAll") {
    description = "Run all tests (unit + integration)"
    group = "verification"
    dependsOn("unitTest", "integrationTest")
}