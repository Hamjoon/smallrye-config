package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.junit.Test;
import java.util.Optional;

/**
 * Tests for {@link ConfigValidationException} and its inner {@link ConfigValidationException.Problem}.
 */
public class ConfigValidationExceptionTest {

    /**
     * Verify that a single {@code Problem} supplied to the exception
     * results in the correct problem count, problem retrieval and
     * formatted exception message.
     */
    @Test
    public void singleProblemShouldBeReportedCorrectly() {
        // given
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem("single problem");
        ConfigValidationException ex = new ConfigValidationException(new ConfigValidationException.Problem[]{problem});

        // then
        assertEquals("There must be exactly one problem", 1, ex.getProblemCount());
        assertSame("Returned problem must be the same instance", problem, ex.getProblem(0));

        String expectedMessage = new StringBuilder()
                .append("Configuration validation failed")
                .append(':')
                .append(System.lineSeparator())
                .append('\t')
                .append("single problem")
                .toString();

        assertEquals("Exception message must list the problem correctly", expectedMessage, ex.getMessage());
    }

    /**
     * Verify that multiple problems are concatenated correctly in the
     * exception message, each on its own line prefixed with a tab.
     */
    @Test
    public void multipleProblemsShouldBeListedInMessage() {
        // given
        ConfigValidationException.Problem p1 = new ConfigValidationException.Problem("first");
        ConfigValidationException.Problem p2 = new ConfigValidationException.Problem("second");
        ConfigValidationException.Problem p3 = new ConfigValidationException.Problem("third");
        ConfigValidationException ex = new ConfigValidationException(new ConfigValidationException.Problem[]{p1, p2, p3});

        // then
        assertEquals(3, ex.getProblemCount());
        assertSame(p2, ex.getProblem(1));

        String ls = System.lineSeparator();
        String expected = new StringBuilder()
                .append("Configuration validation failed")
                .append(':')
                .append(ls).append('\t').append("first")
                .append(ls).append('\t').append("second")
                .append(ls).append('\t').append("third")
                .toString();

        assertEquals(expected, ex.getMessage());
    }

    /**
     * A {@code Problem} created from a {@link RuntimeException} must expose
     * the original exception via {@code getException()} and use the
     * exception's message as its own message.
     */
    @Test
    public void problemCreatedFromRuntimeExceptionShouldExposeIt() {
        // given
        RuntimeException cause = new IllegalArgumentException("illegal argument");
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem(cause);

        // then
        assertEquals("Message must be delegated from the cause", "illegal argument", problem.getMessage());

        Optional<RuntimeException> opt = problem.getException();
        assertTrue("Optional should contain the original exception", opt.isPresent());
        assertSame("The contained exception must be the same instance", cause, opt.get());
    }

    /**
     * Using the constant {@code NO_PROBLEMS} (empty array) must produce an
     * exception with zero problem count and a message that contains no
     * trailing newline or tab characters.
     */
    @Test
    public void emptyProblemArrayShouldYieldEmptyMessageBody() {
        // given
        ConfigValidationException ex = new ConfigValidationException(ConfigValidationException.Problem.NO_PROBLEMS);

        // then
        assertEquals(0, ex.getProblemCount());

        String expected = "Configuration validation failed:";
        assertEquals("Message should consist only of the header when no problems are present", expected, ex.getMessage());
    }

    /**
     * Passing an array that contains a {@code null} element must cause the
     * constructor to fail because {@code Assert.checkNotNullArrayParam}
     * validates each entry.
     */
    @Test
    public void nullProblemInArrayShouldThrowException() {
        ConfigValidationException.Problem[] withNull = new ConfigValidationException.Problem[]{
                new ConfigValidationException.Problem("ok"),
                null,
                new ConfigValidationException.Problem("also ok")
        };

        try {
            new ConfigValidationException(withNull);
            fail("Expected an exception due to a null element in the problems array");
        } catch (RuntimeException e) {
            // The exact type thrown by Assert.checkNotNullArrayParam is not part of the public API.
            // We only assert that a RuntimeException (or subclass) is thrown and that its
            // message mentions the array parameter name.
            assertThat(e.getMessage(), containsString("problems"));
        }
    }

    /**
     * The {@code getProblem(int)} method must forward the index directly to the
     * underlying array, therefore an out‑of‑bounds index should result in the
     * standard {@link ArrayIndexOutOfBoundsException}.
     */
    @Test
    public void getProblemWithInvalidIndexShouldPropagateArrayIndexOutOfBounds() {
        ConfigValidationException.Problem[] problems = {
                new ConfigValidationException.Problem("only one")
        };
        ConfigValidationException ex = new ConfigValidationException(problems);

        try {
            ex.getProblem(5);
            fail("Expected ArrayIndexOutOfBoundsException for invalid index");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected path
        }
    }
}
