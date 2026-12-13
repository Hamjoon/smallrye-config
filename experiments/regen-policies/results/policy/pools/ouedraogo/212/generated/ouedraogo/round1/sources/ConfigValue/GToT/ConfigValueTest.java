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
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigValueTest {

    /* ----------------------------------------------------------------------
     * Helper methods
     * ---------------------------------------------------------------------- */
    private ConfigValue minimalValue() {
        return ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(0)
                .withLineNumber(-1)
                .build();
    }

    private Problem problem(String msg) {
        return new Problem(msg);
    }

    /* ----------------------------------------------------------------------
     * 1‑12 – getters & simple derived methods
     * ---------------------------------------------------------------------- */
    @Test
    public void testGettersAndDerivedMethods() {
        ConfigValue cv = ConfigValue.builder()
                .withName("my.prop")
                .withValue("val")
                .withRawValue("raw")
                .withProfile("dev")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(200)
                .withConfigSourcePosition(5)
                .withLineNumber(42)
                .build();

        assertEquals("my.prop", cv.getName());
        assertEquals("%dev.my.prop", cv.getNameProfiled());
        assertEquals("val", cv.getValue());
        assertEquals("raw", cv.getRawValue());
        assertEquals("dev", cv.getProfile());
        assertEquals("mySource", cv.getSourceName());
        assertEquals(200, cv.getSourceOrdinal());
        assertEquals("mySource", cv.getConfigSourceName());
        assertEquals(200, cv.getConfigSourceOrdinal());
        assertEquals(5, cv.getConfigSourcePosition());
        assertEquals(42, cv.getLineNumber());
        assertEquals("mySource:42", cv.getLocation());
        assertFalse(cv.hasProblems());
        assertTrue(cv.getProblems().isEmpty());
    }

    @Test
    public void testGetNameProfiledWhenProfileIsNullOrEmpty() {
        ConfigValue withNoProfile = ConfigValue.builder()
                .withName("foo")
                .build();
        assertEquals("foo", withNoProfile.getNameProfiled());

        ConfigValue withEmptyProfile = ConfigValue.builder()
                .withName("foo")
                .withProfile("")
                .build();
        // Empty profile still triggers the prefix logic
        assertEquals("%.", withEmptyProfile.getNameProfiled());
    }

    @Test
    public void testGetLocationWhenLineNumberIsMinusOne() {
        ConfigValue cv = ConfigValue.builder()
                .withName("x")
                .withConfigSourceName("src")
                .withLineNumber(-1)
                .build();
        assertEquals("src", cv.getLocation());
    }

    /* ----------------------------------------------------------------------
     * 13‑14 – problem handling
     * ---------------------------------------------------------------------- */
    @Test
    public void testProblemsBehaviour() {
        Problem p1 = problem("first");
        Problem p2 = problem("second");

        ConfigValue cv = ConfigValue.builder()
                .withName("p")
                .withProblems(Collections.singletonList(p1))
                .build();

        assertTrue(cv.hasProblems());
        List<Problem> probs = cv.getProblems();
        assertEquals(1, probs.size());
        assertSame(p1, probs.get(0));

        // immutability
        try {
            probs.add(p2);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
        }

        // adding a problem via builder should nullify the value
        ConfigValue cv2 = ConfigValue.builder()
                .withName("p")
                .withValue("some")
                .addProblem(p2)
                .build();
        assertTrue(cv2.hasProblems());
        assertNull(cv2.getValue());
    }

    @Test
    public void testBuilderWithProblemsNullAndNoProblems() {
        ConfigValue cv = ConfigValue.builder()
                .withName("n")
                .withProblems(null)   // should be a no‑op
                .noProblems()         // explicitly set to empty list
                .build();

        assertFalse(cv.hasProblems());
        assertTrue(cv.getProblems().isEmpty());
    }

    /* ----------------------------------------------------------------------
     * 15‑21 – with* methods create new instances with one field changed
     * ---------------------------------------------------------------------- */
    @Test
    public void testWithNameChangesOnlyName() {
        ConfigValue original = minimalValue();
        ConfigValue changed = original.withName("new.name");
        assertEquals("new.name", changed.getName());
        assertEquals(original.getValue(), changed.getValue());
        assertEquals(original.getProfile(), changed.getProfile());
    }

    @Test
    public void testWithValueChangesOnlyValue() {
        ConfigValue original = minimalValue();
        ConfigValue changed = original.withValue("newValue");
        assertEquals("newValue", changed.getValue());
        assertEquals(original.getName(), changed.getName());
    }

    @Test
    public void testWithProfileChangesOnlyProfile() {
        ConfigValue original = minimalValue();
        ConfigValue changed = original.withProfile("test");
        assertEquals("test", changed.getProfile());
        assertEquals(original.getName(), changed.getName());
    }

    @Test
    public void testWithConfigSourceNameChangesOnlySourceName() {
        ConfigValue original = minimalValue();
        ConfigValue changed = original.withConfigSourceName("newSource");
        assertEquals("newSource", changed.getConfigSourceName());
        assertEquals(original.getName(), changed.getName());
    }

    @Test
    public void testWithConfigSourceOrdinalChangesOnlyOrdinal() {
        ConfigValue original = minimalValue();
        ConfigValue changed = original.withConfigSourceOrdinal(999);
        assertEquals(999, changed.getConfigSourceOrdinal());
        assertEquals(original.getName(), changed.getName());
    }

    @Test
    public void testWithConfigSourcePositionChangesOnlyPosition() {
        ConfigValue original = minimalValue();
        ConfigValue changed = original.withConfigSourcePosition(77);
        assertEquals(77, changed.getConfigSourcePosition());
    }

    @Test
    public void testWithLineNumberChangesOnlyLineNumber() {
        ConfigValue original = minimalValue();
        ConfigValue changed = original.withLineNumber(123);
        assertEquals(123, changed.getLineNumber());
    }

    @Test
    public void testNoProblemsClearsProblems() {
        ConfigValue cv = ConfigValue.builder()
                .withName("n")
                .addProblem(problem("oops"))
                .build();
        assertTrue(cv.hasProblems());

        ConfigValue cleared = cv.noProblems();
        assertFalse(cleared.hasProblems());
        assertTrue(cleared.getProblems().isEmpty());
    }

    @Test
    public void testWithProblemsMergesLists() {
        Problem p1 = problem("p1");
        Problem p2 = problem("p2");
        ConfigValue cv = ConfigValue.builder()
                .withName("n")
                .withProblems(Collections.singletonList(p1))
                .build();

        ConfigValue merged = cv.withProblems(Collections.singletonList(p2));
        assertTrue(merged.hasProblems());
        assertEquals(2, merged.getProblems().size());
        assertThat(merged.getProblems(), containsInAnyOrder(p1, p2));
    }

    /* ----------------------------------------------------------------------
     * 22‑24 – builder / from()
     * ---------------------------------------------------------------------- */
    @Test
    public void testFromBuilderCreatesEquivalentObject() {
        ConfigValue original = ConfigValue.builder()
                .withName("a")
                .withValue("v")
                .withRawValue("raw")
                .withProfile("p")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(2)
                .withLineNumber(33)
                .addProblem(problem("x"))
                .build();

        ConfigValue rebuilt = original.from().build();
        assertEquals(original, rebuilt);
        assertEquals(original.hashCode(), rebuilt.hashCode());
    }

    @Test
    public void testBuilderBuildResetsValueWhenProblemsExist() {
        ConfigValue cv = ConfigValue.builder()
                .withName("n")
                .withValue("shouldBeNull")
                .addProblem(problem("bad"))
                .build();

        assertTrue(cv.hasProblems());
        assertNull(cv.getValue());
    }

    /* ----------------------------------------------------------------------
     * 25‑27 – equals, hashCode, toString
     * ---------------------------------------------------------------------- */
    @Test
    public void testEqualsAndHashCode() {
        ConfigValue cv1 = minimalValue();
        ConfigValue cv2 = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(0)
                .withLineNumber(-1)
                .build();

        assertEquals(cv1, cv2);
        assertEquals(cv1.hashCode(), cv2.hashCode());

        // different name
        ConfigValue cv3 = cv2.withName("other");
        assertNotEquals(cv1, cv3);
        assertNotEquals(cv1.hashCode(), cv3.hashCode());

        // compare with null / other class
        assertNotEquals(cv1, null);
        assertNotEquals(cv1, "some string");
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
        assertThat(s, allOf(
                containsString("name='n'"),
                containsString("value='v'"),
                containsString("rawValue='r'"),
                containsString("profile='p'"),
                containsString("configSourceName='src'"),
                containsString("configSourceOrdinal=1"),
                containsString("configSourcePosition=2"),
                containsString("lineNumber=3")
        ));
    }

    /* ----------------------------------------------------------------------
     * 28 – CONFIG_SOURCE_COMPARATOR
     * ---------------------------------------------------------------------- */
    @Test
    public void testComparatorOrdersByOrdinal() {
        ConfigValue low = ConfigValue.builder().withName("a").withConfigSourceOrdinal(10).build();
        ConfigValue high = ConfigValue.builder().withName("b").withConfigSourceOrdinal(20).build();

        Comparator<ConfigValue> cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        assertTrue(cmp.compare(low, high) < 0);
        assertTrue(cmp.compare(high, low) > 0);
    }

    @Test
    public void testComparatorOrdersByPositionWhenOrdinalEqual() {
        ConfigValue first = ConfigValue.builder()
                .withName("a")
                .withConfigSourceOrdinal(5)
                .withConfigSourcePosition(1)
                .build();
        ConfigValue second = ConfigValue.builder()
                .withName("b")
                .withConfigSourceOrdinal(5)
                .withConfigSourcePosition(3)
                .build();

        Comparator<ConfigValue> cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        // higher position wins (because comparator multiplies by -1)
        assertTrue(cmp.compare(first, second) > 0);
        assertTrue(cmp.compare(second, first) < 0);
    }

    @Test
    public void testComparatorPrefersMoreSpecificProfile() {
        // Both have a profile, same ordinal & position
        ConfigValue generic = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(0)
                .build();

        ConfigValue specific = ConfigValue.builder()
                .withName("%dev.us-east-1.my.prop")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(0)
                .build();

        Comparator<ConfigValue> cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        // specific has more profile segments → should be ordered before generic
        assertTrue(cmp.compare(specific, generic) < 0);
        assertTrue(cmp.compare(generic, specific) > 0);
    }

    @Test
    public void testComparatorWhenNamesDoNotStartWithPercent() {
        ConfigValue a = ConfigValue.builder()
                .withName("plain")
                .withConfigSourceOrdinal(1)
                .withConfigSourcePosition(0)
                .build();
        ConfigValue b = ConfigValue.builder()
                .withName("%profile.plain")
                .withConfigSourceOrdinal(1)
                .withConfigSourcePosition(0)
                .build();

        Comparator<ConfigValue> cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        // No special profile handling because only one name starts with '%'
        assertEquals(0, cmp.compare(a, b));
    }
}
