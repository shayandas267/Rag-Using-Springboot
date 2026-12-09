package com.rag.App.service;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@Service
public class DocumentService {

    private final VectorStore vectorStore;

    public DocumentService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public String uploadPdf(MultipartFile file) throws Exception {
        String name = file.getOriginalFilename().toLowerCase();
        List<Document> docs;

        if (name.endsWith(".pdf")) {
            PagePdfDocumentReader reader = new PagePdfDocumentReader(new ByteArrayResource(file.getBytes()));
            docs = reader.get();

        } else if (name.endsWith(".txt") || name.endsWith(".md") || name.endsWith(".csv")) {
            TextReader reader = new TextReader(new ByteArrayResource(file.getBytes()));
            docs = reader.get();

        } else if (name.endsWith(".docx")) {
            docs = List.of(new Document(readDocx(file.getBytes())));

        } else {
            return "Sirf PDF, TXT, MD, CSV, DOCX allowed hai";
        }

        var splitter = TokenTextSplitter.builder()
                .withChunkSize(500)
                .withMinChunkSizeChars(350)
                .withMinChunkLengthToEmbed(5)
                .withMaxNumChunks(10000)
                .withKeepSeparator(true)
                .build();

        List<Document> chunks = splitter.apply(docs);
        vectorStore.add(chunks);
        return "Upload ho gaya. Total chunks: " + chunks.size();
    }

    private String readDocx(byte[] bytes) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (XWPFDocument doc = new XWPFDocument(new java.io.ByteArrayInputStream(bytes))) {
            for (XWPFParagraph p : doc.getParagraphs()) {
                sb.append(p.getText()).append("\n");
            }
        }
        return sb.toString();
    }
}