package com.example.demo.sevice;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RagChatService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    private final SearchRequest baseRequest;

    public RagChatService(ChatClient.Builder builder, VectorStore vectorStore) {
        this.vectorStore = vectorStore;

        // 1. Define the base search settings
        this.baseRequest = SearchRequest.builder()
                .topK(3)
                .similarityThreshold(0.7)
                .build();

        // 2. Build the ChatClient
        this.chatClient = builder.build();
    }

    public String chatWithPdf(String userQuery) {
        // 3. Create a specific search request for this query
        SearchRequest finalRequest = SearchRequest.from(this.baseRequest)
                .query(userQuery)
                .build();

        // 4. Configure the modular RetrievalAugmentationAdvisor
        var ragAdvisor = RetrievalAugmentationAdvisor.builder()
                .documentRetriever(VectorStoreDocumentRetriever.builder()
                        .vectorStore(vectorStore)
                        .similarityThreshold(finalRequest.getSimilarityThreshold())
                        .build())
                .build();

        // 5. Execute the chat with the advisor
        return chatClient.prompt()
                .user(userQuery)
                .advisors(ragAdvisor)
                .call()
                .content();
    }
}