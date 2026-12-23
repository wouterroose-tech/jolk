package test;

import org.graalvm.polyglot.Value;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import jolk.test.TestRunner;

/// # TestRunner
///
/// run the jolk TestRunner, will be replaced by the JolkTestEngine for the JUnit test framework
///
/// @author Wouter Roose
///
public class DemoTestSuite extends TestRunner {

    @BeforeAll
    public static void setUp() {
        jolk.test.TestRunner.setUp();
        // examples
        load("/examples/Circle.jolk");
        load("/examples/Complex.jolk");
        // domain
        load("/demo/validation/domain/ContactForm.jolk");
        load("/demo/validation/domain/Document.jolk");
        load("/demo/validation/domain/Person.jolk");
        load("/demo/validation/domain/User.jolk");
        // validation engine
        load("/demo/validation/core/Severity.jolk");
        load("/demo/validation/core/Problem.jolk");
        load("/demo/validation/core/Interrupt.jolk");
        load("/demo/validation/core/ExecutionContext.jolk");
        load("/demo/validation/core/Node.jolk");
        load("/demo/validation/core/SubNode.jolk");
        load("/demo/validation/core/SubNodes.jolk");
        load("/demo/validation/core/Constraint.jolk");
        load("/demo/validation/core/Predicate.jolk");
        load("/demo/validation/core/Group.jolk");
        // business services
        load("/demo/validation/services/City.jolk");
        load("/demo/validation/services/GeoGraphicalService.jolk");
        load("/demo/validation/services/UserManager.jolk");
        load("/demo/validation/services/UserRepository.jolk");
        // mock
        load("/mock/UserRepositoryMock.jolk");
        // demonstrators
        load("/demonstrators/CollectionLiteralDemonstrator.jolk");
        load("/demonstrators/CoreCollectionDemonstrator.jolk");
        // validation rules
        load("/demo/validation/rules/SsnValidation.jolk");
        load("/demo/validation/rules/ZipValidation.jolk");
        load("/demo/validation/rules/DocumentValidation.jolk");
        load("/demo/validation/rules/ContactFormValidation.jolk");
    }
    
    @Test
    @Disabled
    public void runAllTests() {
        load("/examples/CircleTest.jolk");
        load("/examples/ComplexTest.jolk");
        load("/demo/validation/domain/PersonTest.jolk");
        load("/demo/validation/domain/ContactFormTest.jolk");
        load("/demonstrators/ClassTest.jolk");
        load("/demonstrators/EnumTest.jolk");
        load("/demonstrators/RecordTest.jolk");
        load("/demonstrators/ClosureTest.jolk");
        load("/demonstrators/CollectionLiteralTest.jolk");
        load("/demonstrators/CoreCollectionTest.jolk");
        load("/demonstrators/CoreProtocolTest.jolk");
        load("/demonstrators/EqualityTest.jolk");
        load("/demonstrators/ExceptionHandlingTest.jolk");
        load("/demo/validation/core/SubNodeTest.jolk");
        load("/demo/validation/core/SubNodesTest.jolk");
        load("/demo/validation/core/SeverityTest.jolk");
        load("/demo/validation/core/ProblemTest.jolk");
        load("/demo/validation/rules/DocumentValidationTest.jolk");
        load("/demo/validation/rules/SsnValidationTest.jolk");
        load("/demo/validation/rules/ZipValidationTest.jolk");
        load("/demo/validation/rules/ContactFormValidationTest.jolk");
        load("/mock/MockTest.jolk");
        load("/DemoTestRunner.jolk")
            .invokeMember("new")
            .invokeMember("run");
    }
    
    @Test
    public void runDemonstratorTest() {
        
        Value testClass;

        testClass = load("/demonstrators/ClassTest.jolk");
        runTestClass(testClass);
        
        testClass = load("/demonstrators/ClosureTest.jolk");
        runTestClass(testClass);

        testClass = load("/demonstrators/CollectionLiteralTest.jolk");
        runTestClass(testClass);

        testClass = load("/demonstrators/CoreCollectionTest.jolk");
        runTestClass(testClass);
        
        testClass = load("/demonstrators/EnumTest.jolk");
        runTestClass(testClass);
        
        testClass = load("/demonstrators/EqualityTest.jolk");
        runTestClass(testClass);

        testClass = load("/demonstrators/ExceptionHandlingTest.jolk");
        runTestClass(testClass);
        
        testClass = load("/demonstrators/MetaFieldProjectionTest.jolk");
        runTestClass(testClass);
        
        testClass = load("/demonstrators/PatternMatchingTest.jolk");
        runTestClass(testClass);
        
        testClass = load("/demonstrators/ExpressionTest.jolk");
        runTestClass(testClass);

        testClass = load("/demonstrators/StableAndConstantFieldTest.jolk");
        runTestClass(testClass);

        testClass = load("/demonstrators/PresenceTest.jolk");
        runTestClass(testClass);
        
        testClass = load("/demonstrators/RecordTest.jolk");
        runTestClass(testClass);

        testClass = load("/demonstrators/TernaryExpressionTest.jolk");
        runTestClass(testClass);
    }
    
    // examples
    @Test
    public void runCircleTest() {
        load("/examples/Circle.jolk");
        Value testClass = load("/examples/CircleTest.jolk");
        runTestClass(testClass);
    }
    
    @Test
    public void runComplexTest() {
        load("/examples/Complex.jolk");
        Value testClass = load("/examples/ComplexTest.jolk");
        runTestClass(testClass);
    }
    
    @Test
    public void runDomainTest() {
        Value personTest = load("/demo/validation/domain/PersonTest.jolk");
        runTestClass(personTest);

        Value documentTest = load("/demo/validation/domain/DocumentTest.jolk");
        runTestClass(documentTest);

        Value contactFormTest = load("/demo/validation/domain/ContactFormTest.jolk");
        runTestClass(contactFormTest);
    }
    
    @Test
    public void runValidationTest() {
        Value testClass;
        load("/demo/validation/rules/SsnValidation.jolk");
        testClass = load("/demo/validation/rules/SsnValidationTest.jolk");
        runTestClass(testClass);

        load("/demo/validation/rules/ZipValidation.jolk");
        testClass = load("/demo/validation/rules/ZipValidationTest.jolk");
        runTestClass(testClass);

        load("/demo/validation/rules/DocumentValidation.jolk");
        testClass = load("/demo/validation/rules/DocumentValidationTest.jolk");
        runTestClass(testClass);

        load("/demo/validation/rules/ContactFormValidation.jolk");
        testClass = load("/demo/validation/rules/ContactFormValidationTest.jolk");
        runTestClass(testClass);
    }
    
    @Test
    public void runValidationEngineTest() {
        Value testClass;
        testClass = load("/demo/validation/core/SeverityTest.jolk");
        runTestClass(testClass);
        
        testClass = load("/demo/validation/core/ProblemTest.jolk");
        runTestClass(testClass);
        
        testClass = load("/demo/validation/core/SubNodeTest.jolk");
        runTestClass(testClass);
        
        testClass = load("/demo/validation/core/SubNodesTest.jolk");
        runTestClass(testClass);
    }
    
    @Test
    public void runMockTest() {
        Value testClass;
        testClass = load("/mock/MockTest.jolk");
        runTestClass(testClass);
    }

}