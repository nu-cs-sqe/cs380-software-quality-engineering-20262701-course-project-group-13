
plugins {
    id("java")
    id("application")
    id("jacoco")
    id("checkstyle")
    id("info.solidsoft.pitest") version "1.15.0"
    id("com.github.spotbugs") version "6.0.26"
}

group = "nu.csse.sqe"
version = "1.0"

repositories {
    mavenCentral()
}

application {
    mainClass.set("ui.Main")
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(11)
    }
}

tasks.compileJava {
    options.release = 11
}

tasks.test {
    useJUnitPlatform()
    finalizedBy(tasks.jacocoTestReport)
}

// JaCoCo configuration

jacoco {
    toolVersion = "0.8.12"
}

// The rubric exempts View/Main classes. Application logic remains covered.
val coverageClasses = sourceSets.main.get().output.classesDirs.asFileTree.matching {
    exclude("ui/Main.class", "ui/SetupWindow*.class", "ui/BoardView*.class")
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    classDirectories.setFrom(coverageClasses)

    reports {
        html.required.set(true)
        xml.required.set(true)
        csv.required.set(false)
    }
}

tasks.jacocoTestCoverageVerification {
    dependsOn(tasks.test)
    classDirectories.setFrom(coverageClasses)

    violationRules {
        rule {
            limit {
                counter = "COMPLEXITY"
                value = "MISSEDCOUNT"
                maximum = 0.toBigDecimal()
            }
        }
    }
}

tasks.check {
    dependsOn(tasks.jacocoTestCoverageVerification)
}

// PIT configuration

pitest {
    junit5PluginVersion.set("1.2.2")
    targetClasses.set(setOf("domain.*", "application.*"))
    targetTests.set(setOf("domain.*", "application.*", "ui.*"))
    outputFormats.set(setOf("HTML", "XML"))
    timestampedReports.set(false)
    mutationThreshold.set(100)
}

// Checkstyle configuration

checkstyle {
    toolVersion = "10.17.0"
    configFile = file("config/checkstyle/checkstyle.xml")
    isIgnoreFailures = false
    maxWarnings = 0
}

tasks.withType<Checkstyle>().configureEach {
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
}

// SpotBugs configuration

spotbugs {
    toolVersion.set("4.8.6")
    ignoreFailures.set(false)
    excludeFilter.set(file("config/spotbugs/exclude.xml"))
}

tasks.withType<com.github.spotbugs.snom.SpotBugsTask>().configureEach {
    reports.create("html") {
        required.set(true)
    }
}
