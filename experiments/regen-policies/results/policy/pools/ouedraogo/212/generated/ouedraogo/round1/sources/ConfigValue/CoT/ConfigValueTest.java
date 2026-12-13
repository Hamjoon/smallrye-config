package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValue.ConfigValueBuilder;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigValueTest {

    /* -------------------------------------------------
     *  Helper methods
     * ------------------------------------------------- */

    private ConfigValue buildSample() {
        return ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("rawValue")
                .withProfile("dev")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(5)
                .withLineNumber(12)
                .build();
    }

    private Problem problem(String msg) {
        return new Problem(msg);
    }

    /* -------------------------------------------------
     *  Public method signatures (extracted)
     * -------------------------------------------------
     *
     * String getName()
     * String getNameProfiled()
     * String getValue()
     * String getRawValue()
     * String getProfile()
     * String getSourceName()
     * int    getSourceOrdinal()
     * String getConfigSourceName()
     * int    getConfigSourceOrdinal()
     * int    getConfigSourcePosition()
     * int    getLineNumber()
     * String getLocation()
     * boolean hasProblems()
     * List<Problem> getProblems()
     * ConfigValue withName(String name)
     * ConfigValue withValue(String value)
     * ConfigValue withProfile(String profile)
     * ConfigValue withConfigSourceName(String configSourceName)
     * ConfigValue withConfigSourceOrdinal(int configSourceOrdinal)
     * ConfigValue withConfigSourcePosition(int configSourcePosition)
     * ConfigValue withLineNumber(int lineNumber)
     * ConfigValue noProblems()
     * ConfigValue withProblems(List<Problem> problems)
     * ConfigValueBuilder from()
     * static ConfigValueBuilder builder()
     * boolean equals(Object o)
     * int hashCode()
     * String toString()
     * static final Comparator<ConfigValue> CONFIG_SOURCE_COMPARATOR
     *
     */

    /* -------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void testGettersReflectBuilderValues() {
        ConfigValue cv = buildSample();

        assertEquals("my.prop", cv.getName());
        assertEquals("value", cv.getValue());
        assertEquals("rawValue", cv.getRawValue());
        assertEquals("dev", cv.getProfile());
        assertEquals("mySource", cv.getConfigSourceName());
        assertEquals(100, cv.getConfigSourceOrdinal());
        assertEquals(5, cv.getConfigSourcePosition());
        assertEquals(12, cv.getLineNumber());

        // methods that delegate to the same fields
        assertEquals(cv.getConfigSourceName(), cv.getSourceName());
        assertEquals(cv.getConfigSourceOrdinal(), cv.getSourceOrdinal());
    }

    @Test
    public void testGetNameProfiledWhenProfileIsSet() {
        ConfigValue cv = ConfigValue.builder()
                .withName("my.prop")
                .withProfile("test")
                .build();

        assertEquals("%test.my.prop", cv.getNameProfiled());
    }

    @Test
    public void testGetNameProfiledWhenProfileIsNull() {
        ConfigValue cv = ConfigValue.builder()
                .withName("my.prop")
                .build();

        assertEquals("my.prop", cv.getNameProfiled());
    }

    @Test
    public void testGetLocationWithLineNumber() {
        ConfigValue cv = ConfigValue.builder()
                .withConfigSourceName("src")
                .withLineNumber(42)
                .build();

        assertEquals("src:42", cv.getLocation());
    }

    @Test
    public void testGetLocationWithoutLineNumber() {
        ConfigValue cv = ConfigValue.builder()
                .withConfigSourceName("src")
                .withLineNumber(-1) // default value
                .build();

        assertEquals("src", cv.getLocation());
    }

    @Test
    public void testProblemsHandling_NoProblems() {
        ConfigValue cv = ConfigValue.builder()
                .withName("a")
                .build();

        assertFalse(cv.hasProblems());
        assertTrue(cv.getProblems().isEmpty());
    }

    @Test
    public void testProblemsHandling_WithProblems() {
        List<Problem> list = new ArrayList<>();
        list.add(problem("first"));
        list.add(problem("second"));

        ConfigValue cv = ConfigValue.builder()
                .withName("a")
                .withProblems(list)
                .build();

        assertTrue(cv.hasProblems());
        assertThat(cv.getProblems(), hasSize(2));
        assertEquals("first", cv.getProblems().get(0).getMessage());

        // ensure the returned list is unmodifiable
        try {
            cv.getProblems().add(problem("new"));
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testWithMethodsCreateNewInstances() {
        ConfigValue original = buildSample();

        ConfigValue renamed = original.withName("other.prop");
        assertNotSame(original, renamed);
        assertEquals("other.prop", renamed.getName());
        assertEquals(original.getValue(), renamed.getValue());

        ConfigValue withValue = original.withValue("newVal");
        assertEquals("newVal", withValue.getValue());
        assertEquals(original.getName(), withValue.getName());

        ConfigValue withProfile = original.withProfile("prod");
        assertEquals("prod", withProfile.getProfile());

        ConfigValue withSourceName = original.withConfigSourceName("newSource");
        assertEquals("newSource", withSourceName.getConfigSourceName());

        ConfigValue withOrdinal = original.withConfigSourceOrdinal(200);
        assertEquals(200, withOrdinal.getConfigSourceOrdinal());

        ConfigValue withPos = original.withConfigSourcePosition(9);
        assertEquals(9, withPos.getConfigSourcePosition());

        ConfigValue withLine = original.withLineNumber(99);
        assertEquals(99, withLine.getLineNumber());
    }

    @Test
    public void testNoProblemsClearsExistingProblems() {
        ConfigValue cv = ConfigValue.builder()
                .withName("a")
                .withProblems(Collections.singletonList(problem("p")))
                .build();

        assertTrue(cv.hasProblems());

        ConfigValue cleared = cv.noProblems();
        assertFalse(cleared.hasProblems());
        assertTrue(cleared.getProblems().isEmpty());
    }

    @Test
    public void testWithProblemsNullListDoesNotThrow() {
        ConfigValue cv = ConfigValue.builder()
                .withName("a")
                .withProblems(null) // should be a no‑op
                .build();

        assertFalse(cv.hasProblems());
    }

    @Test
    public void testEqualsAndHashCode() {
        ConfigValue cv1 = buildSample();
        ConfigValue cv2 = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("rawValue")
                .withProfile("dev")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(5)
                .withLineNumber(12)
                .build();

        assertEquals(cv1, cv2);
        assertEquals(cv1.hashCode(), cv2.hashCode());

        ConfigValue cv3 = cv1.withValue("different");
        assertNotEquals(cv1, cv3);
    }

    @Test
    public void testToStringContainsAllFields() {
        ConfigValue cv = buildSample();
        String s = cv.toString();

        assertThat(s, allOf(
                containsString("name='my.prop'"),
                containsString("value='value'"),
                containsString("rawValue='rawValue'"),
                containsString("profile='dev'"),
                containsString("configSourceName='mySource'"),
                containsString("configSourceOrdinal=100"),
                containsString("configSourcePosition=5"),
                containsString("lineNumber=12")
        ));
    }

    /* -------------------------------------------------
     *  Edge case tests
     * ------------------------------------------------- */

    @Test
    public void testBuilderAllowsNullValues() {
        ConfigValue cv = ConfigValue.builder()
                .withName(null)
                .withValue(null)
                .withRawValue(null)
                .withProfile(null)
                .withConfigSourceName(null)
                .withConfigSourceOrdinal(0)
                .withConfigSourcePosition(0)
                .withLineNumber(-1)
                .build();

        assertNull(cv.getName());
        assertNull(cv.getValue());
        assertNull(cv.getRawValue());
        assertNull(cv.getProfile());
        assertNull(cv.getConfigSourceName());
        assertEquals(0, cv.getConfigSourceOrdinal());
        assertEquals(0, cv.getConfigSourcePosition());
        assertEquals(-1, cv.getLineNumber());
    }

    @Test
    public void testWithProblemsAddsToExistingList() {
        Problem p1 = problem("p1");
        Problem p2 = problem("p2");

        ConfigValue cv = ConfigValue.builder()
                .withName("a")
                .addProblem(p1)
                .withProblems(Collections.singletonList(p2))
                .build();

        assertThat(cv.getProblems(), containsInAnyOrder(p1, p2));
    }

    @Test
    public void testAddProblemCreatesListWhenNull() {
        Problem p = problem("only");
        ConfigValue cv = ConfigValue.builder()
                .withName("a")
                .addProblem(p)
                .build();

        assertTrue(cv.hasProblems());
        assertEquals(1, cv.getProblems().size());
        assertEquals(p, cv.getProblems().get(0));
    }

    /* -------------------------------------------------
     *  Comparator tests (CONFIG_SOURCE_COMPARATOR)
     * ------------------------------------------------- */

    @Test
    public void testComparatorOrdersByOrdinal() {
        ConfigValue low = ConfigValue.builder()
                .withName("a")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue high = ConfigValue.builder()
                .withName("b")
                .withConfigSourceOrdinal(20)
                .withConfigSourcePosition(1)
                .build();

        Comparator<ConfigValue> cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        assertTrue(cmp.compare(low, high) < 0);
        assertTrue(cmp.compare(high, low) > 0);
    }

    @Test
    public void testComparatorOrdersByPositionWhenOrdinalEqual() {
        ConfigValue first = ConfigValue.builder()
                .withName("a")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(5)
                .build();

        ConfigValue second = ConfigValue.builder()
                .withName("b")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(2)
                .build();

        Comparator<ConfigValue> cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        // higher position (5) should come before lower position (2)
        assertTrue(cmp.compare(first, second) < 0);
        assertTrue(cmp.compare(second, first) > 0);
    }

    @Test
    public void testComparatorProfileSpecificity() {
        // Both have same ordinal & position, both names start with '%'
        ConfigValue lessSpecific = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(1)
                .build();

        // profile list contains two profiles (dev,test) => more specific
        ConfigValue moreSpecific = ConfigValue.builder()
                .withName("%dev,test.my.prop")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(1)
                .build();

        Comparator<ConfigValue> cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        // moreSpecific should be ordered before lessSpecific
        assertTrue(cmp.compare(lessSpecific, moreSpecific) > 0);
        assertTrue(cmp.compare(moreSpecific, lessSpecific) < 0);
    }

    @Test
    public void testComparatorFallsBackWhenNotBothProfiled() {
        ConfigValue profiled = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue plain = ConfigValue.builder()
                .withName("plain.prop")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(1)
                .build();

        Comparator<ConfigValue> cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        // Neither the profile‑specific nor the plain name should trigger the profile‑specific block
        // ordering will be determined by previous rules (ordinal & position) which are equal => result 0
        assertEquals(0, cmp.compare(profiled, plain));
        assertEquals(0, cmp.compare(plain, profiled));
    }

    /* -------------------------------------------------
     *  Additional edge cases for builder behaviour
     * ------------------------------------------------- */

    @Test
    public void testBuilderLineNumberDefaultsToMinusOne() {
        ConfigValue cv = ConfigValue.builder()
                .withName("a")
                .build();

        assertEquals(-1, cv.getLineNumber());
        assertEquals("null", cv.getLocation()); // configSourceName is null, location returns "null"
    }

    @Test
    public void testBuilderNoProblemsSetsEmptyUnmodifiableList() {
        ConfigValue cv = ConfigValue.builder()
                .withName("a")
                .noProblems()
                .build();

        assertFalse(cv.hasProblems());
        assertTrue(cv.getProblems().isEmpty());
        try {
            cv.getProblems().add(problem("x"));
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }
}
