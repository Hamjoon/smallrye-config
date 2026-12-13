package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.function.IntFunction;

/**
 * Unit tests for {@link ProfileConfigSourceInterceptor}.
 *
 * The tests use a tiny in‑memory implementation of {@link ConfigSourceInterceptorContext}
 * that stores a map of property name → {@link ConfigValue}.  Real {@link ConfigValue}
 * instances are created via the builder API supplied by the library.
 */
public class ProfileConfigSourceInterceptorTest {

    /** Simple in‑memory {@link ConfigSourceInterceptorContext} implementation. */
    private static class TestContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values = new HashMap<>();

        /** Register a value that will be returned for the given name. */
        void add(String name, ConfigValue value) {
            values.put(name, value);
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // For the purpose of these tests restart behaves the same as proceed.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Helper to create a {@link ConfigValue} with the minimal set of fields we need. */
    private static ConfigValue cfg(String name, String value, int sourceOrdinal, int sourcePosition) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(sourceOrdinal)
                .withConfigSourcePosition(sourcePosition)
                .build();
    }

    @Test
    public void testActiveNameSingleProfileMatch() {
        List<String> profiles = Arrays.asList("dev", "test");
        assertEquals("foo", ProfileConfigSourceInterceptor.activeName("%dev.foo", profiles));
        assertEquals("bar.baz", ProfileConfigSourceInterceptor.activeName("%test.bar.baz", profiles));
        // No matching profile – name must stay unchanged
        assertEquals("%unknown.xyz", ProfileConfigSourceInterceptor.activeName("%unknown.xyz", profiles));
        // Name without leading % stays unchanged
        assertEquals("plain.name", ProfileConfigSourceInterceptor.activeName("plain.name", profiles));
    }

    @Test
    public void testActiveNameMultipleProfilesMatch() {
        List<String> profiles = Arrays.asList("dev", "test", "prod");
        // The first profile that appears in the list (dev) is present → strip it
        assertEquals("service.url", ProfileConfigSourceInterceptor.activeName("%dev,test.service.url", profiles));
        // When the first token does not match but the second does, it still strips
        assertEquals("db.password", ProfileConfigSourceInterceptor.activeName("%staging,prod.db.password", profiles));
        // No profile matches → name unchanged
        assertEquals("%alpha,beta.xyz", ProfileConfigSourceInterceptor.activeName("%alpha,beta.xyz", profiles));
    }

    @Test
    public void testConvertProfileTrimsAndSplits() {
        String profileSpec = " dev , test,prod ";
        List<String> result = ProfileConfigSourceInterceptor.convertProfile(profileSpec);
        assertEquals(Arrays.asList("dev", "test", "prod"), result);
    }

    @Test
    public void testConstructorReversesProfilesAndBuildsPrefixes() {
        List<String> input = Arrays.asList("a", "b", "c");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(input);
        // The internal list is reversed
        assertEquals(Arrays.asList("c", "b", "a"), interceptor.getProfiles());
    }

    @Test
    public void testGetProfileValueFindsFirstMatchingProfile() {
        // Interceptor is created with profiles ["dev","test"]; internally reversed to ["test","dev"]
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev", "test"));
        TestContext ctx = new TestContext();

        ConfigValue devValue = cfg("%dev.foo", "devValue", 100, 0);
        ConfigValue testValue = cfg("%test.foo", "testValue", 200, 0);

        // Register both prefixed values
        ctx.add("%dev.foo", devValue);
        ctx.add("%test.foo", testValue);

        // The interceptor should return the value for the first profile in its reversed list (test)
        ConfigValue result = interceptor.getProfileValue(ctx, "foo");
        assertNotNull(result);
        assertEquals(testValue, result);
        // The returned value must have its profile set to the matching profile ("test")
        assertEquals("test", result.getProfile());
    }

    @Test
    public void testGetValuePrefersHigherOrdinal() {
        // Profiles: ["dev"]; reversed list is the same
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.singletonList("dev"));
        TestContext ctx = new TestContext();

        // Profile specific value
        ConfigValue profileVal = cfg("%dev.timeout", "30", 100, 0);
        ctx.add("%dev.timeout", profileVal);

        // Original (non‑profile) value with a higher source ordinal → should win
        ConfigValue originalVal = cfg("timeout", "60", 200, 0);
        ctx.add("timeout", originalVal);

        ConfigValue result = interceptor.getValue(ctx, "timeout");
        // Because original has higher ordinal, it should be returned unchanged
        assertSame(originalVal, result);
    }

    @Test
    public void testGetValueFallsBackToProfileWhenOriginalLower() {
        // Profiles: ["dev"]; reversed list is the same
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.singletonList("dev"));
        TestContext ctx = new TestContext();

        // Profile specific value with higher ordinal
        ConfigValue profileVal = cfg("%dev.timeout", "30", 300, 0);
        ctx.add("%dev.timeout", profileVal);

        // Original (non‑profile) value with lower ordinal
        ConfigValue originalVal = cfg("timeout", "60", 100, 0);
        ctx.add("timeout", originalVal);

        ConfigValue result = interceptor.getValue(ctx, "timeout");
        // Profile value should be returned, but its name must be the normalized (non‑prefixed) name
        assertEquals("timeout", result.getName());
        assertEquals("30", result.getValue());
        assertEquals("dev", result.getProfile());
    }

    @Test
    public void testIterateNamesTransformsProfileNames() {
        // Profiles: ["dev"]; reversed order is the same
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.singletonList("dev"));
        TestContext ctx = new TestContext();

        ctx.add("plain", cfg("plain", "p", 100, 0));
        ctx.add("%dev.special", cfg("%dev.special", "s", 100, 0));

        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }

        // The iterator should have transformed "%dev.special" → "special"
        assertTrue(collected.contains("plain"));
        assertTrue(collected.contains("special"));
        assertFalse(collected.contains("%dev.special"));
    }
}
