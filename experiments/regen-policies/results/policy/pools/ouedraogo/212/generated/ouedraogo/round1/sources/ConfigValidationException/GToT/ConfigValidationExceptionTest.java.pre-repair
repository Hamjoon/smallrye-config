package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Optional;

/**
 * Tests for {@link ConfigValidationException} and its nested {@link ConfigValidationException.Problem}.
 */
public class ConfigValidationExceptionTest {

    /* ------------------------------------------------------------------------
     *  ConfigValidationException public API tests
     * ----------------------------------------------------------------------*/

    @Test
    public void constructorWithMultipleProblems_buildsCorrectMessage() {
        ConfigValidationException.Problem p1 = new ConfigValidationException.Problem("first problem");
        ConfigValidationException.Problem p2 = new ConfigValidationException.Problem("second problem");
        ConfigValidationException ex = new ConfigValidationException(new ConfigValidationException.Problem[]{p1, p2});

        // verify problem count
        assertEquals(2, ex.getProblemCount());

        // verify individual problems are stored correctly
        assertSame(p1, ex.getProblem(0));
        assertSame(p2, ex.getProblem(1));

        // verify the exception message format
        String expectedPrefix = "Configuration validation failed:";
        assertTrue(ex.getMessage().startsWith(expectedPrefix));

        // each problem message should appear on its own line prefixed by a tab
        String[] lines = ex.getMessage().split(System.lineSeparator());
        assertThat(lines, arrayWithSize(3)); // prefix line + two problem lines
        assertEquals("\tfirst problem", lines[1]);
        assertEquals("\tsecond problem", lines[2]);
    }

    @Test
    public void constructorWithEmptyProblemArray_producesOnlyHeaderMessage() {
        ConfigValidationException ex = new ConfigValidationException(new ConfigValidationException.Problem[0]);

        assertEquals(0, ex.getProblemCount());
        // Message should be exactly the header followed by a colon, no trailing newline
        assertEquals("Configuration validation failed:", ex.getMessage());
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullArray_throwsNullPointerException() {
        new ConfigValidationException(null);
    }

    @Test
    public void constructorWithNullElementInArray_throwsIllegalArgumentException() {
        ConfigValidationException.Problem[] problems = new ConfigValidationException.Problem[]{null};
        try {
            new ConfigValidationException(problems);
            fail("Expected IllegalArgumentException due to null element in problems array");
        } catch (IllegalArgumentException e) {
            // expected – message should mention the parameter name "problems"
            assertThat(e.getMessage(), containsString("problems"));
        }
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void getProblem_withInvalidIndex_throwsArrayIndexOutOfBoundsException() {
        ConfigValidationException.Problem p = new ConfigValidationException.Problem("only problem");
        ConfigValidationException ex = new ConfigValidationException(new ConfigValidationException.Problem[]{p});
        ex.getProblem(1); // out of range
    }

    /* ------------------------------------------------------------------------
     *  ConfigValidationException.Problem tests
     * ----------------------------------------------------------------------*/

    @Test
    public void problemMessageConstructor_holdsMessageAndHasNoException() {
        String msg = "some validation error";
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem(msg);

        assertEquals(msg, problem.getMessage());

        Optional<RuntimeException> opt = problem.getException();
        assertNotNull(opt);
        assertFalse(opt.isPresent());
    }

    @Test
    public void problemMessageConstructor_allowsNullMessage() {
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem((String) null);
        assertNull(problem.getMessage());
        assertFalse(problem.getException().isPresent());
    }

    @Test
    public void problemNoProblemsConstant_isEmptyArray() {
        assertNotNull(ConfigValidationException.Problem.NO_PROBLEMS);
        assertEquals(0, ConfigValidationException.Problem.NO_PROBLEMS.length);
    }

    // The package‑private constructor that accepts a RuntimeException cannot be called directly,
    // but we can still verify the behaviour of getException() when the internal field is null.
    @Test
    public void getException_returnsEmptyWhenCreatedViaMessageConstructor() {
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem("msg");
        assertFalse(problem.getException().isPresent());
    }
}
