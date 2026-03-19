package com.example.dagrag.rag

import dev.langchain4j.data.segment.TextSegment
import dev.langchain4j.model.chat.ChatModel
import dev.langchain4j.model.embedding.EmbeddingModel
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever
import dev.langchain4j.service.AiServices
import dev.langchain4j.store.embedding.EmbeddingStore

// LangChain4j magic: declare an interface — get a working implementation
interface DagAssistant {
  fun answer(question: String): String
}

class DagRagService(
  chatModel: ChatModel,
  embeddingModel: EmbeddingModel,
  embeddingStore: EmbeddingStore<TextSegment>
) {

  private val assistant: DagAssistant

  init {
    val retriever = EmbeddingStoreContentRetriever.builder()
      .embeddingStore(embeddingStore)
      .embeddingModel(embeddingModel)
      .maxResults(5)          // top-5 most relevant chunks
      .minScore(0.65)         // relevance threshold
      .build()

    assistant = AiServices.builder(DagAssistant::class.java)
      .chatModel(chatModel)
      .contentRetriever(retriever)
      .systemMessage("""
                You are an expert on Apache Airflow DAG pipelines.
                Answer questions based on the provided DAG code and configs.
                Be specific: mention DAG IDs, task IDs, schedules, owners.
                If you can't find the answer in the context, say so clearly.
            """.trimIndent())
      .build()
  }

  fun query(question: String): String = assistant.answer(question)
}
