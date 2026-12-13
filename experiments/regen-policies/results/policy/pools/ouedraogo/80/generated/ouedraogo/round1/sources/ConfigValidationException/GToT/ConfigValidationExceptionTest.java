package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;

import java.util.Optional;

/**
 * JUnit 4 test suite for {@link ConfigValidationException} and its nested {@link ConfigValidationException.Problem}.
 */
public class ConfigValidationExceptionTest {

    /* -------------------------------------------------
     *  Tests for ConfigValidationException constructors
     * ------------------------------------------------- */

    @Test
    public void constructorSingleProblemCreatesCorrectMessage() {
        ConfigValidationException.Problem p = new ConfigValidationException.Problem("single problem");
        ConfigValidationException ex = new ConfigValidationException(new ConfigValidationException.Problem[]{p});

        String expectedPrefix = "Configuration validation failed:";
        String expectedProblemLine = "\t" + p.getMessage();

        String actualMessage = ex.getMessage();
        assertThat(actualMessage, startsWith(expectedPrefix));
        assertThat(actualMessage, containsString(System.lineSeparator() + expectedProblemLine));
    }

    @Test
    public void constructorMultipleProblemsCreatesMessageWithAllProblems() {
        ConfigValidationException.Problem p1 = new ConfigValidationException.Problem("first");
        ConfigValidationException.Problem p2 = new ConfigValidationException.Problem("second");
        ConfigValidationException.Problem p3 = new ConfigValidationException.Problem("third");

        ConfigValidationException ex = new ConfigValidationException(
                new ConfigValidationException.Problem[]{p1, p2, p3});

        String msg = ex.getMessage();
        String prefix = "Configuration validation failed:";
        assertThat(msg, startsWith(prefix));

        // each problem should appear on its own line prefixed by a tab
        String[] lines = msg.split(System.lineSeparator());
        assertEquals(4, lines.length); // prefix + 3 problem lines
        assertEquals("\t" + p1.getMessage(), lines[1]);
        assertEquals("\t" + p2.getMessage(), lines[2]);
        assertEquals("\t" + p3.getMessage(), lines[3]);
    }

    @Test
    public void constructorEmptyProblemArrayCreatesMessageWithoutProblemLines() {
        ConfigValidationException ex = new ConfigValidationException(ConfigValidationException.Problem.NO_PROBLEMS);
        String msg = ex.getMessage();
        // Should contain only the prefix and no additional line separators
        assertEquals("Configuration validation failed:", msg);
    }

    @Test(expected = NullPointerException.class)
    public void constructorNullProblemArrayThrowsNPE() {
        new ConfigValidationException(null);
    }

    @Test(expected = NullPointerException.class)
    public void constructorArrayContainingNullProblemThrowsNPE() {
        ConfigValidationException.Problem[] arr = new ConfigValidationException.Problem[]{
                new ConfigValidationException.Problem("ok"),
                null,
                new ConfigValidationException.Problem("also ok")
        };
        new ConfigValidationException(arr);
    }

    /* -------------------------------------------------
     *  Tests for getProblemCount() and getProblem(int)
     * ------------------------------------------------- */

    @Test
    public void getProblemCountReflectsArrayLength() {
        ConfigValidationException.Problem[] problems = new ConfigValidationException.Problem[]{
                new ConfigValidationException.Problem("a"),
                new ConfigValidationException.Problem("b")
        };
        ConfigValidationException ex = new ConfigValidationException(problems);
        assertEquals(2, ex.getProblemCount());
    }

    @Test
    public void getProblemReturnsCorrectElement() {
        ConfigValidationException.Problem p0 = new ConfigValidationException.Problem("zero");
        ConfigValidationException.Problem p1 = new ConfigValidationException.Problem("one");
        ConfigValidationException ex = new ConfigValidationException(new ConfigValidationException.Problem[]{p0, p1});

        assertSame(p0, ex.getProblem(0));
        assertSame(p1, ex.getProblem(1));
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void getProblemWithInvalidIndexThrowsException() {
        ConfigValidationException ex = new ConfigValidationException(new ConfigValidationException.Problem[]{
                new ConfigValidationException.Problem("only")
        });
        ex.getProblem(5); // out‑of‑bounds
    }

    /* -------------------------------------------------
     *  Tests for ConfigValidationException.Problem
     * ------------------------------------------------- */

    @Test
    public void problemConstructorStoresMessage() {
        String msg = "problem message";
        ConfigValidationException.Problem p = new ConfigValidationException.Problem(msg);
        assertEquals(msg, p.getMessage());
    }

    @Test
    public void problemConstructorAcceptsNullMessage() {
        ConfigValidationException.Problem p = new ConfigValidationException.Problem((String) null);
        assertNull(p.getMessage());
    }

    @Test
    public void problemNoProblemsConstantIsEmptyArray() {
        assertNotNull(ConfigValidationException.Problem.NO_PROBLEMS);
        assertEquals(0, ConfigValidationException.Problem.NO_PROBLEMS.length);
    }

    @Test
    public void problemGetExceptionIsEmptyWhenConstructedWithMessage() {
        ConfigValidationException.Problem p = new ConfigValidationException.Problem("msg");
        Optional<RuntimeException> opt = p.getException();
        assertFalse(opt.isPresent());
    }

    // The package‑private constructor that accepts a RuntimeException cannot be called directly from
    // a test in a different package, but we can still verify its behaviour indirectly by using reflection.
    @Test
    public void problemWithRuntimeExceptionStoresMessageAndException() throws Exception {
        RuntimeException cause = new IllegalArgumentException("illegal");
        // Use reflection to access the package‑private constructor
        java.lang.reflect.Constructor<ConfigValidationException.Problem> ctor =
                ConfigValidationException.Problem.class.getDeclaredConstructor(RuntimeException.class);
        ctor.setAccessible(true);
        ConfigValidationException.Problem p = ctor.newInstance(cause);

        assertEquals(cause.getMessage(), p.getMessage());
        Optional<RuntimeException> opt = p.getException();
        assertTrue(opt.isPresent());
        assertSame(cause, opt.get());
    }
}
