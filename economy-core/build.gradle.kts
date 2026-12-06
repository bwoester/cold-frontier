plugins {
    `java-library`
}

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = 25
}

dependencies {
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.archunit)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.test {
    useJUnitPlatform()
}

val acceptanceTest = testing.suites.register<JvmTestSuite>("acceptanceTest") {
    useJUnitJupiter(libs.versions.junit.jupiter.get())
    sources.java.srcDir(rootProject.layout.projectDirectory.dir("acceptance-support/src"))
    dependencies {
        implementation(project())
        implementation(platform(libs.junit.bom))
        implementation(libs.cucumber.java)
        implementation(libs.cucumber.picocontainer)
        implementation(libs.cucumber.junit.platform.engine)
        implementation(libs.junit.platform.suite)
    }
    targets.all {
        testTask.configure {
            classpath += files(rootProject.layout.projectDirectory.dir("doc/game-design"))
            useJUnitPlatform {
                includeEngines("junit-platform-suite")
            }
            testLogging {
                events("passed", "failed", "skipped")
            }
            shouldRunAfter(tasks.test)
        }
    }
}

val verifyIsolation = tasks.register("verifyIsolation") {
    val productionClasspath = files(configurations.compileClasspath, configurations.runtimeClasspath)
    inputs.files(productionClasspath)
    doLast {
        check(productionClasspath.isEmpty) { "Economy core production must depend only on the JDK" }
    }
}

tasks.check {
    dependsOn(acceptanceTest, verifyIsolation)
}
