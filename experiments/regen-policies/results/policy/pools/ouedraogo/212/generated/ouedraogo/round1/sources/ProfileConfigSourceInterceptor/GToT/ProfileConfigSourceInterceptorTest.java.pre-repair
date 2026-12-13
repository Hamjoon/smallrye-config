package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class ProfileConfigSourceInterceptorTest {

    /* ----------------------------------------------------------------------
     * Helper context implementation – a very small in‑memory ConfigSourceInterceptorContext
     * ---------------------------------------------------------------------- */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;
        private final List<String> names;

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = new HashMap<>(values);
            this.names = new ArrayList<>(values.keySet());
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // not used in the tests
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return names.iterator();
        }
    }

    /* ----------------------------------------------------------------------
     * 1. Constructors and getProfiles()
     * ---------------------------------------------------------------------- */
    @Test
    public void testConstructorWithNullProfileStringCreatesEmptyProfileList() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor((String) null);
        assertTrue("Profiles list must be empty when null profile string is supplied", interceptor.getProfiles().isEmpty());
    }

    @Test
    public void testConstructorWithCommaSeparatedProfileStringReversesOrder() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev,prod , test");
        // The converter trims items and returns [dev, prod, test]; the interceptor reverses it.
        List<String> expected = Arrays.asList("test", "prod", "dev");
        assertEquals(expected, interceptor.getProfiles());
    }

    @Test
    public void testConstructorWithListReversesOrderAndCreatesPrefixProfiles() {
        List<String> input = Arrays.asList("alpha", "beta");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(input);
        List<String> expected = Arrays.asList("beta", "alpha"); // reversed
        assertEquals(expected, interceptor.getProfiles());
    }

    /* ----------------------------------------------------------------------
     * 2. static activeName(...)
     * ---------------------------------------------------------------------- */
    @Test
    public void testActiveNameSingleProfileMatch() {
        List<String> profiles = Collections.singletonList("dev");
        String result = ProfileConfigSourceInterceptor.activeName("%dev.foo.bar", profiles);
        assertEquals("foo.bar", result);
    }

    @Test
    public void testActiveNameSingleProfileNoMatchReturnsOriginal() {
        List<String> profiles = Collections.singletonList("prod");
        String result = ProfileConfigSourceInterceptor.activeName("%dev.foo", profiles);
        assertEquals("%dev.foo", result);
    }

    @Test
    public void testActiveNameMultipleProfilesMatch() {
        List<String> profiles = Arrays.asList("dev", "test");
        String result = ProfileConfigSourceInterceptor.activeName("%dev,test.foo", profiles);
        assertEquals("foo", result);
    }

    @Test
    public void testActiveNameMultipleProfilesPartialMatch() {
        List<String> profiles = Arrays.asList("dev", "test");
        // Only "test" matches, the method should still resolve to the property name after the dot.
        String result = ProfileConfigSourceInterceptor.activeName("%test,prod.foo", profiles);
        assertEquals("foo", result);
    }

    @Test
    public void testActiveNameWithoutPercentReturnsUnchanged() {
        List<String> profiles = Arrays.asList("dev");
        assertEquals("plain.name", ProfileConfigSourceInterceptor.activeName("plain.name", profiles));
    }

    @Test
    public void testActiveNameEmptyStringReturnsEmpty() {
        List<String> profiles = Collections.singletonList("dev");
        assertEquals("", ProfileConfigSourceInterceptor.activeName("", profiles));
    }

    /* ----------------------------------------------------------------------
     * 3. static convertProfile(...)
     * ---------------------------------------------------------------------- */
    @Test
    public void testConvertProfileTrimsAndSplits() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile(" dev , prod ,test ");
        List<String> expected = Arrays.asList("dev", "prod", "test");
        assertEquals(expected, result);
    }

    @Test
    public void testConvertProfileNullOrEmptyReturnsEmptyList() {
        assertTrue(ProfileConfigSourceInterceptor.convertProfile(null).isEmpty());
        assertTrue(ProfileConfigSourceInterceptor.convertProfile("").isEmpty());
    }

    /* ----------------------------------------------------------------------
     * 4. getProfileValue(...)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetProfileValueReturnsFirstMatchingProfile() {
        // Prepare a context with two prefixed values
        ConfigValue devValue = ConfigValue.builder()
                .withName("%dev.foo")
                .withValue("devValue")
                .withConfigSourceOrdinal(100)
                .build();

        ConfigValue prodValue = ConfigValue.builder()
                .withName("%prod.foo")
                .withValue("prodValue")
                .withConfigSourceOrdinal(200)
                .build();

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("%dev.foo", devValue);
        map.put("%prod.foo", prodValue);
        SimpleContext ctx = new SimpleContext(map);

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev", "prod"));
        ConfigValue result = interceptor.getProfileValue(ctx, "foo");

        // The first matching profile is "dev"
        assertNotNull(result);
        assertEquals("devValue", result.getValue());
        assertEquals("dev", result.getProfile());
    }

    @Test
    public void testGetProfileValueReturnsNullWhenNoProfileMatches() {
        SimpleContext ctx = new SimpleContext(Collections.emptyMap());
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.singletonList("dev"));
        ConfigValue result = interceptor.getProfileValue(ctx, "missing");
        assertNull(result);
    }

    /* ----------------------------------------------------------------------
     * 5. getValue(...)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetValueWithNoProfilesFallsBackToProceed() {
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("orig")
                .withConfigSourceOrdinal(150)
                .build();

        SimpleContext ctx = new SimpleContext(Collections.singletonMap("my.prop", original));
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.emptyList());

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame("When no profiles are configured the original value must be returned", original, result);
    }

    @Test
    public void testGetValueProfileOverridesWhenHigherOrdinal() {
        // Profile value has higher source ordinal (200) than original (100)
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("orig")
                .withConfigSourceOrdinal(100)
                .build();

        ConfigValue profile = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withValue("profile")
                .withConfigSourceOrdinal(200)
                .build();

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("my.prop", original);
        map.put("%dev.my.prop", profile);
        SimpleContext ctx = new SimpleContext(map);

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // Profile should win because its source ordinal is higher
        assertEquals("profile", result.getValue());
        // The name returned must be the normalized (non‑profile) name
        assertEquals("my.prop", result.getName());
        assertEquals("dev", result.getProfile());
    }

    @Test
    public void testGetValueOriginalWinsWhenHigherOrdinal() {
        // Original value has higher source ordinal (300) than profile (200)
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("orig")
                .withConfigSourceOrdinal(300)
                .build();

        ConfigValue profile = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withValue("profile")
                .withConfigSourceOrdinal(200)
                .build();

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("my.prop", original);
        map.put("%dev.my.prop", profile);
        SimpleContext ctx = new SimpleContext(map);

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // Original should win because comparator finds it “greater”
        assertEquals("orig", result.getValue());
        assertEquals("my.prop", result.getName());
        assertNull("Original value has no profile attached", result.getProfile());
    }

    @Test
    public void testGetValueWhenProfileValueIsNullContinuesWithOriginal() {
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("orig")
                .withConfigSourceOrdinal(150)
                .build();

        // Context only contains the original value – no profile entry
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("my.prop", original));
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame(original, result);
    }

    /* ----------------------------------------------------------------------
     * 6. iterateNames(...)
     * ---------------------------------------------------------------------- */
    @Test
    public void testIterateNamesAppliesActiveNameTransformation() {
        Map<String, ConfigValue> map = new HashMap<>();
        // The underlying context returns the raw names
        map.put("%dev.foo", ConfigValue.builder().withName("%dev.foo").withValue("v1").build());
        map.put("plain", ConfigValue.builder().withName("plain").withValue("v2").build());

        SimpleContext ctx = new SimpleContext(map);
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");

        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }

        // Expected: "%dev.foo" becomes "foo", "plain" stays unchanged.
        List<String> expected = Arrays.asList("foo", "plain");
        assertEquals(expected, collected);
    }

    /* ----------------------------------------------------------------------
     * 7. Edge cases for activeName (malformed strings)
     * ---------------------------------------------------------------------- */
    @Test
    public void testActiveNameWithPercentButNoDotReturnsOriginal() {
        List<String> profiles = Collections.singletonList("dev");
        assertEquals("%dev", ProfileConfigSourceInterceptor.activeName("%dev", profiles));
    }

    @Test
    public void testActiveNameWithEmptyProfileSectionReturnsOriginal() {
        List<String> profiles = Collections.singletonList("dev");
        // "%.foo" has an empty profile before the dot – should be unchanged.
        assertEquals("%.foo", ProfileConfigSourceInterceptor.activeName("%.foo", profiles));
    }
}
