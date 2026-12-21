plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kapt)
    alias(libs.plugins.micronaut.application)
    alias(libs.plugins.shadow)
    alias(libs.plugins.detekt)
    alias(libs.plugins.kotlinter)
}

version = "0.1"
group = "com.leeturner.spektrum"

repositories {
    mavenCentral()
}

dependencies {
    kapt(libs.picocli.codegen)
    implementation(libs.picocli)
    implementation(libs.micronaut.picocli)
    runtimeOnly(libs.logback.classic)

    testImplementation(libs.junit.platform.suite)
    testImplementation(libs.strikt.core)

    // detekt and ktlint bundle the Kotlin analysis API, which pulls in old Guava and OpenTelemetry; keep them past the open advisories.
    // Constraints, not platforms: any dependency on "detekt" replaces the detekt-cli it adds by default
    constraints {
        for (tool in listOf("detekt", "ktlint")) {
            add(tool, libs.guava)
            add(tool, libs.opentelemetry.api)
        }
    }
}

// The analysis API also pulls in org.lz4:lz4-java, which is abandoned with open advisories; its fixes ship in the at.yawk.lz4 fork
configurations.configureEach {
    resolutionStrategy.dependencySubstitution {
        substitute(module("org.lz4:lz4-java")).using(module(libs.lz4.java.get().toString()))
    }
}

application {
    mainClass = "com.leeturner.spektrum.SpektrumCommand"
}

kotlin {
    jvmToolchain(25)
}

detekt {
    toolVersion = libs.versions.detekt.get()
    config.setFrom(file("config/detekt/detekt.yml"))
    buildUponDefaultConfig = true
}

tasks.check { dependsOn(tasks.detektMain, tasks.detektTest) }

micronaut {
    version(libs.versions.micronaut.version.get())
    testRuntime("junit5")
    processing {
        incremental(true)
        annotations("com.leeturner.spektrum*")
    }
}
