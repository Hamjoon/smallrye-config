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

        SimpleContext put(String name, ConfigValue value) {
            values.put(name, value);
            return this;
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

    /** Helper to create a {@link ConfigValue} with the given name, value and source ordinal. */
    private static ConfigValue cv(String name, String value, int ordinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(ordinal)
                .build();
    }

    @Test
    public void testGetValue_NoProfiles_FallsBackToProceed() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor((String) null);
        SimpleContext ctx = new SimpleContext()
                .put("my.prop", cv("my.prop", "original", 200));

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertNotNull(result);
        assertEquals("original", result.getValue());
        assertEquals("my.prop", result.getName());
    }

    @Test
    public void testGetValue_WithProfile_OriginalHasHigherOrdinal() {
        // profiles = ["dev"]
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");
        SimpleContext ctx = new SimpleContext()
                .put("%dev.my.prop", cv("%dev.my.prop", "profiled", 100))
                .put("my.prop", cv("my.prop", "original", 200)); // higher ordinal -> wins

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertNotNull(result);
        // original wins because its source ordinal (200) > profile's (100)
        assertEquals("original", result.getValue());
        assertEquals("my.prop", result.getName());
    }

    @Test
    public void testGetValue_WithProfile_ProfileWinsWhenOriginalIsLower() {
        // profiles = ["dev"]
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");
        SimpleContext ctx = new SimpleContext()
                .put("%dev.my.prop", cv("%dev.my.prop", "profiled", 300))
                .put("my.prop", cv("my.prop", "original", 100)); // lower ordinal -> profile wins

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertNotNull(result);
        // profile value should be returned (but name must be normalized)
        assertEquals("profiled", result.getValue());
        assertEquals("my.prop", result.getName()); // name is normalized by interceptor
        assertEquals("dev", result.getProfile());
    }

    @Test
    public void testGetProfileValue_ReturnsFirstMatchingProfile() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev", "test"));
        SimpleContext ctx = new SimpleContext()
                .put("%dev.my.prop", cv("%dev.my.prop", "devValue", 100))
                .put("%test.my.prop", cv("%test.my.prop", "testValue", 100));

        ConfigValue profileValue = interceptor.getProfileValue(ctx, "my.prop");
        assertNotNull(profileValue);
        // The interceptor iterates profiles in reverse order (test, dev) – first match is %test
        assertEquals("testValue", profileValue.getValue());
        assertEquals("test", profileValue.getProfile());
    }

    @Test
    public void testIterateNames_ActiveNameTransformation() {
        // profiles = ["dev"]
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");
        SimpleContext ctx = new SimpleContext()
                .put("plain.name", cv("plain.name", "v1", 100))
                .put("%dev.special.name", cv("%dev.special.name", "v2", 100))
                .put("%test.unrelated.name", cv("%test.unrelated.name", "v3", 100));

        Iterator<String> it = interceptor.iterateNames(ctx);
        Set<String> names = new HashSet<>();
        it.forEachRemaining(names::add);

        // Expected: "plain.name" stays unchanged, "%dev.special.name" becomes "special.name"
        // "%test.unrelated.name" does not match active profile, so it stays as is
        assertTrue(names.contains("plain.name"));
        assertTrue(names.contains("special.name"));
        assertTrue(names.contains("%test.unrelated.name"));
        assertEquals(3, names.size());
    }

    @Test
    public void testActiveName_SingleProfileMatch() {
        String[] profiles = new String[]{"dev", "test"};
        assertEquals("my.prop", ProfileConfigSourceInterceptor.activeName("%dev.my.prop", profiles));
        assertEquals("my.prop", ProfileConfigSourceInterceptor.activeName("%test.my.prop", profiles));
        // No matching profile – should return original name
        assertEquals("%unknown.my.prop", ProfileConfigSourceInterceptor.activeName("%unknown.my.prop", profiles));
    }

    @Test
    public void testActiveName_MultipleProfilesMatch() {
        String[] profiles = new String[]{"dev", "test"};
        // name contains two profiles, one of which is active
        assertEquals("my.prop",
                ProfileConfigSourceInterceptor.activeName("%dev,test.my.prop", profiles));
        assertEquals("my.prop",
                ProfileConfigSourceInterceptor.activeName("%test,dev.my.prop", profiles));
        // No active profile in the list – original name returned
        assertEquals("%prod,stage.my.prop",
                ProfileConfigSourceInterceptor.activeName("%prod,stage.my.prop", profiles));
    }

    @Test
    public void testConvertProfile_TrimsAndSplits() {
        List<String> list = ProfileConfigSourceInterceptor.convertProfile(" dev , test ,prod ");
        assertEquals(Arrays.asList("dev", "test", "prod"), list);
    }

    @Test
    public void testGetProfiles_ReflectsConstructorInput() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("a", "b", "c"));
        // Constructor reverses the list – expect ["c","b","a"]
        assertArrayEquals(new String[]{"c", "b", "a"}, interceptor.getProfiles());
    }
}
