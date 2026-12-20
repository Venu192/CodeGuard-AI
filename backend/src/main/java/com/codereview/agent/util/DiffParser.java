package com.codereview.agent.util;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses unified Git diffs returned by the GitHub Pull Request Files API.
 * Produces exact added/modified line numbers on the RIGHT (new file) side so that
 * AI-generated line numbers can be strictly verified before persistence or GitHub publishing.
 */
public final class DiffParser {

    private static final Pattern HUNK_HEADER = Pattern.compile("^@@\\s+-\\d+(?:,\\d+)?\\s+\\+(\\d+)(?:,(\\d+))?\\s+@@");

    private DiffParser() {}

    public static Set<Integer> extractAddedLines(String patch) {
        Set<Integer> addedLines = new LinkedHashSet<>();
        if (patch == null || patch.isBlank()) {
            return addedLines;
        }
        String[] lines = patch.split("\\r?\\n");
        int newLineNum = -1;
        for (String line : lines) {
            Matcher matcher = HUNK_HEADER.matcher(line);
            if (matcher.find()) {
                newLineNum = Integer.parseInt(matcher.group(1));
                continue;
            }
            if (newLineNum < 0) {
                continue;
            }
            if (line.startsWith("+") && !line.startsWith("+++")) {
                addedLines.add(newLineNum);
                newLineNum++;
            } else if (line.startsWith("-") && !line.startsWith("---")) {
                // Deleted line does not advance new file line counter
            } else if (line.startsWith("\\")) {
                // "\ No newline at end of file"
            } else {
                newLineNum++;
            }
        }
        return addedLines;
    }

    public static Set<Integer> extractAllVisibleNewLines(String patch) {
        Set<Integer> visibleLines = new LinkedHashSet<>();
        if (patch == null || patch.isBlank()) {
            return visibleLines;
        }
        String[] lines = patch.split("\\r?\\n");
        int newLineNum = -1;
        for (String line : lines) {
            Matcher matcher = HUNK_HEADER.matcher(line);
            if (matcher.find()) {
                newLineNum = Integer.parseInt(matcher.group(1));
                continue;
            }
            if (newLineNum < 0) {
                continue;
            }
            if (line.startsWith("-") && !line.startsWith("---")) {
                continue;
            }
            if (line.startsWith("\\")) {
                continue;
            }
            visibleLines.add(newLineNum);
            newLineNum++;
        }
        return visibleLines;
    }

    public static String annotatePatchWithLineNumbers(String patch) {
        if (patch == null || patch.isBlank()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        String[] lines = patch.split("\\r?\\n");
        int newLineNum = -1;
        for (String line : lines) {
            Matcher matcher = HUNK_HEADER.matcher(line);
            if (matcher.find()) {
                newLineNum = Integer.parseInt(matcher.group(1));
                sb.append(line).append("\n");
                continue;
            }
            if (newLineNum < 0) {
                sb.append(line).append("\n");
                continue;
            }
            if (line.startsWith("+") && !line.startsWith("+++")) {
                sb.append(String.format("[L%d] %s%n", newLineNum, line));
                newLineNum++;
            } else if (line.startsWith("-") && !line.startsWith("---")) {
                sb.append(String.format("[DEL] %s%n", line));
            } else if (line.startsWith("\\")) {
                sb.append(line).append("\n");
            } else {
                sb.append(String.format("[L%d] %s%n", newLineNum, line));
                newLineNum++;
            }
        }
        return sb.toString();
    }

    public static String extractAddedCodeOnly(String patch) {
        if (patch == null || patch.isBlank()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String line : patch.split("\\r?\\n")) {
            if (line.startsWith("+") && !line.startsWith("+++")) {
                sb.append(line.substring(1)).append("\n");
            }
        }
        return sb.toString();
    }
}
