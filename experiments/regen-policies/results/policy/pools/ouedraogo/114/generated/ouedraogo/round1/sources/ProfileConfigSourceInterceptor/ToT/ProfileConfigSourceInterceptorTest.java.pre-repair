package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptorTest {

    /** Simple in‑memory implementation of {@link ConfigSourceInterceptorContext}. */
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
            // For the purposes of these tests a restart is equivalent to proceed.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Helper to build a {@link ConfigValue} with the required fields for comparison. */
    private static ConfigValue buildValue(String name, String value, int sourceOrdinal) {
        // The real builder API is not documented in the snippet, but the typical methods are name,
        // value and sourceOrdinal.  We use the fluent API that is present in the actual SmallRye code.
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceName("test-source")
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    /* ----------- tests for static utility methods ----------- */

    @Test
    public void testConvertProfileSingleAndMultiple() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("dev, test ,prod");
        assertEquals(Arrays.asList("dev", "test", "prod"), result);
    }

    @Test
    public void testConvertProfileEmptyString() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("");
        assertTrue(result.isEmpty());
    }

    @Test
    public void testConvertProfileNull() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile(null);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testActiveNameSingleProfileMatch() {
        List<String> profiles = Arrays.asList("dev");
        String normalized = ProfileConfigSourceInterceptor.activeName("%dev.foo.bar", profiles);
        assertEquals("foo.bar", normalized);
    }

    @Test
    public void testActiveNameMultipleProfilesMatch() {
        List<String> profiles = Arrays.asList("dev", "test");
        String normalized = ProfileConfigSourceInterceptor.activeName("%dev,test.bar", profiles);
        assertEquals("bar", normalized);
    }

    @Test
    public void testActiveNameNoMatchingProfileKeepsOriginal() {
        List<String> profiles = Arrays.asList("prod");
        String original = "%dev.foo";
        String normalized = ProfileConfigSourceInterceptor.activeName(original, profiles);
        assertEquals(original, normalized);
    }

    @Test
    public void testActiveNameEmptyString() {
        List<String> profiles = Arrays.asList("any");
        assertEquals("", ProfileConfigSourceInterceptor.activeName("", profiles));
    }

    /* ----------- tests for constructor and getters ----------- */

    @Test
    public void testConstructorReversesProfiles() {
        List<String> input = Arrays.asList("prod", "dev", "test");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(input);
        // The constructor reverses the list
        assertEquals(Arrays.asList("test", "dev", "prod"), interceptor.getProfiles());
    }

    @Test
    public void testStringConstructorUsesConvertProfile() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("alpha, beta");
        assertEquals(Arrays.asList("alpha", "beta"), interceptor.getProfiles());
    }

    /* ----------- tests for getProfileValue ----------- */

    @Test
    public void testGetProfileValueFindsFirstMatchingProfile() {
        SimpleContext ctx = new SimpleContext()
                .add("%dev.my.prop", buildValue("%dev.my.prop", "devValue", 100))
                .add("%test.my.prop", buildValue("%test.my.prop", "testValue", 100));

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(
                Arrays.asList("dev", "test"));

        ConfigValue result = interceptor.getProfileValue(ctx, "my.prop");
        assertNotNull(result);
        assertEquals("devValue", result.getValue());
        assertEquals("dev", result.getProfile());
    }

    @Test
    public void testGetProfileValueReturnsNullWhenNoProfileMatch() {
        SimpleContext ctx = new SimpleContext()
                .add("%other.my.prop", buildValue("%other.my.prop", "otherValue", 100));

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(
                Arrays.asList("dev", "test"));

        ConfigValue result = interceptor.getProfileValue(ctx, "my.prop");
        assertNull(result);
    }

    /* ----------- tests for getValue ----------- */

    @Test
    public void testGetValueReturnsOriginalWhenHigherOrdinal() {
        SimpleContext ctx = new SimpleContext()
                .add("%dev.foo", buildValue("%dev.foo", "profileValue", 100))
                .add("foo", buildValue("foo", "originalValue", 200)); // higher ordinal

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(
                Collections.singletonList("dev"));

        ConfigValue result = interceptor.getValue(ctx, "foo");
        assertNotNull(result);
        assertEquals("originalValue", result.getValue());
        assertEquals("foo", result.getName());
    }

    @Test
    public void testGetValueReturnsProfileWhenOriginalMissing() {
        SimpleContext ctx = new SimpleContext()
                .add("%dev.foo", buildValue("%dev.foo", "profileValue", 100));

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(
                Collections.singletonList("dev"));

        ConfigValue result = interceptor.getValue(ctx, "foo");
        assertNotNull(result);
        assertEquals("profileValue", result.getValue());
        assertEquals("foo", result.getName()); // name is normalized
        assertEquals("dev", result.getProfile());
    }

    @Test
    public void testGetValueFallsBackToProceedWhenNoProfilesConfigured() {
        SimpleContext ctx = new SimpleContext()
                .add("plain", buildValue("plain", "plainValue", 100));

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(
                Collections.emptyList());

        ConfigValue result = interceptor.getValue(ctx, "plain");
        assertNotNull(result);
        assertEquals("plainValue", result.getValue());
        assertEquals("plain", result.getName());
    }

    /* ----------- tests for iterateNames ----------- */

    @Test
    public void testIterateNamesTransformsProfileNames() {
        SimpleContext ctx = new SimpleContext()
                .add("%dev.foo", buildValue("%dev.foo", "v1", 100))
                .add("regular", buildValue("regular", "v2", 100));

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(
                Collections.singletonList("dev"));

        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }

        // "%dev.foo" becomes "foo", "regular" stays unchanged
        assertEquals(Arrays.asList("foo", "regular"), collected);
    }

    @Test
    public void testIterateNamesWhenNoProfilesLeavesNamesUnchanged() {
        SimpleContext ctx = new SimpleContext()
                .add("%dev.foo", buildValue("%dev.foo", "v1", 100))
                .add("regular", buildValue("regular", "v2", 100));

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(
                Collections.emptyList());

        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }

        // No profile handling – names are returned exactly as they are in the context
        assertEquals(Arrays.asList("%dev.foo", "regular"), collected);
    }
}
