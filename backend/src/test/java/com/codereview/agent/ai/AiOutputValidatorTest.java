package com.codereview.agent.ai;

import com.codereview.agent.dto.github.PrFileDto;
import com.codereview.agent.dto.review.AiIssuePayload;
import com.codereview.agent.entity.IssueSeverity;
import com.codereview.agent.entity.ReviewIssue;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AiOutputValidatorTest {

    @Test
    void shouldNullOutUnverifiedLinesAndDropUnknownFiles() {
        PrFileDto file = new PrFileDto();
        file.setFilename("src/App.java");
        file.setPatch("@@ -1,2 +1,3 @@\n class App {\n+  int x = 1;\n }");

        AiIssuePayload valid = new AiIssuePayload();
        valid.setFileName("src/App.java");
        valid.setLineNumber(2);
        valid.setTitle("Unused variable");
        valid.setDescription("Variable x is never used");
        valid.setSeverity("LOW");
        valid.setCategory("BEST_PRACTICE");

        AiIssuePayload badLine = new AiIssuePayload();
        badLine.setFileName("src/App.java");
        badLine.setLineNumber(999);
        badLine.setTitle("Invented line issue");
        badLine.setDescription("Claims line 999 has a bug");
        badLine.setSeverity("HIGH");
        badLine.setCategory("LOGIC_BUG");

        AiIssuePayload unknownFile = new AiIssuePayload();
        unknownFile.setFileName("src/Ghost.java");
        unknownFile.setLineNumber(1);
        unknownFile.setTitle("Hallucinated file");
        unknownFile.setDescription("Not in PR");
        unknownFile.setSeverity("CRITICAL");

        AiOutputValidator validator = new AiOutputValidator();
        List<ReviewIssue> result = validator.validateAndConvert(List.of(valid, badLine, unknownFile), List.of(file), "AI_LLM");

        assertEquals(2, result.size());
        assertEquals(2, result.get(0).getLineNumber());
        assertTrue(result.get(0).isLineVerified());
        assertEquals(IssueSeverity.LOW, result.get(0).getSeverity());

        assertNull(result.get(1).getLineNumber());
        assertFalse(result.get(1).isLineVerified());
    }
}
