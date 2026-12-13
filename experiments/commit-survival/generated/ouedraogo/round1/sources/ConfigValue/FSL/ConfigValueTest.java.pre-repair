package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValue.ConfigValueBuilder;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigValueTest {

    // -------------------------------------------------------------------------
    // Basic getters and derived getters
    // -------------------------------------------------------------------------
    @Test
    public void testBasicGetters() {
        ConfigValue cv = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withProfile("dev")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(2)
                .withLineNumber(42)
                .withExtendedExpressionHandler("handler")
                .build();

        assertEquals("my.prop", cv.getName());
        assertEquals("%dev.my.prop", cv.getNameProfiled());
        assertEquals("value", cv.getValue());
        assertEquals("raw", cv.getRawValue());
        assertEquals("dev", cv.getProfile());
        assertEquals("source", cv.getConfigSourceName());
        assertEquals("source", cv.getSourceName());
        assertEquals(100, cv.getConfigSourceOrdinal());
        assertEquals(100, cv.getSourceOrdinal());
        assertEquals(2, cv.getConfigSourcePosition());
        assertEquals(42, cv.getLineNumber());
        assertEquals("source:42", cv.getLocation());
        assertEquals("handler", cv.getExtendedExpressionHandler());
    }

    @Test
    public void testLocationWhenLineNumberNotSet() {
        ConfigValue cv = ConfigValue.builder()
                .withName("prop")
                .withConfigSourceName("src")
                .build();

        assertEquals(-1, cv.getLineNumber());
        assertEquals("src", cv.getLocation());
    }

    // -------------------------------------------------------------------------
    // Problems handling
    // -------------------------------------------------------------------------
    @Test
    public void testNoProblems() {
        ConfigValue cv = ConfigValue.builder()
                .withName("p")
                .noProblems()
                .build();

        assertFalse(cv.hasProblems());
        assertTrue(cv.getProblems().isEmpty());
        // verify unmodifiable – attempting to add should throw
        try {
            cv.getProblems().add(new Problem("should fail"));
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testWithProblemsClearsValue() {
        List<Problem> list = new ArrayList<>();
        list.add(new Problem("first"));
        list.add(new Problem("second"));

        ConfigValue cv = ConfigValue.builder()
                .withName("p")
                .withValue("someValue")
                .withProblems(list)
                .build();

        assertTrue(cv.hasProblems());
        assertEquals(2, cv.getProblems().size());
        assertNull(cv.getValue()); // value is forced to null when problems exist
    }

    @Test
    public void testAddProblemViaBuilder() {
        ConfigValue cv = ConfigValue.builder()
                .withName("p")
                .addProblem(new Problem("only"))
                .build();

        assertTrue(cv.hasProblems());
        assertEquals(1, cv.getProblems().size());
        assertEquals("only", cv.getProblems().get(0).getMessage());
    }

    // -------------------------------------------------------------------------
    // with* methods – immutability check
    // -------------------------------------------------------------------------
    @Test
    public void testWithMethodsCreateNewInstances() {
        ConfigValue original = ConfigValue.builder()
                .withName("orig")
                .withValue("v")
                .withRawValue("rv")
                .withProfile("prod")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(5)
                .withLineNumber(7)
                .withExtendedExpressionHandler("h")
                .build();

        ConfigValue changedName = original.withName("newName");
        assertNotSame(original, changedName);
        assertEquals("newName", changedName.getName());
        assertEquals(original.getValue(), changedName.getValue());

        ConfigValue changedValue = original.withValue("newValue");
        assertEquals("newValue", changedValue.getValue());
        assertEquals(original.getName(), changedValue.getName());

        ConfigValue changedProfile = original.withProfile("test");
        assertEquals("test", changedProfile.getProfile());

        ConfigValue changedSourceName = original.withConfigSourceName("newSrc");
        assertEquals("newSrc", changedSourceName.getConfigSourceName());

        ConfigValue changedOrdinal = original.withConfigSourceOrdinal(99);
        assertEquals(99, changedOrdinal.getConfigSourceOrdinal());

        ConfigValue changedPosition = original.withConfigSourcePosition(88);
        assertEquals(88, changedPosition.getConfigSourcePosition());

        ConfigValue changedLine = original.withLineNumber(123);
        assertEquals(123, changedLine.getLineNumber());

        ConfigValue changedHandler = original.withExtendedExpressionHandler("newHandler");
        assertEquals("newHandler", changedHandler.getExtendedExpressionHandler());

        ConfigValue noProblems = original.noProblems();
        assertFalse(noProblems.hasProblems());
    }

    // -------------------------------------------------------------------------
    // equals, hashCode and toString
    // -------------------------------------------------------------------------
    @Test
    public void testEqualsAndHashCode() {
        ConfigValue a = ConfigValue.builder()
                .withName("a")
                .withValue("v")
                .withRawValue("rv")
                .withProfile("p")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(1)
                .withConfigSourcePosition(2)
                .build();

        ConfigValue b = ConfigValue.builder()
                .withName("a")
                .withValue("v")
                .withRawValue("rv")
                .withProfile("p")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(1)
                .withConfigSourcePosition(2)
                .build();

        ConfigValue c = ConfigValue.builder()
                .withName("c")
                .withValue("v")
                .build();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
        assertNotEquals(a.hashCode(), c.hashCode());
    }

    @Test
    public void testToStringContainsAllFields() {
        ConfigValue cv = ConfigValue.builder()
                .withName("n")
                .withValue("val")
                .withRawValue("raw")
                .withProfile("prof")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(3)
                .withConfigSourcePosition(4)
                .withLineNumber(5)
                .build();

        String s = cv.toString();
        assertTrue(s.contains("name='n'"));
        assertTrue(s.contains("value='val'"));
        assertTrue(s.contains("rawValue='raw'"));
        assertTrue(s.contains("profile='prof'"));
        assertTrue(s.contains("configSourceName='src'"));
        assertTrue(s.contains("configSourceOrdinal=3"));
        assertTrue(s.contains("configSourcePosition=4"));
        assertTrue(s.contains("lineNumber=5"));
    }

    // -------------------------------------------------------------------------
    // Comparator tests
    // -------------------------------------------------------------------------
    @Test
    public void testComparatorByOrdinal() {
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
    public void testComparatorByPositionWhenOrdinalEqual() {
        ConfigValue first = ConfigValue.builder()
                .withName("x")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(5)
                .build();

        ConfigValue second = ConfigValue.builder()
                .withName("x")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(2)
                .build();

        // higher position (5) is prioritized -> compare should be negative when first is original
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(first, second) < 0);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(second, first) > 0);
    }

    @Test
    public void testComparatorByProfileSpecificity() {
        // Both have same ordinal and position, names start with '%'
        ConfigValue lessSpecific = ConfigValue.builder()
                .withName("%dev.foo")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue moreSpecific = ConfigValue.builder()
                .withName("%dev.test.foo")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(1)
                .build();

        // moreSpecific has a longer profile chain -> should be ordered before lessSpecific
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(moreSpecific, lessSpecific) < 0);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(lessSpecific, moreSpecific) > 0);
    }

    @Test
    public void testComparatorWhenNamesDoNotStartWithPercent() {
        ConfigValue a = ConfigValue.builder()
                .withName("a")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue b = ConfigValue.builder()
                .withName("b")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(1)
                .build();

        // Neither name starts with '%', comparator should fall through to result == 0
        assertEquals(0, ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(a, b));
    }
}
