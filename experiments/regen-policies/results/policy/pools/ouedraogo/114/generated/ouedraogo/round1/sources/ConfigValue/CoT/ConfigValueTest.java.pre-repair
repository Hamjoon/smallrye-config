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

    /* -------------------------------------------------
     *  1.  List of public methods (signatures)
     * ------------------------------------------------- */
    // String getName()
    // String getNameProfiled()
    // String getValue()
    // String getRawValue()
    // String getProfile()
    // String getSourceName()
    // int getSourceOrdinal()
    // String getConfigSourceName()
    // int getConfigSourceOrdinal()
    // int getConfigSourcePosition()
    // int getLineNumber()
    // String getLocation()
    // ConfigValue withName(String name)
    // ConfigValue withValue(String value)
    // ConfigValue withProfile(String profile)
    // ConfigValue withConfigSourceName(String configSourceName)
    // ConfigValue withConfigSourceOrdinal(int configSourceOrdinal)
    // ConfigValue withConfigSourcePosition(int configSourcePosition)
    // ConfigValue withLineNumber(int lineNumber)
    // ConfigValue noProblems()
    // ConfigValue withProblems(List<Problem> problems)
    // ConfigValueBuilder from()
    // static ConfigValueBuilder builder()
    // boolean equals(Object o)
    // int hashCode()
    // String toString()

    /* -------------------------------------------------
     *  2.  Basic functionality tests
     * ------------------------------------------------- */

    private ConfigValue buildSample() {
        return ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withRawValue("123")
                .withProfile("dev")
                .withConfigSourceName("my-source")
                .withConfigSourceOrdinal(200)
                .withConfigSourcePosition(5)
                .withLineNumber(42)
                .build();
    }

    @Test
    public void testGettersBasic() {
        ConfigValue cv = buildSample();

        assertEquals("my.prop", cv.getName());
        assertEquals("%dev.my.prop", cv.getNameProfiled());
        assertEquals("123", cv.getValue());
        assertEquals("123", cv.getRawValue());
        assertEquals("dev", cv.getProfile());
        assertEquals("my-source", cv.getSourceName());
        assertEquals(200, cv.getSourceOrdinal());
        assertEquals("my-source", cv.getConfigSourceName());
        assertEquals(200, cv.getConfigSourceOrdinal());
        assertEquals(5, cv.getConfigSourcePosition());
        assertEquals(42, cv.getLineNumber());
        assertEquals("my-source:42", cv.getLocation());
    }

    @Test
    public void testGetNameProfiledWithoutProfile() {
        ConfigValue cv = ConfigValue.builder()
                .withName("plain.prop")
                .withProfile(null)
                .build();

        assertEquals("plain.prop", cv.getNameProfiled());
    }

    @Test
    public void testGetLocationWithoutLineNumber() {
        ConfigValue cv = ConfigValue.builder()
                .withName("x")
                .withConfigSourceName("src")
                .withLineNumber(-1)      // default value – means “no line”
                .build();

        assertEquals("src", cv.getLocation());
    }

    @Test
    public void testWithMethodsCreateNewInstances() {
        ConfigValue original = buildSample();

        ConfigValue changedName = original.withName("other.prop");
        assertEquals("other.prop", changedName.getName());
        assertEquals(original.getValue(), changedName.getValue());

        ConfigValue changedValue = original.withValue("456");
        assertEquals("456", changedValue.getValue());
        assertEquals(original.getName(), changedValue.getName());

        ConfigValue changedProfile = original.withProfile("test");
        assertEquals("%test.my.prop", changedProfile.getNameProfiled());

        ConfigValue changedSource = original.withConfigSourceName("other-source");
        assertEquals("other-source", changedSource.getConfigSourceName());

        ConfigValue changedOrdinal = original.withConfigSourceOrdinal(300);
        assertEquals(300, changedOrdinal.getConfigSourceOrdinal());

        ConfigValue changedPosition = original.withConfigSourcePosition(10);
        assertEquals(10, changedPosition.getConfigSourcePosition());

        ConfigValue changedLine = original.withLineNumber(99);
        assertEquals(99, changedLine.getLineNumber());
    }

    @Test
    public void testNoProblemsClearsProblemsAndRestoresValue() {
        Problem p = new Problem("sample problem");
        ConfigValue withProblem = ConfigValue.builder()
                .withName("p")
                .withValue("val")
                .addProblem(p)               // adds a problem – builder will nullify value
                .build();

        assertTrue(withProblem.getProblems().size() == 1);
        assertNull(withProblem.getValue());   // value is forced to null when problems exist

        ConfigValue cleared = withProblem.noProblems();
        assertTrue(cleared.getProblems().isEmpty());
        // after clearing problems the value stays whatever the builder set (null), so we
        // explicitly set a value before calling noProblems to see it preserved.
        ConfigValue restored = ConfigValue.builder()
                .withName("p")
                .withValue("val")
                .addProblem(p)
                .noProblems()
                .build();
        assertTrue(restored.getProblems().isEmpty());
        assertEquals("val", restored.getValue());
    }

    @Test
    public void testWithProblemsAddsProblemsAndNullifiesValue() {
        Problem p1 = new Problem("first");
        Problem p2 = new Problem("second");
        List<Problem> list = new ArrayList<>();
        list.add(p1);
        list.add(p2);

        ConfigValue cv = ConfigValue.builder()
                .withName("x")
                .withValue("keep")
                .withProblems(list)
                .build();

        assertEquals(2, cv.getProblems().size());
        assertNull(cv.getValue()); // builder nullifies value when problems are present
    }

    @Test
    public void testWithProblemsNullDoesNotCreateProblems() {
        ConfigValue cv = ConfigValue.builder()
                .withName("x")
                .withValue("v")
                .withProblems(null)   // should be a no‑op
                .build();

        assertTrue(cv.getProblems().isEmpty());
        assertEquals("v", cv.getValue());
    }

    @Test
    public void testEqualsAndHashCode() {
        ConfigValue a = buildSample();
        ConfigValue b = buildSample(); // same data → equal
        ConfigValue different = ConfigValue.builder()
                .withName("other")
                .withValue("123")
                .withConfigSourceOrdinal(200)
                .build();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        assertNotEquals(a, different);
        assertNotEquals(a.hashCode(), different.hashCode());
    }

    @Test(expected = NullPointerException.class)
    public void testEqualsWithNullNameThrowsNPE() {
        ConfigValue withNullName = ConfigValue.builder()
                .withName(null)
                .withValue("v")
                .build();

        ConfigValue other = ConfigValue.builder()
                .withName("something")
                .withValue("v")
                .build();

        // The equals implementation calls name.equals(...), therefore a NPE is expected.
        withNullName.equals(other);
    }

    /* -------------------------------------------------
     *  3.  Comparator edge‑case tests
     * ------------------------------------------------- */

    @Test
    public void testComparatorByOrdinal() {
        ConfigValue low = ConfigValue.builder()
                .withName("x")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .build();

        ConfigValue high = ConfigValue.builder()
                .withName("x")
                .withConfigSourceOrdinal(200)
                .withConfigSourcePosition(1)
                .build();

        Comparator<ConfigValue> cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        assertTrue(cmp.compare(low, high) < 0);   // lower ordinal → comes first
        assertTrue(cmp.compare(high, low) > 0);
    }

    @Test
    public void testComparatorByPositionWhenOrdinalsEqual() {
        ConfigValue first = ConfigValue.builder()
                .withName("x")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(5)   // higher position
                .build();

        ConfigValue second = ConfigValue.builder()
                .withName("x")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(2)   // lower position
                .build();

        Comparator<ConfigValue> cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR;
        // Position is compared * -1, therefore the one with the higher position is considered *less* (higher priority)
        assertTrue(cmp.compare(first, second) < 0);
        assertTrue(cmp.compare(second, first) > 0);
    }

    // The profile‑specific part of the comparator depends on NameIterator and
    // ProfileConfigSourceInterceptor.convertProfile, which are part of the library.
    // We verify that when both names are not profiled the comparator falls back to the
    // ordinal/position result (already covered above).  A full profile‑specific test
    // would require those internal classes, which are out of scope for this unit test.

}
