package demo.validation.core;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.graalvm.polyglot.Value;
import org.junit.jupiter.api.Test;

import tolk.JolcTestBase;

public class ProblemTest extends JolcTestBase {

    private Value issueType() {
        String source = """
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
            enum Severity {
                ERROR; WARNING; INFO; DEBUG; 

                Boolean isError() { ^ self == ERROR }
                Boolean isWarning() { ^ self == WARNING }
                Boolean isInfo() { ^ self == INFO }
                Boolean isDebug() { ^ self == DEBUG }
            }""";  
        return eval(source);
    }

    private Value issueTest() {
        String source = """
            class ProblemTest {
                Boolean test_getProblem() {
                    Problem issue = Problem #new(null, "INVALID",  Severity #ERROR);
                    ^ issue #message == "INVALID"  && issue #level #isError
                }
            }""";  
        return eval(source);
    }

    @Test
    void testParsing() {
        this.issueType();
        this.levelEnum();
        this.issueTest();
    }

    @Test
    void testProblem() {
        Value level = this.levelEnum().getMember("ERROR");
        Value issue = this.issueType().invokeMember("new", null, "Test message", level);
        assertTrue(issue.invokeMember("match", level).asBoolean());
    }

    @Test
    public void test_getProblem() {
        this.issueType();
        this.levelEnum();
        Value testInstance = this.issueTest().invokeMember("new");
        assertTrue(testInstance.invokeMember("test_getProblem").asBoolean());
    }

}
