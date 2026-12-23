package demo.validation.rules;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.graalvm.polyglot.Value;
import org.junit.jupiter.api.Test;

import tolk.JolcTestBase;

public class SsnValidationTest  extends JolcTestBase {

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

    private Value context() {
        String source = """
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
                    ^ #hasMatch {i -> i #level #isError }
                }
                Boolean hasWarning() {
                    ^ #hasMatch {i -> i #match(WARNING) }
                }
                Boolean hasProblem(Object subject) {
                    ^ #hasMatch {i -> i #concerns(subject) }
                }
                private Boolean hasMatch(Predicate[Problem] p) {
                    ^ #issues #anyMatch(p)
                }
            }""";  
        return eval(source);
    }

    private Value interrupt() {
        String source = """
            ~ test;
            class Interrupt extends RuntimeException {
                meta constant Interrupt HALT = Interrupt #new;
                meta Interrupt new() {
                    ^super #new("Validation Halt", null, false, false)
                }   
            }""";
        return eval(source);
    }

    private Value validation() {
        String source = """
            package abstract class Constraint[T] {
                protected Boolean satisfiesPreCondition(T subject, ExecutionContext executionContext) {
                    ^ true
                }
                @Override
                package final accept(T subject, ExecutionContext executionContext) {
                    #satisfiesPreCondition(subject, executionContext) ? { #doAccept(subject, executionContext) }
                }
                package abstract doAccept(T subject, ExecutionContext executionContext);
                protected Interrupt interrupt() {
                    ^ Interrupt #NO_INTERRUPT
                }
            }""";
        return eval(source);
    }

    private Value predicate() {
        String source = """
            abstract class Predicate[T] extends Constraint[T] {
                package final doAccept(T subject, ExecutionContext executionContext) {
                    #isValid(subject) ? { ^ self };
                    executionContext #add(subject, #getProblem(subject, executionContext));
                    #interrupt #ifPresent { i -> i #throw }
                }
                protected abstract Boolean isValid(T subject);
                protected abstract Problem getProblem(T subject, ExecutionContext executionContext);
            }""";
        return eval(source);
    }

    private Value SsnPredicate() {
        String source = """
            + demo.validation.domain.Person;
            #! class SsnPredicate : Predicate[Person] {
                #: Boolean isValid(Person person) {
                    ^ #isValid(person #ssn)
                }
                #- Boolean isValid(Long ssn) {
                    ^ 97 - ((ssn / 100) % 97) == (ssn % 100)
                }
                #: Problem getProblem(Person person,  ExecutionContext executionContext) {
                    ^ Problem #new(person, "SSN_INVALID",  Severity #ERROR)
                }
                #: Interrupt interrupt() {
                    ^ FORM_INTERRUPT
                }
            }""";
        return eval(source);
    }

    private Value person() {
        String source = """
            ~ demo.validation.domain;
            public class Person {
                Long ssn;
            }""";
        return eval(source);
    }

    private Value testSsnPredicate() {
        String source = """
            + demo.validation.domain.Person;
            public class Test {
                Boolean test() {
                    ExecutionContext context = ExecutionContext #new;
                    // Use a valid SSN logic: 800101035 -> 97 - (8001010 % 97) = 35
                    Person person = Person #new #ssn(800101035);
                    SsnPredicate #new #accept(person, context);
                    ^ !context #hasProblem
                }
            }""";
        return eval(source);
    }

    @Test
    void testParsing() {
        this.issueType();
        this.context();
        this.levelEnum();
        this.person();
        this.interrupt();
        this.validation();
        this.predicate();
        this.SsnPredicate();
        this.testSsnPredicate();
    }

    @Test
    void test() {
        this.issueType();
        this.context();
        this.levelEnum();
        this.person();
        this.interrupt();
        this.validation();
        this.predicate();
        this.SsnPredicate();
        Value test = this.testSsnPredicate().invokeMember("new");
        assertTrue(test.invokeMember("test").asBoolean());
    }

}
