plugins {
    application
    id("org.openjfx.javafxplugin") version "0.1.0"      // new
}
repositories {
    mavenCentral()
}
dependencies {
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

javafx {                                                 // new
    version = "25"
    modules = listOf("javafx.controls", "javafx.fxml")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}
application {
    mainClass = "interpreter.view.gui.GuiMain"           // the GUI starts by default
}
tasks.named<JavaExec>("run") {
    standardInput = System.`in`
    workingDir = rootDir // test.in and log files in the project root
}
// the text menu of A3-A6 stays available: ./gradlew runText
tasks.register<JavaExec>("runText") {                    // new
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "interpreter.Main"
    standardInput = System.`in`
    workingDir = rootDir
}
tasks.named<Test>("test") {
    useJUnitPlatform()
}