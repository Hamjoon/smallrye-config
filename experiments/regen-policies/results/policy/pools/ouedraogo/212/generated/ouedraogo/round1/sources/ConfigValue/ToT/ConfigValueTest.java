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
import static org.hamcrest.Matchers.*;

public class ConfigValueTest {

    /*** Helper to create a fully‑populated ConfigValue ***/
    private ConfigValue createBase() {
        return ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withProfile(null)
                .withConfigSourceName("my-source")
                .withConfigSourceOrdinal(200)
                .withConfigSourcePosition(5)
                .withLineNumber(12)
                .build();
    }

    /*** ---------- Simple getters ---------- ***/

    @Test
    public void getName_andGetValue_andRawValue() {
        ConfigValue cv = createBase();
        assertEquals("my.prop", cv.getName());
        assertEquals("value", cv.getValue());
        assertEquals("raw", cv.getRawValue());
    }

    @Test
    public void getProfile_andNameProfiled_whenProfileIsNull() {
        ConfigValue cv = createBase();
        assertNull(cv.getProfile());
        assertEquals("my.prop", cv.getNameProfiled());
    }

    @Test
    public void getNameProfiled_whenProfileIsSet() {
        ConfigValue cv = ConfigValue.builder()
                .withName("my.prop")
                .withProfile("dev")
                .build();
        assertEquals("%dev.my.prop", cv.getNameProfiled());
    }

    @Test
    public void sourceName_andOrdinal() {
        ConfigValue cv = createBase();
        assertEquals("my-source", cv.getSourceName());
        assertEquals(200, cv.getSourceOrdinal());
        assertEquals("my-source", cv.getConfigSourceName());
        assertEquals(200, cv.getConfigSourceOrdinal());
    }

    @Test
    public void configSourcePosition_andLineNumber() {
        ConfigValue cv = createBase();
        assertEquals(5, cv.getConfigSourcePosition());
        assertEquals(12, cv.getLineNumber());
    }

    @Test
    public void getLocation_withLineNumber() {
        ConfigValue cv = createBase();
        assertEquals("my-source:12", cv.getLocation());
    }

    @Test
    public void getLocation_withoutLineNumber() {
        ConfigValue cv = ConfigValue.builder()
                .withName("x")
                .withConfigSourceName("src")
                .withLineNumber(-1)
                .build();
        assertEquals("src", cv.getLocation());
    }

    /*** ---------- Problem handling ---------- ***/

    @Test
    public void hasProblems_andGetProblems_whenNone() {
        ConfigValue cv = createBase();
        assertFalse(cv.hasProblems());
        assertTrue(cv.getProblems().isEmpty());
    }

    @Test
    public void hasProblems_andGetProblems_whenPresent() {
        Problem p1 = new Problem("first problem");
        Problem p2 = new Problem("second problem");
        List<Problem> list = new ArrayList<>();
        list.add(p1);
        list.add(p2);
        ConfigValue cv = ConfigValue.builder()
                .withName("x")
                .withProblems(list)
                .build();

        assertTrue(cv.hasProblems());
        // getProblems should be unmodifiable – attempting to add must throw
        List<Problem> problems = cv.getProblems();
        assertThat(problems, contains(p1, p2));
        try {
            problems.add(new Problem("illegal"));
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void builder_noProblems_clearsValue() {
        ConfigValue cv = ConfigValue.builder()
                .withName("x")
                .withValue("something")
                .noProblems()
                .build();
        // When problems list is empty, value stays unchanged
        assertEquals("something", cv.getValue());
    }

    @Test
    public void builder_withProblems_nullifiesValue() {
        ConfigValue cv = ConfigValue.builder()
                .withName("x")
                .withValue("something")
                .withProblems(Collections.singletonList(new Problem("bad")))
                .build();
        // According to build() implementation, presence of problems forces value to null
        assertNull(cv.getValue());
    }

    /*** ---------- withX methods (immutability) ---------- ***/

    @Test
    public void withNameCreatesNewInstance() {
        ConfigValue original = createBase();
        ConfigValue changed = original.withName("other.prop");
        assertEquals("other.prop", changed.getName());
        assertEquals(original.getValue(), changed.getValue());
        assertNotSame(original, changed);
    }

    @Test
    public void withValueCreatesNewInstance() {
        ConfigValue original = createBase();
        ConfigValue changed = original.withValue("newValue");
        assertEquals("newValue", changed.getValue());
        assertEquals(original.getName(), changed.getName());
    }

    @Test
    public void withProfileCreatesNewInstance() {
        ConfigValue original = createBase();
        ConfigValue changed = original.withProfile("test");
        assertEquals("test", changed.getProfile());
        assertEquals("%test.my.prop", changed.getNameProfiled());
    }

    @Test
    public void withConfigSourceNameAndOrdinalAndPositionAndLineNumber() {
        ConfigValue original = createBase();
        ConfigValue changed = original.withConfigSourceName("new-src")
                .withConfigSourceOrdinal(300)
                .withConfigSourcePosition(1)
                .withLineNumber(99);
        assertEquals("new-src", changed.getConfigSourceName());
        assertEquals(300, changed.getConfigSourceOrdinal());
        assertEquals(1, changed.getConfigSourcePosition());
        assertEquals(99, changed.getLineNumber());
    }

    @Test
    public void noProblemsCreatesCopyWithoutProblems() {
        ConfigValue cv = ConfigValue.builder()
                .withName("x")
                .withProblems(Collections.singletonList(new Problem("p")))
                .noProblems()
                .build();
        assertFalse(cv.hasProblems());
        assertTrue(cv.getProblems().isEmpty());
    }

    @Test
    public void withProblemsAddsToExistingList() {
        Problem p1 = new Problem("p1");
        ConfigValue cv = ConfigValue.builder()
                .withName("x")
                .withProblems(Collections.singletonList(p1))
                .withProblems(Collections.singletonList(new Problem("p2")))
                .build();

        assertTrue(cv.hasProblems());
        assertThat(cv.getProblems(), hasSize(2));
        assertThat(cv.getProblems(), contains(p1, new Problem("p2")));
    }

    /*** ---------- Equality, hashCode and toString ---------- ***/

    @Test
    public void equalsAndHashCode_reflexiveAndConsistent() {
        ConfigValue a = createBase();
        ConfigValue b = createBase();

        assertTrue(a.equals(a)); // reflexive
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        ConfigValue different = a.withValue("other");
        assertFalse(a.equals(different));
    }

    @Test
    public void equals_handlesNullAndOtherClass() {
        ConfigValue a = createBase();
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));
    }

