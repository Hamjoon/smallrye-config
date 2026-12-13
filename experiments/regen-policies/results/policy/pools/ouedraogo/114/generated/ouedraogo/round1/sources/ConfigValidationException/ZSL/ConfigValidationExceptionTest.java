package io.smallrye.config;
import io.smallrye.config.ConfigValidationException.Problem;


import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Optional;

/**
 * Tests for {@link ConfigValidationException} and its nested {@link ConfigValidationException.Problem} class.
 */
public class ConfigValidationExceptionTest {

    @Test
    public void constructorWithMultipleProblems_buildsCorrectMessage() {
        // Arrange
        Problem p1 = new Problem("first problem");
        Problem p2 = new Problem("second problem");
        Problem[] problems = new Problem[] { p1, p2 };

        // Act
        ConfigValidationException ex = new ConfigValidationException(problems);

        // Assert
        String expectedMessage = "Configuration validation failed:" +
                System.lineSeparator() + "\t" + p1.getMessage() +
                System.lineSeparator() + "\t" + p2.getMessage();
        assertEquals(expectedMessage, ex.getMessage());

        assertEquals(2, ex.getProblemCount());
        assertSame(p1, ex.getProblem(0));
        assertSame(p2, ex.getProblem(1));
    }

    @Test
    public void constructorWithNoProblems_returnsBaseMessageOnly() {
        // Arrange
        Problem[] empty = new Problem[0];

        // Act
        ConfigValidationException ex = new ConfigValidationException(empty);

        // Assert
        assertEquals("Configuration validation failed:", ex.getMessage());
        assertEquals(0, ex.getProblemCount());
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullProblemInArray_throwsException() {
        // Arrange
        Problem[] problems = new Problem[] { null };

        // Act
        new ConfigValidationException(problems);

        // Expect NullPointerException from Assert.checkNotNullArrayParam
    }

    @Test
    public void problemCreatedWithMessage_hasNoException() {
        // Arrange
        String msg = "simple problem";
        Problem p = new Problem(msg);

        // Act & Assert
        assertEquals(msg, p.getMessage());
        Optional<RuntimeException> opt = p.getException();
        assertFalse(opt.isPresent());
    }

    @Test
    public void problemCreatedWithException_holdsExceptionAndMessage() {
        // Arrange
        RuntimeException cause = new RuntimeException("root cause");
        Problem p = new Problem(cause); // package‑private constructor, accessible because test is in same package

        // Act & Assert
        assertEquals("root cause", p.getMessage());
        Optional<RuntimeException> opt = p.getException();
        assertTrue(opt.isPresent());
        assertSame(cause, opt.get());
    }

    @Test
    public void noProblemsConstantIsEmptyArray() {
        // Assert
        assertNotNull(Problem.NO_PROBLEMS);
        assertEquals(0, Problem.NO_PROBLEMS.length);
    }

    @Test
    public void getProblemByIndex_returnsCorrectInstance() {
        // Arrange
        Problem p0 = new Problem("zero");
        Problem p1 = new Problem("one");
        Problem[] array = new Problem[] { p0, p1 };
        ConfigValidationException ex = new ConfigValidationException(array);

        // Act & Assert
        assertSame(p0, ex.getProblem(0));
        assertSame(p1, ex.getProblem(1));
    }

    @Test
    public void getProblemCountReflectsArrayLength() {
        // Arrange
        Problem[] three = new Problem[] {
                new Problem("a"),
                new Problem("b"),
                new Problem("c")
        };
        ConfigValidationException ex = new ConfigValidationException(three);

        // Assert
        assertEquals(3, ex.getProblemCount());
    }

    @Test
    public void exceptionMessageContainsSystemLineSeparator() {
        // Arrange
        Problem p = new Problem("msg");
        ConfigValidationException ex = new ConfigValidationException(new Problem[] { p });

        // Act
        String msg = ex.getMessage();

        // Assert: the message must contain a line separator after the colon
        assertThat(msg, containsString(":" + System.lineSeparator()));
        // And the message must end with the problem message prefixed by a tab
        assertThat(msg, endsWith("\t" + p.getMessage()));
    }
}
