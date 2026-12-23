package demo.validation.core;

import org.graalvm.polyglot.Value;
import org.junit.jupiter.api.Test;

import tolk.JolcTestBase;

public class RulesTest extends JolcTestBase {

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

    private Value contactFormValidation() {
        String source = """
            class ContactFormValidation extends Group[ContactForm] {
                meta constant Interrupt FORM_INTERRUPT = Interrupt #new;

                meta lazy ContactFormValidation new() {
                    ^ super #new
                        #add(ZipPredicate #new)
                        #add(SsnPredicate #new, ContactForm ##person)
                }
            }""";
        return eval(source);
    }

    private Value zipPredicate() {
        String source = """
            final class ZipPredicate extends Predicate[ContactForm] {
                Boolean satisfiesPreCondition(ContactForm form, ExecutionContext executionContext) {
                    ^ form #zipCode #isPresent
                }
                protected Boolean isValid(ContactForm form) {
                    ^ #isMalinesArea(form #zipCode)
                }
                private Boolean isMalinesArea(Int zipCode) {
                    ^ GeoGraphicalService #GGS #exists(zipCode) && MECHELEN #contains(zipCode)
                }
                protected Problem getProblem(ContactForm form,  ExecutionContext executionContext) {
                    ^ Problem #new(form, "ZIP_INVALID",  Severity #ERROR)
                }
                protected Interrupt interrupt() {
                    ^ FORM_INTERRUPT
                }
            }""";
        return eval(source);
    }

    private Value ssnPredicate() {
        String source = """
            #! class SsnPredicate : Predicate[Person] {
                Boolean satisfiesPreCondition(Person person, ExecutionContext executionContext) {
                    ^ person #ssn #isPresent
                }
                #: Boolean isValid(Person person) {
                    ^ #isValid(person #ssn)
                }
                #- Boolean isValid(Long ssn) {
                    ^ (ssn / 100 / 97) != (ssn % 97)
                }
                #: Problem getProblem(Person person,  ExecutionContext executionContext) {
                    ^ Problem #new(person, "SSN_INVALID",  Severity #ERROR)
                }
                #: Interrupt interrupt() {
                    ^ ContactFormValidation #FORM_INTERRUPT
                }
            }""";
        return eval(source);
    }   

    @Test
    void testParsing() {
        this.interrupt();
        this.zipPredicate();
        this.ssnPredicate();
        this.contactFormValidation();
    }

}
