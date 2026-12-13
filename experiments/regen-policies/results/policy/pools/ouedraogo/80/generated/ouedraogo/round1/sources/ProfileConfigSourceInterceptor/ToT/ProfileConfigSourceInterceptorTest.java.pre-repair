package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue.ConfigValueBuilder;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptorTest {

    /** Simple in‑memory implementation of {@link ConfigSourceInterceptorContext} used by the tests. */
    private static class TestContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values = new LinkedHashMap<>();

        /** Adds a {@link ConfigValue} for the given name. */
        TestContext add(String name, ConfigValue value) {
            values.put(name, value);
            return this;
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for the current tests – behave like {@code proceed}
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Helper to create a {@link ConfigValue} with the given parameters. */
    private static ConfigValue cfg(String name, String value, int sourceOrdinal) {
        ConfigValueBuilder builder = ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceName("testSource")
                .withConfigSourceOrdinal(sourceOrdinal);
        return builder.build();
    }

    /* ---------------------------------------------------------------------- */
    /*  Constructor / convertProfile tests                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConvertProfile_nullInput_returnsEmptyList() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile(null);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testConvertProfile_singleAndMultipleProfiles() {
        List<String> single = ProfileConfigSourceInterceptor.convertProfile("dev");
        assertEquals(Collections.singletonList("dev"), single);

        List<String> multiple = ProfileConfigSourceInterceptor.convertProfile("dev, prod ,test");
        // The converter trims whitespace and splits on commas
        assertEquals(Arrays.asList("dev", "prod", "test"), multiple);
    }

    @Test
    public void testConstructor_withStringProfile_usesConvertedListInReverseOrder() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev,prod");
        // The constructor reverses the list – expected order: [prod, dev]
        assertEquals(Arrays.asList("prod", "dev"), interceptor.getProfiles());
    }

    @Test
    public void testConstructor_withListProfile_keepsReversedOrder() {
        List<String> input = Arrays.asList("alpha", "beta", "gamma");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(input);
        // reversed list should be [gamma, beta, alpha]
        assertEquals(Arrays.asList("gamma", "beta", "alpha"), interceptor.getProfiles());
    }

    /* ---------------------------------------------------------------------- */
    /*  activeName tests                                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testActiveName_withoutPercent_returnsOriginal() {
        String result = ProfileConfigSourceInterceptor.activeName("my.prop", Collections.emptyList());
        assertEquals("my.prop", result);
    }

    @Test
    public void testActiveName_singleProfileMatch_returnsStrippedName() {
        List<String> profiles = Arrays.asList("dev");
        String result = ProfileConfigSourceInterceptor.activeName("%dev.my.prop", profiles);
        assertEquals("my.prop", result);
    }

    @Test
    public void testActiveName_singleProfileNoMatch_returnsOriginal() {
        List<String> profiles = Arrays.asList("prod");
        String result = ProfileConfigSourceInterceptor.activeName("%dev.my.prop", profiles);
        assertEquals("%dev.my.prop", result);
    }

    @Test
    public void testActiveName_multipleProfilesMatch_returnsStrippedName() {
        // profiles are examined in the order supplied to the interceptor (already reversed)
        List<String> profiles = Arrays.asList("prod", "dev");
        String result = ProfileConfigSourceInterceptor.activeName("%dev,prod.my.prop", profiles);
        assertEquals("my.prop", result);
    }

    @Test
    public void testActiveName_multipleProfilesNoMatch_returnsOriginal() {
        List<String> profiles = Arrays.asList("stage", "qa");
        String result = ProfileConfigSourceInterceptor.activeName("%dev,prod.my.prop", profiles);
        assertEquals("%dev,prod.my.prop", result);
    }

    /* ---------------------------------------------------------------------- */
    /*  getProfileValue tests                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetProfileValue_foundInFirstProfile() {
        TestContext ctx = new TestContext()
                .add("%dev.my.prop", cfg("%dev.my.prop", "devValue", 200))
                .add("%prod.my.prop", cfg("%prod.my.prop", "prodValue", 200));

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev,prod");
        ConfigValue result = interceptor.getProfileValue(ctx, "my.prop");
        assertNotNull(result);
        assertEquals("devValue", result.getValue());
        assertEquals("dev", result.getProfile());
    }

    @Test
    public void testGetProfileValue_notFound_returnsNull() {
        TestContext ctx = new TestContext()
                .add("%prod.my.prop", cfg("%prod.my.prop", "prodValue", 200));

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");
        ConfigValue result = interceptor.getProfileValue(ctx, "my.prop");
        assertNull(result);
    }

    /* ---------------------------------------------------------------------- */
    /*  getValue tests (profile handling vs original)                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetValue_profilePresent_originalAbsent_returnsProfile() {
        TestContext ctx = new TestContext()
                .add("%dev.my.prop", cfg("%dev.my.prop", "profileValue", 150));

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");
        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        assertNotNull(result);
        assertEquals("profileValue", result.getValue());
        assertEquals("my.prop", result.getName()); // name should be normalized
        assertEquals("dev", result.getProfile());
    }

    @Test
    public void testGetValue_profileAndOriginal_originalHigherOrdinalWins() {
        TestContext ctx = new TestContext()
                .add("%dev.my.prop", cfg("%dev.my.prop", "profileValue", 100))
                .add("my.prop", cfg("my.prop", "originalValue", 300)); // higher ordinal

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");
        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        // original value has higher ordinal, should be returned unchanged
        assertNotNull(result);
        assertEquals("originalValue", result.getValue());
        assertEquals("my.prop", result.getName());
        assertNull(result.getProfile());
    }

    @Test
    public void testGetValue_noProfiles_delegatesDirectly() {
        TestContext ctx = new TestContext()
                .add("simple.prop", cfg("simple.prop", "value", 100));

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor((String) null);
        ConfigValue result = interceptor.getValue(ctx, "simple.prop");

        assertNotNull(result);
        assertEquals("value", result.getValue());
        assertEquals("simple.prop", result.getName());
    }

    /* ---------------------------------------------------------------------- */
    /*  iterateNames tests                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIterateNames_normalizesProfiledNames_andRemovesDuplicates() {
        TestContext ctx = new TestContext()
                .add("common.prop", cfg("common.prop", "c1", 100))
                .add("%dev.common.prop", cfg("%dev.common.prop", "c2", 200))
                .add("%prod.other.prop", cfg("%prod.other.prop", "o", 200));

        // profiles are dev then prod (reversed internally to [prod, dev])
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev,prod");

        Set<String> names = new HashSet<>();
        interceptor.iterateNames(ctx).forEachRemaining(names::add);

        // Expected normalized names: "common.prop", "other.prop"
        assertEquals(new HashSet<>(Arrays.asList("common.prop", "other.prop")), names);
    }

    @Test
    public void testIterateNames_withoutProfiles_returnsOriginalNames() {
        TestContext ctx = new TestContext()
                .add("a", cfg("a", "v", 100))
                .add("b", cfg("b", "v", 100));

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor((String) null);
        Set<String> names = new HashSet<>();
        interceptor.iterateNames(ctx).forEachRemaining(names::add);

        assertEquals(new HashSet<>(Arrays.asList("a", "b")), names);
    }

    /* ---------------------------------------------------------------------- */
    /*  getProfiles accessor test                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetProfiles_returnsReversedList() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("alpha,beta,gamma");
        List<String> profiles = interceptor.getProfiles();
        assertEquals(Arrays.asList("gamma", "beta", "alpha"), profiles);
    }
}
