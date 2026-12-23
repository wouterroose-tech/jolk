package demo.validation.core;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.graalvm.polyglot.Value;
import org.junit.jupiter.api.Test;

import tolk.JolcTestBase;

public class ExecutionContextTest  extends JolcTestBase {

    private Value issueType() {
        String source = """
            ~ demo.validation.core;
            record Problem {
                Object subject;
                String message;
                Severity level;
                Boolean concerns(Object subject) { ^ #subject == subject }
                Boolean match(Severity level) { ^ #level == level }
            }""";
        return eval(source);
    }

    private Value levelEnum() {
        String source = """
            ~ demo.validation.core;
            enum Severity {
                ERROR; WARNING; INFO; DEBUG;
                Boolean isError() { ^ self == ERROR }
            }""";  
        return eval(source);
    }

    private Value executionContext() {
        String source = """
            ~ demo.validation.core;
            & java.util.function.Predicate;
            & java.util.ArrayList;
            & demo.validation.core.Severity.WARNING;
            class ExecutionContext {
                stable ArrayList[Problem] issues = #[];
                Self add(Object subject, Problem issue) {
                    #issues #add(issue)
                }
                Boolean hasProblem() {
                    ^ !#issues #isEmpty
                }
                Boolean hasError() {
                    ^ #hasMatch { i -> i #level #isError }
                }
                Boolean hasWarning() {
                    ^ #hasMatch { i -> i #match(WARNING) }
                }
                Boolean hasProblem(Object subject) {
                    ^ #hasMatch { i -> i #concerns(subject) }
                }
                private Boolean hasMatch(Predicate[Problem] p) {
                    ^ #issues #anyMatch(p)
                }
            }""";  
        return eval(source);
    }

    @Test
    void testParsing() {
        this.issueType();
        this.levelEnum();
        this.executionContext();
    }

    @Test
    void testProblem() {
        Value levelClass = this.levelEnum();
        Value issueClass = this.issueType();
        Value level = levelClass.getMember("ERROR");
        Value issue = issueClass.invokeMember("new", null, "Test message", level);
        Value context = this.executionContext().invokeMember("new");
        assertFalse(context.invokeMember("hasProblem").asBoolean());
        assertFalse(context.invokeMember("hasError").asBoolean());
        assertFalse(context.invokeMember("hasWarning").asBoolean());

        // ERROR
        context.invokeMember("add", null, issue);
        assertTrue(context.invokeMember("hasProblem").asBoolean());
        assertTrue(context.invokeMember("hasError").asBoolean());
        assertFalse(context.invokeMember("hasWarning").asBoolean());

        // WARNING
        level = levelClass.getMember("WARNING");
        issue = issueClass.invokeMember("new", null, "Test message", level);
        context.invokeMember("add", null, issue);
        assertTrue(context.invokeMember("hasWarning").asBoolean());
    }

}
