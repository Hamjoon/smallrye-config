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

    /* -------------------------------------------------
     *  Helper factory – creates a baseline ConfigValue
     * ------------------------------------------------- */
    private ConfigValue createBaseline() {
        return ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withRawValue("123")
                .withProfile(null)
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(5)
                .withLineNumber(42)
                .build();
    }

    /* ------------------------------
     *  1. Getter – happy path tests
     * ------------------------------ */
    @Test
    public void testGetters() {
        ConfigValue cv = createBaseline();

        assertEquals("my.prop", cv.getName());
        assertEquals("my.prop", cv.getNameProfiled()); // profile null → unchanged
        assertEquals("123", cv.getValue());
        assertEquals("123", cv.getRawValue());
        assertNull(cv.getProfile());
        assertEquals("mySource", cv.getSourceName());
        assertEquals(100, cv.getSourceOrdinal());
        assertEquals("mySource", cv.getConfigSourceName());
        assertEquals(100, cv.getConfigSourceOrdinal());
        assertEquals(5, cv.getConfigSourcePosition());
        assertEquals(42, cv.getLineNumber());
        assertEquals("mySource:42", cv.getLocation());
        assertFalse(cv.hasProblems());
        assertTrue(cv.getProblems().isEmpty());
    }

    /* ---------------------------------
     *  2. getNameProfiled – with profile
     * --------------------------------- */
    @Test
    public void testGetNameProfiledWithProfile() {
        ConfigValue cv = ConfigValue.builder()
                .withName("my.prop")
                .withProfile("dev")
                .build();

        assertEquals("%dev.my.prop", cv.getNameProfiled());
    }

    /* ---------------------------------
     *  3. getLocation – lineNumber -1
     * --------------------------------- */
    @Test
    public void testGetLocationWithoutLineNumber() {
        ConfigValue cv = ConfigValue.builder()
                .withName("prop")
                .withConfigSourceName("src")
                .withLineNumber(-1)
                .build();

        assertEquals("src", cv.getLocation());
    }

    /* ---------------------------------
     *  4. Problems handling
     * --------------------------------- */
    @Test
    public void testProblemsEmptyAndNonEmpty() {
        Problem p1 = new Problem("first problem");
        List<Problem> list = new ArrayList<>();
        list.add(p1);

        ConfigValue cvWithProblems = ConfigValue.builder()
                .withName("x")
                .withProblems(list)
                .build();

        // builder with problems forces value to null
        assertNull(cvWithProblems.getValue());
        assertTrue(cvWithProblems.hasProblems());
        assertThat(cvWithProblems.getProblems(), contains(p1));

        // noProblems() → immutable empty list
        ConfigValue cvNoProblems = ConfigValue.builder()
                .withName("y")
                .noProblems()
                .build();

        assertFalse(cvNoProblems.hasProblems());
        assertTrue(cvNoProblems.getProblems().isEmpty());
        try {
            cvNoProblems.getProblems().add(p1);
            fail("Returned problems list should be immutable");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testBuilderWithNullProblemsIsIgnored() {
        ConfigValue cv = ConfigValue.builder()
                .withName("z")
                .withProblems(null)   // should be ignored, not NPE
                .build();

        assertFalse(cv.hasProblems());
        assertTrue(cv.getProblems().isEmpty());
    }

    @Test
    public void testBuilderAddProblemCreatesListIfNull() {
        Problem p = new Problem("added");
        ConfigValue cv = ConfigValue.builder()
                .withName("a")
                .addProblem(p)
                .build();

        assertTrue(cv.hasProblems());
        assertThat(cv.getProblems(), contains(p));
    }

    /* ---------------------------------
     *  5. withX methods – only one field changes
     * --------------------------------- */
    @Test
    public void testWithMethodsCreateNewInstance() {
        ConfigValue original = createBaseline();

        ConfigValue changedName = original.withName("other.prop");
        assertEquals("other.prop", changedName.getName());
        assertEquals(original.getValue(), changedName.getValue());

        ConfigValue changedValue = original.withValue("456");
        assertEquals("456", changedValue.getValue());
        assertEquals(original.getName(), changedValue.getName());

        ConfigValue changedProfile = original.withProfile("test");
        assertEquals("%test.my.prop", changedProfile.getNameProfiled());

        ConfigValue changedSourceName = original.withConfigSourceName("otherSource");
        assertEquals("otherSource", changedSourceName.getConfigSourceName());

        ConfigValue changedOrdinal = original.withConfigSourceOrdinal(200);
        assertEquals(200, changedOrdinal.getConfigSourceOrdinal());

        ConfigValue changedPosition = original.withConfigSourcePosition(9);
        assertEquals(9, changedPosition.getConfigSourcePosition());

        ConfigValue changedLine = original.withLineNumber(99);
        assertEquals(99, changedLine.getLineNumber());
    }

    /* ---------------------------------
     *  6. equals / hashCode
     * --------------------------------- */
    @Test
    public void testEqualsAndHashCode() {
        ConfigValue a = createBaseline();
        ConfigValue b = createBaseline(); // identical
        ConfigValue c = a.withValue("different");

        // reflexive, symmetric, transitive basics
        assertTrue(a.equals(a));
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertFalse(a.equals(c));
        assertFalse(a.equals(null));
        assertFalse(a.equals("not a ConfigValue"));

        // hashCode contract
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a.hashCode(), c.hashCode());
    }

    /* ---------------------------------
     *  7. toString contains all fields
     * --------------------------------- */
    @Test
    public void testToStringContainsAllFields() {
        ConfigValue cv = createBaseline();
        String s = cv.toString();

        assertThat(s, allOf(
                containsString("name='my.prop'"),
                containsString("value='123'"),
                containsString("rawValue='123'"),
                containsString("profile='null'"),
                containsString("configSourceName='mySource'"),
                containsString("configSourceOrdinal=100"),
                containsString("configSourcePosition=5"),
                containsString("lineNumber=42")
        ));
    }

    /* ---------------------------------
     *  8. Comparator – ordinal precedence
     * --------------------------------- */
    @Test
    public void testComparatorByOrdinal() {
        ConfigValue low = ConfigValue.builder().withName("a").withConfigSourceOrdinal(10).withConfigSourcePosition(1).build();
        ConfigValue high = ConfigValue.builder().withName("b").withConfigSourceOrdinal(20).withConfigSourcePosition(1).build();

        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(low, high) < 0);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(high, low) > 0);
    }

    /* ---------------------------------
     *  9. Comparator – position (higher wins)
     * --------------------------------- */
    @Test
    public void testComparatorByPosition() {
        ConfigValue earlier = ConfigValue.builder()
                .withName("a")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue later = ConfigValue.builder()
                .withName("b")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(5)
                .build();

        // because of * -1, later (higher position) is considered *smaller* (i.e. comes first)
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(earlier, later) > 0);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(later, earlier) < 0);
    }

    /* ---------------------------------
     * 10. Comparator – profile specificity
     *    (both start with '%' and have same ordinal/position)
     * --------------------------------- */
    @Test
    public void testComparatorProfileSpecificity() {
        // %a.b.prop   → two profile parts (a, b)
        ConfigValue lessSpecific = ConfigValue.builder()
                .withName("%a.prop")
                .withConfigSourceOrdinal(5)
                .withConfigSourcePosition(2)
                .build();

        // %a.b.c.prop → three profile parts (a, b, c)
        ConfigValue moreSpecific = ConfigValue.builder()
                .withName("%a.b.c.prop")
                .withConfigSourceOrdinal(5)
                .withConfigSourcePosition(2)
                .build();

        // moreSpecific should win (i.e. compare < 0)
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(moreSpecific, lessSpecific) < 0);
        assertTrue(ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(lessSpecific, moreSpecific) > 0);
    }

    /* -------------------------------------------------
     * 11. Builder – noProblems creates immutable empty list
     * ------------------------------------------------- */
    @Test
    public void testBuilderNoProblemsImmutability() {
        ConfigValue cv = ConfigValue.builder()
                .withName("x")
                .noProblems()
                .build();

        assertTrue(cv.getProblems().isEmpty());

        try {
            cv.getProblems().add(new Problem("should fail"));
            fail("Problems list must be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
