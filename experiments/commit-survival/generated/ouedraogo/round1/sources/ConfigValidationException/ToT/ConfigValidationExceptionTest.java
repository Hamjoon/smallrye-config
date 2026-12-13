package io.smallrye.config;
import io.smallrye.config.ConfigValidationException.Problem;


import io.smallrye.common.constraint.Assert;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigValidationExceptionTest {

    /* -----------------------------------------------------------
     *  Tests for the ConfigValidationException constructor / message
     * ----------------------------------------------------------- */

    @Test
    public void testExceptionMessageWithMultipleProblems() {
        Problem p1 = new Problem("first problem");
        Problem p2 = new Problem("second problem");
        Problem[] problems = new Problem[]{p1, p2};

        ConfigValidationException ex = new ConfigValidationException(problems);

        String expectedHeader = "Configuration validation failed:";
        String expectedBody = "\tfirst problem" + System.lineSeparator() + "\tsecond problem";

        // The message should start with the header and then contain each problem on its own line
        String message = ex.getMessage();
        assertThat(message, startsWith(expectedHeader));
        assertThat(message, containsString(System.lineSeparator() + "\tfirst problem"));
        assertThat(message, containsString(System.lineSeparator() + "\tsecond problem"));
        // verify exact format
        String expectedFull = expectedHeader + System.lineSeparator() + "\tfirst problem"
                + System.lineSeparator() + "\tsecond problem";
        assertEquals(expectedFull, message);
    }

    @Test
    public void testExceptionMessageWithNoProblems() {
        ConfigValidationException ex = new ConfigValidationException(Problem.NO_PROBLEMS);
        // When there are no problems we only get the header and the trailing colon
        assertEquals("Configuration validation failed:", ex.getMessage());
    }

    @Test
    public void testConstructorRejectsNullProblemArrayElement() {
        Problem[] problems = new Problem[]{null};
        try {
            new ConfigValidationException(problems);
            fail("Expected IllegalArgumentException because a null element is present in the problems array");
        } catch (IllegalArgumentException e) {
            // The Assert utility builds a message that contains the parameter name and index
            assertThat(e.getMessage(),
                    containsString("problems[0]"));
        }
    }

    /* -----------------------------------------------------------
     *  Tests for getProblemCount() and getProblem(int)
     * ----------------------------------------------------------- */

    @Test
    public void testGetProblemCount() {
        Problem[] problems = new Problem[]{
                new Problem("one"),
                new Problem("two"),
                new Problem("three")
        };
        ConfigValidationException ex = new ConfigValidationException(problems);
        assertEquals(3, ex.getProblemCount());
    }

    @Test
    public void testGetProblemValidIndex() {
        Problem p = new Problem("unique");
        ConfigValidationException ex = new ConfigValidationException(new Problem[]{p});
        assertSame(p, ex.getProblem(0));
    }

    @Test
    public void testGetProblemInvalidIndexThrows() {
        ConfigValidationException ex = new ConfigValidationException(new Problem[]{new Problem("a")});
        try {
            ex.getProblem(5);
            fail("Expected ArrayIndexOutOfBoundsException for out‑of‑range index");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // ok
        }
    }

    /* -----------------------------------------------------------
     *  Tests for the nested Problem class
     * ----------------------------------------------------------- */

    @Test
    public void testProblemMessageConstructor() {
        String msg = "my problem message";
        Problem p = new Problem(msg);
        assertEquals(msg, p.getMessage());
    }

    @Test
    public void testProblemExceptionConstructorKeepsMessageAndException() {
        RuntimeException cause = new RuntimeException("root cause");
        Problem p = new Problem(cause);
        assertEquals("root cause", p.getMessage());

        Optional<RuntimeException> opt = p.getException();
        assertTrue(opt.isPresent());
        assertSame(cause, opt.get());
    }

    @Test
    public void testProblemExceptionAbsentWhenCreatedFromMessage() {
        Problem p = new Problem("plain message");
        Optional<RuntimeException> opt = p.getException();
        assertFalse(opt.isPresent());
    }
}
