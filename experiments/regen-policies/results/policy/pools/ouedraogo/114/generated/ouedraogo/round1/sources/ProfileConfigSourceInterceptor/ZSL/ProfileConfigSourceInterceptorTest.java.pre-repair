package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ProfileConfigSourceInterceptorTest {

    /**
     * Simple in‑memory implementation of {@link ConfigSourceInterceptorContext}
     * that returns values from a supplied map and iterates over a supplied list of names.
     */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;
        private final List<String> names;

        SimpleContext(Map<String, ConfigValue> values, List<String> names) {
            this.values = values != null ? values : Collections.emptyMap();
            this.names = names != null ? names : Collections.emptyList();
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
            return names.iterator();
        }
    }

    /** Helper to create a {@link ConfigValue} with the given name, value and source ordinal. */
    private static ConfigValue cv(String name, String value, int ordinal) {
        // The concrete builder API of ConfigValue is not part of the supplied source,
        // but the public static builder() method is. We assume the usual fluent setters.
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(ordinal)
                .build();
    }

    @Test
    public void testActiveNameSingleProfileMatches() {
        List<String> profiles = Arrays.asList("dev", "test");
        String result = ProfileConfigSourceInterceptor.activeName("%dev.my.prop", profiles);
        assertEquals("my.prop", result);

        // non‑matching profile – should stay unchanged
        String unchanged = ProfileConfigSourceInterceptor.activeName("%prod.my.prop", profiles);
        assertEquals("%prod.my.prop", unchanged);
    }

    @Test
    public void testActiveNameMultipleProfilesMatches() {
        List<String> profiles = Arrays.asList("dev", "test", "prod");
        // name contains two profiles, dev and test – dev is first in the list, so it matches
        String result = ProfileConfigSourceInterceptor.activeName("%dev,test.my.prop", profiles);
        assertEquals("my.prop", result);

        // order of profiles in the name does not matter; the method scans the supplied profile list
        String result2 = ProfileConfigSourceInterceptor.activeName("%test,dev.my.prop", profiles);
        assertEquals("my.prop", result2);

        // none of the supplied profiles match – the name should be returned unchanged
        String unchanged = ProfileConfigSourceInterceptor.activeName("%stage,qa.my.prop", profiles);
        assertEquals("%stage,qa.my.prop", unchanged);
    }

    @Test
    public void testConvertProfileTrimsAndSplits() {
        String raw = " dev , test ,  prod ";
        List<String> converted = ProfileConfigSourceInterceptor.convertProfile(raw);
        assertThat(converted, contains("dev", "test", "prod"));
    }

    @Test
    public void testGetProfileValueReturnsFirstMatching() {
        // profiles are stored reversed internally, so "dev" will be looked up before "test"
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev", "test"));

        ConfigValue devValue = cv("%dev.my.prop", "devValue", 100);
        ConfigValue testValue = cv("%test.my.prop", "testValue", 200);

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("%dev.my.prop", devValue);
        map.put("%test.my.prop", testValue);
        SimpleContext ctx = new SimpleContext(map, null);

        ConfigValue result = interceptor.getProfileValue(ctx, "my.prop");
        assertNotNull(result);
        // The returned ConfigValue must have the profile set to the matching profile ("dev")
        assertEquals("dev", result.getProfile());
        // The underlying value must be the one we stored for %dev.my.prop
        assertEquals("devValue", result.getValue());
    }

    @Test
    public void testGetProfileValueSkipsMissingFirstProfile() {
        // profiles list: ["dev","test"]; "dev" is missing, "test" is present
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev", "test"));

        ConfigValue testValue = cv("%test.my.prop", "testValue", 150);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("%test.my.prop", testValue);
        SimpleContext ctx = new SimpleContext(map, null);

        ConfigValue result = interceptor.getProfileValue(ctx, "my.prop");
        assertNotNull(result);
        assertEquals("test", result.getProfile());
        assertEquals("testValue", result.getValue());
    }

    @Test
    public void testGetValuePrefersHigherOrdinal() {
        // profiles: ["dev"]
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");

        // Profile value (lower ordinal)
        ConfigValue profileVal = cv("%dev.my.prop", "profile", 100);
        // Original value (higher ordinal)
        ConfigValue originalVal = cv("my.prop", "original", 500);

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("%dev.my.prop", profileVal);
        map.put("my.prop", originalVal);
        SimpleContext ctx = new SimpleContext(map, null);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertNotNull(result);
        // Since the original value has a higher ordinal, it should win
        assertEquals("original", result.getValue());
        assertEquals("my.prop", result.getName());
    }

    @Test
    public void testGetValueReturnsProfileWhenHigherOrdinal() {
        // profiles: ["dev"]
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");

        // Profile value (higher ordinal)
        ConfigValue profileVal = cv("%dev.my.prop", "profile", 600);
        // Original value (lower ordinal)
        ConfigValue originalVal = cv("my.prop", "original", 200);

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("%dev.my.prop", profileVal);
        map.put("my.prop", originalVal);
        SimpleContext ctx = new SimpleContext(map, null);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertNotNull(result);
        // Profile value wins because its source ordinal is higher
        assertEquals("profile", result.getValue());
        // The name must be the normalized name (no leading %profile)
        assertEquals("my.prop", result.getName());
        // The profile attribute must be set
        assertEquals("dev", result.getProfile());
    }

    @Test
    public void testIterateNamesTransformsActiveNames() {
        // profiles: ["dev"]
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");

        List<String> rawNames = Arrays.asList("%dev.foo", "plain", "%dev.bar");
        SimpleContext ctx = new SimpleContext(null, rawNames);

        Iterator<String> iterator = interceptor.iterateNames(ctx);
        List<String> transformed = new ArrayList<>();
        while (iterator.hasNext()) {
            transformed.add(iterator.next());
        }

        // Expected: "%dev.foo" -> "foo", "plain" unchanged, "%dev.bar" -> "bar"
        assertThat(transformed, contains("foo", "plain", "bar"));
    }

    @Test
    public void testGetProfilesReturnsReversedList() {
        // Input list is ["dev","test"], internal order should be reversed ["test","dev"]
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev", "test"));
        List<String> internal = interceptor.getProfiles();
        assertThat(internal, contains("test", "dev"));
    }
}
