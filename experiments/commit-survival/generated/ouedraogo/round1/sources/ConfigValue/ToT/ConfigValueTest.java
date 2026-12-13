package io.smallrye.config;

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

    /* -------------------------------------------------------------
     * Helper methods to create ConfigValue instances used throughout
     * ------------------------------------------------------------- */
    private ConfigValue simpleValue() {
        return ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withProfile(null)
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .withLineNumber(-1)
                .withExtendedExpressionHandler(null)
                .noProblems()
                .build();
    }

    private ConfigValue profiledValue(String profile, String name) {
        return ConfigValue.builder()
                .withName("%" + profile + "." + name)
                .withValue("val")
                .withRawValue("raw")
                .withProfile(profile)
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(200)
                .withConfigSourcePosition(2)
                .withLineNumber(10)
                .withExtendedExpressionHandler("handler")
                .noProblems()
                .build();
    }

    /* -------------------------------------------------------------
     * Basic getter tests
     * ------------------------------------------------------------- */
    @Test
    public void testGettersAndDerivedNames() {
        ConfigValue cv = simpleValue();

        assertEquals("my.prop", cv.getName());
        assertEquals("my.prop", cv.getNameProfiled()); // no profile -> same as name
        assertEquals("value", cv.getValue());
        assertEquals("raw", cv.getRawValue());
        assertNull(cv.getProfile());

        assertEquals("source", cv.getSourceName());
        assertEquals(100, cv.getSourceOrdinal());

        assertEquals("source", cv.getConfigSourceName());
        assertEquals(100, cv.getConfigSourceOrdinal());
        assertEquals(1, cv.getConfigSourcePosition());
        assertEquals(-1, cv.getLineNumber());

        // location when lineNumber is -1 should be just the source name
        assertEquals("source", cv.getLocation());

        assertNull(cv.getExtendedExpressionHandler());

        // No problems initially
        assertFalse(cv.hasProblems());
        assertTrue(cv.getProblems().isEmpty());
    }

    @Test
    public void testProfiledNameAndLocation() {
        ConfigValue cv = profiledValue("dev", "my.prop");

        assertEquals("%dev.my.prop", cv.getName());
        assertEquals("%dev.my.prop", cv.getNameProfiled());

        // location includes line number when present
        assertEquals("src:10", cv.getLocation());

        assertEquals("handler", cv.getExtendedExpressionHandler());
    }

    /* -------------------------------------------------------------
     * Problem handling tests
     * ------------------------------------------------------------- */
    @Test
    public void testProblemsPresenceAndImmutability() {
        Problem p1 = new Problem("first problem");
        Problem p2 = new Problem("second problem");
        List<Problem> list = new ArrayList<>();
        list.add(p1);
        list.add(p2);

        ConfigValue cv = ConfigValue.builder()
                .withName("prop")
                .withValue("val")
                .withProblems(list)
                .build();

        // builder adds problems -> value must be null per build() logic
        assertNull(cv.getValue());

        assertTrue(cv.hasProblems());
        List<Problem> returned = cv.getProblems();
        assertThat(returned, contains(p1, p2));

        // ensure returned list is unmodifiable
        try {
            returned.add(new Problem("new"));
            fail("Returned problems list should be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testNoProblemsAndWithProblemsFluentMethods() {
        ConfigValue base = simpleValue();

        // with no problems – should keep original value
        ConfigValue noProb = base.noProblems();
        assertFalse(noProb.hasProblems());
        assertEquals("value", noProb.getValue());

        // with added problems – value becomes null
        Problem p = new Problem("oops");
        ConfigValue withProb = base.withProblems(Collections.singletonList(p));
        assertTrue(withProb.hasProblems());
        assertNull(withProb.getValue());
        assertEquals(1, withProb.getProblems().size());
        assertEquals("oops", withProb.getProblems().get(0).getMessage());
    }

    /* -------------------------------------------------------------
     * Builder copy (from) and fluent with* methods
     * ------------------------------------------------------------- */
    @Test
    public void testFromBuilderCopiesAllFields() {
        ConfigValue original = profiledValue("test", "my.prop")
                .withLineNumber(42)
                .withConfigSourceOrdinal(123)
                .withConfigSourcePosition(5);

        ConfigValue copy = original.from().build();

        assertEquals(original, copy);
        assertEquals(original.getLocation(), copy.getLocation());
        assertEquals(original.getExtendedExpressionHandler(), copy.getExtendedExpressionHandler());
        assertEquals(original.getConfigSourcePosition(), copy.getConfigSourcePosition());
    }

    @Test
    public void testFluentWithMethodsCreateModifiedCopies() {
        ConfigValue base = simpleValue();

        ConfigValue changedName = base.withName("other.prop");
        assertEquals("other.prop", changedName.getName());
        assertEquals(base.getValue(), changedName.getValue());

        ConfigValue changedValue = base.withValue("newValue");
        assertEquals("newValue", changedValue.getValue());

        ConfigValue changedProfile = base.withProfile("prod");
        assertEquals("prod", changedProfile.getProfile());
        assertEquals("%prod.my.prop", changedProfile.getNameProfiled());

        ConfigValue changedSource = base.withConfigSourceName("newSrc")
                .withConfigSourceOrdinal(300)
                .withConfigSourcePosition(7);
        assertEquals("newSrc", changedSource.getConfigSourceName());
        assertEquals(300, changedSource.getConfigSourceOrdinal());
        assertEquals(7, changedSource.getConfigSourcePosition());

        ConfigValue changedLine = base.withLineNumber(99);
        assertEquals(99, changedLine.getLineNumber());

        ConfigValue changedHandler = base.withExtendedExpressionHandler("newHandler");
        assertEquals("newHandler", changedHandler.getExtendedExpressionHandler());
    }

    /* -------------------------------------------------------------
     * Equality, hashCode and toString
     * ------------------------------------------------------------- */
    @Test
    public void testEqualsAndHashCode() {
        ConfigValue a = simpleValue();
        ConfigValue b = simpleValue(); // identical fields
        ConfigValue c = a.withValue("different");

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        assertFalse(a.equals(c));
        assertNotEquals(a.hashCode(), c.hashCode());

        // Different class should be false
        assertFalse(a.equals("some string"));
        assertFalse(a.equals(null));
    }

    @Test
    public void testToStringContainsAllFields() {
        ConfigValue cv = profiledValue("dev", "my.prop")
                .withLineNumber(12)
                .withConfigSourceOrdinal(50)
                .withConfigSourcePosition(3);

        String str = cv.toString();

        assertThat(str, allOf(
                containsString("name='%dev.my.prop'"),
                containsString("value='val'"),
                containsString("rawValue='raw'"),
                containsString("profile='dev'"),
                containsString("configSourceName='src'"),
                containsString("configSourceOrdinal=50"),
                containsString("configSourcePosition=3"),
                containsString("lineNumber=12")
        ));
    }

    /* -------------------------------------------------------------
     * Comparator tests – covering ordinal, position and profile specificity
     * ------------------------------------------------------------- */
    @Test
    public void testComparatorOrdersByOrdinal() {
        ConfigValue lower = simpleValue().withConfigSourceOrdinal(10);
        ConfigValue higher = simpleValue().withConfigSourceOrdinal(20);

        Comparator<ConfigValue> comp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        assertTrue(comp.compare(lower, higher) < 0);
        assertTrue(comp.compare(higher, lower) > 0);
        assertEquals(0, comp.compare(lower, lower));
    }

    @Test
    public void testComparatorOrdersByPositionWhenOrdinalEqual() {
        ConfigValue first = simpleValue()
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(5);
        ConfigValue second = simpleValue()
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(10); // higher position should win (because multiplied by -1)

        Comparator<ConfigValue> comp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        // second has larger position -> should be considered "smaller" (higher priority)
        assertTrue(comp.compare(first, second) > 0);
        assertTrue(comp.compare(second, first) < 0);
    }

    @Test
    public void testComparatorProfileSpecificity() {
        // Both have same ordinal and position, both names start with '%'
        ConfigValue generic = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue specific = ConfigValue.builder()
                .withName("%dev.test.my.prop") // more segments after %
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        Comparator<ConfigValue> comp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        // specific should win (more specific profile -> larger list size -> negative result)
        assertTrue(comp.compare(generic, specific) > 0);
        assertTrue(comp.compare(specific, generic) < 0);
    }

    @Test
    public void testComparatorWhenNeitherNameIsProfiled() {
        ConfigValue a = ConfigValue.builder()
                .withName("plain.one")
                .withConfigSourceOrdinal(5)
                .withConfigSourcePosition(2)
                .build();

        ConfigValue b = ConfigValue.builder()
                .withName("plain.two")
                .withConfigSourceOrdinal(5)
                .withConfigSourcePosition(2)
                .build();

        Comparator<ConfigValue> comp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        // All comparison fields equal, result should be 0
        assertEquals(0, comp.compare(a, b));
    }
}
