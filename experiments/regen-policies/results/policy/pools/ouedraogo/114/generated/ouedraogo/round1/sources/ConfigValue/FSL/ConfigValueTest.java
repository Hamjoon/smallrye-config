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

public class ConfigValueTest {

    // --------------------------------------------------------------------
    // Basic getters and derived values
    // --------------------------------------------------------------------
    @Test
    public void testBasicGettersAndDerivedValues() {
        ConfigValue cv = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("${my.prop}")
                .withProfile("dev")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(250)
                .withConfigSourcePosition(5)
                .withLineNumber(42)
                .build();

        assertEquals("my.prop", cv.getName());
        assertEquals("%dev.my.prop", cv.getNameProfiled());
        assertEquals("value", cv.getValue());
        assertEquals("${my.prop}", cv.getRawValue());
        assertEquals("dev", cv.getProfile());
        assertEquals("mySource", cv.getConfigSourceName());
        assertEquals(250, cv.getConfigSourceOrdinal());
        assertEquals(5, cv.getConfigSourcePosition());
        assertEquals(42, cv.getLineNumber());
        assertEquals("mySource:42", cv.getLocation());
        // source name/ordinal are delegated to config source getters
        assertEquals("mySource", cv.getSourceName());
        assertEquals(250, cv.getSourceOrdinal());
    }

    @Test
    public void testDerivedValuesWhenOptionalFieldsAreMissing() {
        ConfigValue cv = ConfigValue.builder()
                .withName("simple")
                .withValue("v")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(100)
                .build();

        // profile is null -> getNameProfiled returns the plain name
        assertEquals("simple", cv.getNameProfiled());
        // lineNumber defaults to -1 -> location is just the source name
        assertEquals("src", cv.getLocation());
    }

    // --------------------------------------------------------------------
    // Problems handling
    // --------------------------------------------------------------------
    @Test
    public void testNoProblems() {
        ConfigValue cv = ConfigValue.builder()
                .withName("n")
                .noProblems()
                .build();

        assertFalse(cv.hasProblems());
        assertTrue(cv.getProblems().isEmpty());
    }

