package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValue.ConfigValueBuilder;
import io.smallrye.config.ConfigValidationException.Problem;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Comprehensive unit tests for {@link ConfigValue}.
 */
public class ConfigValueTest {

    /* ----------------------------------------------------------------------
     * Helper methods
     * ---------------------------------------------------------------------- */

    private ConfigValue sampleConfigValue() {
        return ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withRawValue("123")
                .withProfile(null)
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(5)
                .withLineNumber(10)
                .withExtendedExpressionHandler("handler")
                .noProblems()
                .build();
    }

    private Problem problem(String msg) {
        return new Problem(msg);
    }

    /* ----------------------------------------------------------------------
     * Basic getters and derived values
     * ---------------------------------------------------------------------- */

    @Test
    public void testBasicGetters() {
        ConfigValue cv = sampleConfigValue();

        assertEquals("my.prop", cv.getName());
        assertEquals("my.prop", cv.getNameProfiled()); // no profile
        assertEquals("123", cv.getValue());
        assertEquals("123", cv.getRawValue());
        assertNull(cv.getProfile());
        assertEquals("source", cv.getSourceName());
        assertEquals(100, cv.getSourceOrdinal());
        assertEquals("source", cv.getConfigSourceName());
        assertEquals(100, cv.getConfigSourceOrdinal());
        assertEquals(5, cv.getConfigSourcePosition());
        assertEquals(10, cv.getLineNumber());
        assertEquals("source:10", cv.getLocation());
        assertEquals("handler", cv.getExtendedExpressionHandler());
        assertFalse(cv.hasProblems());
        assertTrue(cv.getProblems().isEmpty());
    }

    @Test
    public void testNameProfiledWhenProfilePresent() {
        ConfigValue cv = ConfigValue.builder()
                .withName("my.prop")
                .withProfile("dev")
                .withValue("v")
                .build();

        assertEquals("%dev.my.prop", cv.getNameProfiled());
    }

    @Test
    public void testLocationWhenLineNumberAbsent() {
        ConfigValue cv = ConfigValue.builder()
                .withName("x")
                .withConfigSourceName("src")
                .withLineNumber(-1) // default
                .build();

        assertEquals("src", cv.getLocation());
    }

    /* ----------------------------------------------------------------------
     * Problem handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testProblemsAreReturnedUnmodifiable() {
        List<Problem> list = new ArrayList<>();
        list.add(problem("first"));
        ConfigValue cv = ConfigValue.builder()
                .withName("p")
                .withProblems(list)
                .build();

        assertTrue(cv.hasProblems());
        List<Problem> problems = cv.getProblems();
        assertEquals(1, problems.size());
        assertEquals("first", problems.get(0).getMessage());

        // the returned list must be unmodifiable
        try {
            problems.add(problem("new"));
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testBuilderProblemMethods() {
        Problem p1 = problem("p1");
        Problem p2 = problem("p2");

        ConfigValueBuilder builder = ConfigValue.builder()
                .withName("test")
                .withValue("v")
                .addProblem(p1)
                .withProblems(Collections.singletonList(p2));

        ConfigValue cv = builder.build();

        // When problems are present, value must be null per builder logic
        assertNull(cv.getValue());
        assertTrue(cv.hasProblems());
        assertThat(cv.getProblems(), containsInAnyOrder(p1, p2));
    }

    @Test
    public void testNoProblemsClearsProblems() {
        Problem p = problem("p");
        ConfigValue cv = ConfigValue.builder()
                .withName("n")
                .withValue("v")
                .addProblem(p)
                .build()
                .noProblems();

        assertFalse(cv.hasProblems());
        assertTrue(cv.getProblems().isEmpty());
    }

    /* ----------------------------------------------------------------------
     * Immutability via with* methods
     * ---------------------------------------------------------------------- */

    @Test
    public void testWithMethodsCreateNewInstances() {
        ConfigValue original = sampleConfigValue();

        ConfigValue changedName = original.withName("new.name");
        assertNotSame(original, changedName);
        assertEquals("new.name", changedName.getName());
        assertEquals(original.getValue(), changedName.getValue());

        ConfigValue changedValue = original.withValue("456");
        assertEquals("456", changedValue.getValue());
        assertEquals(original.getName(), changedValue.getName());

        ConfigValue changedProfile = original.withProfile("test");
        assertEquals("%test.my.prop", changedProfile.getNameProfiled());

        ConfigValue changedSource = original.withConfigSourceName("newSource")
                .withConfigSourceOrdinal(200)
                .withConfigSourcePosition(8);
        assertEquals("newSource", changedSource.getConfigSourceName());
        assertEquals(200, changedSource.getConfigSourceOrdinal());
        assertEquals(8, changedSource.getConfigSourcePosition());

        ConfigValue changedLine = original.withLineNumber(99);
        assertEquals(99, changedLine.getLineNumber());

        ConfigValue changedHandler = original.withExtendedExpressionHandler("newHandler");
        assertEquals("newHandler", changedHandler.getExtendedExpressionHandler());
    }

