package com.gler.assignment.controller;

import com.gler.assignment.service.TextReplacementService;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class TextReplaceController {

    private final TextReplacementService textReplacementService;

    public TextReplaceController(TextReplacementService textReplacementService) {
        this.textReplacementService = textReplacementService;
    }

    @GetMapping("/replace")
    public ResponseEntity<String> replaceText(
            @RequestParam 
            @NotNull 
            String text) {
        
        String result = textReplacementService.replaceText(text);
        return ResponseEntity.ok(result);
    }
}
