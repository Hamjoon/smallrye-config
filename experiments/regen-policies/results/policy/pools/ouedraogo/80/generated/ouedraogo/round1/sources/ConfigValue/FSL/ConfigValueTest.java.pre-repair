package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValue.ConfigValueBuilder;
import io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigValueTest {

    /* -------------------------------------------------------
     *  Basic getters and derived getters
     * ------------------------------------------------------- */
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
                .build();

        assertEquals("my.prop", cv.getName());
        assertEquals("%dev.my.prop", cv.getNameProfiled());
        assertEquals("value", cv.getValue());
        assertEquals("raw", cv.getRawValue());
        assertEquals("dev", cv.getProfile());
        assertEquals("source", cv.getSourceName());
        assertEquals(100, cv.getSourceOrdinal());
        assertEquals("source", cv.getConfigSourceName());
        assertEquals(100, cv.getConfigSourceOrdinal());
        assertEquals(2, cv.getConfigSourcePosition());
        assertEquals(42, cv.getLineNumber());
        assertEquals("source:42", cv.getLocation());
    }

    @Test
    public void testLocationWhenLineNumberMissing() {
        ConfigValue cv = ConfigValue.builder()
                .withName("prop")
                .withConfigSourceName("src")
                .withLineNumber(-1) // default is -1, but set explicitly for clarity
                .build();

        assertEquals("src", cv.getLocation());
    }

    /* -------------------------------------------------------
     *  Problems handling
     * ------------------------------------------------------- */
    @Test
    public void testProblemsEmpty() {
        ConfigValue cv = ConfigValue.builder()
                .withName("p")
                .noProblems()
                .build();

        assertFalse(cv.hasProblems());
        assertTrue(cv.getProblems().isEmpty());

        // the returned list must be immutable
        try {
            cv.getProblems().add(new Problem("should fail"));
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testProblemsNonEmpty() {
        Problem problem1 = new Problem("first");
        Problem problem2 = new Problem("second");

        List<Problem> list = new ArrayList<>();
        list.add(problem1);
        list.add(problem2);

        ConfigValue cv = ConfigValue.builder()
                .withName("p")
                .withProblems(list)
                .build();

        assertTrue(cv.hasProblems());
        List<Problem> returned = cv.getProblems();
        assertEquals(2, returned.size());
        assertThat(returned, containsInAnyOrder(problem1, problem2));

        // the original list can still be modified without affecting the ConfigValue
        list.clear();
        assertEquals(2, returned.size());

        // the returned list must be immutable
        try {
            returned.remove(0);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    /* -------------------------------------------------------
     *  with* methods – immutability and field replacement
     * ------------------------------------------------------- */
    @Test
    public void testWithMethodsCreateNewInstances() {
        ConfigValue original = ConfigValue.builder()
                .withName("original")
                .withValue("v")
                .withRawValue("raw")
                .withProfile("prod")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(200)
                .withConfigSourcePosition(5)
                .withLineNumber(10)
                .build();

        ConfigValue changedName = original.withName("changed");
        ConfigValue changedValue = original.withValue("newV");
        ConfigValue changedProfile = original.withProfile("test");
        ConfigValue changedSourceName = original.withConfigSourceName("newSrc");
        ConfigValue changedOrdinal = original.withConfigSourceOrdinal(300);
        ConfigValue changedPosition = original.withConfigSourcePosition(7);
        ConfigValue changedLine = original.withLineNumber(99);
        ConfigValue noProblems = original.noProblems();
        ConfigValue withProblems = original.withProblems(Collections.singletonList(new Problem("oops")));

        // original remains unchanged
        assertEquals("original", original.getName());
        assertEquals("v", original.getValue());
        assertEquals("prod", original.getProfile());
        assertEquals("src", original.getConfigSourceName());
        assertEquals(200, original.getConfigSourceOrdinal());
        assertEquals(5, original.getConfigSourcePosition());
        assertEquals(10, original.getLineNumber());
        assertTrue(original.hasProblems()); // builder did not clear problems, default is null -> false, but after build with no problems it stays null; we didn't set problems, so hasProblems()==false

        // each with* returns a new object with only the targeted field changed
        assertEquals("changed", changedName.getName());
        assertEquals("v", changedName.getValue());

        assertEquals("newV", changedValue.getValue());
        assertEquals("v", original.getValue());

        assertEquals("test", changedProfile.getProfile());
        assertEquals("prod", original.getProfile());

        assertEquals("newSrc", changedSourceName.getConfigSourceName());

        assertEquals(300, changedOrdinal.getConfigSourceOrdinal());

        assertEquals(7, changedPosition.getConfigSourcePosition());

        assertEquals(99, changedLine.getLineNumber());

        // noProblems clears problems
        assertFalse(noProblems.hasProblems());

        // withProblems adds a problem (value becomes null per builder logic)
        assertTrue(withProblems.hasProblems());
        assertNull(withProblems.getValue());
    }

    /* -------------------------------------------------------
     *  equals, hashCode and toString
     * ------------------------------------------------------- */
    @Test
    public void testEqualsAndHashCode() {
        ConfigValue a = ConfigValue.builder()
                .withName("a")
                .withValue("val")
                .withRawValue("raw")
                .withProfile("dev")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue b = ConfigValue.builder()
                .withName("a")
                .withValue("val")
                .withRawValue("raw")
                .withProfile("dev")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue different = ConfigValue.builder()
                .withName("a")
                .withValue("other")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(1)
                .build();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        assertNotEquals(a, different);
        assertNotEquals(a, null);
        assertNotEquals(a, "some string");
    }

    @Test
    public void testToStringContainsAllFields() {
        ConfigValue cv = ConfigValue.builder()
                .withName("my.name")
                .withValue("v")
                .withRawValue("raw")
                .withProfile("prod")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(42)
                .withConfigSourcePosition(3)
                .withLineNumber(7)
                .build();

        String s = cv.toString();
        assertThat(s, allOf(
                containsString("name='my.name'"),
                containsString("value='v'"),
                containsString("rawValue='raw'"),
                containsString("profile='prod'"),
                containsString("configSourceName='src'"),
                containsString("configSourceOrdinal=42"),
                containsString("configSourcePosition=3"),
                containsString("lineNumber=7")
        ));
    }

    /* -------------------------------------------------------
     *  Comparator tests
     * ------------------------------------------------------- */
    @Test
    public void testComparatorByOrdinal() {
        ConfigValue lower = ConfigValue.builder()
                .withName("x")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(0)
                .build();

        ConfigValue higher = ConfigValue.builder()
                .withName("x")
                .withConfigSourceOrdinal(20)
                .withConfigSourcePosition(0)
                .build();

        // lower ordinal should come first (negative result)
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(lower, higher) < 0);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(higher, lower) > 0);
    }

    @Test
    public void testComparatorByPositionWhenOrdinalEqual() {
        ConfigValue first = ConfigValue.builder()
                .withName("x")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(5) // higher position
                .build();

        ConfigValue second = ConfigValue.builder()
                .withName("x")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(2) // lower position
                .build();

        // higher position (5) should be ordered before lower (2)
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(first, second) < 0);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(second, first) > 0);
    }

    @Test
    public void testComparatorByProfileSpecificity() {
        // Both names are profiled (start with '%')
        ConfigValue lessSpecific = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue moreSpecific = ConfigValue.builder()
                .withName("%dev.test.my.prop")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(1)
                .build();

        // more specific (more profile segments) should be ordered before less specific
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(moreSpecific, lessSpecific) < 0);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(lessSpecific, moreSpecific) > 0);
    }

    @Test
    public void testComparatorWhenNeitherProfiledAndAllOtherEqual() {
        ConfigValue a = ConfigValue.builder()
                .withName("a.prop")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue b = ConfigValue.builder()
                .withName("b.prop")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(1)
                .build();

        // Neither name starts with '%', and all other fields equal -> comparator returns 0
        assertEquals(0, ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(a, b));
        assertEquals(0, ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(b, a));
    }
}
