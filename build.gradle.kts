group = "progmeth_2026_1"
version = "1"

application {
    mainClass.set("main.Main")
}

plugins {
    java
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation("org.testfx:testfx-core:4.0.17")
    testImplementation("org.testfx:testfx-junit5:4.0.17")
    testImplementation("org.hamcrest:hamcrest:2.2")

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

dependencyLocking {
    lockAllConfigurations()
}

javafx {
    version = "25.0.4"
    modules = listOf(
        "javafx.controls", "javafx.fxml", "javafx.graphics",
        "javafx.media", "javafx.web", "javafx.swing",
    )
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}

tasks.test {
    useJUnitPlatform()

    systemProperty("testfx.robot", "glass")
    systemProperty("testfx.setup.timeout", "60000")
    systemProperty("testfx.launch.timeout", "60000")

    outputs.upToDateWhen { false }
}

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    from(sourceSets.main.get().output)

    from(sourceSets.main.get().allSource)

    manifest {
        attributes("Main-Class" to application.mainClass.get())
    }

    archiveFileName = "${project.name}-${project.version}-with-sources.jar"
}
