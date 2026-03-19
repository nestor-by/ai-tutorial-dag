package com.example.dagrag.indexer

import dev.langchain4j.data.document.Document
import dev.langchain4j.data.document.Metadata
import dev.langchain4j.data.document.splitter.DocumentByLineSplitter
import dev.langchain4j.data.segment.TextSegment
import dev.langchain4j.model.embedding.EmbeddingModel
import dev.langchain4j.store.embedding.EmbeddingStore
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.extension
import kotlin.io.path.name

class DagIndexer(
    private val embeddingStore: EmbeddingStore<TextSegment>,
    private val embeddingModel: EmbeddingModel
) {

    fun indexDirectory(dagDir: Path) {
        Files.walk(dagDir)
            .filter { it.extension in listOf("py", "yaml", "sql") }
            .forEach { file -> indexFile(file) }
    }

    private fun indexFile(path: Path) {
        val content = Files.readString(path)
        val metadata = Metadata.from(mapOf(
            "file" to path.name,
            "path" to path.toString(),
            "type" to path.extension
        ))
        val document = Document.from(content, metadata)

        // Chunking: split into blocks of ~50 lines with overlap
        val splitter = DocumentByLineSplitter(50, 10)
        val segments = splitter.split(document)

        // Compute embeddings in batch and store them
        val embeddings = embeddingModel.embedAll(segments).content()
        embeddingStore.addAll(embeddings, segments)

        println("Indexed: ${path.name} → ${segments.size} chunks")
    }
}
