plugins {
    java
    id("org.gradle.java-library")
}

repositories {
    mavenCentral()
}

dependencies {
    // Основные зависимости
    implementation("com.opencsv:opencsv:5.9")

    // JUnit 5
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

tasks {
    compileJava {
        options.encoding = "UTF-8"
    }

    compileTestJava {
        options.encoding = "UTF-8"
    }

    test {
        useJUnitPlatform()
        testLogging {
            events("passed", "failed", "skipped")
            showStandardStreams = true
        }
        systemProperty("file.encoding", "UTF-8")
    }
}

tasks.register<JavaExec>("runMain") {
    group = "application"
    description = "Runs the main class"
    mainClass.set("org.example.Main")
    classpath = sourceSets.main.get().runtimeClasspath
    systemProperty("file.encoding", "UTF-8")
}