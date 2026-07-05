import com.vanniktech.maven.publish.SonatypeHost

plugins {
    `java-library`
    id("com.vanniktech.maven.publish") version "0.30.0"
}

group = "ke.govconnect"
version = "0.1.0"

repositories {
    mavenCentral()
}

// Note: the com.vanniktech.maven.publish plugin already adds the sources and
// javadoc jars for a java-library, so we must NOT also call withSourcesJar() /
// withJavadocJar() here (that produces duplicate artifacts and fails publish).

tasks.withType<JavaCompile>().configureEach {
    // Library targets Java 11 (needs java.net.http.HttpClient) regardless of the build JDK.
    options.release.set(11)
}

dependencies {
    implementation("com.fasterxml.jackson.core:jackson-databind:2.17.2")
    testImplementation(platform("org.junit:junit-bom:5.10.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

mavenPublishing {
    // New Sonatype Central Portal; auto-release once the upload validates.
    publishToMavenCentral(SonatypeHost.CENTRAL_PORTAL, automaticRelease = true)
    signAllPublications()
    coordinates("ke.govconnect", "taifa-mail-sdk", version.toString())

    pom {
        name.set("Taifa Mail")
        description.set("Official Java client for Taifa Mail: email delivery for Kenyan government ministries, counties, and agencies.")
        inceptionYear.set("2026")
        url.set("https://github.com/GovConnectKenya/taifa-mail-sdks")
        licenses {
            license {
                name.set("MIT")
                url.set("https://opensource.org/licenses/MIT")
            }
        }
        developers {
            developer {
                id.set("taifamail")
                name.set("Taifa Mail")
                url.set("https://govconnect.ke")
            }
        }
        scm {
            url.set("https://github.com/GovConnectKenya/taifa-mail-sdks")
            connection.set("scm:git:git://github.com/GovConnectKenya/taifa-mail-sdks.git")
            developerConnection.set("scm:git:ssh://git@github.com/GovConnectKenya/taifa-mail-sdks.git")
        }
    }
}
