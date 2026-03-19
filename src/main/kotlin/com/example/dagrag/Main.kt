package com.example.dagrag


import com.example.dagrag.indexer.DagIndexer
import com.example.dagrag.mcp.DagMcpServer
import com.example.dagrag.rag.DagRagService
import dev.langchain4j.data.segment.TextSegment
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel
import dev.langchain4j.model.openai.OpenAiChatModel
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.*
import io.ktor.server.cio.*
import io.ktor.server.engine.*
import io.ktor.server.plugins.contentnegotiation.*
import io.modelcontextprotocol.kotlin.sdk.server.mcpStreamableHttp
import io.modelcontextprotocol.kotlin.sdk.types.McpJson
import java.nio.file.Path

fun main() {
  // 1. Embedding model — local, no external API required
  val embeddingModel = AllMiniLmL6V2EmbeddingModel()
  val embeddingStore = InMemoryEmbeddingStore<TextSegment>()

  // 2. Index the DAG repository
  val indexer = DagIndexer(embeddingStore, embeddingModel)
  indexer.indexDirectory(Path.of("./sample-dags"))

  // 3. Chat model for answer generation
  val chatModel = OpenAiChatModel.builder()
    .apiKey(System.getenv("OPENAI_API_KEY"))
    .modelName("gpt-4o-mini")
    .build()

  // 4. RAG service
  val ragService = DagRagService(chatModel, embeddingModel, embeddingStore)

  // 5. MCP server
  val mcpServer = DagMcpServer(ragService).create()

  embeddedServer(CIO, host = "127.0.0.1", port = 3000) {
    install(ContentNegotiation) {
      json(McpJson)
    }
    mcpStreamableHttp {
      mcpServer
    }
  }.start(wait = true)
}