    @Test
    public void testFromBuilderCopiesAllFields() {
        ConfigValue original = sampleConfigValue();
        ConfigValue copy = original.from().build();

        assertEquals(original, copy);
        assertNotSame(original, copy);
        // ensure mutable collections are not shared
        assertThat(copy.getProblems(), is(empty()));
    }

    /* ----------------------------------------------------------------------
     * equals, hashCode and toString
     * ---------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCode() {
        ConfigValue a = sampleConfigValue();
        ConfigValue b = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withRawValue("123")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(5)
                .withLineNumber(10)
                .withExtendedExpressionHandler("handler")
                .noProblems()
                .build();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // different name
        ConfigValue c = a.withName("other");
        assertNotEquals(a, c);

        // different ordinal
        ConfigValue d = a.withConfigSourceOrdinal(101);
        assertNotEquals(a, d);
    }

    @Test
    public void testEqualsHandlesNullAndOtherClass() {
        ConfigValue cv = sampleConfigValue();
        assertNotEquals(cv, null);
        assertNotEquals(cv, "some string");
    }

    @Test
    public void testToStringContainsAllFields() {
        ConfigValue cv = sampleConfigValue();
        String s = cv.toString();

        assertThat(s, allOf(
                containsString("name='my.prop'"),
                containsString("value='123'"),
                containsString("rawValue='123'"),
                containsString("profile='null'"),
                containsString("configSourceName='source'"),
                containsString("configSourceOrdinal=100"),
                containsString("configSourcePosition=5"),
                containsString("lineNumber=10")
        ));
    }

    /* ----------------------------------------------------------------------
     * Comparator tests (ordinal, position)
     * ---------------------------------------------------------------------- */

    @Test
    public void comparatorOrdersByOrdinal() {
        ConfigValue low = ConfigValue.builder()
                .withName("x")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue high = ConfigValue.builder()
                .withName("x")
                .withConfigSourceOrdinal(20)
                .withConfigSourcePosition(1)
                .build();

        // lower ordinal should come first (negative result)
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(low, high) < 0);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(high, low) > 0);
    }

    @Test
    public void comparatorOrdersByPositionWhenOrdinalEqual() {
        ConfigValue earlier = ConfigValue.builder()
                .withName("x")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(5) // smaller position
                .build();

        ConfigValue later = ConfigValue.builder()
                .withName("x")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(10) // larger position
                .build();

        // Larger position should be considered "higher priority" => compare returns negative
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(earlier, later) > 0);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(later, earlier) < 0);
    }

    @Test
    public void comparatorReturnsZeroWhenOrdinalAndPositionEqual() {
        ConfigValue a = ConfigValue.builder()
                .withName("x")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(5)
                .build();

        ConfigValue b = ConfigValue.builder()
                .withName("x")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(5)
                .build();

        assertEquals(0, ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(a, b));
    }

    /* ----------------------------------------------------------------------
     * Additional edge cases
     * ---------------------------------------------------------------------- */

    @Test
    public void builderDefaultsLineNumberToMinusOne() {
        ConfigValue cv = ConfigValue.builder()
                .withName("n")
                .withValue("v")
                .build();

        assertEquals(-1, cv.getLineNumber());
        assertEquals("null", cv.getLocation()); // configSourceName is null, location becomes "null"
    }

    @Test
    public void withProblemsReplacesExistingProblems() {
        Problem p1 = problem("p1");
        Problem p2 = problem("p2");

        ConfigValue base = ConfigValue.builder()
                .withName("x")
                .withValue("v")
                .addProblem(p1)
                .build();

        ConfigValue replaced = base.withProblems(Collections.singletonList(p2));

        // p1 should be gone, only p2 present
        assertThat(replaced.getProblems(), contains(p2));
        assertNull(replaced.getValue()); // value nullified because problems exist
    }
}
