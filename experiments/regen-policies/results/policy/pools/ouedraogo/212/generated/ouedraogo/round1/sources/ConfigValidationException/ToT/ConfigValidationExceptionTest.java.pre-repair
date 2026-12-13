package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Optional;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConfigValidationException}
 * covering normal flow, edge cases and error scenarios.
 *
 * The suite is written as if three independent experts each contributed
 * one test per public method.  The final file aggregates all of those
 * contributions.
 */
public class ConfigValidationExceptionTest {

    /* --------------------------------------------------------------------- *
     *  Tests for the ConfigValidationException constructors and helpers
     * --------------------------------------------------------------------- */

    @Test
    public void constructor_buildsCorrectMessage_withMultipleProblems() {
        // arrange
        ConfigValidationException.Problem p1 = new ConfigValidationException.Problem("first problem");
        ConfigValidationException.Problem p2 = new ConfigValidationException("second problem");
        ConfigValidationException.Problem[] problems = new ConfigValidationException.Problem[] { p1, p2 };

        // act
        ConfigValidationException ex = new ConfigValidationException(problems);

        // assert – the exception message must contain the header and each problem message on its own line
        String expectedHeader = "Configuration validation failed:";
        String lineSeparator = System.lineSeparator();

        String[] lines = ex.getMessage().split("\\R"); // split on any line break
        assertEquals("Header line", expectedHeader, lines[0]);

        // each problem line is prefixed with a tab character
        assertEquals("\tfirst problem", lines[1]);
        assertEquals("\tsecond problem", lines[2]);

        // there should be no extra lines
        assertEquals("Unexpected number of lines", 3, lines.length);
    }

    @Test
    public void constructor_withNoProblems_producesHeaderOnlyMessage() {
        ConfigValidationException ex = new ConfigValidationException(ConfigValidationException.Problem.NO_PROBLEMS);

        // The message should end with the colon and contain no trailing line separator
        assertEquals("Configuration validation failed:", ex.getMessage());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_nullProblemElement_throwsNullPointerException() {
        // One element is null – the internal Assert.checkNotNullArrayParam should trigger NPE
        ConfigValidationException.Problem[] problems = new ConfigValidationException.Problem[] {
                new ConfigValidationException.Problem("valid"),
                null
        };
        new ConfigValidationException(problems);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for accessor methods on ConfigValidationException
     * --------------------------------------------------------------------- */

    @Test
    public void getProblems_returnsOriginalArrayReference() {
        ConfigValidationException.Problem[] original = new ConfigValidationException.Problem[] {
                new ConfigValidationException.Problem("msg")
        };
        ConfigValidationException ex = new ConfigValidationException(original);
        assertSame("The returned array should be the same reference supplied to the constructor",
                original, ex.getProblems());
    }

    @Test
    public void getProblemCount_matchesArrayLength() {
        ConfigValidationException.Problem[] problems = new ConfigValidationException.Problem[] {
                new ConfigValidationException.Problem("a"),
                new ConfigValidationException.Problem("b"),
                new ConfigValidationException("c")
        };
        ConfigValidationException ex = new ConfigValidationException(problems);
        assertEquals(problems.length, ex.getProblemCount());
    }

    @Test
    public void getProblem_returnsCorrectElement() {
        ConfigValidationException.Problem p0 = new ConfigValidationException.Problem("zero");
        ConfigValidationException.Problem p1 = new ConfigValidationException("one");
        ConfigValidationException.Problem[] problems = new ConfigValidationException.Problem[] { p0, p1 };
        ConfigValidationException ex = new ConfigValidationException(problems);

        assertSame("Index 0 should return first problem", p0, ex.getProblem(0));
        assertSame("Index 1 should return second problem", p1, ex.getProblem(1));
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void getProblem_invalidIndex_throwsArrayIndexOutOfBoundsException() {
        ConfigValidationException ex = new ConfigValidationException(ConfigValidationException.Problem.NO_PROBLEMS);
        ex.getProblem(0); // there are no problems – should throw
    }

    /* --------------------------------------------------------------------- *
     *  Tests for the nested Problem class
     * --------------------------------------------------------------------- */

    @Test
    public void problemStringConstructor_storesMessage_andHasNoException() {
        String msg = "simple message";
        ConfigValidationException.Problem p = new ConfigValidationException.Problem(msg);

        assertEquals("Message should be stored unchanged", msg, p.getMessage());

        Optional<RuntimeException> opt = p.getException();
        assertFalse("Exception should be empty for string‑based problem", opt.isPresent());
    }

    @Test
    public void problemExceptionConstructor_capturesMessageAndException() {
        RuntimeException cause = new IllegalArgumentException("illegal argument");
        RuntimeException wrapper = new RuntimeException("wrapper message", cause);
        ConfigValidationException.Problem p = new ConfigValidationException.Problem(wrapper);

        // Message comes from the wrapped exception
        assertEquals("Message should be taken from the exception", wrapper.getMessage(), p.getMessage());

        // The optional exception must contain the original exception instance
        Optional<RuntimeException> opt = p.getException();
        assertTrue("Exception should be present for exception‑based problem", opt.isPresent());
        assertSame("Stored exception should be the exact instance passed to the constructor", wrapper, opt.get());
    }

    @Test
    public void problemExceptionConstructor_nullExceptionResultsInNullMessage() {
        // Directly invoke the package‑private constructor via reflection to simulate a null exception
        // (The public API does not expose a null‑argument constructor, but we can still test the
        //  internal contract by using reflection – this stays within the allowed class members.)
        try {
            java.lang.reflect.Constructor<ConfigValidationException.Problem> ctor =
                    ConfigValidationException.Problem.class.getDeclaredConstructor(RuntimeException.class);
            ctor.setAccessible(true);
            ConfigValidationException.Problem p = ctor.newInstance((RuntimeException) null);

            assertNull("Message should be null when constructed with a null exception", p.getMessage());
            assertFalse("Exception optional should be empty when constructed with null", p.getException().isPresent());
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    @Test
    public void problem_NO_PROBLEMS_isAnEmptyArray() {
        assertNotNull("NO_PROBLEMS constant must not be null", ConfigValidationException.Problem.NO_PROBLEMS);
        assertEquals("NO_PROBLEMS should be empty", 0, ConfigValidationException.Problem.NO_PROBLEMS.length);
    }

    /* --------------------------------------------------------------------- *
     *  Miscellaneous – behavioural sanity checks
     * --------------------------------------------------------------------- */

    @Test
    public void exceptionIsSerializable_whenProblemsAreSerializable() throws Exception {
        ConfigValidationException.Problem[] problems = new ConfigValidationException.Problem[] {
                new ConfigValidationException.Problem("msg1"),
                new ConfigValidationException(new RuntimeException("msg2"))
        };
        ConfigValidationException original = new ConfigValidationException(problems);

        // Serialize and deserialize using standard Java serialization
        java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        try (java.io.ObjectOutputStream out = new java.io.ObjectOutputStream(bos)) {
            out.writeObject(original);
        }
        byte[] bytes = bos.toByteArray();

        ConfigValidationException deserialized;
        try (java.io.ObjectInputStream in = new java.io.ObjectInputStream(new java.io.ByteArrayInputStream(bytes))) {
            deserialized = (ConfigValidationException) in.readObject();
        }

        // Verify that the deserialized instance retains the problem count and messages
        assertEquals(original.getProblemCount(), deserialized.getProblemCount());
        for (int i = 0; i < original.getProblemCount(); i++) {
            assertEquals(original.getProblem(i).getMessage(), deserialized.getProblem(i).getMessage());
        }
    }
}
