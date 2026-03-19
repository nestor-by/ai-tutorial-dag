package com.example.dagrag.mcp

import com.example.dagrag.rag.DagRagService
import io.modelcontextprotocol.kotlin.sdk.server.Server
import io.modelcontextprotocol.kotlin.sdk.server.ServerOptions
import io.modelcontextprotocol.kotlin.sdk.types.CallToolResult
import io.modelcontextprotocol.kotlin.sdk.types.Implementation
import io.modelcontextprotocol.kotlin.sdk.types.ServerCapabilities
import io.modelcontextprotocol.kotlin.sdk.types.TextContent
import io.modelcontextprotocol.kotlin.sdk.types.ToolSchema
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

class DagMcpServer(private val ragService: DagRagService) {

  fun create(): Server {
    val server = Server(
      serverInfo = Implementation(name = "dag-rag-server", version = "1.0.0"),
      options = ServerOptions(
        capabilities = ServerCapabilities(
          tools = ServerCapabilities.Tools(listChanged = false)
        )
      )
    )

    // Tool 1: semantic search over the DAG repository
    server.addTool(
      name = "search_dags",
      description = """
                Search the Airflow DAG repository by natural language query.
                Returns relevant DAG code, configs, and SQL with source file info.
                Use this to answer questions about pipelines, schedules, owners.
            """.trimIndent(),
      inputSchema = ToolSchema(buildJsonObject {
        put("type", "object")
        putJsonObject("properties") {
          putJsonObject("query") {
            put("type", "string")
            put("description", "Natural language question about DAGs")
          }
        }
        putJsonArray("required") { add("query") }
      })
    ) { request ->
      val query = request.arguments?.get("query")?.jsonPrimitive?.content
        ?: return@addTool CallToolResult(
          content = listOf(TextContent("Missing query parameter")),
          isError = true
        )

      val answer = ragService.query(query)
      CallToolResult(content = listOf(TextContent(answer)))
    }

    // Tool 2: list all DAGs with metadata
    server.addTool(
      name = "list_dags",
      description = "List all indexed DAGs with their IDs, owners, schedules and tags.",
      inputSchema = ToolSchema(buildJsonObject { put("type", "object") })
    ) { _ ->
      val summary = ragService.query(
        "List all DAG IDs with their owners, schedules and tags in a structured format"
      )
      CallToolResult(content = listOf(TextContent(summary)))
    }
    return server
  }
}
