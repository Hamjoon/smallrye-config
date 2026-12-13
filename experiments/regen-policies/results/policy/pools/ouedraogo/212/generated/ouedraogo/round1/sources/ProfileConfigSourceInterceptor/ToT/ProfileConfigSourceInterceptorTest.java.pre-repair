package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import org.junit.Test;

/**
 * Comprehensive JUnit‑4 test suite for {@link ProfileConfigSourceInterceptor}.
 *
 * The tests cover:
 * <ul>
 *   <li>Constructor behaviour (reversal of profile order and prefix generation)</li>
 *   <li>{@link #getValue(ConfigSourceInterceptorContext, String)} with and without profiles,
 *       including priority handling via {@link ConfigValue#CONFIG_SOURCE_COMPARATOR}</li>
 *   <li>{@link #getProfileValue(ConfigSourceInterceptorContext, String)}</li>
 *   <li>{@link #iterateNames(ConfigSourceInterceptorContext)}</li>
 *   <li>Static helpers {@link #activeName(String, List)} and {@link #convertProfile(String)}</li>
 * </ul>
 *
 * A tiny in‑memory implementation of {@link ConfigSourceInterceptorContext}
 * (named {@code SimpleContext}) is used instead of mocking – this satisfies the
 * requirement to construct real objects from the public API only.
 */
public class ProfileConfigSourceInterceptorTest {

    /** Simple in‑memory {@link ConfigSourceInterceptorContext} implementation. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values = new LinkedHashMap<>();

        /** Register a {@link ConfigValue} for a given name. */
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
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Helper to build a {@link ConfigValue} with a specific source ordinal. */
    private static ConfigValue cv(String name, String value, int sourceOrdinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceName("test-source")
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    /* --------------------------------------------------------------
     *  Constructor tests
     * -------------------------------------------------------------- */

    @Test
    public void constructorReversesProfilesAndCreatesPrefixes() {
        List<String> original = Arrays.asList("dev", "test", "prod");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(original);

        // Expected order is reversed
        List<String> expectedReversed = Arrays.asList("prod", "test", "dev");
        assertEquals(expectedReversed, interceptor.getProfiles());

        // Prefixes are %profile.
        List<String> expectedPrefixes = new ArrayList<>();
        for (String p : expectedReversed) {
            expectedPrefixes.add("%" + p + ".");
        }
        // Use reflection to read the private field (allowed in tests)
        try {
            java.lang.reflect.Field f = ProfileConfigSourceInterceptor.class.getDeclaredField("prefixProfiles");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<String> actualPrefixes = (List<String>) f.get(interceptor);
            assertEquals(expectedPrefixes, actualPrefixes);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /* --------------------------------------------------------------
     *  getValue() – no profiles
     * -------------------------------------------------------------- */

    @Test
    public void getValue_NoProfiles_DelegatesDirectly() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor((String) null);
        SimpleContext ctx = new SimpleContext()
                .add("my.prop", cv("my.prop", "value", 100));

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame("Should return the value from the context unchanged", ctx.proceed("my.prop"), result);
    }

    /* --------------------------------------------------------------
     *  getValue() – profile value overrides when higher priority
     * -------------------------------------------------------------- */

    @Test
    public void getValue_ProfileOverridesWhenHigherPriority() {
        // Profiles: ["prod"] (single)
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("prod");

        // Context contains a profile‑specific value with higher ordinal (200)
        SimpleContext ctx = new SimpleContext()
                .add("%prod.my.prop", cv("%prod.my.prop", "profileValue", 200));

        // No non‑profile value present
        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertNotNull(result);
        // The returned ConfigValue must have the *normalized* name ("my.prop")
        assertEquals("my.prop", result.getName());
        // The profile should be attached
        assertEquals("prod", result.getProfile());
        // Value must be the one from the profile source
        assertEquals("profileValue", result.getValue());
    }

    /* --------------------------------------------------------------
     *  getValue() – original value wins when it has higher priority
     * -------------------------------------------------------------- */

    @Test
    public void getValue_OriginalWinsWhenHigherPriority() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("prod");

        SimpleContext ctx = new SimpleContext()
                // Profile value with low ordinal (100)
                .add("%prod.my.prop", cv("%prod.my.prop", "profileLow", 100))
                // Original value with higher ordinal (300)
                .add("my.prop", cv("my.prop", "originalHigh", 300));

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertNotNull(result);
        // Original value should be returned unchanged
        assertEquals("originalHigh", result.getValue());
        assertEquals("my.prop", result.getName());
        // Profile should NOT be set because we kept the original value
        assertNull(result.getProfile());
    }

    /* --------------------------------------------------------------
     *  getProfileValue() – first matching profile is returned
     * -------------------------------------------------------------- */

    @Test
    public void getProfileValue_ReturnsFirstMatchingProfile() {
        // Two profiles: dev (higher priority) and test (lower)
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(
                Arrays.asList("dev", "test")); // constructor reverses → ["test","dev"]

        SimpleContext ctx = new SimpleContext()
                .add("%test.my.prop", cv("%test.my.prop", "testValue", 100))
                .add("%dev.my.prop", cv("%dev.my.prop", "devValue", 200));

        // normalized name is "my.prop"
        ConfigValue result = interceptor.getProfileValue(ctx, "my.prop");
        assertNotNull(result);
        // Because the internal order is reversed, the first lookup is for %test.
        // The test profile exists, so it should be returned with profile="test".
        assertEquals("test", result.getProfile());
        assertEquals("testValue", result.getValue());
    }

    /* --------------------------------------------------------------
     *  iterateNames() – activeName transformation
     * -------------------------------------------------------------- */

    @Test
    public void iterateNames_TransformsNamesUsingActiveName() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("prod");

        SimpleContext ctx = new SimpleContext()
                .add("%prod.foo.bar", cv("%prod.foo.bar", "v1", 100))
                .add("plain.name", cv("plain.name", "v2", 100));

        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }

