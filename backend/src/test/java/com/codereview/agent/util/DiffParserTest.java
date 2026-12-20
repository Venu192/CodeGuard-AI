package com.codereview.agent.util;

import org.junit.jupiter.api.Test;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class DiffParserTest {

    @Test
    void shouldExtractAccurateAddedLineNumbers() {
        String patch = """
            @@ -10,3 +10,5 @@ public class UserService {
                 public void find() {
            -        String sql = "old";
            +        String sql = "SELECT * FROM users WHERE id=" + id;
            +        System.out.println(sql);
                     return;
            """;

        Set<Integer> added = DiffParser.extractAddedLines(patch);
        assertEquals(Set.of(11, 12), added);

        String annotated = DiffParser.annotatePatchWithLineNumbers(patch);
        assertTrue(annotated.contains("[L11] +        String sql"));
        assertTrue(annotated.contains("[L12] +        System.out.println"));
    }
}
