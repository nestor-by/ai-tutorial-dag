plugins {
  kotlin("jvm") version "2.3.0"
  kotlin("plugin.serialization") version "2.3.0"
  application
}

group = "com.example.dagrag"
version = "1.0.0"

repositories {
  mavenCentral()
}

dependencies {
  implementation(platform("dev.langchain4j:langchain4j-bom:1.12.2"))

  implementation("dev.langchain4j:langchain4j")
  implementation("dev.langchain4j:langchain4j-open-ai")
  implementation("dev.langchain4j:langchain4j-embeddings-all-minilm-l6-v2")
  implementation("dev.langchain4j:langchain4j-mcp")

  implementation("io.modelcontextprotocol:kotlin-sdk-server:0.9.0")

  implementation("io.ktor:ktor-server-core:3.4.1")
  implementation("io.ktor:ktor-server-cio:3.4.1")
  implementation("io.ktor:ktor-server-content-negotiation:3.4.1")
  implementation("io.ktor:ktor-serialization-kotlinx-json:3.4.1")

  implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
}

application {
  mainClass.set("com.example.dagrag.MainKt")
}

tasks.test {
  useJUnitPlatform()
}

kotlin {
  jvmToolchain(17)
}
