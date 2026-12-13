package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptorTest {

    /** Simple in‑memory implementation of ConfigSourceInterceptorContext for testing. */
    private static class TestContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values = new HashMap<>();
        private final List<String> nameOrder = new ArrayList<>();

        /** Register a ConfigValue that will be returned for the given name. */
        void add(String name, ConfigValue value) {
            values.put(name, value);
            if (!nameOrder.contains(name)) {
                nameOrder.add(name);
            }
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // not used in the current tests
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return nameOrder.iterator();
        }
    }

    // ------------------------------------------------------------------------
    //  Public method extraction (for documentation purposes)
    // ------------------------------------------------------------------------
    // ConfigValue getValue(ConfigSourceInterceptorContext context, String name)
    // ConfigValue getProfileValue(ConfigSourceInterceptorContext context, String normalizeName)
    // Iterator<String> iterateNames(ConfigSourceInterceptorContext context)
    // List<String> getProfiles()
    // static String activeName(String name, List<String> profiles)
    // static List<String> convertProfile(String profile)

    // ------------------------------------------------------------------------
    //  Basic functionality tests
    // ------------------------------------------------------------------------

    @Test
    public void testConstructorWithNullStringCreatesEmptyProfileList() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor((String) null);
        assertTrue("Profiles list should be empty when null is supplied", interceptor.getProfiles().isEmpty());
    }

    @Test
    public void testConstructorWithSingleProfileReversesOrder() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");
        List<String> profiles = interceptor.getProfiles();
        assertEquals(1, profiles.size());
        assertEquals("dev", profiles.get(0));
    }

    @Test
    public void testConstructorWithMultipleProfilesReversesOrder() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev,prod");
        List<String> profiles = interceptor.getProfiles();
        // conversion yields ["dev","prod"], then reversed -> ["prod","dev"]
        assertEquals(Arrays.asList("prod", "dev"), profiles);
    }

    @Test
    public void testGetValueReturnsProfileValueWhenHigherPriority() {
        // interceptor with profile "dev"
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");

        TestContext context = new TestContext();

        // Profile specific value (%dev.my.prop) with low ordinal (100)
        ConfigValue profileVal = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withValue("profile")
                .withConfigSourceOrdinal(100)
                .build();
        context.add("%dev.my.prop", profileVal);

        // Original value (my.prop) with higher ordinal (200) – should be ignored because profile value wins
        ConfigValue originalVal = ConfigValue.builder()
                .withName("my.prop")
                .withValue("original")
                .withConfigSourceOrdinal(200)
                .build();
        context.add("my.prop", originalVal);

        ConfigValue result = interceptor.getValue(context, "my.prop");
        assertNotNull(result);
        assertEquals("profile", result.getValue());
        // name must be normalized (without the profile prefix)
        assertEquals("my.prop", result.getName());
        // profile field must be set to "dev"
        assertEquals("dev", result.getProfile());
    }

    @Test
    public void testGetValueReturnsOriginalWhenOriginalHigherPriority() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");
        TestContext context = new TestContext();

        // Profile specific value with low ordinal
        ConfigValue profileVal = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withValue("profile")
                .withConfigSourceOrdinal(100)
                .build();
        context.add("%dev.my.prop", profileVal);

        // Original value with higher ordinal (300) – should win
        ConfigValue originalVal = ConfigValue.builder()
                .withName("my.prop")
                .withValue("original")
                .withConfigSourceOrdinal(300)
                .build();
        context.add("my.prop", originalVal);

        ConfigValue result = interceptor.getValue(context, "my.prop");
        assertNotNull(result);
        assertEquals("original", result.getValue());
        assertEquals("my.prop", result.getName());
        // original value must keep its original profile (null)
        assertNull(result.getProfile());
    }

    @Test
    public void testGetProfileValueReturnsNullWhenNoProfileMatch() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");
        TestContext context = new TestContext();

        // No entry for %dev.xxx
        ConfigValue result = interceptor.getProfileValue(context, "some.prop");
        assertNull(result);
    }

    @Test
    public void testIterateNamesTransformsProfileNames() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev,prod");
        TestContext context = new TestContext();

        // Names as they appear in the underlying source
        context.add("%dev.my.prop", ConfigValue.builder().withName("%dev.my.prop").withValue("v1").build());
        context.add("%prod.other.prop", ConfigValue.builder().withName("%prod.other.prop").withValue("v2").build());
        context.add("plain.prop", ConfigValue.builder().withName("plain.prop").withValue("v3").build());

        Iterator<String> it = interceptor.iterateNames(context);
        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }

        // Expected: profile prefixes stripped, order preserved
        assertEquals(Arrays.asList("my.prop", "other.prop", "plain.prop"), collected);
    }

    @Test
    public void testActiveNameSingleProfileMatch() {
        List<String> profiles = Arrays.asList("dev");
        String result = ProfileConfigSourceInterceptor.activeName("%dev.my.prop", profiles);
        assertEquals("my.prop", result);
    }

    @Test
    public void testActiveNameSingleProfileNoMatch() {
        List<String> profiles = Arrays.asList("prod");
        String name = "%dev.my.prop";
        String result = ProfileConfigSourceInterceptor.activeName(name, profiles);
        // No matching profile – name should stay unchanged
        assertEquals(name, result);
    }

    @Test
    public void testActiveNameMultipleProfilesMatchFirst() {
        List<String> profiles = Arrays.asList("dev", "prod");
        String result = ProfileConfigSourceInterceptor.activeName("%dev,prod.my.prop", profiles);
        assertEquals("my.prop", result);
    }

    @Test
    public void testActiveNameMultipleProfilesMatchSecond() {
        List<String> profiles = Arrays.asList("prod", "dev");
        String result = ProfileConfigSourceInterceptor.activeName("%dev,prod.my.prop", profiles);
        // The algorithm checks each profile in the supplied order; "prod" is second in list but present in the name,
        // so it should still resolve to the base name.
        assertEquals("my.prop", result);
    }

    @Test
    public void testActiveNameWithoutPercentReturnsOriginal() {
        List<String> profiles = Arrays.asList("dev");
        String name = "plain.prop";
        assertEquals(name, ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    public void testConvertProfileNullReturnsEmptyList() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile(null);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testConvertProfileEmptyStringReturnsEmptyList() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("");
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testConvertProfileMultipleValuesTrimmed() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("dev, prod ,test");
        // The underlying converter trims each entry.
        assertEquals(Arrays.asList("dev", "prod", "test"), result);
    }

    // ------------------------------------------------------------------------
    //  Edge‑case tests for activeName (complex parsing)
    // ------------------------------------------------------------------------

    @Test
    public void testActiveNameMultipleProfilesWithExtraCommas() {
        List<String> profiles = Arrays.asList("dev", "prod", "test");
        // name contains three profiles, one of them matches the supplied list
        String result = ProfileConfigSourceInterceptor.activeName("%dev,unknown,test.my.prop", profiles);
        assertEquals("my.prop", result);
    }

    @Test
    public void testActiveNameProfilePrefixButNoDotKeepsOriginal() {
        List<String> profiles = Arrays.asList("dev");
        String name = "%devmyprop"; // missing '.' after profile
        assertEquals(name, ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    public void testActiveNameEmptyString() {
        List<String> profiles = Arrays.asList("dev");
        assertEquals("", ProfileConfigSourceInterceptor.activeName("", profiles));
    }

    // ------------------------------------------------------------------------
    //  Helper to build ConfigValue (the real builder is part of the library)
    // ------------------------------------------------------------------------
    // The test uses ConfigValue.builder() which is part of the public API.
    // No additional helper methods are required.

}
