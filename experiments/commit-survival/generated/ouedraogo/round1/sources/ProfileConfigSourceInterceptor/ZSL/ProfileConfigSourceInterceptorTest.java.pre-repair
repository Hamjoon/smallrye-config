package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ProfileConfigSourceInterceptorTest {

    /** Simple in‑memory implementation of {@link ConfigSourceInterceptorContext}. */
    private static final class TestContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;
        private final Set<String> names;

        TestContext(Map<String, ConfigValue> values) {
            this.values = new HashMap<>(values);
            this.names = new HashSet<>(values.keySet());
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // not required for the current tests
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return names.iterator();
        }
    }

    /** Helper to create a {@link ConfigValue} with a given name, value and source ordinal. */
    private static ConfigValue cv(String name, String value, int ordinal) {
        // The builder API is part of the public contract; we use the most common methods.
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(ordinal)
                .build();
    }

    // ----------------------------------------------------------------------
    // Tests for the static helper methods
    // ----------------------------------------------------------------------

    @Test
    public void testConvertProfile_singleAndMultiple() {
        List<String> list = ProfileConfigSourceInterceptor.convertProfile("dev, prod ,test");
        assertThat(list, contains("dev", "prod", "test"));
    }

    @Test
    public void testConvertProfile_nullAndEmpty() {
        assertTrue(ProfileConfigSourceInterceptor.convertProfile(null).isEmpty());
        assertTrue(ProfileConfigSourceInterceptor.convertProfile("").isEmpty());
    }

    @Test
    public void testActiveName_singleProfileMatch() {
        String[] profiles = new String[]{"dev"};
        assertEquals("my.prop", ProfileConfigSourceInterceptor.activeName("%dev.my.prop", profiles));
    }

    @Test
    public void testActiveName_singleProfileNoMatch() {
        String[] profiles = new String[]{"dev"};
        assertEquals("%test.my.prop", ProfileConfigSourceInterceptor.activeName("%test.my.prop", profiles));
    }

    @Test
    public void testActiveName_multipleProfilesMatch() {
        String[] profiles = new String[]{"dev", "prod"};
        assertEquals("my.prop", ProfileConfigSourceInterceptor.activeName("%dev,prod.my.prop", profiles));
    }

    @Test
    public void testActiveName_multipleProfilesPartialMatch() {
        String[] profiles = new String[]{"prod"};
        // only “prod” is an active profile – the string contains “dev” which is not active,
        // therefore the name must stay unchanged.
        assertEquals("%dev,prod.my.prop", ProfileConfigSourceInterceptor.activeName("%dev,prod.my.prop", profiles));
    }

    @Test
    public void testActiveName_notPrefixed() {
        String[] profiles = new String[]{"dev"};
        assertEquals("plain.name", ProfileConfigSourceInterceptor.activeName("plain.name", profiles));
    }

    // ----------------------------------------------------------------------
    // Tests for getProfileValue()
    // ----------------------------------------------------------------------

    @Test
    public void testGetProfileValue_returnsFirstMatchingProfile() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("%dev.foo", cv("%dev.foo", "devValue", 100));
        map.put("%prod.foo", cv("%prod.foo", "prodValue", 100));

        TestContext ctx = new TestContext(map);
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("prod", "dev"));

        ConfigValue result = interceptor.getProfileValue(ctx, "foo");
        // “prod” is first in the reversed profile order, therefore the prod value should win.
        assertNotNull(result);
        assertEquals("prodValue", result.getValue());
        assertEquals("prod", result.getProfile());
    }

    @Test
    public void testGetProfileValue_noMatchReturnsNull() {
        TestContext ctx = new TestContext(Collections.emptyMap());
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.singletonList("dev"));
        assertNull(interceptor.getProfileValue(ctx, "missing"));
    }

    // ----------------------------------------------------------------------
    // Tests for getValue()
    // ----------------------------------------------------------------------

    @Test
    public void testGetValue_profileValueWhenNoOriginal() {
        Map<String, ConfigValue> map = new HashMap<>();
        // only the profile‑specific entry exists
        map.put("%dev.my.prop", cv("%dev.my.prop", "profileVal", 100));

        TestContext ctx = new TestContext(map);
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertNotNull(result);
        // The returned value must have the *normalized* name and the profile attached.
        assertEquals("my.prop", result.getName());
        assertEquals("profileVal", result.getValue());
        assertEquals("dev", result.getProfile());
    }

    @Test
    public void testGetValue_originalWinsWhenHigherOrdinal() {
        Map<String, ConfigValue> map = new HashMap<>();
        // original (no profile) has a higher ordinal → higher priority
        map.put("my.prop", cv("my.prop", "originalVal", 200));
        map.put("%dev.my.prop", cv("%dev.my.prop", "profileVal", 100));

        TestContext ctx = new TestContext(map);
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertNotNull(result);
        // Should be the original value unchanged
        assertEquals("originalVal", result.getValue());
        assertEquals("my.prop", result.getName());
        assertNull(result.getProfile()); // original has no profile
    }

    @Test
    public void testGetValue_fallbackWhenNoProfilesDefined() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("plain", cv("plain", "plainVal", 50));

        TestContext ctx = new TestContext(map);
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.emptyList());

        ConfigValue result = interceptor.getValue(ctx, "plain");
        assertNotNull(result);
        assertEquals("plainVal", result.getValue());
    }

    // ----------------------------------------------------------------------
    // Tests for iterateNames()
    // ----------------------------------------------------------------------

    @Test
    public void testIterateNames_normalizesProfileNames() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("my.prop", cv("my.prop", "v1", 10));
        map.put("%dev.my.prop", cv("%dev.my.prop", "v2", 10));
        map.put("%prod.other", cv("%prod.other", "v3", 10));
        map.put("%dev,prod.shared", cv("%dev,prod.shared", "v4", 10));

        TestContext ctx = new TestContext(map);
        // profiles = [dev, prod] – constructor reverses order to [prod, dev]
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev", "prod"));

        Set<String> names = new HashSet<>();
        iteratorToSet(interceptor.iterateNames(ctx), names);

        // Expected normalized names:
        // "my.prop" (already normal)
        // "my.prop" (profile dev stripped – duplicate, set removes)
        // "other"   (profile prod stripped)
        // "shared"  (multiple profiles stripped)
        assertThat(names, containsInAnyOrder("my.prop", "other", "shared"));
    }

    private static void iteratorToSet(Iterator<String> it, Set<String> set) {
        while (it.hasNext()) {
            set.add(it.next());
        }
    }
}
