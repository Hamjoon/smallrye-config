package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class ProfileConfigSourceInterceptorTest {

    /** Simple in‑memory implementation of {@link ConfigSourceInterceptorContext}. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values = new HashMap<>();

        /** Register a {@link ConfigValue} for a given name. */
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

    /** Helper to build a {@link ConfigValue} with the essential fields. */
    private static ConfigValue cfg(String name, String value, int ordinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(ordinal)
                .build();
    }

    @Test
    public void testGetValue_ProfileWinsWhenHigherOrdinal() {
        // profiles = ["dev"]
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");

        SimpleContext ctx = new SimpleContext();
        // Original (non‑profile) value – lower ordinal
        ctx.add("my.prop", cfg("my.prop", "original", 100));
        // Profile specific value – higher ordinal
        ctx.add("%dev.my.prop", cfg("%dev.my.prop", "profile", 200));

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // Expect the profile value because its ordinal (200) > original (100)
        assertNotNull(result);
        assertEquals("my.prop", result.getName()); // name must be normalized
        assertEquals("profile", result.getValue());
        assertEquals("dev", result.getProfile());
    }

    @Test
    public void testGetValue_OriginalWinsWhenHigherOrdinal() {
        // profiles = ["dev"]
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");

        SimpleContext ctx = new SimpleContext();
        // Original value – higher ordinal
        ctx.add("my.prop", cfg("my.prop", "original", 300));
        // Profile value – lower ordinal
        ctx.add("%dev.my.prop", cfg("%dev.my.prop", "profile", 200));

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // Original value should be returned unchanged
        assertNotNull(result);
        assertEquals("my.prop", result.getName());
        assertEquals("original", result.getValue());
        // profile field must be null because we did not go through the profile path
        assertNull(result.getProfile());
    }

    @Test
    public void testGetProfileValue_FirstMatchingProfileReturned() {
        // profiles = ["dev","test"]; order is reversed internally to ["test","dev"]
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev", "test"));

        SimpleContext ctx = new SimpleContext();
        // Only the "test" profile entry exists
        ctx.add("%test.my.prop", cfg("%test.my.prop", "testValue", 150));

        ConfigValue profileValue = interceptor.getProfileValue(ctx, "my.prop");
        assertNotNull(profileValue);
        assertEquals("my.prop", profileValue.getName()); // name unchanged – getProfileValue does not rename
        assertEquals("testValue", profileValue.getValue());
        assertEquals("test", profileValue.getProfile());
    }

    @Test
    public void testIterateNames_NormalizesProfileNames() {
        // profiles = ["dev","test"]; reversed -> ["test","dev"]
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev", "test"));

        SimpleContext ctx = new SimpleContext();
        ctx.add("%dev.db.url", cfg("%dev.db.url", "jdbc:h2:mem", 100));
        ctx.add("%test.db.url", cfg("%test.db.url", "jdbc:h2:test", 100));
        ctx.add("plain.prop", cfg("plain.prop", "plain", 100));

        Iterator<String> it = interceptor.iterateNames(ctx);
        Set<String> names = new HashSet<>();
        while (it.hasNext()) {
            names.add(it.next());
        }

        // Both profile specific entries should be normalized to "db.url"
        assertTrue(names.contains("db.url"));
        // Plain name must stay unchanged
        assertTrue(names.contains("plain.prop"));
        // No raw %… entries should be present
        assertFalse(names.contains("%dev.db.url"));
        assertFalse(names.contains("%test.db.url"));
    }

    @Test
    public void testGetProfiles_ReturnsReversedArray() {
        List<String> original = Arrays.asList("first", "second", "third");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(original);
        String[] reversed = interceptor.getProfiles();

        assertArrayEquals(new String[]{"third", "second", "first"}, reversed);
    }

    @Test
    public void testActiveName_SingleProfilePrefixIsStripped() {
        String[] profiles = {"dev", "test"};
        String result = ProfileConfigSourceInterceptor.activeName("%dev.some.property", profiles);
        assertEquals("some.property", result);
    }

    @Test
    public void testActiveName_MultipleProfilesPrefixIsStrippedWhenOneMatches() {
        String[] profiles = {"test", "dev"}; // order matters for matching
        // The name contains two profiles, dev and another; dev is present in the list
        String result = ProfileConfigSourceInterceptor.activeName("%dev,another.my.prop", profiles);
        assertEquals("my.prop", result);
    }

    @Test
    public void testActiveName_NoMatchingProfileLeavesNameUntouched() {
        String[] profiles = {"prod"};
        String name = "%dev.unmatched.prop";
        assertEquals(name, ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    public void testActiveName_NameWithoutPercentIsReturnedAsIs() {
        String[] profiles = {"dev"};
        String name = "regular.prop";
        assertEquals(name, ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    public void testConvertProfile_ValidCommaSeparatedString() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("dev, test ,prod");
        assertThat(result, contains("dev", "test", "prod"));
    }

    @Test
    public void testConvertProfile_NullInputReturnsEmptyList() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile(null);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testConvertProfile_EmptyStringReturnsEmptyList() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("");
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
