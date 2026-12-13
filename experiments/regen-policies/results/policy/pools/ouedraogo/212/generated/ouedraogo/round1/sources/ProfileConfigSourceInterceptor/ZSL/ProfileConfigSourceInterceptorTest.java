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
        private final Map<String, ConfigValue> values;
        private final List<String> nameOrder;

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = new HashMap<>(values);
            this.nameOrder = new ArrayList<>(values.keySet());
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return nameOrder.iterator();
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
    public void testConvertProfileSingle() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("dev");
        assertEquals(Collections.singletonList("dev"), result);
    }

    @Test
    public void testConvertProfileMultiple() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("dev,prod , test");
        assertEquals(Arrays.asList("dev", "prod", "test"), result);
    }

    @Test
    public void testActiveNameSingleProfileMatch() {
        List<String> profiles = Arrays.asList("dev");
        String active = ProfileConfigSourceInterceptor.activeName("%dev.foo.bar", profiles);
        assertEquals("foo.bar", active);
    }

    @Test
    public void testActiveNameSingleProfileNoMatch() {
        List<String> profiles = Arrays.asList("dev");
        String active = ProfileConfigSourceInterceptor.activeName("%prod.foo", profiles);
        assertEquals("%prod.foo", active);
    }

    @Test
    public void testActiveNameMultipleProfilesMatch() {
        List<String> profiles = Arrays.asList("dev", "prod");
        String active = ProfileConfigSourceInterceptor.activeName("%dev,prod.foo", profiles);
        assertEquals("foo", active);
    }

    @Test
    public void testActiveNameMultipleProfilesPartialMatch() {
        List<String> profiles = Arrays.asList("dev", "prod");
        // only dev matches, prod does not – the method should still return the suffix
        String active = ProfileConfigSourceInterceptor.activeName("%dev,unknown.foo", profiles);
        assertEquals("foo", active);
    }

    @Test
    public void testGetProfilesOrderIsReversed() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev", "prod"));
        // constructor reverses the list
        assertEquals(Arrays.asList("prod", "dev"), interceptor.getProfiles());
    }

    @Test
    public void testGetProfileValueFirstMatchWins() {
        // original list ["dev","prod"] becomes reversed ["prod","dev"]
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev", "prod"));

        Map<String, ConfigValue> data = new HashMap<>();
        data.put("%prod.foo", cv("%prod.foo", "prodValue", 100));
        data.put("%dev.foo", cv("%dev.foo", "devValue", 100));
        SimpleContext ctx = new SimpleContext(data);

        ConfigValue result = interceptor.getProfileValue(ctx, "foo");
        assertNotNull(result);
        // first match is %prod.foo, therefore profile should be "prod"
        assertEquals("prod", result.getProfile());
        assertEquals("prodValue", result.getValue());
    }

    @Test
    public void testGetValueProfileHigherPriorityThanOriginal() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");

        // profile value has higher source ordinal (200) than original (100)
        Map<String, ConfigValue> data = new HashMap<>();
        data.put("%dev.my.prop", cv("%dev.my.prop", "profileVal", 200));
        data.put("my.prop", cv("my.prop", "originalVal", 100));
        SimpleContext ctx = new SimpleContext(data);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // profile value should win, but its name must be normalized (no %dev.)
        assertEquals("my.prop", result.getName());
        assertEquals("profileVal", result.getValue());
        assertEquals("dev", result.getProfile());
    }

    @Test
    public void testGetValueOriginalHigherPriorityThanProfile() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");

        // original value has higher source ordinal (300) than profile (100)
        Map<String, ConfigValue> data = new HashMap<>();
        data.put("%dev.my.prop", cv("%dev.my.prop", "profileVal", 100));
        data.put("my.prop", cv("my.prop", "originalVal", 300));
        SimpleContext ctx = new SimpleContext(data);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // original should be returned unchanged
        assertEquals("my.prop", result.getName());
        assertEquals("originalVal", result.getValue());
        // profile must stay null because original outranks it
        assertNull(result.getProfile());
    }

    @Test
    public void testIterateNamesAppliesActiveName() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");

        Map<String, ConfigValue> data = new HashMap<>();
        data.put("%dev.foo", cv("%dev.foo", "v1", 100));
        data.put("plain", cv("plain", "v2", 100));
        SimpleContext ctx = new SimpleContext(data);

        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }

        // "%dev.foo" becomes "foo", "plain" stays "plain"
        assertEquals(Arrays.asList("foo", "plain"), collected);
    }

    @Test
    public void testGetValueWhenNoProfilesDefinedFallsBackToOriginal() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor((String) null);

        Map<String, ConfigValue> data = new HashMap<>();
        data.put("my.prop", cv("my.prop", "original", 100));
        SimpleContext ctx = new SimpleContext(data);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertEquals("original", result.getValue());
        assertEquals("my.prop", result.getName());
        assertNull(result.getProfile());
    }

    @Test
    public void testGetValueWhenProfileValueNotFoundFallsBackToOriginal() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");

        Map<String, ConfigValue> data = new HashMap<>();
        // No entry for %dev.some.prop
        data.put("some.prop", cv("some.prop", "original", 100));
        SimpleContext ctx = new SimpleContext(data);

        ConfigValue result = interceptor.getValue(ctx, "some.prop");
        assertEquals("original", result.getValue());
        assertEquals("some.prop", result.getName());
        assertNull(result.getProfile());
    }
}
