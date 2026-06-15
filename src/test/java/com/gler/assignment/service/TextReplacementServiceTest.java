package com.gler.assignment.service;

import com.gler.assignment.exception.TextValidationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class TextReplacementServiceTest {

    @Autowired
    private TextReplacementService textReplacementService;

    @Test
    public void testTextLengthLessThanTwo() {
        assertThrows(TextValidationException.class, () -> {
            textReplacementService.replaceText("a");
        });
    }

    @Test
    public void testTextLengthEqualToTwo() {
        String result = textReplacementService.replaceText("ab");
        assertEquals("", result);
    }

    @Test
    public void testTextLengthGreaterThanTwo_Elephant() {
        String result = textReplacementService.replaceText("elephant");
        assertEquals("*lephan$", result);
    }

    @Test
    public void testTextLengthGreaterThanTwo_Home() {
        String result = textReplacementService.replaceText("home");
        assertEquals("*om$", result);
    }

    @Test
    public void testTextWithSpecialCharacters() {
        String result = textReplacementService.replaceText("abc#20xyz");
        assertEquals("*bc#20xy$", result);
    }

    @Test
    public void testTextWithThreeCharacters() {
        String result = textReplacementService.replaceText("abc");
        assertEquals("*b$", result);
    }

    @Test
    public void testLongText() {
        String result = textReplacementService.replaceText("TetingCodeAssignmentProject");
        assertEquals("*etingCodeAssignmentProjec$", result);
    }

    @Test
    public void testTextWithSpaces() {
        String result = textReplacementService.replaceText("My Test Project");
        assertEquals("*y Test Projec$", result);
    }

    @Test
    public void testEmptyString() {
        assertThrows(TextValidationException.class, () -> {
            textReplacementService.replaceText("");
        });
    }
}
