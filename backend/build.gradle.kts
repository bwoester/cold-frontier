plugins {
    java
    alias(libs.plugins.quarkus)
    alias(libs.plugins.web.bundler.native)
}

repositories {
    mavenCentral()
    mavenLocal()
}

dependencies {
    implementation(enforcedPlatform(libs.quarkus.bom))
    implementation(libs.quarkus.arc)
    implementation(libs.quarkus.rest)
    implementation(libs.quarkus.web.bundler)
    implementation("io.quarkus:quarkus-oidc")
    implementation(project(":lib"))
    testImplementation(libs.quarkus.junit5)
    testImplementation(libs.rest.assured)
}

group = "de.bwoester.coldfrontier"
version = "1.0.0-SNAPSHOT"

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

tasks.withType<Test> {
    systemProperty("java.util.logging.manager", "org.jboss.logmanager.LogManager")
}
tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.release = 21
    options.compilerArgs.add("-parameters")
}