    @Test
    public void testAddProblemAndImmutabilityOfReturnedList() {
        Problem p = new Problem("test problem");
        ConfigValue cv = ConfigValue.builder()
                .withName("n")
                .addProblem(p)
                .build();

        assertTrue(cv.hasProblems());
        List<Problem> problems = cv.getProblems();
        assertEquals(1, problems.size());
        assertEquals("test problem", problems.get(0).getMessage());

        // The list returned by getProblems() must be unmodifiable
        try {
            problems.add(new Problem("another"));
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testWithProblemsCopiesList() {
        List<Problem> src = new ArrayList<>();
        src.add(new Problem("first"));
        src.add(new Problem("second"));

        ConfigValue cv = ConfigValue.builder()
                .withName("n")
                .withProblems(src)
                .build();

        // Ensure the internal list is a copy – mutating src does not affect cv
        src.clear();
        assertEquals(2, cv.getProblems().size());
    }

    // --------------------------------------------------------------------
    // with* methods create new instances
    // --------------------------------------------------------------------
    @Test
    public void testWithMethodsCreateNewInstances() {
        ConfigValue original = ConfigValue.builder()
                .withName("a")
                .withValue("v")
                .withProfile("p")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(1)
                .withLineNumber(7)
                .build();

        ConfigValue changedName = original.withName("b");
        assertEquals("b", changedName.getName());
        assertEquals(original.getValue(), changedName.getValue());

        ConfigValue changedValue = original.withValue("v2");
        assertEquals("v2", changedValue.getValue());
        assertEquals(original.getName(), changedValue.getName());

        ConfigValue changedProfile = original.withProfile("prod");
        assertEquals("prod", changedProfile.getProfile());
        assertEquals(original.getName(), changedProfile.getName());

        ConfigValue changedSource = original.withConfigSourceName("src2");
        assertEquals("src2", changedSource.getConfigSourceName());

        ConfigValue changedOrdinal = original.withConfigSourceOrdinal(99);
        assertEquals(99, changedOrdinal.getConfigSourceOrdinal());

        ConfigValue changedPosition = original.withConfigSourcePosition(5);
        assertEquals(5, changedPosition.getConfigSourcePosition());

        ConfigValue changedLine = original.withLineNumber(100);
        assertEquals(100, changedLine.getLineNumber());

        ConfigValue noProblems = original.noProblems();
        assertFalse(noProblems.hasProblems());
    }

    // --------------------------------------------------------------------
    // equals, hashCode and toString
    // --------------------------------------------------------------------
    @Test
    public void testEqualsAndHashCode() {
        ConfigValue cv1 = ConfigValue.builder()
                .withName("x")
                .withValue("1")
                .withRawValue("raw")
                .withProfile("dev")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(2)
                .build();

        ConfigValue cv2 = ConfigValue.builder()
                .withName("x")
                .withValue("1")
                .withRawValue("raw")
                .withProfile("dev")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(2)
                .build();

        assertEquals(cv1, cv2);
        assertEquals(cv1.hashCode(), cv2.hashCode());

        // Different name
        ConfigValue cvDiffName = cv1.withName("y");
        assertNotEquals(cv1, cvDiffName);

        // Different value (including null)
        ConfigValue cvDiffValue = cv1.withValue(null);
        assertNotEquals(cv1, cvDiffValue);

        // Different profile
        ConfigValue cvDiffProfile = cv1.withProfile("prod");
        assertNotEquals(cv1, cvDiffProfile);

        // Different ordinal
        ConfigValue cvDiffOrdinal = cv1.withConfigSourceOrdinal(99);
        assertNotEquals(cv1, cvDiffOrdinal);
    }

    @Test
    public void testEqualsWithNullAndOtherClass() {
        ConfigValue cv = ConfigValue.builder().withName("n").build();
        assertNotEquals(cv, null);
        assertNotEquals(cv, "some string");
    }

    @Test
    public void testToStringContainsAllFields() {
        ConfigValue cv = ConfigValue.builder()
                .withName("test")
                .withValue("val")
                .withRawValue("raw")
                .withProfile("dev")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(123)
                .withConfigSourcePosition(4)
                .withLineNumber(99)
                .build();

        String s = cv.toString();
        assertTrue(s.contains("name='test'"));
        assertTrue(s.contains("value='val'"));
        assertTrue(s.contains("rawValue='raw'"));
        assertTrue(s.contains("profile='dev'"));
        assertTrue(s.contains("configSourceName='src'"));
        assertTrue(s.contains("configSourceOrdinal=123"));
        assertTrue(s.contains("configSourcePosition=4"));
        assertTrue(s.contains("lineNumber=99"));
    }

    // --------------------------------------------------------------------
    // Comparator tests
    // --------------------------------------------------------------------
    @Test
    public void testComparatorOrdersByOrdinal() {
        ConfigValue low = ConfigValue.builder().withName("a").withConfigSourceOrdinal(100).build();
        ConfigValue high = ConfigValue.builder().withName("b").withConfigSourceOrdinal(200).build();

        Comparator<ConfigValue> cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        assertTrue(cmp.compare(low, high) < 0);
        assertTrue(cmp.compare(high, low) > 0);
    }

    @Test
    public void testComparatorOrdersByPositionWhenOrdinalEqual() {
        ConfigValue earlier = ConfigValue.builder()
                .withName("a")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue later = ConfigValue.builder()
                .withName("b")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(5)
                .build();

        Comparator<ConfigValue> cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        // later (higher position) should come before earlier
        assertTrue(cmp.compare(earlier, later) > 0);
        assertTrue(cmp.compare(later, earlier) < 0);
    }

    @Test
    public void testComparatorPrefersMoreSpecificProfileWhenBothNamesAreProfiled() {
        // Both have same ordinal and position
        ConfigValue generic = ConfigValue.builder()
                .withName("%dev.prop")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(0)
                .build();

        ConfigValue specific = ConfigValue.builder()
                .withName("%dev.test.prop")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(0)
                .build();

        Comparator<ConfigValue> cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        // more specific (more profile segments) should be ordered first
        assertTrue(cmp.compare(generic, specific) > 0);
        assertTrue(cmp.compare(specific, generic) < 0);
    }

    @Test
    public void testComparatorFallsBackToZeroWhenAllTie() {
        ConfigValue cv1 = ConfigValue.builder()
                .withName("plain")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(2)
                .build();

        ConfigValue cv2 = ConfigValue.builder()
                .withName("plain")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(2)
                .build();

        Comparator<ConfigValue> cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        assertEquals(0, cmp.compare(cv1, cv2));
    }

    // --------------------------------------------------------------------
    // Helper to create a Problem (uses the public constructor)
    // --------------------------------------------------------------------
    private Problem problem(String msg) {
        return new Problem(msg);
    }
}
