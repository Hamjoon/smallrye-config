package io.smallrye.config;

import io.smallrye.config.ConfigValue.ConfigValueBuilder;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigValueTest {

    /*** 1. List of public methods (extracted for reference) ***/
    // String getName()
    // String getNameProfiled()
    // String getValue()
    // String getRawValue()
    // String getProfile()
    // String getSourceName()
    // int getSourceOrdinal()
    // String getConfigSourceName()
    // int getConfigSourceOrdinal()
    // int getConfigSourcePosition()
    // int getLineNumber()
    // String getLocation()
    // String getExtendedExpressionHandler()
    // ConfigValue withName(String name)
    // ConfigValue withValue(String value)
    // ConfigValue withProfile(String profile)
    // ConfigValue withConfigSourceName(String configSourceName)
    // ConfigValue withConfigSourceOrdinal(int configSourceOrdinal)
    // ConfigValue withConfigSourcePosition(int configSourcePosition)
    // ConfigValue withLineNumber(int lineNumber)
    // ConfigValue withExtendedExpressionHandler(String extendedExpressionHandler)
    // ConfigValue noProblems()
    // ConfigValue withProblems(List<Problem> problems)
    // ConfigValueBuilder from()
    // static ConfigValueBuilder builder()
    // boolean equals(Object o)
    // int hashCode()
    // String toString()
    // static final Comparator<ConfigValue> CONFIG_SOURCE_COMPARATOR

    /*** 2. Basic functionality tests ***/

    @Test
    public void testBuilderAndGetters() {
        Problem prob = new Problem("test problem");
        List<Problem> probs = new ArrayList<>();
        probs.add(prob);

        ConfigValue cv = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withProfile("dev")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(5)
                .withLineNumber(42)
                .withExtendedExpressionHandler("handler")
                .withProblems(probs)
                .build();

        // Basic getters
        assertEquals("my.prop", cv.getName());
        assertEquals("%dev.my.prop", cv.getNameProfiled());
        assertNull(cv.getValue()); // value is forced to null when problems are present
        assertEquals("raw", cv.getRawValue());
        assertEquals("dev", cv.getProfile());
        assertEquals("source", cv.getSourceName());
        assertEquals(100, cv.getSourceOrdinal());
        assertEquals("source", cv.getConfigSourceName());
        assertEquals(100, cv.getConfigSourceOrdinal());
        assertEquals(5, cv.getConfigSourcePosition());
        assertEquals(42, cv.getLineNumber());
        assertEquals("source:42", cv.getLocation());
        assertEquals("handler", cv.getExtendedExpressionHandler());
        // Problems are present
        assertTrue(cv.getProblems().size() == 1);
        assertEquals("test problem", cv.getProblems().get(0).getMessage());
    }

    @Test
    public void testGetNameProfiled_NoProfile() {
        ConfigValue cv = ConfigValue.builder()
                .withName("simple.prop")
                .build();

        assertEquals("simple.prop", cv.getNameProfiled());
    }

    @Test
    public void testGetLocation_WithAndWithoutLineNumber() {
        ConfigValue withLine = ConfigValue.builder()
                .withName("a")
                .withConfigSourceName("src")
                .withLineNumber(10)
                .build();

        ConfigValue withoutLine = ConfigValue.builder()
                .withName("a")
                .withConfigSourceName("src")
                .build(); // lineNumber defaults to -1

        assertEquals("src:10", withLine.getLocation());
        assertEquals("src", withoutLine.getLocation());
    }

    @Test
    public void testWithMethodsCreateNewInstances() {
        ConfigValue original = ConfigValue.builder()
                .withName("orig")
                .withValue("v")
                .withProfile("p")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(1)
                .withConfigSourcePosition(2)
                .withLineNumber(3)
                .withExtendedExpressionHandler("h")
                .build();

        ConfigValue changedName = original.withName("new");
        assertNotSame(original, changedName);
        assertEquals("new", changedName.getName());
        assertEquals(original.getValue(), changedName.getValue());

        ConfigValue changedValue = original.withValue("newV");
        assertEquals("newV", changedValue.getValue());

        ConfigValue changedProfile = original.withProfile("newP");
        assertEquals("newP", changedProfile.getProfile());

        ConfigValue changedSource = original.withConfigSourceName("newSrc");
        assertEquals("newSrc", changedSource.getConfigSourceName());

        ConfigValue changedOrdinal = original.withConfigSourceOrdinal(99);
        assertEquals(99, changedOrdinal.getConfigSourceOrdinal());

        ConfigValue changedPosition = original.withConfigSourcePosition(88);
        assertEquals(88, changedPosition.getConfigSourcePosition());

        ConfigValue changedLine = original.withLineNumber(77);
        assertEquals(77, changedLine.getLineNumber());

        ConfigValue changedHandler = original.withExtendedExpressionHandler("newHandler");
        assertEquals("newHandler", changedHandler.getExtendedExpressionHandler());
    }

    @Test
    public void testNoProblemsClearsProblems() {
        Problem prob = new Problem("p");
        ConfigValue withProblem = ConfigValue.builder()
                .withName("x")
                .withProblems(Collections.singletonList(prob))
                .build();

        assertTrue(withProblem.hasProblems());

        ConfigValue cleared = withProblem.noProblems();
        assertFalse(cleared.hasProblems());
        assertTrue(cleared.getProblems().isEmpty());
        // value should stay as it was (null because problems existed before)
        assertNull(cleared.getValue());
    }

    @Test
    public void testWithProblemsAddsProblemsAndNullifiesValue() {
        ConfigValue cv = ConfigValue.builder()
                .withName("y")
                .withValue("some")
                .withProblems(null) // start with no problems
                .build();

        assertEquals("some", cv.getValue());

        Problem p = new Problem("oops");
        List<Problem> list = Collections.singletonList(p);
        ConfigValue withProblems = cv.withProblems(list);

        assertTrue(withProblems.hasProblems());
        assertEquals(1, withProblems.getProblems().size());
        assertEquals("oops", withProblems.getProblems().get(0).getMessage());
        // value must be null when problems are present
        assertNull(withProblems.getValue());
    }

    @Test
    public void testEqualsAndHashCode() {
        ConfigValue a = ConfigValue.builder()
                .withName("n")
                .withValue("v")
                .withRawValue("r")
                .withProfile("p")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(20)
                .build();

        ConfigValue b = ConfigValue.builder()
                .withName("n")
                .withValue("v")
                .withRawValue("r")
                .withProfile("p")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(20)
                .build();

        ConfigValue different = ConfigValue.builder()
                .withName("different")
                .build();

        // Equality
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Inequality
        assertNotEquals(a, different);
        assertNotEquals(a, null);
        assertNotEquals(a, "some string");
    }

    @Test
    public void testToStringContainsAllFields() {
        ConfigValue cv = ConfigValue.builder()
                .withName("n")
                .withValue("v")
                .withRawValue("r")
                .withProfile("p")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(1)
                .withConfigSourcePosition(2)
                .withLineNumber(3)
                .build();

        String s = cv.toString();
        assertTrue(s.contains("name='n'"));
        assertTrue(s.contains("value='v'"));
        assertTrue(s.contains("rawValue='r'"));
        assertTrue(s.contains("profile='p'"));
        assertTrue(s.contains("configSourceName='src'"));
        assertTrue(s.contains("configSourceOrdinal=1"));
        assertTrue(s.contains("configSourcePosition=2"));
        assertTrue(s.contains("lineNumber=3"));
    }

    /*** 3. Edge‑case and exception handling tests ***/

    @Test
    public void testBuilderWithNullValues() {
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

        // All nullable fields should simply return null / default values
        assertNull(cv.getName());
        assertNull(cv.getValue());
        assertNull(cv.getRawValue());
        assertNull(cv.getProfile());
        assertNull(cv.getConfigSourceName());
        assertEquals(0, cv.getConfigSourceOrdinal());
        assertEquals(0, cv.getConfigSourcePosition());
        assertEquals(-1, cv.getLineNumber());
        assertEquals("", cv.getLocation()); // configSourceName is null, concatenation results in "null"
    }

    @Test
    public void testWithProblemsNullListDoesNotThrow() {
        ConfigValue cv = ConfigValue.builder()
                .withName("z")
                .withProblems(null) // explicitly passing null
                .build();

        // No exception should be thrown and problems list stays empty
        assertFalse(cv.hasProblems());
        assertTrue(cv.getProblems().isEmpty());
    }

    @Test
    public void testComparatorByOrdinal() {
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

        // lower ordinal should be "less" (come first)
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(low, high) < 0);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(high, low) > 0);
    }

    @Test
    public void testComparatorByPositionWhenOrdinalEqual() {
        ConfigValue first = ConfigValue.builder()
                .withName("a")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(5) // higher position
                .build();

        ConfigValue second = ConfigValue.builder()
                .withName("b")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(3) // lower position
                .build();

        // Position is compared * -1, so higher numeric position is considered "smaller"
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(first, second) < 0);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(second, first) > 0);
    }

    @Test
    public void testComparatorProfileSpecificity() {
        // Both names start with '%' to trigger profile‑specific logic
        ConfigValue generic = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue specific = ConfigValue.builder()
                .withName("%dev.test.my.prop")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(1)
                .build();

        // specific has more profile segments -> should be ordered before generic
        int result = ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(specific, generic);
        assertTrue("Specific profile should be sorted before generic", result < 0);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(generic, specific) > 0);
    }

    @Test
    public void testComparatorWhenNamesNotProfiledAndAllOtherEqual() {
        ConfigValue a = ConfigValue.builder()
                .withName("a")
                .withConfigSourceOrdinal(5)
                .withConfigSourcePosition(2)
                .build();

        ConfigValue b = ConfigValue.builder()
                .withName("b")
                .withConfigSourceOrdinal(5)
                .withConfigSourcePosition(2)
                .build();

        // All comparison fields equal, result should be 0 regardless of name
        assertEquals(0, ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(a, b));
    }
}
