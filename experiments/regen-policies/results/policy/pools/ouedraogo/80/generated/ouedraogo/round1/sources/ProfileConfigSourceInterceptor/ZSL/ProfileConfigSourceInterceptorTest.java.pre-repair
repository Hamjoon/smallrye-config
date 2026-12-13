package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ProfileConfigSourceInterceptorTest {

    /* ----------------------------------------------------------------------
     * Helper – a very small concrete implementation of ConfigSourceInterceptorContext
     * ---------------------------------------------------------------------- */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;
        private final Set<String> names;

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = new HashMap<>(values);
            this.names = new HashSet<>(values.keySet());
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for the current tests
            throw new UnsupportedOperationException("restart not used in tests");
        }

        @Override
        public Iterator<String> iterateNames() {
            return names.iterator();
        }
    }

    /* ----------------------------------------------------------------------
     * Helper – create a ConfigValue with the required fields only
     * ---------------------------------------------------------------------- */
    private static ConfigValue cv(String name, String value, int ordinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(ordinal)
                .build();
    }

    /* ----------------------------------------------------------------------
     * Constructor and getProfiles()
     * ---------------------------------------------------------------------- */
    @Test
    public void testConstructorWithStringAndProfileReversal() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev, test ,prod");
        List<String> expected = Arrays.asList("prod", "test", "dev"); // reversed order
        assertEquals(expected, interceptor.getProfiles());
    }

    @Test
    public void testConstructorWithListReversal() {
        List<String> input = Arrays.asList("alpha", "beta", "gamma");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(input);
        List<String> expected = Arrays.asList("gamma", "beta", "alpha");
        assertEquals(expected, interceptor.getProfiles());
    }

    /* ----------------------------------------------------------------------
     * activeName() – various parsing scenarios
     * ---------------------------------------------------------------------- */
    @Test
    public void testActiveNameSingleProfileMatch() {
        List<String> profiles = Arrays.asList("dev", "test");
        String name = "%dev.database.url";
        assertEquals("database.url", ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    public void testActiveNameSingleProfileNoMatch() {
        List<String> profiles = Collections.singletonList("prod");
        String name = "%dev.database.url";
        assertEquals(name, ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    public void testActiveNameMultipleProfilesMatch() {
        List<String> profiles = Arrays.asList("dev", "test");
        String name = "%dev,test.service.timeout";
        assertEquals("service.timeout", ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    public void testActiveNameMultipleProfilesPartialMatch() {
        List<String> profiles = Arrays.asList("dev", "test");
        String name = "%dev,stage.service.timeout";
        // “stage” is not in the active profile list → name unchanged
        assertEquals(name, ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    public void testActiveNameWithoutPercent() {
        List<String> profiles = Arrays.asList("dev");
        String name = "plain.property";
        assertEquals(name, ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    /* ----------------------------------------------------------------------
     * convertProfile()
     * ---------------------------------------------------------------------- */
    @Test
    public void testConvertProfileTrimsAndSplits() {
        String raw = "  dev , test,prod  ";
        List<String> result = ProfileConfigSourceInterceptor.convertProfile(raw);
        assertThat(result, contains("dev", "test", "prod"));
    }

    @Test
    public void testConvertProfileNullOrEmpty() {
        assertTrue(ProfileConfigSourceInterceptor.convertProfile(null).isEmpty());
        assertTrue(ProfileConfigSourceInterceptor.convertProfile("").isEmpty());
    }

    /* ----------------------------------------------------------------------
     * getProfileValue()
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetProfileValueFirstMatchIsReturned() {
        // profiles will be reversed by the interceptor constructor
        List<String> input = Arrays.asList("dev", "test");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(input);

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("%test.my.prop", cv("%test.my.prop", "testValue", 100));
        map.put("%dev.my.prop", cv("%dev.my.prop", "devValue", 200));
        SimpleContext context = new SimpleContext(map);

        ConfigValue result = interceptor.getProfileValue(context, "my.prop");
        assertNotNull(result);
        // because the internal list is reversed, "test" is checked first
        assertEquals("testValue", result.getValue());
        assertEquals("test", result.getProfile());
    }

    @Test
    public void testGetProfileValueReturnsNullWhenNoMatch() {
        List<String> profiles = Collections.singletonList("dev");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(profiles);
        SimpleContext context = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getProfileValue(context, "missing.prop");
        assertNull(result);
    }

    /* ----------------------------------------------------------------------
     * getValue() – decision logic based on source ordinal comparison
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetValueReturnsOriginalWhenOriginalHasHigherOrdinal() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.singletonList("dev"));

        Map<String, ConfigValue> map = new HashMap<>();
        // profile specific value (lower ordinal)
        map.put("%dev.my.prop", cv("%dev.my.prop", "profileValue", 100));
        // original value (higher ordinal)
        map.put("my.prop", cv("my.prop", "originalValue", 200));

        SimpleContext context = new SimpleContext(map);
        ConfigValue result = interceptor.getValue(context, "my.prop");

        // Original wins because its ordinal (200) > profile's (100)
        assertEquals("originalValue", result.getValue());
        assertEquals("my.prop", result.getName());
        assertNull(result.getProfile());
    }

    @Test
    public void testGetValueReturnsProfileWhenProfileHasHigherOrdinal() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.singletonList("dev"));

        Map<String, ConfigValue> map = new HashMap<>();
        // profile specific value (higher ordinal)
        map.put("%dev.my.prop", cv("%dev.my.prop", "profileValue", 300));
        // original value (lower ordinal)
        map.put("my.prop", cv("my.prop", "originalValue", 100));

        SimpleContext context = new SimpleContext(map);
        ConfigValue result = interceptor.getValue(context, "my.prop");

        // Profile value should be returned, but its name must be normalized (no %dev prefix)
        assertEquals("profileValue", result.getValue());
        assertEquals("my.prop", result.getName());
        assertEquals("dev", result.getProfile());
    }

    @Test
    public void testGetValueReturnsProfileWhenOriginalIsMissing() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.singletonList("dev"));

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("%dev.my.prop", cv("%dev.my.prop", "profileOnly", 150));

        SimpleContext context = new SimpleContext(map);
        ConfigValue result = interceptor.getValue(context, "my.prop");

        assertNotNull(result);
        assertEquals("profileOnly", result.getValue());
        assertEquals("my.prop", result.getName());
        assertEquals("dev", result.getProfile());
    }

    @Test
    public void testGetValueWhenNoProfilesDefinedFallsBackToProceed() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.emptyList());

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("plain.prop", cv("plain.prop", "plainValue", 50));

        SimpleContext context = new SimpleContext(map);
        ConfigValue result = interceptor.getValue(context, "plain.prop");

        assertNotNull(result);
        assertEquals("plainValue", result.getValue());
        assertEquals("plain.prop", result.getName());
        assertNull(result.getProfile());
    }

    /* ----------------------------------------------------------------------
     * iterateNames()
     * ---------------------------------------------------------------------- */
    @Test
    public void testIterateNamesNormalizesProfilePrefixedNames() {
        List<String> profiles = Arrays.asList("dev", "test");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(profiles);

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("%dev.database.url", cv("%dev.database.url", "url1", 100));
        map.put("%test.cache.size", cv("%test.cache.size", "size1", 100));
        map.put("regular.prop", cv("regular.prop", "value", 100));

        SimpleContext context = new SimpleContext(map);
        Iterator<String> it = interceptor.iterateNames(context);
        Set<String> result = new HashSet<>();
        while (it.hasNext()) {
            result.add(it.next());
        }

        // Expected normalized names
        Set<String> expected = new HashSet<>(Arrays.asList("database.url", "cache.size", "regular.prop"));
        assertEquals(expected, result);
    }
}
