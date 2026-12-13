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

    /* -----------------------------------------------------------------------
     * Helper methods to build ConfigValue objects for the tests
     * ----------------------------------------------------------------------- */
    private ConfigValue buildSimpleValue() {
        return ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withRawValue("123")
                .withProfile(null)
                .withConfigSourceName("sourceA")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .withLineNumber(-1)
                .build();
    }

    private ConfigValue buildProfiledValue(String profile, String name) {
        return ConfigValue.builder()
                .withName(name)
                .withValue("val")
                .withRawValue("val")
                .withProfile(profile)
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(200)
                .withConfigSourcePosition(2)
                .withLineNumber(10)
                .build();
    }

    /* -----------------------------------------------------------------------
     * Basic getter tests
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetters() {
        ConfigValue cv = buildSimpleValue();

        assertEquals("my.prop", cv.getName());
        assertEquals("my.prop", cv.getNameProfiled()); // no profile -> same as name
        assertEquals("123", cv.getValue());
        assertEquals("123", cv.getRawValue());
        assertNull(cv.getProfile());
        assertEquals("sourceA", cv.getSourceName());
        assertEquals(100, cv.getSourceOrdinal());
        assertEquals("sourceA", cv.getConfigSourceName());
        assertEquals(100, cv.getConfigSourceOrdinal());
        assertEquals(1, cv.getConfigSourcePosition());
        assertEquals(-1, cv.getLineNumber());
        assertEquals("sourceA", cv.getLocation()); // lineNumber -1 -> just name
    }

    @Test
    public void testGetNameProfiledWithProfile() {
        ConfigValue cv = buildProfiledValue("dev", "my.prop");
        assertEquals("%dev.my.prop", cv.getNameProfiled());
    }

    @Test
    public void testGetLocationWithLineNumber() {
        ConfigValue cv = ConfigValue.builder()
                .withName("prop")
                .withConfigSourceName("file.conf")
                .withLineNumber(42)
                .build();
        assertEquals("file.conf:42", cv.getLocation());
    }

    /* -----------------------------------------------------------------------
     * Problem handling tests
     * ----------------------------------------------------------------------- */
    @Test
    public void testNoProblems() {
        ConfigValue cv = ConfigValue.builder()
                .withName("p")
                .noProblems()
                .build();

        assertFalse(cv.hasProblems());
        assertTrue(cv.getProblems().isEmpty());
        // the list returned must be immutable
        try {
            cv.getProblems().add(new Problem("oops"));
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testWithProblemsMakesValueNull() {
        Problem prob = new Problem("validation failed");
        List<Problem> list = Collections.singletonList(prob);

        ConfigValue cv = ConfigValue.builder()
                .withName("p")
                .withValue("some")
                .withProblems(list)
                .build();

        assertTrue(cv.hasProblems());
        assertEquals(1, cv.getProblems().size());
        assertSame(prob, cv.getProblems().get(0));
        assertNull(cv.getValue()); // value is forced to null when problems exist
    }

    @Test
    public void testAddProblemViaBuilder() {
        ConfigValue cv = ConfigValue.builder()
                .withName("p")
                .addProblem(new Problem("first"))
                .addProblem(new Problem("second"))
                .build();

        assertTrue(cv.hasProblems());
        assertEquals(2, cv.getProblems().size());
        assertEquals("first", cv.getProblems().get(0).getMessage());
        assertEquals("second", cv.getProblems().get(1).getMessage());
    }

    @Test
    public void testWithProblemsNullIsNoOp() {
        ConfigValue cv = ConfigValue.builder()
                .withName("p")
                .withProblems(null) // should not throw
                .build();

        assertFalse(cv.hasProblems());
        assertTrue(cv.getProblems().isEmpty());
    }

    /* -----------------------------------------------------------------------
     * 'with*' immutable‑style methods tests
     * ----------------------------------------------------------------------- */
    @Test
    public void testWithNameCreatesNewInstance() {
        ConfigValue original = buildSimpleValue();
        ConfigValue modified = original.withName("other.prop");

        assertEquals("my.prop", original.getName());
        assertEquals("other.prop", modified.getName());
        // other fields stay the same
        assertEquals(original.getValue(), modified.getValue());
        assertEquals(original.getConfigSourceName(), modified.getConfigSourceName());
    }

    @Test
    public void testWithValueCreatesNewInstance() {
        ConfigValue original = buildSimpleValue();
        ConfigValue modified = original.withValue("999");

        assertEquals("123", original.getValue());
        assertEquals("999", modified.getValue());
    }

    @Test
    public void testWithProfileCreatesNewInstance() {
        ConfigValue original = buildSimpleValue();
        ConfigValue modified = original.withProfile("test");

        assertNull(original.getProfile());
        assertEquals("test", modified.getProfile());
        assertEquals("%test.my.prop", modified.getNameProfiled());
    }

    @Test
    public void testWithConfigSourceNameAndOrdinal() {
        ConfigValue original = buildSimpleValue();
        ConfigValue modified = original.withConfigSourceName("sourceB")
                .withConfigSourceOrdinal(500)
                .withConfigSourcePosition(3)
                .withLineNumber(77);

        assertEquals("sourceA", original.getConfigSourceName());
        assertEquals("sourceB", modified.getConfigSourceName());
        assertEquals(100, original.getConfigSourceOrdinal());
        assertEquals(500, modified.getConfigSourceOrdinal());
        assertEquals(1, original.getConfigSourcePosition());
        assertEquals(3, modified.getConfigSourcePosition());
        assertEquals(-1, original.getLineNumber());
        assertEquals(77, modified.getLineNumber());
    }

    @Test
    public void testNoProblemsCreatesCopyWithoutProblems() {
        Problem p = new Problem("bad");
        ConfigValue withProb = ConfigValue.builder()
                .withName("x")
                .addProblem(p)
                .build();

        ConfigValue withoutProb = withProb.noProblems();

        assertTrue(withProb.hasProblems());
        assertFalse(withoutProb.hasProblems());
        assertNull(withoutProb.getValue()); // value remains null because original had problems
    }

    @Test
    public void testWithProblemsCopiesExistingAndAddsMore() {
        Problem p1 = new Problem("first");
        ConfigValue base = ConfigValue.builder()
                .withName("x")
                .addProblem(p1)
                .build();

        Problem p2 = new Problem("second");
        ConfigValue extended = base.withProblems(Collections.singletonList(p2));

        assertEquals(2, extended.getProblems().size());
        assertThat(extended.getProblems(), hasItems(p1, p2));
    }

    /* -----------------------------------------------------------------------
     * equals, hashCode and toString tests
     * ----------------------------------------------------------------------- */
    @Test
    public void testEqualsAndHashCode() {
        ConfigValue a = buildSimpleValue();
        ConfigValue b = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withRawValue("123")
                .withConfigSourceName("sourceA")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .withLineNumber(-1)
                .build();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        ConfigValue c = a.withValue("different");
        assertNotEquals(a, c);
    }

    @Test
    public void testToStringContainsAllFields() {
        ConfigValue cv = buildSimpleValue();
        String s = cv.toString();

        assertThat(s, allOf(
                containsString("name='my.prop'"),
                containsString("value='123'"),
                containsString("rawValue='123'"),
                containsString("profile='null'"),
                containsString("configSourceName='sourceA'"),
                containsString("configSourceOrdinal=100"),
                containsString("configSourcePosition=1"),
                containsString("lineNumber=-1")
        ));
    }

    /* -----------------------------------------------------------------------
     * Comparator tests (CONFIG_SOURCE_COMPARATOR)
     * ----------------------------------------------------------------------- */
    @Test
    public void testComparatorOrdersByOrdinal() {
        ConfigValue low = ConfigValue.builder().withName("a").withConfigSourceOrdinal(10).withConfigSourcePosition(0).build();
        ConfigValue high = ConfigValue.builder().withName("b").withConfigSourceOrdinal(20).withConfigSourcePosition(0).build();

        Comparator<ConfigValue> cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        assertTrue(cmp.compare(low, high) < 0);
        assertTrue(cmp.compare(high, low) > 0);
    }

    @Test
    public void testComparatorOrdersByPositionWhenOrdinalsEqual() {
        ConfigValue first = ConfigValue.builder().withName("a").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        ConfigValue second = ConfigValue.builder().withName("b").withConfigSourceOrdinal(100).withConfigSourcePosition(2).build();

        Comparator<ConfigValue> cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        // position is compared * -1, so higher position value is considered *smaller* (more recent)
        assertTrue(cmp.compare(first, second) > 0);
        assertTrue(cmp.compare(second, first) < 0);
    }

    @Test
    public void testComparatorProfileSpecificity() {
        // both names are profiled, candidate has more specific profile (%dev%test.prop)
        ConfigValue original = ConfigValue.builder()
                .withName("%dev.prop")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(0)
                .build();

        ConfigValue candidate = ConfigValue.builder()
                .withName("%dev%test.prop")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(0)
                .build();

        Comparator<ConfigValue> cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        // more specific (more profile segments) should be ordered before (i.e., negative result)
        assertTrue(cmp.compare(original, candidate) > 0);
        assertTrue(cmp.compare(candidate, original) < 0);
    }

    @Test
    public void testComparatorWhenNeitherNameIsProfiled() {
        ConfigValue a = ConfigValue.builder()
                .withName("plainA")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(0)
                .build();

        ConfigValue b = ConfigValue.builder()
                .withName("plainB")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(0)
                .build();

        Comparator<ConfigValue> cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        // No difference, comparator should return 0
        assertEquals(0, cmp.compare(a, b));
    }

    /* -----------------------------------------------------------------------
     * Builder edge‑case tests
     * ----------------------------------------------------------------------- */
    @Test
    public void testBuilderAllowsNullValuesAndNames() {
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
        assertEquals("%null.null", cv.getNameProfiled()); // profile is null, falls back to name (null)
    }

    @Test
    public void testBuilderLineNumberDefaultsToMinusOne() {
        ConfigValue cv = ConfigValue.builder()
                .withName("n")
                .build();
        assertEquals(-1, cv.getLineNumber());
        assertEquals("null", cv.getLocation()); // configSourceName is null, lineNumber -1
    }

    @Test
    public void testBuilderWithProblemsClearsValue() {
        ConfigValue cv = ConfigValue.builder()
                .withName("n")
                .withValue("v")
                .withProblems(Collections.singletonList(new Problem("bad")))
                .build();

        assertNull(cv.getValue()); // forced to null
        assertTrue(cv.hasProblems());
    }

    @Test
    public void testBuilderNoProblemsSetsEmptyListNotNull() {
        ConfigValue cv = ConfigValue.builder()
                .withName("n")
                .noProblems()
                .build();

        assertFalse(cv.hasProblems());
        assertTrue(cv.getProblems().isEmpty());
        // ensure the underlying list is indeed the immutable emptyList()
        assertSame(Collections.emptyList(), cv.getProblems());
    }
}
