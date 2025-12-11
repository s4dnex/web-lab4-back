plugins {
    java
    war
}

repositories {
    mavenCentral()
}

dependencies {
    compileOnly(libs.bundles.jakarta)
    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)
    implementation(libs.bundles.hibernate)
    implementation(libs.bundles.jackson)
    implementation(libs.jbcrypt)
    implementation(libs.jjwt.api)
    implementation(libs.bundles.apache.batik)
    runtimeOnly(libs.jjwt.impl)
    runtimeOnly(libs.jjwt.jackson)
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(libs.versions.java.get())
    }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.jar {
    enabled = false
}

tasks.war {
    from("/src/webapp") {
        into("")
    }

    archiveFileName = "ROOT.war"
}