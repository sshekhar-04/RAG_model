package com.example.demo.controller;

import com.example.demo.sevice.IngestionService;
import com.example.demo.sevice.RagChatService;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/ai")
public class QnAcontroller {

        private final IngestionService ingestionService;
        private final RagChatService chatService;
        private final VectorStore vectorStore;

        public QnAcontroller(IngestionService ingestionService, RagChatService chatService, VectorStore vectorStore) {
            this.ingestionService = ingestionService;
            this.chatService = chatService;
            this.vectorStore=vectorStore;
        }

        @PostMapping("/ingest")
        public String uploadPdf(@RequestParam("file") MultipartFile file) {
            ingestionService.ingest(file.getResource());
            return "PDF ingested successfully!";
        }

        @GetMapping("/ask")
        public String ask(@RequestParam String question) {
            return chatService.chatWithPdf(question, vectorStore);
        }

}
