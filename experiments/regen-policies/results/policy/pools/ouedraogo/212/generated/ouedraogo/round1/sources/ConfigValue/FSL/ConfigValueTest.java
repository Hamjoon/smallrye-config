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

    /* -------------------------------------------------------
     * Basic getters and derived values
     * ------------------------------------------------------- */
    @Test
    public void testBasicGettersAndDerivedValues() {
        ConfigValue cv = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withProfile("dev")
                .withConfigSourceName("my-source")
                .withConfigSourceOrdinal(200)
                .withConfigSourcePosition(5)
                .withLineNumber(42)
                .build();

        assertEquals("my.prop", cv.getName());
        assertEquals("value", cv.getValue());
        assertEquals("raw", cv.getRawValue());
        assertEquals("dev", cv.getProfile());
        assertEquals("my-source", cv.getConfigSourceName());
        assertEquals(200, cv.getConfigSourceOrdinal());
        assertEquals(5, cv.getConfigSourcePosition());
        assertEquals(42, cv.getLineNumber());

        // derived getters
        assertEquals("%dev.my.prop", cv.getNameProfiled());
        assertEquals("my-source:42", cv.getLocation());

        // when profile is null the nameProfiled should be the plain name
        ConfigValue cvNoProfile = ConfigValue.builder()
                .withName("plain.prop")
                .withValue("v")
                .build();
        assertEquals("plain.prop", cvNoProfile.getNameProfiled());
    }

    /* -------------------------------------------------------
     * Location handling when line number is absent
     * ------------------------------------------------------- */
    @Test
    public void testLocationWithoutLineNumber() {
        ConfigValue cv = ConfigValue.builder()
                .withName("a")
                .withConfigSourceName("src")
                .withLineNumber(-1) // default is -1, but set explicitly for clarity
                .build();

        assertEquals("src", cv.getLocation());
    }

    /* -------------------------------------------------------
     * Problems handling – empty, added and immutable list
     * ------------------------------------------------------- */
    @Test
    public void testProblemsEmptyAndImmutable() {
        ConfigValue cv = ConfigValue.builder()
                .withName("p")
                .noProblems()
                .build();

        assertFalse(cv.hasProblems());
        assertTrue(cv.getProblems().isEmpty());

        // adding a problem via builder should make hasProblems true and value become null
        Problem prob = new Problem("test problem");
        ConfigValue cvWithProblem = ConfigValue.builder()
                .withName("p")
                .addProblem(prob)
                .build();

        assertTrue(cvWithProblem.hasProblems());
        assertEquals(1, cvWithProblem.getProblems().size());
        assertEquals("test problem", cvWithProblem.getProblems().get(0).getMessage());

        // value must be null when problems are present (builder logic)
        assertNull(cvWithProblem.getValue());

        // the returned list must be unmodifiable
        List<Problem> problems = cvWithProblem.getProblems();
        try {
            problems.add(new Problem("another"));
            fail("Expected UnsupportedOperationException when modifying problems list");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    /* -------------------------------------------------------
     * with* methods – immutability and field replacement
     * ------------------------------------------------------- */
    @Test
    public void testWithMethodsCreateNewInstances() {
        ConfigValue original = ConfigValue.builder()
                .withName("orig")
                .withValue("v1")
                .withRawValue("raw1")
                .withProfile("prod")
                .withConfigSourceName("src1")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .withLineNumber(10)
                .build();

        ConfigValue changedName = original.withName("newName");
        assertNotSame(original, changedName);
        assertEquals("newName", changedName.getName());
        assertEquals(original.getValue(), changedName.getValue());

        ConfigValue changedValue = original.withValue("v2");
        assertEquals("v2", changedValue.getValue());
        assertEquals(original.getName(), changedValue.getName());

        ConfigValue changedProfile = original.withProfile("test");
        assertEquals("test", changedProfile.getProfile());
        assertEquals(original.getName(), changedProfile.getName());

        ConfigValue changedSourceName = original.withConfigSourceName("src2");
        assertEquals("src2", changedSourceName.getConfigSourceName());

        ConfigValue changedOrdinal = original.withConfigSourceOrdinal(300);
        assertEquals(300, changedOrdinal.getConfigSourceOrdinal());

        ConfigValue changedPosition = original.withConfigSourcePosition(7);
        assertEquals(7, changedPosition.getConfigSourcePosition());

        ConfigValue changedLine = original.withLineNumber(99);
        assertEquals(99, changedLine.getLineNumber());

        // ensure original unchanged
        assertEquals("orig", original.getName());
        assertEquals("v1", original.getValue());
        assertEquals("prod", original.getProfile());
        assertEquals("src1", original.getConfigSourceName());
        assertEquals(100, original.getConfigSourceOrdinal());
        assertEquals(1, original.getConfigSourcePosition());
        assertEquals(10, original.getLineNumber());
    }

    /* -------------------------------------------------------
     * equals() and hashCode()
     * ------------------------------------------------------- */
    @Test
    public void testEqualsAndHashCode() {
        ConfigValue cv1 = ConfigValue.builder()
                .withName("eq")
                .withValue("val")
                .withRawValue("raw")
                .withProfile("p")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(2)
                .build();

        ConfigValue cv2 = ConfigValue.builder()
                .withName("eq")
                .withValue("val")
                .withRawValue("raw")
                .withProfile("p")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(2)
                .build();

        ConfigValue cv3 = ConfigValue.builder()
                .withName("neq")
                .withValue("val")
                .build();

        // reflexive, symmetric, transitive
        assertTrue(cv1.equals(cv1));
        assertTrue(cv1.equals(cv2));
        assertTrue(cv2.equals(cv1));
        assertEquals(cv1.hashCode(), cv2.hashCode());

        // different name -> not equal
        assertFalse(cv1.equals(cv3));

        // null and different type
        assertFalse(cv1.equals(null));
        assertFalse(cv1.equals("some string"));
    }

    /* -------------------------------------------------------
     * toString() contains all fields
     * ------------------------------------------------------- */
    @Test
    public void testToStringContainsAllFields() {
        ConfigValue cv = ConfigValue.builder()
                .withName("s")
                .withValue("v")
                .withRawValue("r")
                .withProfile("prof")
                .withConfigSourceName("src")
                .withConfigSourceOrdinal(5)
                .withConfigSourcePosition(3)
                .withLineNumber(8)
                .build();

        String s = cv.toString();
        assertTrue(s.contains("name='s'"));
        assertTrue(s.contains("value='v'"));
        assertTrue(s.contains("rawValue='r'"));
        assertTrue(s.contains("profile='prof'"));
        assertTrue(s.contains("configSourceName='src'"));
        assertTrue(s.contains("configSourceOrdinal=5"));
        assertTrue(s.contains("configSourcePosition=3"));
        assertTrue(s.contains("lineNumber=8"));
    }

    /* -------------------------------------------------------
     * Comparator – ordinal, position and profile specificity
     * ------------------------------------------------------- */
    @Test
    public void testComparatorOrdinalAndPosition() {
        ConfigValue lowOrdinal = ConfigValue.builder()
                .withName("a")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue highOrdinal = ConfigValue.builder()
                .withName("b")
                .withConfigSourceOrdinal(20)
                .withConfigSourcePosition(1)
                .build();

        // lower ordinal comes first (negative result)
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(lowOrdinal, highOrdinal) < 0);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(highOrdinal, lowOrdinal) > 0);

        // same ordinal, higher position should come first (because of * -1)
        ConfigValue pos1 = ConfigValue.builder()
                .withName("c")
                .withConfigSourceOrdinal(30)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue pos2 = ConfigValue.builder()
                .withName("d")
                .withConfigSourceOrdinal(30)
                .withConfigSourcePosition(5)
                .build();

        // pos2 (position 5) should be considered "smaller" (i.e., earlier) than pos1
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(pos1, pos2) > 0);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(pos2, pos1) < 0);
    }

    @Test
    public void testComparatorProfileSpecificity() {
        // Both have same ordinal and position, both names start with '%'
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

        // moreSpecific (2 profile segments) should be ordered before lessSpecific (1 segment)
        int result = ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(lessSpecific, moreSpecific);
        assertTrue("Expected positive result because lessSpecific is less specific", result > 0);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(moreSpecific, lessSpecific) < 0);
    }

    @Test
    public void testComparatorNonProfileNamesReturnZeroWhenOrdinalAndPositionEqual() {
        ConfigValue a = ConfigValue.builder()
                .withName("alpha")
                .withConfigSourceOrdinal(50)
                .withConfigSourcePosition(2)
                .build();

        ConfigValue b = ConfigValue.builder()
                .withName("beta")
                .withConfigSourceOrdinal(50)
                .withConfigSourcePosition(2)
                .build();

        assertEquals(0, ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(a, b));
    }

    /* -------------------------------------------------------
     * Builder – chaining and null handling for optional fields
     * ------------------------------------------------------- */
    @Test
    public void testBuilderChainingAndDefaults() {
        ConfigValue cv = ConfigValue.builder()
                .withName("chain")
                .withValue("v")
                .withConfigSourceOrdinal(123)
                .build();

        // fields not set should have default values (null or -1 for lineNumber)
        assertNull(cv.getRawValue());
        assertNull(cv.getProfile());
        assertNull(cv.getConfigSourceName());
        assertEquals(-1, cv.getLineNumber());
        assertEquals("chain", cv.getName());
        assertEquals("v", cv.getValue());
        assertEquals(123, cv.getConfigSourceOrdinal());
        // default position is 0 (int default)
        assertEquals(0, cv.getConfigSourcePosition());
    }
}
