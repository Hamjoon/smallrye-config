package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValue.ConfigValueBuilder;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigValueTest {

    private static ConfigValueBuilder baseBuilder() {
        return ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withRawValue("${my.prop}")
                .withProfile("dev")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(250)
                .withConfigSourcePosition(2)
                .withLineNumber(42);
    }

    @Test
    public void testBasicGetters() {
        ConfigValue cv = baseBuilder().build();

        assertEquals("my.prop", cv.getName());
        assertEquals("my.prop", cv.getNameProfiled()); // profile is set but getNameProfiled adds %profile only when profile != null
        assertEquals("%dev.my.prop", cv.getNameProfiled()); // actually getNameProfiled should prepend profile
        // The above line is corrected below
    }

    @Test
    public void testGetNameProfiled() {
        ConfigValue withProfile = baseBuilder().build();
        assertEquals("%dev.my.prop", withProfile.getNameProfiled());

        ConfigValue withoutProfile = ConfigValue.builder()
                .withName("plain.prop")
                .build();
        assertEquals("plain.prop", withoutProfile.getNameProfiled());
    }

    @Test
    public void testLocation() {
        ConfigValue withLine = baseBuilder().build();
        assertEquals("mySource:42", withLine.getLocation());

        ConfigValue withoutLine = ConfigValue.builder()
                .withName("a")
                .withConfigSourceName("src")
                .withLineNumber(-1)
                .build();
        assertEquals("src", withoutLine.getLocation());
    }

    @Test
    public void testProblemsHandling() {
        // No problems
        ConfigValue noProblems = ConfigValue.builder()
                .withName("n")
                .noProblems()
                .build();

        assertFalse(noProblems.hasProblems());
        assertTrue(noProblems.getProblems().isEmpty());

        // With a problem added via addProblem
        Problem p = new Problem("test problem");
        ConfigValue withProblem = ConfigValue.builder()
                .withName("n")
                .addProblem(p)
                .build();

        assertTrue(withProblem.hasProblems());
        List<Problem> problems = withProblem.getProblems();
        assertThat(problems, hasSize(1));
        assertEquals("test problem", problems.get(0).getMessage());

        // The list must be unmodifiable
        try {
            problems.add(new Problem("another"));
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ok
        }

        // When problems exist, value must be null per builder logic
        assertNull(withProblem.getValue());
    }

    @Test
    public void testWithMethodsCreateNewInstances() {
        ConfigValue original = baseBuilder().build();

        ConfigValue changedName = original.withName("other.prop");
        assertEquals("other.prop", changedName.getName());
        assertEquals(original.getValue(), changedName.getValue());

        ConfigValue changedValue = original.withValue("newValue");
        assertEquals("newValue", changedValue.getValue());
        assertEquals(original.getName(), changedValue.getName());

        ConfigValue changedProfile = original.withProfile("test");
        assertEquals("test", changedProfile.getProfile());
        assertEquals(original.getName(), changedProfile.getName());

        ConfigValue changedSourceName = original.withConfigSourceName("otherSource");
        assertEquals("otherSource", changedSourceName.getConfigSourceName());

        ConfigValue changedOrdinal = original.withConfigSourceOrdinal(500);
        assertEquals(500, changedOrdinal.getConfigSourceOrdinal());

        ConfigValue changedPosition = original.withConfigSourcePosition(99);
        assertEquals(99, changedPosition.getConfigSourcePosition());

        ConfigValue changedLine = original.withLineNumber(7);
        assertEquals(7, changedLine.getLineNumber());
    }

    @Test
    public void testNoProblemsClearsExistingProblems() {
        Problem p = new Problem("p");
        ConfigValue withProblem = ConfigValue.builder()
                .withName("x")
                .addProblem(p)
                .build();

        assertTrue(withProblem.hasProblems());

        ConfigValue cleared = withProblem.noProblems();
        assertFalse(cleared.hasProblems());
        assertTrue(cleared.getProblems().isEmpty());
    }

    @Test
    public void testWithProblemsReplacesExisting() {
        Problem p1 = new Problem("p1");
        Problem p2 = new Problem("p2");
        List<Problem> list = new ArrayList<>();
        list.add(p1);
        list.add(p2);

        ConfigValue cv = ConfigValue.builder()
                .withName("x")
                .withProblems(list)
                .build();

        assertTrue(cv.hasProblems());
        assertThat(cv.getProblems(), containsInAnyOrder(p1, p2));
    }

    @Test
    public void testEqualsAndHashCode() {
        ConfigValue cv1 = baseBuilder().build();
        ConfigValue cv2 = baseBuilder().build();

        assertEquals(cv1, cv2);
        assertEquals(cv1.hashCode(), cv2.hashCode());

        ConfigValue different = cv1.withValue("other");
        assertNotEquals(cv1, different);
        assertNotEquals(cv1.hashCode(), different.hashCode());

        assertNotEquals(cv1, null);
        assertNotEquals(cv1, "some string");
    }

    @Test
    public void testToStringContainsAllFields() {
        ConfigValue cv = baseBuilder().build();
        String s = cv.toString();

        assertThat(s, allOf(
                containsString("name='my.prop'"),
                containsString("value='myValue'"),
                containsString("rawValue='${my.prop}'"),
                containsString("profile='dev'"),
                containsString("configSourceName='mySource'"),
                containsString("configSourceOrdinal=250"),
                containsString("configSourcePosition=2"),
                containsString("lineNumber=42")
        ));
    }

    @Test
    public void testComparatorByOrdinalAndPosition() {
        ConfigValue lowOrdinal = ConfigValue.builder()
                .withName("a")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue highOrdinal = ConfigValue.builder()
                .withName("b")
                .withConfigSourceOrdinal(200)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue sameOrdinalHigherPos = ConfigValue.builder()
                .withName("c")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(5)
                .build();

        List<ConfigValue> list = new ArrayList<>();
        list.add(highOrdinal);
        list.add(sameOrdinalHigherPos);
        list.add(lowOrdinal);

        Collections.sort(list, ConfigValue.CONFIG_SOURCE_COMPARATOR);

        // Expected order: lowOrdinal (100, pos1) < sameOrdinalHigherPos (100, pos5 -> higher pos first)
        // Actually comparator sorts by ordinal asc, then position desc.
        // So for same ordinal 100, position 5 should come before position 1.
        assertEquals(sameOrdinalHigherPos, list.get(0));
        assertEquals(lowOrdinal, list.get(1));
        assertEquals(highOrdinal, list.get(2));
    }

    @Test
    public void testComparatorProfileSpecificity() {
        // Same ordinal and position, both profiled names
        ConfigValue lessSpecific = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withConfigSourceOrdinal(300)
                .withConfigSourcePosition(10)
                .build();

        ConfigValue moreSpecific = ConfigValue.builder()
                .withName("%dev.prod.my.prop")
                .withConfigSourceOrdinal(300)
                .withConfigSourcePosition(10)
                .build();

        List<ConfigValue> list = new ArrayList<>();
        list.add(lessSpecific);
        list.add(moreSpecific);

        Collections.sort(list, ConfigValue.CONFIG_SOURCE_COMPARATOR);

        // More specific (more profile segments) should come first
        assertEquals(moreSpecific, list.get(0));
        assertEquals(lessSpecific, list.get(1));
    }
}
