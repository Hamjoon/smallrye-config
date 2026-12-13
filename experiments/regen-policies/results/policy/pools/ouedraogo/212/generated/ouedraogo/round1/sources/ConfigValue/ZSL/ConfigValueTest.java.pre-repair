package io.smallrye.config;

import io.smallrye.config.ConfigValue.ConfigValueBuilder;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigValueTest {

    /* ----------------------------------------------------------------------
     * Helper methods
     * ---------------------------------------------------------------------- */
    private ConfigValue simpleConfigValue() {
        return ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withProfile(null)
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .withLineNumber(42)
                .build();
    }

    private Problem problem(String msg) {
        return new Problem(msg);
    }

    /* ----------------------------------------------------------------------
     * Basic getters
     * ---------------------------------------------------------------------- */
    @Test
    public void testBasicGetters() {
        ConfigValue cv = simpleConfigValue();

        assertEquals("my.prop", cv.getName());
        assertEquals("value", cv.getValue());
        assertEquals("raw", cv.getRawValue());
        assertNull(cv.getProfile());
        assertEquals("source", cv.getSourceName());
        assertEquals(100, cv.getSourceOrdinal());
        assertEquals("source", cv.getConfigSourceName());
        assertEquals(100, cv.getConfigSourceOrdinal());
        assertEquals(1, cv.getConfigSourcePosition());
        assertEquals(42, cv.getLineNumber());
        assertEquals("source:42", cv.getLocation());
        assertFalse(cv.hasProblems());
        assertTrue(cv.getProblems().isEmpty());
    }

    @Test
    public void testGetLocationWhenLineNumberAbsent() {
        ConfigValue cv = ConfigValue.builder()
                .withName("prop")
                .withConfigSourceName("src")
                .withLineNumber(-1)
                .build();

        assertEquals("src", cv.getLocation());
    }

    @Test
    public void testGetNameProfiled() {
        ConfigValue withProfile = ConfigValue.builder()
                .withName("prop")
                .withProfile("dev")
                .build();

        ConfigValue withoutProfile = ConfigValue.builder()
                .withName("prop")
                .build();

        assertEquals("%dev.prop", withProfile.getNameProfiled());
        assertEquals("prop", withoutProfile.getNameProfiled());
    }

    /* ----------------------------------------------------------------------
     * with* methods – they must create new instances with the overridden field
     * ---------------------------------------------------------------------- */
    @Test
    public void testWithName() {
        ConfigValue original = simpleConfigValue();
        ConfigValue altered = original.withName("other.prop");

        assertEquals("other.prop", altered.getName());
        // other fields must stay the same
        assertEquals(original.getValue(), altered.getValue());
        assertEquals(original.getConfigSourceName(), altered.getConfigSourceName());
    }

    @Test
    public void testWithValueAndProfile() {
        ConfigValue original = simpleConfigValue();
        ConfigValue altered = original.withValue("newValue").withProfile("test");

        assertEquals("newValue", altered.getValue());
        assertEquals("test", altered.getProfile());
        // name unchanged
        assertEquals(original.getName(), altered.getName());
    }

    @Test
    public void testWithConfigSourceProperties() {
        ConfigValue original = simpleConfigValue();
        ConfigValue altered = original
                .withConfigSourceName("newSource")
                .withConfigSourceOrdinal(200)
                .withConfigSourcePosition(5)
                .withLineNumber(99);

        assertEquals("newSource", altered.getConfigSourceName());
        assertEquals(200, altered.getConfigSourceOrdinal());
        assertEquals(5, altered.getConfigSourcePosition());
        assertEquals(99, altered.getLineNumber());
        assertEquals("newSource:99", altered.getLocation());
    }

    @Test
    public void testProblemHandling() {
        Problem p1 = problem("first");
        Problem p2 = problem("second");

        // Build with a problem – value should become null
        ConfigValue cv = ConfigValue.builder()
                .withName("prop")
                .withValue("value")
                .addProblem(p1)
                .addProblem(p2)
                .build();

        assertTrue(cv.hasProblems());
        assertEquals(2, cv.getProblems().size());
        assertNull(cv.getValue());

        // The returned list must be unmodifiable
        try {
            cv.getProblems().add(problem("illegal"));
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Using noProblems() clears the list and restores value handling
        ConfigValue cleared = cv.noProblems();
        assertFalse(cleared.hasProblems());
        assertTrue(cleared.getProblems().isEmpty());
    }

    @Test
    public void testWithProblemsMergesLists() {
        Problem p1 = problem("p1");
        Problem p2 = problem("p2");
        Problem p3 = problem("p3");

        List<Problem> listA = new ArrayList<>();
        listA.add(p1);
        listA.add(p2);

        List<Problem> listB = Collections.singletonList(p3);

        ConfigValue cv = ConfigValue.builder()
                .withName("prop")
                .withValue("v")
                .withProblems(listA)
                .withProblems(listB) // should merge, not replace
                .build();

        assertTrue(cv.hasProblems());
        assertEquals(3, cv.getProblems().size());
        assertEquals("p1", cv.getProblems().get(0).getMessage());
        assertEquals("p2", cv.getProblems().get(1).getMessage());
        assertEquals("p3", cv.getProblems().get(2).getMessage());
    }

    /* ----------------------------------------------------------------------
     * equals, hashCode and toString
     * ---------------------------------------------------------------------- */
    @Test
    public void testEqualsAndHashCode() {
        ConfigValue a = simpleConfigValue();
        ConfigValue b = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .withLineNumber(42)
                .build();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Change a single field – should break equality
        ConfigValue c = a.withValue("different");
        assertNotEquals(a, c);
    }

    @Test
    public void testToStringContainsAllFields() {
        ConfigValue cv = simpleConfigValue();
        String s = cv.toString();

        assertTrue(s.contains("my.prop"));
        assertTrue(s.contains("value"));
        assertTrue(s.contains("raw"));
        assertTrue(s.contains("source"));
        assertTrue(s.contains("100"));
        assertTrue(s.contains("1"));
        assertTrue(s.contains("42"));
    }

    /* ----------------------------------------------------------------------
     * ConfigValue.CONFIG_SOURCE_COMPARATOR
     * ---------------------------------------------------------------------- */
    @Test
    public void testComparatorByOrdinal() {
        ConfigValue low = ConfigValue.builder()
                .withName("prop")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(0)
                .build();

        ConfigValue high = ConfigValue.builder()
                .withName("prop")
                .withConfigSourceOrdinal(20)
                .withConfigSourcePosition(0)
                .build();

        // low.ordinal < high.ordinal => comparator returns negative
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(low, high) < 0);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(high, low) > 0);
    }

    @Test
    public void testComparatorByPositionHigherWins() {
        ConfigValue posLow = ConfigValue.builder()
                .withName("prop")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(2)
                .build();

        ConfigValue posHigh = ConfigValue.builder()
                .withName("prop")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(5)
                .build();

        // position 5 should win over 2 -> comparator returns negative when first has higher position
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(posHigh, posLow) < 0);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(posLow, posHigh) > 0);
    }

    @Test
    public void testComparatorByProfileSpecificity() {
        // Both have same ordinal and position; names are profile‑qualified.
        ConfigValue lessSpecific = ConfigValue.builder()
                .withName("%dev.foo")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue moreSpecific = ConfigValue.builder()
                .withName("%dev.test.foo")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        // moreSpecific has a longer profile chain (dev, test) -> should be ordered before lessSpecific
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(moreSpecific, lessSpecific) < 0);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(lessSpecific, moreSpecific) > 0);
    }

    @Test
    public void testComparatorWhenNamesNotProfiledFallsBackToOrdinalAndPosition() {
        ConfigValue a = ConfigValue.builder()
                .withName("plain")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(2)
                .build();

        ConfigValue b = ConfigValue.builder()
                .withName("plain")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        // a has higher position -> a < b
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(a, b) < 0);
    }

    /* ----------------------------------------------------------------------
     * from() builder round‑trip
     * ---------------------------------------------------------------------- */
    @Test
    public void testFromBuilderCreatesEqualObject() {
        ConfigValue original = simpleConfigValue();
        ConfigValue rebuilt = original.from().build();

        assertEquals(original, rebuilt);
        // Ensure that the problems list (empty) is also equal
        assertEquals(original.getProblems(), rebuilt.getProblems());
    }
}
