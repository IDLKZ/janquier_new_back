val kotlin_version: String by project
val logback_version: String by project

plugins {
    kotlin("jvm") version "2.3.0"
    kotlin("plugin.serialization") version "2.3.0"
    id("io.ktor.plugin") version "3.4.2"
}

group = "kz.idl"
version = "0.0.1"

application {
    mainClass = "io.ktor.server.netty.EngineMain"
}

kotlin {
    jvmToolchain(21)
}

val ktorVersion = "3.4.2"
val kotlinVersion = "2.3.0"
val KotlinxSerializationJSON = "1.10.0"
val KotlinxSerializationDatetimeJson = "0.7.1"

val ktorOpenApiVersion = "5.6.0"

val swaggerModelsVersion = "2.2.48"

val smiley4Version = "2.7.1"

val micrometerVersion = "1.14.1"
val opentelemetryVersion = "1.60.1"
val postgresVersion = "42.7.10"
val exposedVersion = "1.2.0"
val HickariCpVersion = "7.0.2"
val jwtVersion = "0.13.0"
val redisVersion = "7.4.1"
val kafkaVersion = "4.2.0"
val koinVersion = "4.2.1"
val bcryptVersion = "0.4"
val logbackVersion = "1.5.32"
val mockVersion = "1.14.9"
val flyawayVersion = "12.3.0"
val commonValidationVersion = "1.10.1"
val couroutineCoreVersion = "1.10.2"
val kotlinDateTimeVersion = "0.7.1"
val jakartaValidationVersion = "4.0.0-M1"
val hibernateValidation = "9.1.0.Final"
val slugifyVersion = "3.0.7"
val caffeineVersion = "3.2.3"
val logbackEncoder = "9.0"
val uapParserVersion = "1.6.1"
val geoIpVersion = "5.0.2"

