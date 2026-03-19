# DAG-RAG Article Demo

This project demonstrates how to build a **Model Context Protocol (MCP)** server with a **Retrieval-Augmented Generation (RAG)** system for analyzing Airflow DAG repositories using **LangChain4j**, **Kotlin**, and **Ktor**.

It accompanies the article about building JVM-based AI tools for data engineering teams.

## 🚀 Key Features

- **Local Embeddings**: Uses `all-minilm-l6-v2` ONNX model for local, fast vectorization (no external API calls for indexing).
- **RAG for DAGs**: Automatically indexes Python DAGs, SQL transformations, and YAML configs.
- **MCP Server**: Implements the Model Context Protocol over HTTP, allowing LLMs (like Claude) to explore your DAG repository through tools.
- **Ktor Integration**: Uses Ktor for a lightweight, asynchronous MCP server implementation.
- **LangChain4j Power**: Leverages `AiServices` for high-level assistant logic and `InMemoryEmbeddingStore` for vector management.

## 🛠 Project Structure

- `src/main/kotlin/com/example/dagrag/Main.kt`: Application entry point, wiring components and starting the Ktor server.
- `src/main/kotlin/com/example/dagrag/indexer/DagIndexer.kt`: Scans directories, chunks files, and builds the local vector index.
- `src/main/kotlin/com/example/dagrag/rag/DagRagService.kt`: RAG logic using LangChain4j `AiServices` and `EmbeddingStoreContentRetriever`.
- `src/main/kotlin/com/example/dagrag/mcp/DagMcpServer.kt`: MCP server definition with tools like `search_dags` and `list_dags`.

## 🚦 Getting Started

### Prerequisites

- Java 17+
- An OpenAI API Key (for the chat model)

### 1. Setup Environment

```bash
export OPENAI_API_KEY=sk-your-key-here
```

### 2. Run the Application

```bash
./gradlew run
```

The server will start at `http://127.0.0.1:3000`.

### 3. Usage with MCP Clients

Once the server is running, you can connect it to any MCP-compatible client. The server provides the following tools:

- `search_dags(query)`: Semantic search over DAG code and configs.
- `list_dags()`: Returns a summary of all indexed DAGs.

## 📦 Dependencies

- **LangChain4j**: The core AI framework for JVM.
- **MCP Kotlin SDK**: For implementing the Model Context Protocol.
- **Ktor**: For the HTTP server layer.
- **Kotlin Serialization**: For JSON-RPC handling.

## 📝 Sample Data

A set of sample Airflow DAGs and SQL files is included in the `sample-dags` directory to test the RAG capabilities immediately.
