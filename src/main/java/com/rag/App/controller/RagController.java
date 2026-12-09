package com.rag.App.controller;
import com.rag.App.service.DocumentService;
import com.rag.App.service.RagService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin("*")
public class RagController {
    private final RagService ragService;
    private final DocumentService docService;
    public RagController(RagService rs, DocumentService ds) { this.ragService = rs; this.docService = ds; }

    @PostMapping("/upload")
    public Map<String,String> upload(@RequestParam("file") MultipartFile file) throws Exception {
        String msg = docService.uploadPdf(file);
        return Map.of("message", msg);
    }

    @PostMapping("/ask")
    public Map<String,String> ask(@RequestBody Map<String,String> body) {
        return Map.of("answer", ragService.ask(body.get("question")));
    }
}