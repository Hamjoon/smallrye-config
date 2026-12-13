package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue.ConfigValueBuilder;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ProfileConfigSourceInterceptorTest {

    /* ----------------------------------------------------------------------
     * Helper implementation of ConfigSourceInterceptorContext used in the tests.
     * ---------------------------------------------------------------------- */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;
        private final List<String> names;

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = values != null ? values : Collections.emptyMap();
            this.names = new ArrayList<>(this.values.keySet());
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for current tests
            throw new UnsupportedOperationException("restart not supported in SimpleContext");
        }

        @Override
        public Iterator<String> iterateNames() {
            return names.iterator();
        }
    }

    /* ----------------------------------------------------------------------
     * 1. List of public methods (including inherited ones) of ProfileConfigSourceInterceptor
     * ---------------------------------------------------------------------- */
    // public ConfigValue getValue(ConfigSourceInterceptorContext context, String name)
    // public ConfigValue getProfileValue(ConfigSourceInterceptorContext context, String normalizeName)
    // public Iterator<String> iterateNames(ConfigSourceInterceptorContext context)
    // public List<String> getProfiles()
    // public static String activeName(String name, List<String> profiles)
    // public static List<String> convertProfile(String profile)

    /* ----------------------------------------------------------------------
     * 2. Basic test cases for each public method
     * ---------------------------------------------------------------------- */

    @Test
    public void testConstructorWithNullStringCreatesEmptyProfiles() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor((String) null);
        assertTrue(interceptor.getProfiles().isEmpty());
    }

    @Test
    public void testConstructorWithStringCreatesConvertedProfileList() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev, prod");
        List<String> expected = Arrays.asList("dev", "prod");
        assertEquals(expected, interceptor.getProfiles());
    }

    @Test
    public void testConstructorWithListReversesOrder() {
        List<String> input = Arrays.asList("first", "second", "third");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(input);
        List<String> expected = Arrays.asList("third", "second", "first");
        assertEquals(expected, interceptor.getProfiles());
    }

    @Test
    public void testGetProfilesReturnsImmutableReference() {
        List<String> input = Collections.singletonList("only");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(input);
        // The returned list should be the internal reversed list; modifications to the original
        // list must not affect the interceptor.
        input.add("new"); // this would throw UnsupportedOperationException because input is immutable – just a sanity check
        assertEquals(Collections.singletonList("only"), interceptor.getProfiles());
    }

    @Test
    public void testGetValueReturnsProfileValueWhenNoBaseValue() {
        // profiles = ["test"]
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("test");
        ConfigValue profileVal = ConfigValue.builder()
                .withName("%test.my.prop")
                .withValue("profileValue")
                .withProfile("test")
                .build();

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("%test.my.prop", profileVal); // only profile‑specific entry
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        assertNotNull(result);
        assertEquals("my.prop", result.getName()); // name should be normalized (without %test.)
        assertEquals("profileValue", result.getValue());
        assertEquals("test", result.getProfile());
    }

    @Test
    public void testGetValuePrefersHigherPriorityBaseValue() {
        // profiles = ["test"]
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("test");

        ConfigValue profileVal = ConfigValue.builder()
                .withName("%test.my.prop")
                .withValue("profileValue")
                .withProfile("test")
                .withConfigSourceOrdinal(100) // lower ordinal
                .build();

        ConfigValue baseVal = ConfigValue.builder()
                .withName("my.prop")
                .withValue("baseValue")
                .withConfigSourceOrdinal(200) // higher ordinal → higher priority
                .build();

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("%test.my.prop", profileVal);
        map.put("my.prop", baseVal);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        // The base value should win because its source ordinal is higher
        assertNotNull(result);
        assertEquals("my.prop", result.getName());
        assertEquals("baseValue", result.getValue());
        assertNull(result.getProfile()); // base value has no profile
    }

    @Test
    public void testGetProfileValueReturnsFirstMatchingProfile() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("prod", "dev"));
        // internal order after reversal: ["dev", "prod"]
        ConfigValue devVal = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withValue("devValue")
                .withProfile("dev")
                .build();

        ConfigValue prodVal = ConfigValue.builder()
                .withName("%prod.my.prop")
                .withValue("prodValue")
                .withProfile("prod")
                .build();

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("%dev.my.prop", devVal);
        map.put("%prod.my.prop", prodVal);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getProfileValue(ctx, "my.prop");

        // Because the reversed list is ["dev","prod"], the first match is the dev value.
        assertNotNull(result);
        assertEquals("devValue", result.getValue());
        assertEquals("dev", result.getProfile());
    }

    @Test
    public void testIterateNamesTransformsActiveNames() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev,prod");
        // reversed internal list: ["prod","dev"]
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("%dev.foo", ConfigValue.builder().withName("%dev.foo").withValue("x").build());
        map.put("plain", ConfigValue.builder().withName("plain").withValue("y").build());

        SimpleContext ctx = new SimpleContext(map);
        Iterator<String> it = interceptor.iterateNames(ctx);

        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }

        // "%dev.foo" → "foo" (active name) ; "plain" stays "plain"
        assertThat(collected, containsInAnyOrder("foo", "plain"));
    }

    @Test
    public void testActiveNameSingleProfileMatch() {
        List<String> profiles = Arrays.asList("test");
        String result = ProfileConfigSourceInterceptor.activeName("%test.my.prop", profiles);
        assertEquals("my.prop", result);
    }

    @Test
    public void testActiveNameSingleProfileNoMatchKeepsOriginal() {
        List<String> profiles = Arrays.asList("test");
        String input = "%other.my.prop";
        String result = ProfileConfigSourceInterceptor.activeName(input, profiles);
        assertEquals(input, result);
    }

    @Test
    public void testActiveNameMultipleProfilesMatchFirst() {
        List<String> profiles = Arrays.asList("dev", "prod");
        String input = "%dev,prod.my.prop";
        String result = ProfileConfigSourceInterceptor.activeName(input, profiles);
        assertEquals("my.prop", result);
    }

    @Test
    public void testActiveNameMultipleProfilesMatchSecond() {
        List<String> profiles = Arrays.asList("prod", "dev");
        String input = "%dev,prod.my.prop";
        String result = ProfileConfigSourceInterceptor.activeName(input, profiles);
        assertEquals("my.prop", result);
    }

    @Test
    public void testActiveNameMultipleProfilesNoMatchKeepsOriginal() {
        List<String> profiles = Arrays.asList("dev", "prod");
        String input = "%stage,qa.my.prop";
        String result = ProfileConfigSourceInterceptor.activeName(input, profiles);
        assertEquals(input, result);
    }

    @Test
    public void testConvertProfileNullReturnsEmptyList() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile(null);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testConvertProfileEmptyStringReturnsEmptyList() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("");
        assertTrue(result.isEmpty());
    }

    @Test
    public void testConvertProfileCommaSeparatedStringTrimmed() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile(" dev , prod ,test ");
        List<String> expected = Arrays.asList("dev", "prod", "test");
        assertEquals(expected, result);
    }

    /* ----------------------------------------------------------------------
     * 3. Edge‑case / exception tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetValueWhenProfilesListIsEmptyFallsBackToContextProceed() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.emptyList());

        ConfigValue baseVal = ConfigValue.builder()
                .withName("simple.key")
                .withValue("base")
                .build();

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("simple.key", baseVal);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "simple.key");
        assertNotNull(result);
        assertEquals("base", result.getValue());
        assertEquals("simple.key", result.getName());
    }

    @Test
    public void testActiveNameWithEmptyStringReturnsEmptyString() {
        String result = ProfileConfigSourceInterceptor.activeName("", Collections.singletonList("any"));
        assertEquals("", result);
    }

    @Test
    public void testActiveNameWithNoLeadingPercentReturnsOriginal() {
        String input = "regular.name";
        String result = ProfileConfigSourceInterceptor.activeName(input, Collections.singletonList("test"));
        assertEquals(input, result);
    }

    @Test
    public void testConvertProfileWithOnlyWhitespaceReturnsEmptyList() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("   ");
        assertTrue(result.isEmpty());
    }

    @Test
    public void testIterateNamesWithNoUnderlyingNamesReturnsEmptyIterator() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");
        SimpleContext ctx = new SimpleContext(Collections.emptyMap());
        Iterator<String> it = interceptor.iterateNames(ctx);
        assertFalse(it.hasNext());
    }
}