dependencies {
    // Ktor Core
    implementation("io.ktor:ktor-server-core-jvm:${ktorVersion}")
    implementation("io.ktor:ktor-server-netty-jvm:${ktorVersion}")

    // HTTP Plugins
    implementation("io.ktor:ktor-server-default-headers-jvm:${ktorVersion}")
    implementation("io.ktor:ktor-server-cors-jvm:${ktorVersion}")
    implementation("io.ktor:ktor-server-compression-jvm:${ktorVersion}")
    implementation("io.ktor:ktor-server-conditional-headers-jvm:${ktorVersion}")
    implementation("io.ktor:ktor-server-caching-headers-jvm:${ktorVersion}")
    implementation("io.ktor:ktor-server-http-redirect-jvm:${ktorVersion}")

    // Api Client
    implementation("io.ktor:ktor-client-core:${ktorVersion}")
    implementation("io.ktor:ktor-client-cio:${ktorVersion}")
    implementation("io.ktor:ktor-client-content-negotiation:${ktorVersion}")
    implementation("io.ktor:ktor-client-logging:${ktorVersion}")
    implementation("io.ktor:ktor-client-auth:${ktorVersion}")

    // для Bearer токенов
    // Content Negotiation & Serialization
    implementation("io.ktor:ktor-server-content-negotiation-jvm:$ktorVersion")
    implementation("io.ktor:ktor-serialization-kotlinx-json-jvm:$ktorVersion")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:$KotlinxSerializationJSON")
    implementation("org.jetbrains.kotlinx:kotlinx-datetime:$KotlinxSerializationDatetimeJson")

    // OpenAPI & Swagger (smiley4/ktor-openapi-tools)
    implementation("io.github.smiley4:ktor-openapi:$ktorOpenApiVersion")
    implementation("io.github.smiley4:ktor-swagger-ui:$ktorOpenApiVersion")
    implementation("io.swagger.core.v3:swagger-models:$swaggerModelsVersion")
    implementation("io.github.smiley4:schema-kenerator-core:$smiley4Version")
    implementation("io.github.smiley4:schema-kenerator-reflection:$smiley4Version")
    implementation("io.github.smiley4:schema-kenerator-swagger:$smiley4Version")
    implementation("io.github.smiley4:schema-kenerator-serialization:$smiley4Version")

    // Authentication & Sessions
    implementation("io.ktor:ktor-server-auth-jvm:${ktorVersion}")
    implementation("io.ktor:ktor-server-auth-jwt-jvm:${ktorVersion}")
    implementation("io.ktor:ktor-server-sessions-jvm:${ktorVersion}")

    // Routing
    implementation("io.ktor:ktor-server-auto-head-response-jvm:${ktorVersion}")
    implementation("io.ktor:ktor-server-resources:${ktorVersion}")
    implementation("io.ktor:ktor-server-status-pages-jvm:${ktorVersion}")
    implementation("io.ktor:ktor-server-request-validation:${ktorVersion}")

    // Monitoring & Metrics
    implementation("io.ktor:ktor-server-call-logging-jvm:${ktorVersion}")
    implementation("io.ktor:ktor-server-call-id-jvm:${ktorVersion}")
    implementation("io.ktor:ktor-server-metrics-jvm:${ktorVersion}")
    implementation("io.ktor:ktor-server-metrics-micrometer-jvm:${ktorVersion}")

    // Micrometer
    implementation("io.micrometer:micrometer-registry-prometheus:${micrometerVersion}")
    // OpenTelemetry
    implementation("io.opentelemetry:opentelemetry-api:${opentelemetryVersion}")
    implementation("io.opentelemetry:opentelemetry-sdk:${opentelemetryVersion}")

    // WebSockets
    implementation("io.ktor:ktor-server-websockets-jvm:${ktorVersion}")
    // Templating
    implementation("io.ktor:ktor-server-html-builder-jvm:${ktorVersion}")
    // Rate Limiting
    implementation("io.ktor:ktor-server-rate-limit:${ktorVersion}")
    // Database - PostgreSQL & Exposed
    implementation("org.postgresql:postgresql:${postgresVersion}")

    //Exposed ORM
    implementation("org.jetbrains.exposed:exposed-core:$exposedVersion")
    implementation("org.jetbrains.exposed:exposed-jdbc:$exposedVersion")
    implementation("org.jetbrains.exposed:exposed-json:$exposedVersion")
    implementation("org.jetbrains.exposed:exposed-kotlin-datetime:$exposedVersion")

    //HickariCp
    implementation("com.zaxxer:HikariCP:$HickariCpVersion")

    //Redis & Caffeine
    implementation("org.apache.kafka:kafka-clients:$kafkaVersion")
    implementation("com.github.ben-manes.caffeine:caffeine:$caffeineVersion")

    //FlyWay Migration
    implementation("org.flywaydb:flyway-core:$flyawayVersion")
    implementation("org.flywaydb:flyway-database-postgresql:$flyawayVersion")

    // Redis Cache
    implementation("redis.clients:jedis:$redisVersion")

    // Dependency Injection - Koin
    implementation("io.insert-koin:koin-core:$koinVersion")
    implementation("io.insert-koin:koin-ktor:$koinVersion")
    implementation("io.insert-koin:koin-logger-slf4j:$koinVersion")

    //JWT
    implementation("io.jsonwebtoken:jjwt-api:$jwtVersion")
    runtimeOnly("io.jsonwebtoken:jjwt-impl:$jwtVersion")
    runtimeOnly("io.jsonwebtoken:jjwt-jackson:$jwtVersion")
    implementation("io.ktor:ktor-server-auth")
    implementation("io.ktor:ktor-server-auth-jwt")
    implementation("org.mindrot:jbcrypt:$bcryptVersion")

    // Logging
    implementation("ch.qos.logback:logback-classic:$logbackVersion")
    implementation("net.logstash.logback:logstash-logback-encoder:$logbackEncoder")

    // Configuration
    implementation("io.ktor:ktor-server-config-yaml:$ktorVersion")

    // Validation
    implementation("commons-validator:commons-validator:$commonValidationVersion")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:$couroutineCoreVersion")

    // DateTime
    implementation("org.jetbrains.kotlinx:kotlinx-datetime:$kotlinDateTimeVersion")

    //DTO Validation
    implementation("jakarta.validation:jakarta.validation-api:$jakartaValidationVersion")
    implementation("org.hibernate.validator:hibernate-validator:$hibernateValidation")
    implementation("jakarta.validation:jakarta.validation-api:$jakartaValidationVersion")

    //Slugify
    implementation("com.github.slugify:slugify:$slugifyVersion")
    //Geo Ip
    implementation("com.maxmind.geoip2:geoip2:$geoIpVersion")
    implementation("com.github.ua-parser:uap-java:$uapParserVersion")

    // Testing
    testImplementation("io.ktor:ktor-server-test-host-jvm:$ktorVersion")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit:$kotlinVersion")
    testImplementation("io.insert-koin:koin-test:$koinVersion")
    testImplementation("io.mockk:mockk:$mockVersion")
}
