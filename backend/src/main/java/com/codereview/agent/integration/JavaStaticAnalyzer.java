package com.codereview.agent.integration;

import com.codereview.agent.dto.github.PrFileDto;
import com.codereview.agent.dto.review.AiIssuePayload;
import com.codereview.agent.util.DiffParser;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.stmt.CatchClause;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Performs deterministic static and security analysis on changed PR files.
 * Uses JavaParser AST inspection when valid Java compilation units are available,
 * plus targeted pattern checks on unified diff added lines.
 */
@Component
public class JavaStaticAnalyzer {

    private static final Logger log = LoggerFactory.getLogger(JavaStaticAnalyzer.class);

    private static final Pattern SQL_CONCAT_PATTERN = Pattern.compile(
        "(?i)(SELECT|INSERT|UPDATE|DELETE)\\s+.*[\"'`]\\s*\\+\\s*[a-zA-Z_][a-zA-Z0-9_]*"
    );
    private static final Pattern HARDCODED_SECRET_PATTERN = Pattern.compile(
        "(?i)(password|passwd|secret|api[_-]?key|access[_-]?token|private[_-]?key)\\s*[:=]\\s*[\"'][^\"']{6,}[\"']"
    );
    private static final Pattern SYSTEM_OUT_PATTERN = Pattern.compile("System\\.(out|err)\\.print");
    private static final Pattern EVAL_PATTERN = Pattern.compile("\\b(eval|exec|Runtime\\.getRuntime\\(\\)\\.exec)\\s*\\(");
    private static final Pattern EMPTY_CATCH_PATTERN = Pattern.compile("catch\\s*\\([^)]+\\)\\s*\\{\\s*}");

    public List<AiIssuePayload> analyzeFiles(List<PrFileDto> files) {
        List<AiIssuePayload> findings = new ArrayList<>();
        if (files == null) {
            return findings;
        }
        for (PrFileDto file : files) {
            if (file.getPatch() == null || file.getPatch().isBlank()) {
                continue;
            }
            findings.addAll(analyzePatchLines(file));
        }
        return findings;
    }

    public List<AiIssuePayload> analyzeJavaSource(String fileName, String fullSource) {
        List<AiIssuePayload> findings = new ArrayList<>();
        if (fileName == null || !fileName.endsWith(".java") || fullSource == null || fullSource.isBlank()) {
            return findings;
        }
        try {
            CompilationUnit cu = StaticJavaParser.parse(fullSource);

            cu.findAll(CatchClause.class).forEach(cc -> {
                if (cc.getBody().getStatements().isEmpty()) {
                    AiIssuePayload issue = new AiIssuePayload();
                    issue.setFileName(fileName);
                    cc.getBegin().ifPresent(pos -> issue.setLineNumber(pos.line));
                    issue.setTitle("Empty catch block swallows exception");
                    issue.setDescription("A catch block for " + cc.getParameter().getType() + " has no statements.");
                    issue.setSeverity("HIGH");
                    issue.setCategory("EXCEPTION_HANDLING");
                    issue.setWhyProblem("Swallowing exceptions hides production failures and makes debugging difficult.");
                    issue.setRecommendedSolution("Log the exception with context, rethrow as a domain exception, or handle recovery explicitly.");
                    issue.setSuggestedCode("catch (" + cc.getParameter() + ") {\n    log.error(\"Operation failed\", " + cc.getParameter().getNameAsString() + ");\n    throw new IllegalStateException(\"Operation failed\", " + cc.getParameter().getNameAsString() + ");\n}");
                    issue.setEvidence(cc.toString().lines().findFirst().orElse("catch block"));
                    findings.add(issue);
                }
            });

            cu.findAll(MethodDeclaration.class).forEach(method -> {
                if (method.getBegin().isPresent() && method.getEnd().isPresent()) {
                    int length = method.getEnd().get().line - method.getBegin().get().line + 1;
                    if (length > 80) {
                        AiIssuePayload issue = new AiIssuePayload();
                        issue.setFileName(fileName);
                        issue.setLineNumber(method.getBegin().get().line);
                        issue.setTitle("Overly long method (" + length + " lines): " + method.getNameAsString());
                        issue.setDescription("Method '" + method.getNameAsString() + "' spans " + length + " lines.");
                        issue.setSeverity("LOW");
                        issue.setCategory("MAINTAINABILITY");
                        issue.setWhyProblem("Large methods reduce readability, increase cyclomatic complexity, and complicate unit testing.");
                        issue.setRecommendedSolution("Decompose the method into smaller, cohesive helper methods with clear single responsibilities.");
                        issue.setEvidence("Method declaration: " + method.getDeclarationAsString());
                        findings.add(issue);
                    }
                }
            });
        } catch (Exception ex) {
            log.debug("JavaParser could not parse full AST for {}: {}", fileName, ex.getMessage());
        }
        return findings;
    }

