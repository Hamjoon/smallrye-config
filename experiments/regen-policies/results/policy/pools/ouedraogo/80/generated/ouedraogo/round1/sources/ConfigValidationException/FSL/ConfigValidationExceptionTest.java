package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Optional;

public class ConfigValidationExceptionTest {

    @Test
    public void testEmptyProblemsProducesBaseMessageOnly() {
        ConfigValidationException ex = new ConfigValidationException(Problem.NO_PROBLEMS);
        String expected = "Configuration validation failed:";
        assertEquals(expected, ex.getMessage());
        assertEquals(0, ex.getProblemCount());
    }

    @Test
    public void testSingleProblemMessageFormatting() {
        ConfigValidationException.Problem p = new ConfigValidationException.Problem("single problem");
        ConfigValidationException ex = new ConfigValidationException(new ConfigValidationException.Problem[]{p});

        StringBuilder expected = new StringBuilder();
        expected.append("Configuration validation failed").append(':');
        expected.append(System.lineSeparator()).append('\t').append("single problem");

        assertEquals(expected.toString(), ex.getMessage());
        assertEquals(1, ex.getProblemCount());
        assertSame(p, ex.getProblem(0));
    }

    @Test
    public void testMultipleProblemsMessageFormatting() {
        ConfigValidationException.Problem p1 = new ConfigValidationException.Problem("first");
        ConfigValidationException.Problem p2 = new ConfigValidationException.Problem("second");
        ConfigValidationException.Problem p3 = new ConfigValidationException.Problem("third");
        ConfigValidationException ex = new ConfigValidationException(new ConfigValidationException.Problem[]{p1, p2, p3});

        StringBuilder expected = new StringBuilder();
        expected.append("Configuration validation failed").append(':');
        expected.append(System.lineSeparator()).append('\t').append("first");
        expected.append(System.lineSeparator()).append('\t').append("second");
        expected.append(System.lineSeparator()).append('\t').append("third");

        assertEquals(expected.toString(), ex.getMessage());
        assertEquals(3, ex.getProblemCount());
        assertSame(p2, ex.getProblem(1));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullProblemArray() {
        new ConfigValidationException(null);
    }

    @Test
    public void testConstructorRejectsNullElementInArray() {
        ConfigValidationException.Problem[] arrayWithNull = new ConfigValidationException.Problem[]{null};
        try {
            new ConfigValidationException(arrayWithNull);
            fail("Expected an exception due to null element in problems array");
        } catch (Exception e) {
            // The exact type depends on Assert.checkNotNullArrayParam implementation,
            // but it must be a RuntimeException (IllegalArgumentException or NullPointerException)
            assertThat(e, instanceOf(RuntimeException.class));
        }
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetProblemWithInvalidIndexThrows() {
        ConfigValidationException.Problem p = new ConfigValidationException.Problem("only one");
        ConfigValidationException ex = new ConfigValidationException(new ConfigValidationException.Problem[]{p});
        ex.getProblem(1); // out of bounds
    }

    // ---------- Tests for the inner Problem class ----------
    @Test
    public void testProblemMessageConstructor() {
        ConfigValidationException.Problem p = new ConfigValidationException.Problem("my message");
        assertEquals("my message", p.getMessage());
        assertFalse(p.getException().isPresent());
    }

    @Test
    public void testProblemExceptionConstructorStoresExceptionAndMessage() {
        RuntimeException cause = new RuntimeException("cause message");
        ConfigValidationException.Problem p = new ConfigValidationException.Problem(cause);
        assertEquals("cause message", p.getMessage());
        Optional<RuntimeException> opt = p.getException();
        assertTrue(opt.isPresent());
        assertSame(cause, opt.get());
    }

    @Test
    public void testNoProblemsConstantIsEmptyArray() {
        assertNotNull(ConfigValidationException.Problem.NO_PROBLEMS);
        assertEquals(0, ConfigValidationException.Problem.NO_PROBLEMS.length);
    }

    @Test
    public void testProblemSerializationIdIsConstant() {
        // The serialVersionUID is a compile‑time constant; we simply verify that the field exists.
        long serialVersionUID = ConfigValidationException.Problem.class.getDeclaredField("serialVersionUID")
                .getLong(null);
        assertThat(serialVersionUID, is(5984436393578154541L));
    }
}
