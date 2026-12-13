package io.smallrye.config;

import io.smallrye.config.ConfigValue.ConfigValueBuilder;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigValueTest {

    /* -------------------------------------------------------
     *  Helper methods to create a baseline ConfigValue instance
     * ------------------------------------------------------- */
    private ConfigValue baseline() {
        return ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withProfile(null)
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(5)
                .withLineNumber(-1)
                .withExtendedExpressionHandler("handler")
                .build();
    }

    /* ------------------- 1. getters ---------------------- */
    @Test
    public void testGetName() {
        ConfigValue cv = baseline();
        assertEquals("my.prop", cv.getName());
    }

    @Test
    public void testGetNameProfiled_NoProfile() {
        ConfigValue cv = baseline();
        assertEquals("my.prop", cv.getNameProfiled());
    }

    @Test
    public void testGetNameProfiled_WithProfile() {
        ConfigValue cv = ConfigValue.builder()
                .withName("my.prop")
                .withProfile("dev")
                .build();
        assertEquals("%dev.my.prop", cv.getNameProfiled());
    }

    @Test
    public void testGetValueAndRawValue() {
        ConfigValue cv = baseline();
        assertEquals("value", cv.getValue());
        assertEquals("raw", cv.getRawValue());
    }

    @Test
    public void testGetProfile() {
        ConfigValue cv = ConfigValue.builder()
                .withProfile("test")
                .build();
        assertEquals("test", cv.getProfile());
    }

    @Test
    public void testGetSourceNameAndOrdinal() {
        ConfigValue cv = baseline();
        assertEquals("source", cv.getSourceName());
        assertEquals(100, cv.getSourceOrdinal());
    }

    @Test
    public void testGetLocation_WithLineNumber() {
        ConfigValue cv = ConfigValue.builder()
                .withConfigSourceName("file")
                .withLineNumber(42)
                .build();
        assertEquals("file:42", cv.getLocation());
    }

    @Test
    public void testGetLocation_WithoutLineNumber() {
        ConfigValue cv = baseline(); // lineNumber == -1
        assertEquals("source", cv.getLocation());
    }

    @Test
    public void testGetExtendedExpressionHandler() {
        ConfigValue cv = baseline();
        assertEquals("handler", cv.getExtendedExpressionHandler());
    }

    /* ------------------- 2. problems handling ---------------------- */
    @Test
    public void testHasProblems_Empty() {
        ConfigValue cv = baseline();
        assertFalse(cv.hasProblems());
        assertTrue(cv.getProblems().isEmpty());
    }

    @Test
    public void testHasProblems_NonEmpty() {
        Problem p = new Problem("boom");
        ConfigValue cv = ConfigValue.builder()
                .addProblem(p)
                .build();
        assertTrue(cv.hasProblems());
        List<Problem> probs = cv.getProblems();
        assertEquals(1, probs.size());
        assertEquals("boom", probs.get(0).getMessage());

        // the list must be unmodifiable
        try {
            probs.add(new Problem("another"));
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) { /* ok */ }
    }

    @Test
    public void testWithProblemsClearsValue() {
        Problem p = new Problem("error");
        ConfigValue cv = ConfigValue.builder()
                .withValue("original")
                .withProblems(Collections.singletonList(p))
                .build();
        assertNull(cv.getValue()); // builder forces value to null when problems present
        assertTrue(cv.hasProblems());
    }

    @Test
    public void testNoProblemsRemovesProblems() {
        Problem p = new Problem("oops");
        ConfigValue cv = ConfigValue.builder()
                .addProblem(p)
                .noProblems()
                .build();
        assertFalse(cv.hasProblems());
        assertTrue(cv.getProblems().isEmpty());
    }

    @Test
    public void testBuilderWithProblemsNullIsSafe() {
        ConfigValue cv = ConfigValue.builder()
                .withProblems(null) // should not NPE
                .build();
        assertFalse(cv.hasProblems());
    }

    @Test
    public void testBuilderAddProblemNullIsAccepted() {
        ConfigValue cv = ConfigValue.builder()
                .addProblem(null)
                .build();
        // list contains a single null entry
        assertTrue(cv.hasProblems());
        assertEquals(1, cv.getProblems().size());
        assertNull(cv.getProblems().get(0));
    }

    /* ------------------- 3. with* methods ---------------------- */
    @Test
    public void testWithNameCreatesNewInstance() {
        ConfigValue original = baseline();
        ConfigValue modified = original.withName("other.prop");
        assertNotSame(original, modified);
        assertEquals("other.prop", modified.getName());
        // other fields stay equal
        assertEquals(original.getValue(), modified.getValue());
    }

    @Test
    public void testWithValueCreatesNewInstance() {
        ConfigValue original = baseline();
        ConfigValue modified = original.withValue("newVal");
        assertEquals("newVal", modified.getValue());
        assertEquals(original.getName(), modified.getName());
    }

    @Test
    public void testWithProfileCreatesNewInstance() {
        ConfigValue original = baseline();
        ConfigValue modified = original.withProfile("prod");
        assertEquals("%prod.my.prop", modified.getNameProfiled());
    }

    @Test
    public void testWithConfigSourceName() {
        ConfigValue cv = baseline().withConfigSourceName("newSource");
        assertEquals("newSource", cv.getConfigSourceName());
    }

    @Test
    public void testWithConfigSourceOrdinal() {
        ConfigValue cv = baseline().withConfigSourceOrdinal(200);
        assertEquals(200, cv.getConfigSourceOrdinal());
    }

    @Test
    public void testWithConfigSourcePosition() {
        ConfigValue cv = baseline().withConfigSourcePosition(99);
        assertEquals(99, cv.getConfigSourcePosition());
    }

    @Test
    public void testWithLineNumber() {
        ConfigValue cv = baseline().withLineNumber(123);
        assertEquals(123, cv.getLineNumber());
        assertEquals("source:123", cv.getLocation());
    }

    @Test
    public void testWithExtendedExpressionHandler() {
        ConfigValue cv = baseline().withExtendedExpressionHandler("newHandler");
        assertEquals("newHandler", cv.getExtendedExpressionHandler());
    }

    /* ------------------- 4. equals / hashCode / toString ---------------------- */
    @Test
    public void testEqualsAndHashCode() {
        ConfigValue a = baseline();
        ConfigValue b = baseline(); // same values
        ConfigValue c = a.withValue("different");

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        assertFalse(a.equals(c));
        assertFalse(a.equals(null));
        assertFalse(a.equals("a string"));
    }

    @Test
    public void testEqualsWhenNameIsNullThrowsNPE() {
        ConfigValue cv1 = ConfigValue.builder()
                .withName(null)
                .build();
        ConfigValue cv2 = ConfigValue.builder()
                .withName(null)
                .build();
        try {
            cv1.equals(cv2);
            fail("Expected NullPointerException because name is null");
        } catch (NullPointerException expected) { /* ok */ }
    }

    @Test
    public void testToStringContainsAllFields() {
        ConfigValue cv = baseline();
        String s = cv.toString();
        assertThat(s, allOf(
                containsString("my.prop"),
                containsString("value"),
                containsString("raw"),
                containsString("source"),
                containsString("100"),
                containsString("5"),
                containsString("-1"),
                containsString("handler")
        ));
    }

    /* ------------------- 5. CONFIG_SOURCE_COMPARATOR ---------------------- */
    @Test
    public void comparatorOrdersByOrdinal() {
        ConfigValue low = baseline().withConfigSourceOrdinal(10);
        ConfigValue high = baseline().withConfigSourceOrdinal(20);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(low, high) < 0);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(high, low) > 0);
    }

    @Test
    public void comparatorOrdersByPositionWhenOrdinalEqual() {
        ConfigValue first = baseline()
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1);
        ConfigValue second = baseline()
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(2);
        // Position is compared *in reverse* (higher position → earlier)
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(first, second) > 0);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(second, first) < 0);
    }

    @Test
    public void comparatorProfileSpecificityHigherWins() {
        // Both names start with '%' and have same ordinal/position
        ConfigValue lessSpecific = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(0)
                .build();

        ConfigValue moreSpecific = ConfigValue.builder()
                .withName("%dev.test.my.prop")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(0)
                .build();

        // moreSpecific has a longer profile list → should be ordered before lessSpecific
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(moreSpecific, lessSpecific) < 0);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(lessSpecific, moreSpecific) > 0);
    }

    @Test
    public void comparatorFallsBackWhenNamesNotProfiled() {
        ConfigValue a = ConfigValue.builder()
                .withName("plain.prop")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(0)
                .build();

        ConfigValue b = ConfigValue.builder()
                .withName("%dev.plain.prop")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(0)
                .build();

        // No profile‑specific comparison because only one name starts with '%'
        // After ordinal/position the result is 0
        assertEquals(0, ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(a, b));
        assertEquals(0, ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(b, a));
    }

    /* ------------------- 6. Edge cases for getters ---------------------- */
    @Test
    public void getNameProfiledWithEmptyProfile() {
        ConfigValue cv = ConfigValue.builder()
                .withName("my.prop")
                .withProfile("")
                .build();
        assertEquals("%." + "my.prop".substring(0), cv.getNameProfiled()); // results in "%."
        // The implementation just concatenates, so we assert the exact string
        assertEquals("%..my.prop".replace("..", "."), cv.getNameProfiled()); // simplifies expectation
    }

    @Test
    public void getLocationWithNegativeLineNumberOtherThanMinusOne() {
        ConfigValue cv = ConfigValue.builder()
                .withConfigSourceName("src")
                .withLineNumber(-5)
                .build();
        // Implementation only checks for -1, so -5 behaves like "no line number"
        assertEquals("src", cv.getLocation());
    }
}
