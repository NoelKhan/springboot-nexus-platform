package com.selfmade.nexus.ai.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * AI insight service using Spring AI.
 *
 * <p>Spring AI abstracts the underlying LLM — swap OpenAI for Ollama by
 * changing the starter dependency and {@code spring.ai} config. Zero code change.
 *
 * <p>Patterns demonstrated:
 * <ul>
 *   <li>ChatClient (fluent API for LLM calls)</li>
 *   <li>System + user message composition</li>
 *   <li>VectorStore + RAG (Retrieval-Augmented Generation)</li>
 *   <li>@Cacheable on LLM responses to reduce cost + latency</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class InsightService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    /**
     * Generates a reflective AI insight for a journal entry.
     *
     * <p>First retrieves semantically similar past entries from the vector store
     * (RAG), then includes them as context so the LLM can identify patterns
     * across multiple entries.
     */
    @Cacheable(value = "ai.insights", key = "#entryId")
    public String generateJournalInsight(String entryId, String entryContent, String userId) {
        // RAG: retrieve semantically similar past entries
        List<String> similarEntries = vectorStore
                .similaritySearch(SearchRequest.builder()
                        .query(entryContent)
                        .topK(3)
                        .filterExpression(userFilter(userId))
                        .build())
                .stream()
                .map(doc -> doc.getText())
                .toList();

        String context = similarEntries.isEmpty() ? ""
                : "\n\nContext from past journal entries:\n" + String.join("\n---\n", similarEntries);

        return chatClient.prompt()
                .system("""
                        You are a thoughtful journalling coach. Your role is to provide
                        reflective, empathetic, and concise insights about journal entries.
                        Focus on patterns, emotional growth, and actionable observations.
                        Be warm and supportive. Keep responses under 150 words.
                        """)
                .user("Please provide an insight for this journal entry: \n\n"
                        + entryContent + context)
                .call()
                .content();
    }

    /**
     * Summarises a list of journal entries for a weekly/monthly digest.
     */
    @Cacheable(value = "ai.summaries", key = "#userId + ':' + #period")
    public String summariseEntries(List<String> entries, String userId, String period) {
        String combinedContent = String.join("\n\n---\n\n", entries);

        return chatClient.prompt()
                .system("""
                        You are a personal journalling assistant. Summarise the given
                        journal entries into a concise, encouraging digest. Highlight:
                        1. Key themes and recurring topics
                        2. Mood trends
                        3. Achievements and wins
                        4. Areas for growth or attention
                        Keep the summary warm, structured, and under 200 words.
                        """)
                .user("Please summarise these " + period + " journal entries:\n\n" + combinedContent)
                .call()
                .content();
    }

    /**
     * Suggests next actions for a CRM deal using AI.
     * Called by the Kafka consumer when a deal changes stage.
     */
    public String suggestDealNextActions(String dealTitle, String fromStage, String toStage) {
        return chatClient.prompt()
                .system("""
                        You are a sales coach. Given a deal that just moved pipeline stages,
                        suggest 3 concrete next actions the salesperson should take.
                        Be specific and actionable. Format as a numbered list.
                        """)
                .user("Deal: '" + dealTitle + "' moved from " + fromStage + " to " + toStage + ". " +
                      "What are the top 3 next actions?")
                .call()
                .content();
    }

    /**
     * Semantic search across the user's journal entries.
     * Uses the VectorStore's cosine similarity search.
     */
    public List<String> semanticSearch(String query, String userId, int topK) {
        return vectorStore
                .similaritySearch(SearchRequest.builder()
                        .query(query)
                        .topK(topK)
                        .filterExpression(userFilter(userId))
                        .build())
                .stream()
                .map(doc -> doc.getText())
                .toList();
    }

    /** Restrict results to one user. Built with the filter DSL, not string
     *  concatenation, so a quote in a username can't alter the filter. */
    private static Filter.Expression userFilter(String userId) {
        return new FilterExpressionBuilder().eq("userId", userId).build();
    }
}
