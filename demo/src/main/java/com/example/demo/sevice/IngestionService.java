package com.example.demo.sevice;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IngestionService {

    private final VectorStore vectorStore;

    public IngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void ingest(Resource pdfResource) {

        var pdfReader = new PagePdfDocumentReader(pdfResource);
        List<Document> rawDocuments = pdfReader.get();


        TokenTextSplitter splitter = new TokenTextSplitter(
                800,
                200,
                100,
                1000,
                true,
                List.of('.', '!', '?', '\n')
        );


        List<Document> splitDocuments = splitter.apply(rawDocuments);


        splitDocuments.forEach(doc ->
                doc.getMetadata().put("source", pdfResource.getFilename())
        );


        vectorStore.accept(splitDocuments);
    }
}