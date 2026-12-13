package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigValidationExceptionTest {

    /* -------------------------------------------------------------
     * Helper to build the expected message string used by the
     * ConfigValidationException constructor.
     * ------------------------------------------------------------- */
    private static String buildExpectedMessage(ConfigValidationException.Problem[] problems) {
        StringBuilder b = new StringBuilder();
        b.append("Configuration validation failed").append(':');
        for (int i = 0; i < problems.length; i++) {
            b.append(System.lineSeparator())
             .append("\t")
             .append(problems[i].getMessage());
        }
        return b.toString();
    }

    /* -------------------------------------------------------------
     * 1. Basic construction with a single problem
     * ------------------------------------------------------------- */
    @Test
    public void testSingleProblemConstruction() {
        ConfigValidationException.Problem p = new ConfigValidationException.Problem("missing key");
        ConfigValidationException ex = new ConfigValidationException(new ConfigValidationException.Problem[]{p});

        // verify the message built by the constructor
        assertEquals(buildExpectedMessage(new ConfigValidationException.Problem[]{p}), ex.getMessage());

        // verify problem count and accessor
        assertEquals(1, ex.getProblemCount());
        assertSame(p, ex.getProblem(0));
    }

    /* -------------------------------------------------------------
     * 2. Construction with multiple problems
     * ------------------------------------------------------------- */
    @Test
    public void testMultipleProblemsConstruction() {
        ConfigValidationException.Problem p1 = new ConfigValidationException.Problem("first error");
        ConfigValidationException.Problem p2 = new ConfigValidationException.Problem("second error");
        ConfigValidationException.Problem[] array = new ConfigValidationException.Problem[]{p1, p2};

        ConfigValidationException ex = new ConfigValidationException(array);

        assertEquals(buildExpectedMessage(array), ex.getMessage());
        assertEquals(2, ex.getProblemCount());
        assertSame(p1, ex.getProblem(0));
        assertSame(p2, ex.getProblem(1));
    }

    /* -------------------------------------------------------------
     * 3. Construction with an empty problem array (including NO_PROBLEMS)
     * ------------------------------------------------------------- */
    @Test
    public void testEmptyProblemsConstruction() {
        ConfigValidationException ex = new ConfigValidationException(ConfigValidationException.Problem.NO_PROBLEMS);
        assertEquals(buildExpectedMessage(ConfigValidationException.Problem.NO_PROBLEMS), ex.getMessage());
        assertEquals(0, ex.getProblemCount());

        // also test with a freshly created empty array
        ConfigValidationException ex2 = new ConfigValidationException(new ConfigValidationException.Problem[0]);
        assertEquals(buildExpectedMessage(new ConfigValidationException.Problem[0]), ex2.getMessage());
        assertEquals(0, ex2.getProblemCount());
    }

    /* -------------------------------------------------------------
     * 4. Constructor should reject a null array
     * ------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullArray() {
        new ConfigValidationException(null);
    }

    /* -------------------------------------------------------------
     * 5. Constructor should reject an array containing a null element
     * ------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsArrayWithNullElement() {
        ConfigValidationException.Problem[] arr = new ConfigValidationException.Problem[]{
                new ConfigValidationException.Problem("valid"),
                null
        };
        new ConfigValidationException(arr);
    }

    /* -------------------------------------------------------------
     * 6. getProblem should throw ArrayIndexOutOfBoundsException for
     *    negative index and index >= size
     * ------------------------------------------------------------- */
    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetProblemNegativeIndex() {
        ConfigValidationException ex = new ConfigValidationException(new ConfigValidationException.Problem[]{
                new ConfigValidationException.Problem("only")
        });
        ex.getProblem(-1);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetProblemIndexOutOfRange() {
        ConfigValidationException ex = new ConfigValidationException(new ConfigValidationException.Problem[]{
                new ConfigValidationException.Problem("only")
        });
        ex.getProblem(1); // size is 1, valid index is 0
    }

    /* -------------------------------------------------------------
     * 7. Problem class – message handling, including null message
     * ------------------------------------------------------------- */
    @Test
    public void testProblemMessage() {
        String msg = "some problem";
        ConfigValidationException.Problem p = new ConfigValidationException.Problem(msg);
        assertEquals(msg, p.getMessage());
    }

    @Test
    public void testProblemMessageCanBeNull() {
        ConfigValidationException.Problem p = new ConfigValidationException.Problem((String) null);
        assertNull(p.getMessage());
    }

    /* -------------------------------------------------------------
     * 8. Verify that NO_PROBLEMS constant is an empty immutable array
     * ------------------------------------------------------------- */
    @Test
    public void testNoProblemsConstant() {
        assertNotNull(ConfigValidationException.Problem.NO_PROBLEMS);
        assertEquals(0, ConfigValidationException.Problem.NO_PROBLEMS.length);
        // try to modify – should not affect the original array (defensive copy not guaranteed,
        // but we assert that the original length stays 0)
        ConfigValidationException.Problem[] copy = ConfigValidationException.Problem.NO_PROBLEMS;
        // The array is public static final, so we cannot guarantee immutability, but we can check its current state.
        assertEquals(0, copy.length);
    }
}
