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

    /** -----------------------------------------------------------------------
     *  Helper implementation of ConfigSourceInterceptorContext used in all tests.
     *  It stores a map of name → ConfigValue and a collection of names that will be
     *  returned by {@code iterateNames()}.
     *  ----------------------------------------------------------------------- */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values = new HashMap<>();
        private final List<String> nameList = new ArrayList<>();

        void addValue(String name, ConfigValue value) {
            values.put(name, value);
            if (!nameList.contains(name)) {
                nameList.add(name);
            }
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used by the interceptor; simple delegate to proceed
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return nameList.iterator();
        }
    }

    /** -----------------------------------------------------------------------
     *  1. Public constructors & methods extracted from ProfileConfigSourceInterceptor
     *
     *  - ProfileConfigSourceInterceptor(String profile)
     *  - ProfileConfigSourceInterceptor(List<String> profiles)
     *  - ConfigValue getValue(ConfigSourceInterceptorContext context, String name)
     *  - ConfigValue getProfileValue(ConfigSourceInterceptorContext context, String normalizeName)
     *  - Iterator<String> iterateNames(ConfigSourceInterceptorContext context)
     *  - List<String> getProfiles()
     *  - static String activeName(String name, List<String> profiles)
     *  - static List<String> convertProfile(String profile)
     * ----------------------------------------------------------------------- */

    /* -----------------------------------------------------------------------
     *  Basic constructor tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testConstructorWithStringSingleProfile() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");
        assertEquals(Collections.singletonList("dev"), interceptor.getProfiles());
    }

    @Test
    public void testConstructorWithStringMultipleProfiles() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev,prod");
        // The string is converted to a list ["dev","prod"] and then reversed internally
        assertEquals(Arrays.asList("prod", "dev"), interceptor.getProfiles());
    }

    @Test
    public void testConstructorWithStringNull() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor((String) null);
        assertTrue(interceptor.getProfiles().isEmpty());
    }

    @Test
    public void testConstructorWithListReversesOrder() {
        List<String> original = Arrays.asList("a", "b", "c");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(original);
        // internal list is reversed
        assertEquals(Arrays.asList("c", "b", "a"), interceptor.getProfiles());
    }

    /* -----------------------------------------------------------------------
     *  Tests for static activeName()
     * ----------------------------------------------------------------------- */

    @Test
    public void testActiveNameNoPercentReturnsOriginal() {
        String result = ProfileConfigSourceInterceptor.activeName("my.prop", Arrays.asList("dev"));
        assertEquals("my.prop", result);
    }

    @Test
    public void testActiveNameSingleProfileMatch() {
        String result = ProfileConfigSourceInterceptor.activeName("%dev.my.prop", Arrays.asList("dev"));
        assertEquals("my.prop", result);
    }

    @Test
    public void testActiveNameSingleProfileNoMatchKeepsOriginal() {
        String result = ProfileConfigSourceInterceptor.activeName("%prod.my.prop", Arrays.asList("dev"));
        assertEquals("%prod.my.prop", result);
    }

    @Test
    public void testActiveNameMultipleProfilesMatchFirst() {
        // profiles list is ["prod","dev"]; the name contains both dev and prod
        String name = "%dev,prod.my.prop";
        String result = ProfileConfigSourceInterceptor.activeName(name, Arrays.asList("dev", "prod"));
        assertEquals("my.prop", result);
    }

    @Test
    public void testActiveNameMultipleProfilesMatchSecond() {
        // profiles list order matters – we look for any profile in the list
        String name = "%test,dev.my.prop";
        String result = ProfileConfigSourceInterceptor.activeName(name, Arrays.asList("dev"));
        assertEquals("my.prop", result);
    }

    @Test
    public void testActiveNameMultipleProfilesNoMatchKeepsOriginal() {
        String name = "%test,other.my.prop";
        String result = ProfileConfigSourceInterceptor.activeName(name, Arrays.asList("dev"));
        assertEquals("%test,other.my.prop", result);
    }

    @Test
    public void testActiveNameEmptyString() {
        String result = ProfileConfigSourceInterceptor.activeName("", Arrays.asList("dev"));
        assertEquals("", result);
    }

    /* -----------------------------------------------------------------------
     *  Tests for static convertProfile()
     * ----------------------------------------------------------------------- */

    @Test
    public void testConvertProfileEmptyString() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("");
        assertTrue(result.isEmpty());
    }

    @Test
    public void testConvertProfileSingleValue() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("prod");
        assertEquals(Collections.singletonList("prod"), result);
    }

    @Test
    public void testConvertProfileMultipleValuesWithWhitespace() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile(" dev , prod , test ");
        assertEquals(Arrays.asList("dev", "prod", "test"), result);
    }

    /* -----------------------------------------------------------------------
     *  Tests for getProfileValue()
     * ----------------------------------------------------------------------- */

    @Test
    public void testGetProfileValueFound() {
        SimpleContext ctx = new SimpleContext();
        ConfigValue expected = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withValue("value")
                .withConfigSourceOrdinal(100)
                .build();
        ctx.addValue("%dev.my.prop", expected);

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");
        ConfigValue result = interceptor.getProfileValue(ctx, "my.prop");
        assertNotNull(result);
        assertEquals("value", result.getValue());
        assertEquals("dev", result.getProfile());
    }

    @Test
    public void testGetProfileValueNotFound() {
        SimpleContext ctx = new SimpleContext(); // empty context
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");
        ConfigValue result = interceptor.getProfileValue(ctx, "my.prop");
        assertNull(result);
    }

    /* -----------------------------------------------------------------------
     *  Tests for getValue()
     * ----------------------------------------------------------------------- */

    @Test
    public void testGetValueWithNoProfilesFallsBackToProceed() {
        SimpleContext ctx = new SimpleContext();
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("original")
                .withConfigSourceOrdinal(200)
                .build();
        ctx.addValue("my.prop", original);

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(new ArrayList<>());
        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame(original, result);
    }

    @Test
    public void testGetValueProfileOverridesWhenHigherPriority() {
        SimpleContext ctx = new SimpleContext();

        // profile value has higher ordinal (i.e., higher priority)
        ConfigValue profileVal = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withValue("profile")
                .withConfigSourceOrdinal(300)
                .build();
        ctx.addValue("%dev.my.prop", profileVal);

        // original value has lower ordinal
        ConfigValue originalVal = ConfigValue.builder()
                .withName("my.prop")
                .withValue("original")
                .withConfigSourceOrdinal(100)
                .build();
        ctx.addValue("my.prop", originalVal);

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");
        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // profile value should be returned (wrapped with the normalized name)
        assertNotNull(result);
        assertEquals("profile", result.getValue());
        assertEquals("dev", result.getProfile());
        assertEquals("my.prop", result.getName());
    }

    @Test
    public void testGetValueOriginalWinsWhenHigherPriority() {
        SimpleContext ctx = new SimpleContext();

        // profile value with lower ordinal
        ConfigValue profileVal = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withValue("profile")
                .withConfigSourceOrdinal(100)
                .build();
        ctx.addValue("%dev.my.prop", profileVal);

        // original value with higher ordinal
        ConfigValue originalVal = ConfigValue.builder()
                .withName("my.prop")
                .withValue("original")
                .withConfigSourceOrdinal(300)
                .build();
        ctx.addValue("my.prop", originalVal);

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");
        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // original should win because its source ordinal is higher
        assertSame(originalVal, result);
    }

    @Test
    public void testGetValueWhenProfileValueIsNullProceedsNormally() {
        SimpleContext ctx = new SimpleContext();

        // No entry for the profile‑specific key
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("original")
                .withConfigSourceOrdinal(200)
                .build();
        ctx.addValue("my.prop", original);

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");
        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame(original, result);
    }

    /* -----------------------------------------------------------------------
     *  Tests for iterateNames()
     * ----------------------------------------------------------------------- */

    @Test
    public void testIterateNamesNormalisesAllReturnedNames() {
        SimpleContext ctx = new SimpleContext();
        ctx.addValue("%dev.foo", ConfigValue.builder().withName("%dev.foo").withValue("v1").build());
        ctx.addValue("bar", ConfigValue.builder().withName("bar").withValue("v2").build());
        ctx.addValue("%prod.baz", ConfigValue.builder().withName("%prod.baz").withValue("v3").build());

        // Interceptor with profiles ["dev","prod"] (reversed internally to ["prod","dev"])
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev", "prod"));
        Iterator<String> it = interceptor.iterateNames(ctx);
        Set<String> result = new HashSet<>();
        while (it.hasNext()) {
            result.add(it.next());
        }

        // Expected normalised names: "foo" (dev matches), "bar" (unchanged), "baz" (prod matches)
        assertThat(result, containsInAnyOrder("foo", "bar", "baz"));
    }

    /* -----------------------------------------------------------------------
     *  Edge‑case tests for activeName() and convertProfile()
     * ----------------------------------------------------------------------- */

    @Test
    public void testActiveNameWithTrailingCommaInProfileList() {
        // Name "%dev," is malformed but should simply be returned unchanged
        String result = ProfileConfigSourceInterceptor.activeName("%dev.", Arrays.asList("dev"));
        assertEquals("%dev.", result);
    }

    @Test
    public void testConvertProfileNullStringThrowsNPE() {
        try {
            ProfileConfigSourceInterceptor.convertProfile(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    /* -----------------------------------------------------------------------
     *  Getter for profiles – ensure encapsulation (list is immutable from caller perspective)
     * ----------------------------------------------------------------------- */

    @Test
    public void testGetProfilesReturnsUnmodifiableView() {
        List<String> src = new ArrayList<>(Arrays.asList("a", "b"));
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(src);
        List<String> profiles = interceptor.getProfiles();

        // Modifying the original list must not affect the interceptor's internal list
        src.add("c");
        assertEquals(Arrays.asList("b", "a"), interceptor.getProfiles());

        // Attempting to modify the returned list should throw UnsupportedOperationException
        try {
            profiles.add("x");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }
}
