package com.example.demo.sevice;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

@Service
public class RagChatService {

    private final ChatClient chatClient;
    private final SearchRequest baseRequest;

    public RagChatService(ChatClient.Builder builder, VectorStore vectorStore) {

        this.baseRequest = SearchRequest.builder()
                .topK(3)
                .similarityThreshold(0.7)
                .build();

        // 2. Initialize the client
        this.chatClient = builder.build();
    }

    public String chatWithPdf(String userQuery, VectorStore vectorStore) {

        SearchRequest finalRequest = SearchRequest.from(this.baseRequest)
                .query(userQuery)
                .build();

        return chatClient.prompt()
                .user(userQuery)
                .advisors(QuestionAnswerAdvisor.builder(vectorStore)
                        .searchRequest(finalRequest)
                        .build())
                .call()
                .content();
    }
}