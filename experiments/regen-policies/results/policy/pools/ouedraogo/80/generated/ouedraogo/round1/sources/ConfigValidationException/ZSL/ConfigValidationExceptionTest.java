package io.smallrye.config;

import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigValidationExceptionTest {

    @Test
    public void testMessageConstructionWithMultipleProblems() {
        Problem p1 = new Problem("first problem");
        Problem p2 = new Problem("second problem");
        Problem[] problems = new Problem[]{p1, p2};

        ConfigValidationException exception = new ConfigValidationException(problems);

        // verify problem count
        assertEquals(2, exception.getProblemCount());

        // verify problems are stored in order
        assertSame(p1, exception.getProblem(0));
        assertSame(p2, exception.getProblem(1));

        // build expected message
        String expected = "Configuration validation failed:" + System.lineSeparator()
                + "\tfirst problem" + System.lineSeparator()
                + "\tsecond problem";

        assertEquals(expected, exception.getMessage());
    }

    @Test
    public void testMessageConstructionWithSingleProblem() {
        Problem p = new Problem("only problem");
        ConfigValidationException exception = new ConfigValidationException(new Problem[]{p});

        assertEquals(1, exception.getProblemCount());
        assertSame(p, exception.getProblem(0));

        String expected = "Configuration validation failed:" + System.lineSeparator()
                + "\tonly problem";

        assertEquals(expected, exception.getMessage());
    }

    @Test
    public void testMessageConstructionWithNoProblems() {
        ConfigValidationException exception = new ConfigValidationException(Problem.NO_PROBLEMS);

        // No problems should give count 0
        assertEquals(0, exception.getProblemCount());

        // Message should end right after the colon, no extra line separator
        String expected = "Configuration validation failed:";
        assertEquals(expected, exception.getMessage());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNullProblemInArray() {
        // The Assert.checkNotNullArrayParam used inside list(...) throws IllegalArgumentException
        // when a null element is found.
        Problem[] problems = new Problem[]{null};
        new ConfigValidationException(problems);
    }

    @Test
    public void testProblemConstructorWithMessage() {
        String msg = "simple message";
        Problem problem = new Problem(msg);

        assertEquals(msg, problem.getMessage());

        // getException should be empty for the public constructor
        Optional<RuntimeException> opt = problem.getException();
        assertFalse(opt.isPresent());
    }

    @Test
    public void testProblemConstructorWithRuntimeException() {
        RuntimeException inner = new RuntimeException("inner cause");
        // package‑private constructor is accessible because test resides in the same package
        Problem problem = new Problem(inner);

        // Message is derived from the exception's message
        assertEquals(inner.getMessage(), problem.getMessage());

        // getException must return the original exception wrapped in Optional
        Optional<RuntimeException> opt = problem.getException();
        assertTrue(opt.isPresent());
        assertSame(inner, opt.get());
    }

    @Test
    public void testProblemNoProblemsConstantIsEmptyArray() {
        assertNotNull(Problem.NO_PROBLEMS);
        assertEquals(0, Problem.NO_PROBLEMS.length);
        // Mutating the returned array should not affect the constant (defensive copy is not required,
        // but we verify that the array is indeed empty at the moment of the test)
        Problem[] copy = Problem.NO_PROBLEMS.clone();
        assertEquals(0, copy.length);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetProblemWithInvalidIndexThrows() {
        Problem p = new Problem("only one");
        ConfigValidationException exception = new ConfigValidationException(new Problem[]{p});
        // Accessing index 1 should throw because only index 0 exists
        exception.getProblem(1);
    }

    @Test
    public void testExceptionIsSerializable() throws Exception {
        // Simple sanity check that the exception can be serialized and deserialized
        Problem p = new Problem("serializable test");
        ConfigValidationException original = new ConfigValidationException(new Problem[]{p});

        java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        try (java.io.ObjectOutputStream out = new java.io.ObjectOutputStream(bos)) {
            out.writeObject(original);
        }

        byte[] bytes = bos.toByteArray();
        try (java.io.ObjectInputStream in = new java.io.ObjectInputStream(new java.io.ByteArrayInputStream(bytes))) {
            Object obj = in.readObject();
            assertTrue(obj instanceof ConfigValidationException);
            ConfigValidationException deserialized = (ConfigValidationException) obj;
            assertEquals(original.getMessage(), deserialized.getMessage());
            assertEquals(original.getProblemCount(), deserialized.getProblemCount());
            assertEquals(original.getProblem(0).getMessage(), deserialized.getProblem(0).getMessage());
        }
    }
}
