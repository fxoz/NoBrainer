plugins {
    id("application")
    id("java")
}

application {
    mainClass = "org.example.Main"
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.openai:openai-java-core:4.8.0")
    implementation("com.openai:openai-java-client-okhttp:4.8.0")
    implementation("com.formdev:flatlaf:3.6.2")
    implementation("com.miglayout:miglayout-swing:11.4.2")

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}