    @Test
    public void toString_containsAllFields() {
        ConfigValue cv = createBase();
        String s = cv.toString();
        assertThat(s, allOf(
                containsString("name='my.prop'"),
                containsString("value='value'"),
                containsString("rawValue='raw'"),
                containsString("profile='null'"),
                containsString("configSourceName='my-source'"),
                containsString("configSourceOrdinal=200"),
                containsString("configSourcePosition=5"),
                containsString("lineNumber=12")
        ));
    }

    /*** ---------- Builder's from() method (copy‑and‑modify) ---------- ***/

    @Test
    public void fromCreatesBuilderPrepopulatedWithCurrentState() {
        ConfigValue original = createBase();
        ConfigValue copy = original.from()
                .withName("copy.name")
                .build();

        assertEquals("copy.name", copy.getName());
        // other attributes stay the same
        assertEquals(original.getValue(), copy.getValue());
        assertEquals(original.getConfigSourceName(), copy.getConfigSourceName());
    }

    /*** ---------- CONFIG_SOURCE_COMPARATOR ---------- ***/

    @Test
    public void comparator_ordersByOrdinalAscending() {
        ConfigValue low = ConfigValue.builder()
                .withName("a")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();
        ConfigValue high = ConfigValue.builder()
                .withName("b")
                .withConfigSourceOrdinal(200)
                .withConfigSourcePosition(1)
                .build();

        Comparator<ConfigValue> cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        assertTrue(cmp.compare(low, high) < 0);
        assertTrue(cmp.compare(high, low) > 0);
    }

    @Test
    public void comparator_ordersByPositionDescendingWhenOrdinalsEqual() {
        ConfigValue first = ConfigValue.builder()
                .withName("a")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(5)
                .build();
        ConfigValue second = ConfigValue.builder()
                .withName("b")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(3)
                .build();

        Comparator<ConfigValue> cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        // higher position (5) should come before lower (3)
        assertTrue(cmp.compare(first, second) < 0);
        assertTrue(cmp.compare(second, first) > 0);
    }

    @Test
    public void comparator_profilesSpecificityWhenBothNamesAreProfiled() {
        // Helper to build a profiled name: "%profile.prop"
        ConfigValue generic = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue specific = ConfigValue.builder()
                .withName("%dev.test.my.prop")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        Comparator<ConfigValue> cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        // specific (more profile segments) should be ordered before generic
        assertTrue(cmp.compare(specific, generic) < 0);
        assertTrue(cmp.compare(generic, specific) > 0);
    }

    @Test
    public void comparator_returnsZeroWhenAllRelevantFieldsEqual() {
        ConfigValue v1 = ConfigValue.builder()
                .withName("plain")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(2)
                .build();
        ConfigValue v2 = ConfigValue.builder()
                .withName("plain")
                .withConfigSourceOrdinal(10)
                .withConfigSourcePosition(2)
                .build();

        Comparator<ConfigValue> cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        assertEquals(0, cmp.compare(v1, v2));
    }

    /*** ---------- Edge case: Name without leading '%' for profile comparison ***/

    @Test
    public void comparator_ignoresProfileSpecificityWhenOneNameIsNotProfiled() {
        ConfigValue profiled = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue plain = ConfigValue.builder()
                .withName("my.prop")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        Comparator<ConfigValue> cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        // Since only one starts with '%', the comparator should fall back to previous result (0)
        assertEquals(0, cmp.compare(profiled, plain));
        assertEquals(0, cmp.compare(plain, profiled));
    }
}
