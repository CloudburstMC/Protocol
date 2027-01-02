dependencies {
    api(projects.common)
    api(platform(libs.fastutil.bom))
    api(libs.netty.buffer)
    api(libs.fastutil.long.common)
    api(libs.fastutil.long.`object`.maps)
    api(libs.jose4j)
    api(libs.nbt)
    implementation(libs.jackson.annotations)

    // Tests
    testImplementation(libs.jackson.databind)
    testImplementation(libs.junit)
    constraints {
      implementation("com.fasterxml.jackson.core:jackson-core:2.18.11")
    }
}

tasks.jar {
    manifest {
        attributes("Automatic-Module-Name" to "org.cloudburstmc.protocol.bedrock.codec")
    }
}
