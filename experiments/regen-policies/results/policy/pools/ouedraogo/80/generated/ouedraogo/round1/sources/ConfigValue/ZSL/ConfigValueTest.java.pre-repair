package io.smallrye.config;

import io.smallrye.config.ConfigValue;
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

    private ConfigValue createBaseConfigValue() {
        return ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withProfile(null)
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(5)
                .withLineNumber(42)
                .build();
    }

    @Test
    public void testBasicGetters() {
        ConfigValue cv = createBaseConfigValue();

        assertEquals("my.prop", cv.getName());
        assertEquals("my.prop", cv.getNameProfiled());
        assertEquals("value", cv.getValue());
        assertEquals("raw", cv.getRawValue());
        assertNull(cv.getProfile());
        assertEquals("source", cv.getSourceName());
        assertEquals(100, cv.getSourceOrdinal());
        assertEquals("source", cv.getConfigSourceName());
        assertEquals(100, cv.getConfigSourceOrdinal());
        assertEquals(5, cv.getConfigSourcePosition());
        assertEquals(42, cv.getLineNumber());
        assertEquals("source:42", cv.getLocation());
    }

    @Test
    public void testNameProfiledWhenProfileSet() {
        ConfigValue cv = ConfigValue.builder()
                .withName("my.prop")
                .withProfile("dev")
                .build();

        assertEquals("%dev.my.prop", cv.getNameProfiled());
    }

    @Test
    public void testLocationWithoutLineNumber() {
        ConfigValue cv = ConfigValue.builder()
                .withName("my.prop")
                .withConfigSourceName("src")
                .withLineNumber(-1)
                .build();

        assertEquals("src", cv.getLocation());
    }

    @Test
    public void testProblemsHandling_NoProblems() {
        ConfigValue cv = ConfigValue.builder()
                .withName("prop")
                .noProblems()
                .build();

        assertFalse(cv.hasProblems());
        assertTrue(cv.getProblems().isEmpty());

        // ensure the returned list is immutable
        try {
            cv.getProblems().add(new Problem("should fail"));
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testProblemsHandling_WithProblems() {
        Problem p1 = new Problem("first");
        Problem p2 = new Problem("second");
        List<Problem> list = new ArrayList<>();
        list.add(p1);
        list.add(p2);

        ConfigValue cv = ConfigValue.builder()
                .withName("prop")
                .withProblems(list)
                .build();

        assertTrue(cv.hasProblems());
        assertEquals(2, cv.getProblems().size());
        assertThat(cv.getProblems(), containsInAnyOrder(p1, p2));

        // value must be null when problems are present (build() logic)
        assertNull(cv.getValue());

        // returned list must be immutable
        try {
            cv.getProblems().remove(0);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testAddProblemBuilderMethod() {
        Problem p = new Problem("only");
        ConfigValue cv = ConfigValue.builder()
                .withName("prop")
                .addProblem(p)
                .build();

        assertTrue(cv.hasProblems());
        assertEquals(1, cv.getProblems().size());
        assertEquals(p, cv.getProblems().get(0));
        assertNull(cv.getValue());
    }

    @Test
    public void testWithMethodsCreateNewInstances() {
        ConfigValue original = createBaseConfigValue();

        ConfigValue changedName = original.withName("other.prop");
        assertEquals("other.prop", changedName.getName());
        assertEquals(original.getValue(), changedName.getValue());
        assertNotSame(original, changedName);

        ConfigValue changedValue = original.withValue("newValue");
        assertEquals("newValue", changedValue.getValue());

        ConfigValue changedProfile = original.withProfile("test");
        assertEquals("test", changedProfile.getProfile());
        assertEquals("%test.my.prop", changedProfile.getNameProfiled());

        ConfigValue changedSourceName = original.withConfigSourceName("newSource");
        assertEquals("newSource", changedSourceName.getConfigSourceName());

        ConfigValue changedOrdinal = original.withConfigSourceOrdinal(200);
        assertEquals(200, changedOrdinal.getConfigSourceOrdinal());

        ConfigValue changedPosition = original.withConfigSourcePosition(10);
        assertEquals(10, changedPosition.getConfigSourcePosition());

        ConfigValue changedLine = original.withLineNumber(99);
        assertEquals(99, changedLine.getLineNumber());

        ConfigValue noProblems = original.noProblems();
        assertFalse(noProblems.hasProblems());
        // original had no problems, so value stays the same
        assertEquals(original.getValue(), noProblems.getValue());

        List<Problem> probs = Collections.singletonList(new Problem("p"));
        ConfigValue withProblems = original.withProblems(probs);
        assertTrue(withProblems.hasProblems());
        assertNull(withProblems.getValue());
    }

    @Test
    public void testFromBuilderCopiesAllFields() {
        ConfigValue original = createBaseConfigValue();

        ConfigValueBuilder builder = original.from();
        // modify a field via the builder
        ConfigValue modified = builder.withName("changed.name").build();

        assertEquals("changed.name", modified.getName());
        // other fields remain identical
        assertEquals(original.getValue(), modified.getValue());
        assertEquals(original.getConfigSourceName(), modified.getConfigSourceName());
        assertEquals(original.getLineNumber(), modified.getLineNumber());
    }

    @Test
    public void testEqualsAndHashCode() {
        ConfigValue cv1 = createBaseConfigValue();
        ConfigValue cv2 = createBaseConfigValue();

        assertEquals(cv1, cv2);
        assertEquals(cv1.hashCode(), cv2.hashCode());

        ConfigValue cv3 = cv1.withValue("different");
        assertNotEquals(cv1, cv3);
        assertNotEquals(cv1.hashCode(), cv3.hashCode());

        // different name
        ConfigValue cv4 = cv1.withName("other");
        assertNotEquals(cv1, cv4);
    }

    @Test
    public void testToStringContainsAllFields() {
        ConfigValue cv = createBaseConfigValue();
        String s = cv.toString();

        assertThat(s, allOf(
                containsString("name='my.prop'"),
                containsString("value='value'"),
                containsString("rawValue='raw'"),
                containsString("profile='null'"),
                containsString("configSourceName='source'"),
                containsString("configSourceOrdinal=100"),
                containsString("configSourcePosition=5"),
                containsString("lineNumber=42")
        ));
    }

    @Test
    public void testComparatorByOrdinalAndPosition() {
        ConfigValue lowOrdinal = ConfigValue.builder()
                .withName("prop")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue highOrdinal = ConfigValue.builder()
                .withName("prop")
                .withConfigSourceOrdinal(20)
                .withConfigSourcePosition(1)
                .build();

        // lower ordinal should come first (negative result)
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(lowOrdinal, highOrdinal) < 0);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(highOrdinal, lowOrdinal) > 0);

        // same ordinal, higher position wins (because comparator multiplies by -1)
        ConfigValue posLow = ConfigValue.builder()
                .withName("prop")
                .withConfigSourceOrdinal(30)
                .withConfigSourcePosition(5)
                .build();

        ConfigValue posHigh = ConfigValue.builder()
                .withName("prop")
                .withConfigSourceOrdinal(30)
                .withConfigSourcePosition(10)
                .build();

        // posHigh has higher position, should be considered "smaller" (negative)
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(posHigh, posLow) < 0);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(posLow, posHigh) > 0);
    }

    @Test
    public void testComparatorProfileSpecificityFallback() {
        // Both have same ordinal and position, both start with '%' so profile comparison is used.
        // We'll use simple profiles where size of profile list differs.
        // Assuming convertProfile splits on ',' the size will be 1 for a single profile.
        ConfigValue singleProfile = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue multiProfile = ConfigValue.builder()
                .withName("%dev,prod.my.prop") // two profiles separated by ','
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        // More specific (more profiles) should win => result negative when multiProfile compared to singleProfile
        int cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(multiProfile, singleProfile);
        assertTrue("Expected multiProfile to be considered higher priority (negative result)", cmp < 0);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(singleProfile, multiProfile) > 0);
    }
}
