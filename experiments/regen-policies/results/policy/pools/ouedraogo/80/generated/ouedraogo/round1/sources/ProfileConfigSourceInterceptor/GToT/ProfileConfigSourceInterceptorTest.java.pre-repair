package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

import org.junit.Test;

/**
 * Comprehensive JUnit‑4 test suite for {@link ProfileConfigSourceInterceptor}.
 *
 * <p>The tests deliberately avoid using any external mocking framework for the
 * {@code ConfigSourceInterceptorContext} interface because the task requires
 * constructing real objects rather than mocking library interfaces.  A simple
 * in‑memory implementation {@link SimpleContext} is provided for this purpose.
 *
 * <p>All public methods of {@code ProfileConfigSourceInterceptor} are exercised,
 * including normal operation, edge cases and the handling of profile name
 * parsing logic.
 */
public class ProfileConfigSourceInterceptorTest {

    /* ---------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* ---------------------------------------------------------------------- */

    /**
     * Minimal in‑memory implementation of {@link ConfigSourceInterceptorContext}
     * used by the tests.  It stores a map from property name to {@link ConfigValue}
     * and supplies the required {@code proceed} and {@code iterateNames}
     * operations.
     */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values = new HashMap<>();

        SimpleContext add(String name, ConfigValue value) {
            values.put(name, value);
            return this;
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used in the current test suite.
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /**
     * Shortcut for building {@link ConfigValue} instances.
     */
    private static ConfigValue buildValue(String name, String value, int sourceOrdinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceName("test-source")
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    /* ---------------------------------------------------------------------- */
    /* 1.  convertProfile() – basic and edge cases                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConvertProfileSingle() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("dev");
        assertEquals(Arrays.asList("dev"), result);
    }

    @Test
    public void testConvertProfileMultipleAndTrimmed() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("dev,  prod ,test");
        assertEquals(Arrays.asList("dev", "prod", "test"), result);
    }

    @Test
    public void testConvertProfileEmptyString() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("");
        assertTrue(result.isEmpty());
    }

    @Test
    public void testConvertProfileNullString() {
        // The public constructor handles null, but the static helper must be robust.
        List<String> result = ProfileConfigSourceInterceptor.convertProfile(null);
        assertTrue(result.isEmpty());
    }

    /* ---------------------------------------------------------------------- */
    /* 2.  activeName() – parsing logic                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testActiveNameSingleProfileMatch() {
        List<String> profiles = Arrays.asList("dev", "prod");
        String normalized = ProfileConfigSourceInterceptor.activeName("%dev.foo.bar", profiles);
        assertEquals("foo.bar", normalized);
    }

    @Test
    public void testActiveNameSingleProfileNoMatch() {
        List<String> profiles = Arrays.asList("dev", "prod");
        String normalized = ProfileConfigSourceInterceptor.activeName("%test.foo", profiles);
        assertEquals("%test.foo", normalized);
    }

    @Test
    public void testActiveNameMultipleProfilesMatchFirst() {
        // profiles are supplied in the order used by the interceptor (reversed)
        List<String> profiles = Arrays.asList("prod", "dev"); // interceptor will reverse again internally
        String name = "%dev,prod.my.prop";
        String normalized = ProfileConfigSourceInterceptor.activeName(name, profiles);
        assertEquals("my.prop", normalized);
    }

    @Test
    public void testActiveNameMultipleProfilesMatchSecond() {
        List<String> profiles = Arrays.asList("prod", "dev");
        String name = "%other,dev.my.prop";
        String normalized = ProfileConfigSourceInterceptor.activeName(name, profiles);
        assertEquals("my.prop", normalized);
    }

    @Test
    public void testActiveNameMultipleProfilesNoMatch() {
        List<String> profiles = Arrays.asList("prod", "dev");
        String name = "%test,stage.prop";
        String normalized = ProfileConfigSourceInterceptor.activeName(name, profiles);
        assertEquals("%test,stage.prop", normalized);
    }

    @Test
    public void testActiveNameWithoutPercent() {
        List<String> profiles = Arrays.asList("dev");
        String name = "regular.prop";
        assertEquals("regular.prop", ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    /* ---------------------------------------------------------------------- */
    /* 3.  getProfileValue() – normal and missing profile                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetProfileValueFound() {
        SimpleContext ctx = new SimpleContext()
                .add("%dev.my.prop", buildValue("%dev.my.prop", "value-from-dev", 10));

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(
                Arrays.asList("dev", "prod")); // will be reversed internally

        ConfigValue result = interceptor.getProfileValue(ctx, "my.prop");
        assertNotNull(result);
        assertEquals("value-from-dev", result.getValue());
        assertEquals("dev", result.getProfile());
        // name is unchanged; the interceptor adds the profile later via withName()
        assertEquals("%dev.my.prop", result.getName());
    }

    @Test
    public void testGetProfileValueNotFound() {
        SimpleContext ctx = new SimpleContext(); // empty map

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(
                Arrays.asList("dev"));

        ConfigValue result = interceptor.getProfileValue(ctx, "missing.prop");
        assertNull(result);
    }

    /* ---------------------------------------------------------------------- */
    /* 4.  getValue() – various precedence scenarios                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetValueProfileOverridesWhenNoOriginal() {
        SimpleContext ctx = new SimpleContext()
                .add("%dev.my.prop", buildValue("%dev.my.prop", "profile-value", 20));

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertNotNull(result);
        // The returned value must be the profile value with the *normalized* name.
        assertEquals("my.prop", result.getName());
        assertEquals("profile-value", result.getValue());
        assertEquals("dev", result.getProfile());
    }

    @Test
    public void testGetValueOriginalHigherPriorityThanProfile() {
        SimpleContext ctx = new SimpleContext()
                .add("%dev.my.prop", buildValue("%dev.my.prop", "profile-value", 20))
                .add("my.prop", buildValue("my.prop", "original-value", 100)); // higher ordinal

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertNotNull(result);
        // Original value wins because its source ordinal is higher.
        assertEquals("my.prop", result.getName());
        assertEquals("original-value", result.getValue());
        // Original value has no profile attached.
        assertNull(result.getProfile());
    }

    @Test
    public void testGetValueNoProfilesFallsBackToOriginal() {
        SimpleContext ctx = new SimpleContext()
                .add("plain.prop", buildValue("plain.prop", "plain-value", 30));

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(
                Collections.emptyList());

        ConfigValue result = interceptor.getValue(ctx, "plain.prop");
        assertNotNull(result);
        assertEquals("plain.prop", result.getName());
        assertEquals("plain-value", result.getValue());
        assertNull(result.getProfile());
    }

    /* ---------------------------------------------------------------------- */
    /* 5.  iterateNames() – name normalisation                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIterateNamesNormalisesProfileNames() {
        SimpleContext ctx = new SimpleContext()
                .add("a", buildValue("a", "v1", 10))
                .add("%dev.b", buildValue("%dev.b", "v2", 10))
                .add("%prod.c", buildValue("%prod.c", "v3", 10));

        // Interceptor with two profiles: dev (active) and prod (inactive)
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(
                Arrays.asList("dev", "prod"));

        Iterator<String> iterator = interceptor.iterateNames(ctx);
        Set<String> result = new HashSet<>();
        iterator.forEachRemaining(result::add);

        // Expected: "a", "b" (dev is active), "c" (prod is *also* active because both are present)
        // Since the interceptor processes profiles in reverse order, both profiles are considered active.
        assertThat(result, containsInAnyOrder("a", "b", "c"));
    }

    /* ---------------------------------------------------------------------- */
    /* 6.  Constructor edge cases                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConstructorNullStringCreatesEmptyProfileList() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor((String) null);
        assertTrue(interceptor.getProfiles().isEmpty());
    }

    @Test
    public void testConstructorStringCreatesReversedList() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev,prod");
        // The constructor reverses the supplied list.
        assertEquals(Arrays.asList("prod", "dev"), interceptor.getProfiles());
    }

    @Test
    public void testConstructorListReversesOrder() {
        List<String> input = Arrays.asList("first", "second", "third");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(input);
        assertEquals(Arrays.asList("third", "second", "first"), interceptor.getProfiles());
    }

    /* ---------------------------------------------------------------------- */
    /* 7.  getProfiles() – simple accessor test                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetProfilesReturnsInternalListReference() {
        List<String> list = new ArrayList<>(Arrays.asList("a", "b"));
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(list);
        // The returned list should be the reversed internal list.
        assertEquals(Arrays.asList("b", "a"), interceptor.getProfiles());
        // Verify that modifying the original list does not affect the interceptor.
        list.add("c");
        assertEquals(2, interceptor.getProfiles().size());
    }
}
