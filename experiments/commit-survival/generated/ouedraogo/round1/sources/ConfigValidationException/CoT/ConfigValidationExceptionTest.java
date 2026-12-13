package io.smallrye.config;
import io.smallrye.config.ConfigValidationException.Problem;


import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Optional;

/**
 * Tests for {@link ConfigValidationException} and its nested {@link ConfigValidationException.Problem}.
 */
public class ConfigValidationExceptionTest {

    /* --------------------------------------------------------------------- */
    /*  Public methods of ConfigValidationException                           */
    /* --------------------------------------------------------------------- */
    // Constructor: ConfigValidationException(Problem[] problems)
    // Method: int getProblemCount()
    // Method: Problem getProblem(int index)

    /* --------------------------------------------------------------------- */
    /*  Public methods of ConfigValidationException.Problem                  */
    /* --------------------------------------------------------------------- */
    // Constructor: Problem(String message)
    // Method: String getMessage()
    // Field: static final Problem[] NO_PROBLEMS

    /* --------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructorCreatesExceptionMessage() {
        Problem p1 = new Problem("first problem");
        Problem p2 = new Problem("second problem");
        ConfigValidationException ex = new ConfigValidationException(new Problem[] { p1, p2 });

        String msg = ex.getMessage();
        assertThat(msg, startsWith("Configuration validation failed"));
        assertThat(msg, containsString(p1.getMessage()));
        assertThat(msg, containsString(p2.getMessage()));
        assertEquals(2, ex.getProblemCount());
    }

    @Test
    public void testConstructorWithEmptyProblems() {
        ConfigValidationException ex = new ConfigValidationException(Problem.NO_PROBLEMS);
        assertEquals(0, ex.getProblemCount());
        // Message should contain only the header and no problem lines
        String expectedHeader = "Configuration validation failed:";
        assertTrue(ex.getMessage().startsWith(expectedHeader));
        // No line separator after the header
        assertEquals(expectedHeader, ex.getMessage().trim());
    }

    @Test
    public void testGetProblemValidIndex() {
        Problem p = new Problem("only problem");
        ConfigValidationException ex = new ConfigValidationException(new Problem[] { p });
        assertSame(p, ex.getProblem(0));
    }

    @Test
    public void testGetProblemInvalidIndexThrowsArrayIndexOutOfBoundsException() {
        ConfigValidationException ex = new ConfigValidationException(new Problem[] { new Problem("a") });
        try {
            ex.getProblem(1);
            fail("Expected ArrayIndexOutOfBoundsException");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected
        }
    }

    @Test
    public void testProblemMessageConstructor() {
        String message = "some error";
        Problem p = new Problem(message);
        assertEquals(message, p.getMessage());
        // getException should be empty because we used the public constructor
        Optional<RuntimeException> opt = p.getException();
        assertFalse(opt.isPresent());
    }

    @Test
    public void testProblemExceptionConstructor() {
        RuntimeException cause = new IllegalArgumentException("cause message");
        // The constructor is package‑private, but the test class resides in the same package,
        // therefore it can be accessed directly.
        Problem p = new ConfigValidationException.Problem(cause);
        assertEquals(cause.getMessage(), p.getMessage());
        Optional<RuntimeException> opt = p.getException();
        assertTrue(opt.isPresent());
        assertSame(cause, opt.get());
    }

    @Test
    public void testProblemMessageNull() {
        Problem p = new Problem(null);
        assertNull(p.getMessage());
        assertFalse(p.getException().isPresent());
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case and exception handling tests                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructorWithNullArrayThrowsNullPointerException() {
        try {
            new ConfigValidationException(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // The private list(...) method dereferences the array, causing NPE.
        }
    }

    @Test
    public void testConstructorWithNullElementThrowsIllegalArgumentException() {
        Problem[] problems = new Problem[] { new Problem("ok"), null };
        try {
            new ConfigValidationException(problems);
            fail("Expected IllegalArgumentException due to null array element");
        } catch (IllegalArgumentException expected) {
            // Assert.checkNotNullArrayParam throws IllegalArgumentException when an element is null.
            assertThat(expected.getMessage(), containsString("problems"));
        }
    }

    @Test
    public void testExceptionMessageFormattingMultipleProblems() {
        Problem p1 = new Problem("first");
        Problem p2 = new Problem("second");
        ConfigValidationException ex = new ConfigValidationException(new Problem[] { p1, p2 });
        String[] lines = ex.getMessage().split(System.lineSeparator());
        // First line is the header
        assertEquals("Configuration validation failed:", lines[0]);
        // Subsequent lines start with a tab and contain the problem messages
        assertEquals("\tfirst", lines[1]);
        assertEquals("\tsecond", lines[2]);
    }
}