        // Both names must be stripped of the profile prefix
        assertThat(collected, containsInAnyOrder("foo.bar", "plain.name"));
    }

    /* --------------------------------------------------------------
     *  activeName – various scenarios
     * -------------------------------------------------------------- */

    @Test
    public void activeName_SingleProfileMatch() {
        List<String> profiles = Arrays.asList("prod", "dev");
        String input = "%dev.some.prop";
        String result = ProfileConfigSourceInterceptor.activeName(input, profiles);
        assertEquals("some.prop", result);
    }

    @Test
    public void activeName_SingleProfileNoMatch() {
        List<String> profiles = Collections.singletonList("prod");
        String input = "%dev.some.prop";
        String result = ProfileConfigSourceInterceptor.activeName(input, profiles);
        // No match → unchanged
        assertEquals("%dev.some.prop", result);
    }

    @Test
    public void activeName_MultipleProfilesMatch() {
        List<String> profiles = Arrays.asList("dev", "prod");
        // Both "dev" and "prod" are active; the method should return the part after the first dot.
        String input = "%dev,prod.my.prop";
        String result = ProfileConfigSourceInterceptor.activeName(input, profiles);
        assertEquals("my.prop", result);
    }

    @Test
    public void activeName_MultipleProfilesNoMatch() {
        List<String> profiles = Arrays.asList("dev", "prod");
        String input = "%test,stage.my.prop";
        String result = ProfileConfigSourceInterceptor.activeName(input, profiles);
        // No profile in the list matches → unchanged
        assertEquals("%test,stage.my.prop", result);
    }

    @Test
    public void activeName_NameWithoutPrefixIsReturnedUnchanged() {
        List<String> profiles = Collections.singletonList("dev");
        String input = "regular.name";
        String result = ProfileConfigSourceInterceptor.activeName(input, profiles);
        assertEquals("regular.name", result);
    }

    /* --------------------------------------------------------------
     *  convertProfile – conversion from a comma‑separated string
     * -------------------------------------------------------------- */

    @Test
    public void convertProfile_ValidString() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("dev, test ,prod");
        // The converter trims entries and returns them in the order supplied
        assertEquals(Arrays.asList("dev", "test", "prod"), result);
    }

    @Test
    public void convertProfile_NullOrEmptyString() {
        List<String> nullResult = ProfileConfigSourceInterceptor.convertProfile(null);
        assertTrue(nullResult.isEmpty());

        List<String> emptyResult = ProfileConfigSourceInterceptor.convertProfile("");
        assertTrue(emptyResult.isEmpty());
    }
}
