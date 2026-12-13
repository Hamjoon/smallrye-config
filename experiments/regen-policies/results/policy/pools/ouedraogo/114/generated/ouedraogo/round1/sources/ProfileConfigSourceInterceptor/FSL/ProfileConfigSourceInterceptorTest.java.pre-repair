package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue.ConfigValueBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class ProfileConfigSourceInterceptorTest {

    /** Simple in‑memory implementation of {@link ConfigSourceInterceptorContext}. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values = new HashMap<>();
        private final List<String> nameSequence = new ArrayList<>();

        /** Register a value that will be returned for a given name. */
        void addValue(String name, ConfigValue value) {
            values.put(name, value);
        }

        /** Register a name for the iterator returned by {@link #iterateNames()}. */
        void addIteratedName(String name) {
            nameSequence.add(name);
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used in the tests – delegate to proceed.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return nameSequence.iterator();
        }
    }

    /** Helper to build a {@link ConfigValue} with the supplied parameters. */
    private static ConfigValue cv(String name, String value, int ordinal) {
        ConfigValueBuilder builder = ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceName("testSource")
                .withConfigSourceOrdinal(ordinal);
        return builder.build();
    }

    @Test
    public void testActiveNameSingleProfileMatch() {
        List<String> profiles = List.of("dev", "test");
        // name starts with a matching profile → stripped
        assertEquals("foo.bar", ProfileConfigSourceInterceptor.activeName("%dev.foo.bar", profiles));
        // name with non‑matching profile → unchanged
        assertEquals("%prod.foo.bar", ProfileConfigSourceInterceptor.activeName("%prod.foo.bar", profiles));
        // name without leading % → unchanged
        assertEquals("plain.name", ProfileConfigSourceInterceptor.activeName("plain.name", profiles));
    }

    @Test
    public void testActiveNameMultipleProfilesMatch() {
        // active profiles are in reverse order (as the interceptor does)
        List<String> profiles = List.of("test", "dev");

        // name contains two profiles, one of which is active (dev)
        assertEquals("service.url",
                ProfileConfigSourceInterceptor.activeName("%dev,prod.service.url", profiles));

        // both profiles are active – the first match wins, still stripped
        assertEquals("service.url",
                ProfileConfigSourceInterceptor.activeName("%test,dev.service.url", profiles));

        // none of the profiles match → unchanged
        assertEquals("%prod,stage.service.url",
                ProfileConfigSourceInterceptor.activeName("%prod,stage.service.url", profiles));
    }

    @Test
    public void testConvertProfile() {
        // normal conversion – trim and split by comma
        List<String> result = ProfileConfigSourceInterceptor.convertProfile(" dev , test ,prod ");
        assertThat(result, contains("dev", "test", "prod"));

        // empty string → empty list
        assertTrue(ProfileConfigSourceInterceptor.convertProfile("").isEmpty());

        // null input → empty list (handled by constructor, but method itself should be safe)
        assertTrue(ProfileConfigSourceInterceptor.convertProfile(null).isEmpty());
    }

    @Test
    public void testConstructorReversesProfilesAndCreatesPrefixes() {
        List<String> original = List.of("alpha", "beta");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(original);

        // The interceptor reverses the order internally
        assertEquals(List.of("beta", "alpha"), interceptor.getProfiles());

        // Verify that getProfileValue respects the reversed order.
        SimpleContext ctx = new SimpleContext();

        // Both prefixed values exist – the first (beta) should be chosen.
        ctx.addValue("%beta.my.prop", cv("%beta.my.prop", "betaValue", 100));
        ctx.addValue("%alpha.my.prop", cv("%alpha.my.prop", "alphaValue", 100));

        ConfigValue result = interceptor.getProfileValue(ctx, "my.prop");
        assertNotNull(result);
        assertEquals("betaValue", result.getValue());
        assertEquals("beta", result.getProfile());
    }

    @Test
    public void testGetProfileValueReturnsFirstMatchingProfile() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("one", "two"));
        SimpleContext ctx = new SimpleContext();

        // Only the second profile matches
        ctx.addValue("%two.key", cv("%two.key", "twoVal", 100));

        ConfigValue value = interceptor.getProfileValue(ctx, "key");
        assertNotNull(value);
        assertEquals("twoVal", value.getValue());
        assertEquals("two", value.getProfile());
    }

    @Test
    public void testGetValuePrefersOriginalWhenHigherPrecedence() {
        // Profiles = ["dev"]
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("dev"));
        SimpleContext ctx = new SimpleContext();

        // Original (non‑profiled) value with higher source ordinal
        ctx.addValue("my.prop", cv("my.prop", "original", 300));

        // Profiled value with lower source ordinal
        ctx.addValue("%dev.my.prop", cv("%dev.my.prop", "profiled", 100));

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // Original should win because its ordinal (300) > profile (100)
        assertEquals("original", result.getValue());
        assertEquals("my.prop", result.getName());
        // No profile attached to the original value
        assertNull(result.getProfile());
    }

    @Test
    public void testGetValueUsesProfileWhenProfileHigherPrecedence() {
        // Profiles = ["dev"]
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("dev"));
        SimpleContext ctx = new SimpleContext();

        // Original value with lower source ordinal
        ctx.addValue("my.prop", cv("my.prop", "original", 100));

        // Profiled value with higher source ordinal
        ctx.addValue("%dev.my.prop", cv("%dev.my.prop", "profiled", 300));

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // Profiled value should be returned, but its name must be normalized (no %dev.)
        assertEquals("profiled", result.getValue());
        assertEquals("my.prop", result.getName());
        assertEquals("dev", result.getProfile());
    }

    @Test
    public void testIterateNamesTransformsProfiledNames() {
        // Active profiles: ["dev"]
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("dev"));
        SimpleContext ctx = new SimpleContext();

        ctx.addIteratedName("%dev.foo");
        ctx.addIteratedName("plain");

        Iterator<String> it = interceptor.iterateNames(ctx);
        assertTrue(it.hasNext());
        assertEquals("foo", it.next());   // stripped %dev.
        assertTrue(it.hasNext());
        assertEquals("plain", it.next()); // unchanged
        assertFalse(it.hasNext());
    }

    @Test
    public void testGetValueWhenNoProfilesDefinedFallsBackToContext() {
        // No profiles – the interceptor should delegate directly.
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor((String) null);
        SimpleContext ctx = new SimpleContext();

        ctx.addValue("simple.key", cv("simple.key", "value", 200));

        ConfigValue result = interceptor.getValue(ctx, "simple.key");
        assertEquals("value", result.getValue());
        assertEquals("simple.key", result.getName());
    }
}