    private List<AiIssuePayload> analyzePatchLines(PrFileDto file) {
        List<AiIssuePayload> findings = new ArrayList<>();
        String annotated = DiffParser.annotatePatchWithLineNumbers(file.getPatch());
        Pattern linePrefix = Pattern.compile("^\\[L(\\d+)]\\s+\\+(.*)$");

        for (String rawLine : annotated.split("\\r?\\n")) {
            Matcher lm = linePrefix.matcher(rawLine);
            if (!lm.matches()) {
                continue;
            }
            int lineNum = Integer.parseInt(lm.group(1));
            String code = lm.group(2).trim();
            if (code.startsWith("//") || code.startsWith("*") || code.startsWith("/*")) {
                continue;
            }

            if (SQL_CONCAT_PATTERN.matcher(code).find()) {
                findings.add(buildIssue(
                    file.getFilename(), lineNum,
                    "Potential SQL injection via string concatenation",
                    "SQL query appears to concatenate dynamic variables directly into the query string.",
                    "CRITICAL", "SQL_INJECTION",
                    "Attackers can inject arbitrary SQL syntax to read, modify, or delete database records.",
                    "Use parameterized queries / PreparedStatement / Spring Data JPA bound parameters instead.",
                    code,
                    "// Replace concatenation with bound parameters, e.g.:\n// @Query(\"SELECT u FROM User u WHERE u.email = :email\")",
                    code
                ));
            }

            if (HARDCODED_SECRET_PATTERN.matcher(code).find()
                && !code.contains("example") && !code.contains("placeholder") && !code.contains("System.getenv")
                && !code.contains("${")) {
                findings.add(buildIssue(
                    file.getFilename(), lineNum,
                    "Possible hardcoded credential or secret",
                    "A variable resembling a password, API key, or token is assigned a literal string value.",
                    "CRITICAL", "SECURITY",
                    "Hardcoded secrets committed to version control can be leaked to anyone with repository access.",
                    "Load secrets from environment variables, Vault, or external configuration files excluded by .gitignore.",
                    code,
                    "String secret = System.getenv(\"API_SECRET\");",
                    code
                ));
            }

            if (EVAL_PATTERN.matcher(code).find()) {
                findings.add(buildIssue(
                    file.getFilename(), lineNum,
                    "Dangerous dynamic execution call detected",
                    "Direct call to eval/exec or Runtime.exec was added.",
                    "HIGH", "SECURITY",
                    "Passing untrusted input to dynamic execution can allow remote code execution (RCE).",
                    "Avoid dynamic code execution or strictly allowlist commands and sanitize arguments.",
                    code,
                    "// Use safe APIs or ProcessBuilder with validated, constant argument lists.",
                    code
                ));
            }

            if (file.getFilename().endsWith(".java") && SYSTEM_OUT_PATTERN.matcher(code).find()) {
                findings.add(buildIssue(
                    file.getFilename(), lineNum,
                    "Console printing used instead of structured logger",
                    "System.out/System.err call added in Java source file.",
                    "LOW", "BEST_PRACTICE",
                    "System.out bypasses log levels, structured formatting, correlation IDs, and log rotation.",
                    "Use SLF4J Logger (log.info / log.warn / log.error) instead.",
                    code,
                    "log.info(\"Your message here\");",
                    code
                ));
            }

            if (EMPTY_CATCH_PATTERN.matcher(code).find()) {
                findings.add(buildIssue(
                    file.getFilename(), lineNum,
                    "Empty catch block suppresses errors",
                    "An exception is caught and silently ignored.",
                    "HIGH", "EXCEPTION_HANDLING",
                    "Swallowing exceptions conceals runtime failures and complicates root-cause analysis.",
                    "Log the error with context and handle or rethrow appropriately.",
                    code,
                    "catch (Exception ex) {\n    log.error(\"Unexpected error\", ex);\n    throw ex;\n}",
                    code
                ));
            }
        }
        return findings;
    }

    private AiIssuePayload buildIssue(String file, int line, String title, String desc,
                                      String severity, String category, String why, String solution,
                                      String original, String suggested, String evidence) {
        AiIssuePayload p = new AiIssuePayload();
        p.setFileName(file);
        p.setLineNumber(line);
        p.setTitle(title);
        p.setDescription(desc);
        p.setSeverity(severity);
        p.setCategory(category);
        p.setWhyProblem(why);
        p.setRecommendedSolution(solution);
        p.setOriginalCode(original);
        p.setSuggestedCode(suggested);
        p.setEvidence(evidence);
        return p;
    }
}
