package com.gler.assignment.service;

import com.gler.assignment.exception.TextValidationException;
import com.gler.assignment.util.TextReplacementUtil;
import org.springframework.stereotype.Service;

@Service
public class TextReplacementService {

    public String replaceText(String text) {
        int length = text.length();

        if (length < 2) {
            throw new TextValidationException("Text length must be at least 2 characters");
        }

        if (length == 2) {
            return "";
        }

        return TextReplacementUtil.replaceFirstAndLastCharacters(text);
    }
}
