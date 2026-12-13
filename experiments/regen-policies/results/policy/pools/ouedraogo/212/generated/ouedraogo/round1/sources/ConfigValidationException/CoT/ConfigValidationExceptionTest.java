package io.smallrye.config;

import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Optional;

/**
 * JUnit 4 test suite for {@link ConfigValidationException} and its nested {@link Problem} class.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API extraction and basic behaviour verification.</li>
 *   <li>Edge‑case handling such as empty problem lists, {@code null} arguments and out‑of‑bounds access.</li>
 *   <li>Exception‑throwing paths triggered by {@code Assert.checkNotNullArrayParam}.</li>
 *   <li>Correct construction of the exception message string.</li>
 * </ul>
 */
public class ConfigValidationExceptionTest {

    // ----------------------------------------------------------------------
    // Public methods of ConfigValidationException (extracted)
    // ----------------------------------------------------------------------
    //   public ConfigValidationException(Problem[] problems)
    //   public int getProblemCount()
    //   public Problem getProblem(int index)
    //   public static final class Problem implements Serializable
    //       public static final Problem[] NO_PROBLEMS
    //       public Problem(String message)
    //       public String getMessage()
    // ----------------------------------------------------------------------


    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testConstructorWithMultipleProblemsCreatesCorrectMessage() {
        Problem p1 = new Problem("first problem");
        Problem p2 = new Problem("second problem");
        Problem[] problems = new Problem[]{p1, p2};

        ConfigValidationException ex = new ConfigValidationException(problems);

        // Verify problem count
        assertEquals(2, ex.getProblemCount());

        // Verify individual problems are stored correctly
        assertSame(p1, ex.getProblem(0));
        assertSame(p2, ex.getProblem(1));

        // Verify the exception message format
        String expectedHeader = "Configuration validation failed:";
        String lineSep = System.lineSeparator();
        String expectedMessage = expectedHeader + lineSep + "\t" + p1.getMessage()
                + lineSep + "\t" + p2.getMessage();
        assertEquals(expectedMessage, ex.getMessage());
    }

    @Test
    public void testConstructorWithEmptyProblemArray() {
        Problem[] empty = Problem.NO_PROBLEMS; // empty array
        ConfigValidationException ex = new ConfigValidationException(empty);

        assertEquals(0, ex.getProblemCount());
        // Message should contain only the header and colon, no extra lines
        assertEquals("Configuration validation failed:", ex.getMessage());
    }

    @Test
    public void testProblemStringConstructor() {
        String msg = "a simple message";
        Problem p = new Problem(msg);

        assertEquals(msg, p.getMessage());
        // The exception field is transient and not exposed publicly; getException() is package‑private
        Optional<RuntimeException> opt = p.getException();
        assertFalse(opt.isPresent());
    }

    @Test
    public void testProblemExceptionConstructor() {
        RuntimeException cause = new RuntimeException("root cause");
        Problem p = new Problem(cause); // package‑private ctor, accessible because test is in same package

        assertEquals("root cause", p.getMessage());
        Optional<RuntimeException> opt = p.getException();
        assertTrue(opt.isPresent());
        assertSame(cause, opt.get());
    }

    @Test
    public void testProblemWithNullMessage() {
        Problem p = new Problem((String) null);
        assertNull(p.getMessage());
        assertFalse(p.getException().isPresent());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetProblemWithInvalidIndexThrowsException() {
        Problem[] problems = new Problem[]{new Problem("only one")};
        ConfigValidationException ex = new ConfigValidationException(problems);
        // This should throw IndexOutOfBoundsException
        ex.getProblem(5);
    }

    // ----------------------------------------------------------------------
    // Edge‑case & exception handling tests
    // ----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullArrayThrowsNPE() {
        new ConfigValidationException(null);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithArrayContainingNullProblemThrowsNPE() {
        Problem[] problems = new Problem[]{new Problem("valid"), null};
        new ConfigValidationException(problems);
    }

    // Additional sanity test: ensure that the internal problems array is the same reference
    @Test
    public void testGetProblemsReturnsOriginalArrayReference() {
        Problem p = new Problem("msg");
        Problem[] arr = new Problem[]{p};
        ConfigValidationException ex = new ConfigValidationException(arr);
        // The returned array should be the same object (no defensive copy)
        assertSame(arr, ex.getProblems());
    }

    // Verify that a Problem created from an exception with a null message behaves correctly
    @Test
    public void testProblemFromExceptionWithNullMessage() {
        RuntimeException cause = new RuntimeException((String) null);
        Problem p = new Problem(cause);
        assertNull(p.getMessage());
        Optional<RuntimeException> opt = p.getException();
        assertTrue(opt.isPresent());
        assertSame(cause, opt.get());
    }

    // Verify that the message string contains the system line separator exactly as used in list()
    @Test
    public void testExceptionMessageUsesSystemLineSeparator() {
        Problem p = new Problem("line1");
        ConfigValidationException ex = new ConfigValidationException(new Problem[]{p});
        String expected = "Configuration validation failed:" + System.lineSeparator() + "\t" + p.getMessage();
        assertEquals(expected, ex.getMessage());
    }

    // Verify that the message builder correctly handles a single problem (no trailing line separator)
    @Test
    public void testSingleProblemMessageFormatting() {
        Problem p = new Problem("single");
        ConfigValidationException ex = new ConfigValidationException(new Problem[]{p});
        String expected = "Configuration validation failed:" + System.lineSeparator() + "\t" + "single";
        assertEquals(expected, ex.getMessage());
    }
}
