package com.rag.App.service;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RagService {
    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    public RagService(VectorStore vectorStore, ChatClient.Builder builder) {
        this.vectorStore = vectorStore;
        this.chatClient = builder.build();
    }

    public void ingest(List<Document> docs) {
        vectorStore.add(docs);
    }

    public String ask(String question) {
        List<Document> docs = vectorStore.similaritySearch(
                SearchRequest.builder().query(question).topK(4).build());
        String context = docs.stream().map(Document::getText).collect(Collectors.joining("\n---\n"));
        String prompt = "Sirf neeche diye gaye context se jawab do. Agar context me nahi hai to 'Mujhe is document me nahi mila' bolo.\n\nContext:\n" + context + "\n\nQuestion: " + question;
        return chatClient.prompt(prompt).call().content();
    }
}