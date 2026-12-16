import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

group = "no.ssb.kostra"

repositories { mavenCentral() }

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.sonarqube)
    jacoco
    `maven-publish`
}

dependencies {
    implementation(enforcedPlatform(libs.jackson.bom))

    api(libs.jackson.dataformat.xml)
    api(libs.jackson.dataformat.yaml)
    api(libs.jackson.datatype.jsr310)
    api(libs.jackson.jakarta.rs.xml.provider)
    api(libs.jackson.module.jakarta.xmlbind.annotations)
    api(libs.jackson.module.kotlin)
    api(libs.jaxb.api)

    testImplementation(libs.kotest.runner.junit5.jvm)
}

sonarqube {
    properties {
        property("sonar.organization", "statisticsnorway")
        property("sonar.projectKey", "statisticsnorway_kostra-barnevern-xsd")
        property("sonar.host.url", "https://sonarcloud.io")
    }
}

configure<KotlinJvmProjectExtension> {
    jvmToolchain(25)
    compilerOptions {
        freeCompilerArgs.add("-Xjsr305=strict")
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
    jvmArgs(
        "-Xshare:off",
        "-XX:+EnableDynamicAgentLoading",
        "-Dkotest.framework.classpath.scanning.autoscan.disable=true"
    )
}

tasks.withType<JacocoReport> {
    dependsOn(tasks.withType<Test>())
    reports {
        xml.required.set(true)
    }
}

publishing {
    publications {
        create<MavenPublication>("gpr") {
            groupId = "no.ssb.kostra"
            artifactId = "kostra-barnevern"
            version = project.findProperty("version") as String? ?: "LOCAL-SNAPSHOT"
            from(components["java"])
        }
    }
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/${System.getenv("GITHUB_REPOSITORY")}")
            credentials {
                username = System.getenv("GITHUB_ACTOR")
                password = System.getenv("GITHUB_TOKEN")
            }
        }
    }

}

tasks.withType<PublishToMavenRepository>().configureEach {
    onlyIf {
        project.hasProperty("enablePublishing")
    }
}
