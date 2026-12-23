package demo.validation;

import static org.junit.jupiter.api.Assertions.assertFalse;

import org.graalvm.polyglot.Value;
import org.junit.jupiter.api.Test;

import tolk.JolcTestBase;

public class EngineTest extends JolcTestBase {
    
    private Value subNodesValidation() {
        String source = """
            package final class SubNodeConstraint[T, R] extends Node[T] {
                Function[T, List[R]] supplier;
                Constraint[R] constraint;
                @Override
                accept(T subject, E executionContext) {
                    #delegate(#supplier #apply(subject), executionContext);
                }
                private delegate(List[R] subNodes, E executionContext) {
                    subNodes #isEmpty {^self};
                    { StructuredTaskScope #open(Joiner #allSuccessfulOrThrow) }
                        #try { scope ->
                            subNodes #forEach {subNode -> scope #fork {#constraint #accept(subNode, executionContext) } };
                            scope #join }
                        #catch { InterruptedException e ->
                            Thread #currentThread #interrupt;
                            RuntimeException #new("Validation interrupted.", e) #throw }
                }
            }""";
        return eval(source);
    }
    
    private Value subNodeRequirement() {
        String source = """
            protocol SubNodeRequirement[T, R] {
                Group[T] add(Constraint[R] validation);
            }""";
        return eval(source);
    }
    
    private Value subNodeRequirementBridge() {
        String source = """
            package final class SubNodeValRequirementBridge[T, R] implements SubNodeValRequirement[T, R] {
                Group[T] master;
                Function[T, R] supplier;
                final Group[T] add(Constraint[R] validation) {
                    // Construct the internal node and revert to master
                    #master #add(SubNodeConstraint[T, R] #new(#supplier, #validation))
                }
            }""";
        return eval(source);
    }
    
    private Value subNodeValidation() {
        String source = """
            package final class SubNodeConstraint[T, R] extends Node[T] {
                Function[T, R] supplier;
                Constraint[R] constraint;
                @Override
                accept(T subject, ExecutionContext executionContext) {
                    #supplier #apply(subject) #ifPresent { subNode -> #constraint #accept(subNode, executionContext) }
                }
            }""";
        return eval(source);
    }
    
    private Value predicate() {
        String source = """
            abstract class Predicate[T] extends Constraint[T] {

                @Override
                package final doAccept(T subject, ExecutionContext executionContext) {
                    (#isValid(subject)) ? { ^ self };
                    executionContext #add(subject, #getProblem(subject, executionContext));
                    #interrupt #ifPresent { i -> i #throw }
                }

                /// Returns true when the predicate is violated for the given subject.
                protected abstract Boolean isValid(T subject);

                /// Creates the issue to add when the predicate fails for the given subject.
                protected abstract Problem getProblem(T subject, ExecutionContext executionContext);
            }""";
        return eval(source);
    }
    
    private Value node() {
        String source = """
            package abstract class Node[T] {

                /// Visits this node with the given subject and execution context.
                package abstract accept(T subject, ExecutionContext executionContext);
            }""";
        return eval(source);
    }
    
    private Value validation() {
        String source = """
            package abstract class Constraint[T] extends Node[T] {
                protected Boolean satisfiesPreCondition(T subject, ExecutionContext executionContext) {
                    ^ true
                }
                package final accept(T subject, ExecutionContext executionContext) {
                    #satisfiesPreCondition(subject, executionContext) ? #doAccept(subject, executionContext)
                }
                protected Interrupt interrupt() {
                    ^ Interrupt #NO_INTERRUPT
                }
            }""";
        return eval(source);
    }
    
    private Value validationSuite() {
        String source = """
            abstract class Group[T] extends Constraint[T] {
                stable Array[Node[T]] nodes = #[];
                final add(Predicate[T] predicate) {
                    #nodes #add(predicate)
                }
                package final [R] add(SubNodeConstraint[T, R] suite) {
                    #nodes #add(suite)
                }
                final [R] SubNodeValRequirement[T, R] subject(Function[T, R] supplier) {
                    ^ SubNodeValRequirementBridge[T, R] #new(self, #supplier)
                }
                final validate(T subject, ExecutionContext executionContext) {
                    { #accept(subject, executionContext) }
                        #catch { Interrupt e -> /* ignore */ }
                }
                package final doAccept(T subject, ExecutionContext executionContext) {
                    { #nodes #forEach { node -> node #accept(subject, executionContext) } }
                        #catch { 
                            // the further validation is ignored on an interrupt
                            Interrupt e ->  (e != #interrupt) ? e #throw
                            // no action required, the containing node will resume the validation
                        }
                }
            }""";
        return eval(source);
    }

    private Value interrupt() {
        String source = """
            final class Interrupt extends RuntimeException {
                meta constant Interrupt HALT = Interrupt #new;
                meta Interrupt new() {
                    // Removes the overhead; the identity is now a lightweight flow-control signal.
                    // Disable stack trace (writableStackTrace' = false) for performance.
                    ^super #new("Validation Halt", null, false, false)
                }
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
                    ^ #hasMatch {i -> i #level #isError }
                }
                Boolean hasWarning() {
                    ^ #hasMatch {i -> i #match(WARNING) }
                }
                Boolean hasProblem(Object subject) {
                    ^ #hasMatch {i -> i #concerns(subject)}
                }
                private Boolean hasMatch(Predicate[Problem] p) {
                    ^ #issues #anyMatch(p)
                }
            }""";  
        return eval(source);
    }

    @Test
    void test() {
        this.interrupt();
        this.subNodesValidation();
        this.subNodeRequirement();
        this.subNodeRequirementBridge();
        this.subNodeValidation();
        this.predicate();
        this.node();
        this.validation();
        Value ruleSuiteClass = this.validationSuite();
        Value ruleSuite = ruleSuiteClass.invokeMember("new");
        Value context = this.executionContext().invokeMember("new");
        ruleSuite.invokeMember("validate" , null, context);
        assertFalse(context.invokeMember("hasProblem").asBoolean());
    }

}
