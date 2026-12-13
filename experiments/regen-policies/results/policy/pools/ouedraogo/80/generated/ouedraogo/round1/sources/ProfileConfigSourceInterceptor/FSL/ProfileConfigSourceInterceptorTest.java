package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

import org.junit.Test;

/**
 * Unit tests for {@link ProfileConfigSourceInterceptor}.
 * The tests use a simple in‑memory implementation of {@link ConfigSourceInterceptorContext}
 * that stores a map of configuration names to {@link ConfigValue} instances.
 */
public class ProfileConfigSourceInterceptorTest {

    /** Simple {@link ConfigSourceInterceptorContext} implementation for testing. */
    private static class TestContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values = new HashMap<>();
        private final Set<String> names = new LinkedHashSet<>();

        /** Register a value that will be returned for the given name. */
        void addValue(String name, ConfigValue value) {
            values.put(name, value);
            names.add(name);
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for these tests
            throw new UnsupportedOperationException();
        }

        @Override
        public Iterator<String> iterateNames() {
            return names.iterator();
        }
    }

    /** Helper to create a {@link ConfigValue} with the given properties. */
    private static ConfigValue cv(String name, String value, int ordinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(ordinal)
                .withConfigSourceName("test")
                .build();
    }

    @Test
    public void testConvertProfileSplitsAndTrims() {
        String profileString = "  dev , prod ,  test  ";
        List<String> profiles = ProfileConfigSourceInterceptor.convertProfile(profileString);
        assertThat(profiles, contains("dev", "prod", "test"));
    }

    @Test
    public void testActiveNameSingleProfileMatch() {
        List<String> activeProfiles = Arrays.asList("prod", "dev");
        // name contains a single profile that is active
        String original = "%dev.my.prop";
        String result = ProfileConfigSourceInterceptor.activeName(original, activeProfiles);
        assertEquals("my.prop", result);

        // name contains a single profile that is NOT active -> unchanged
        String notActive = "%test.my.prop";
        assertEquals(notActive, ProfileConfigSourceInterceptor.activeName(notActive, activeProfiles));
    }

    @Test
    public void testActiveNameMultipleProfilesMatch() {
        List<String> activeProfiles = Arrays.asList("prod", "dev");
        // Multiple profiles, one of them matches the active list
        String multi = "%test,dev.my.prop";
        String result = ProfileConfigSourceInterceptor.activeName(multi, activeProfiles);
        assertEquals("my.prop", result);

        // Multiple profiles, none match -> unchanged
        String none = "%test,stage.my.prop";
        assertEquals(none, ProfileConfigSourceInterceptor.activeName(none, activeProfiles));
    }

    @Test
    public void testActiveNameWithoutPercentReturnsUnchanged() {
        List<String> profiles = Arrays.asList("any");
        assertEquals("plain.name", ProfileConfigSourceInterceptor.activeName("plain.name", profiles));
        assertEquals("", ProfileConfigSourceInterceptor.activeName("", profiles));
    }

    @Test
    public void testGetProfilesReversedOrder() {
        List<String> input = Arrays.asList("first", "second", "third");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(input);
        // Constructor reverses the list
        assertThat(interceptor.getProfiles(), contains("third", "second", "first"));
    }

    @Test
    public void testGetProfileValueReturnsFirstMatchAndSetsProfile() {
        List<String> profiles = Arrays.asList("prod", "dev"); // already reversed order
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(profiles);

        TestContext ctx = new TestContext();
        // Only the "dev" profile entry exists
        ctx.addValue("%dev.my.prop", cv("%dev.my.prop", "devValue", 100));
        // The "prod" entry is absent

        ConfigValue result = interceptor.getProfileValue(ctx, "my.prop");
        assertNotNull(result);
        assertEquals("devValue", result.getValue());
        // The returned ConfigValue must have the profile set to "dev"
        assertEquals("dev", result.getProfile());
    }

    @Test
    public void testGetValueUsesProfileWhenHigherPrecedence() {
        // profiles: dev (higher priority because it is later in the original list)
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev", "prod"));

        TestContext ctx = new TestContext();
        // Profile specific value (higher ordinal = higher priority)
        ctx.addValue("%dev.my.prop", cv("%dev.my.prop", "profileValue", 200));
        // Original (non‑profile) value with lower ordinal
        ctx.addValue("my.prop", cv("my.prop", "originalValue", 100));

        ConfigValue result = interceptor.getValue(ctx, "%dev.my.prop");
        // The profile value should win because its source ordinal (200) > original (100)
        assertEquals("profileValue", result.getValue());
        assertEquals("my.prop", result.getName()); // name is normalized (profile prefix removed)
        assertEquals("dev", result.getProfile());
    }

    @Test
    public void testGetValuePrefersOriginalWhenHigherOrdinal() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev"));

        TestContext ctx = new TestContext();
        ctx.addValue("%dev.my.prop", cv("%dev.my.prop", "profileValue", 100));
        ctx.addValue("my.prop", cv("my.prop", "originalValue", 300)); // higher ordinal

        ConfigValue result = interceptor.getValue(ctx, "%dev.my.prop");
        // Original value wins because its ordinal is higher
        assertEquals("originalValue", result.getValue());
        assertEquals("my.prop", result.getName());
        assertNull(result.getProfile()); // original value has no profile
    }

    @Test
    public void testGetValueDelegatesWhenNoProfilesConfigured() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor((String) null);

        TestContext ctx = new TestContext();
        ctx.addValue("simple.prop", cv("simple.prop", "value", 100));

        ConfigValue result = interceptor.getValue(ctx, "simple.prop");
        assertEquals("value", result.getValue());
        assertEquals("simple.prop", result.getName());
    }

    @Test
    public void testIterateNamesNormalizesProfileNames() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev", "prod"));

        TestContext ctx = new TestContext();
        ctx.addValue("%dev.foo", cv("%dev.foo", "v1", 100));
        ctx.addValue("%prod.bar", cv("%prod.bar", "v2", 100));
        ctx.addValue("plain", cv("plain", "v3", 100));

        Iterator<String> it = interceptor.iterateNames(ctx);
        Set<String> result = new HashSet<>();
        it.forEachRemaining(result::add);

        // Profile prefixes should be stripped
        assertThat(result, containsInAnyOrder("foo", "bar", "plain"));
    }
}
