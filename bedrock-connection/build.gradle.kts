dependencies {
    api(projects.bedrockCodec)
    api(libs.netty.transport.raknet)
    api(libs.snappy)
    implementation(libs.zstd)

    testImplementation(libs.junit)
    implementation(platform("io.netty:netty-bom:4.1.136.Final"))
}

tasks.jar {
    manifest {
        attributes("Automatic-Module-Name" to "org.cloudburstmc.protocol.bedrock.connection")
    }
}
