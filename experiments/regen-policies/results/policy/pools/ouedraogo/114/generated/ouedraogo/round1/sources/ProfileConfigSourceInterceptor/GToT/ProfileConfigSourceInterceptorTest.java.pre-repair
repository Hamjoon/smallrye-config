package io.smallrye.config;

import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ProfileConfigSourceInterceptorTest {

    /** Simple stub implementation of ConfigSourceInterceptorContext used for testing. */
    private static class StubContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values = new HashMap<>();
        private final List<String> names = new ArrayList<>();

        /** Register a ConfigValue that will be returned for the given name. */
        void addValue(String name, ConfigValue value) {
            values.put(name, value);
            if (!names.contains(name)) {
                names.add(name);
            }
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for current tests
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return names.iterator();
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Constructor tests                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConstructorWithNullStringCreatesEmptyProfiles() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor((String) null);
        assertTrue(interceptor.getProfiles().isEmpty());
    }

    @Test
    public void testConstructorWithStringParsesProfilesCorrectly() {
        // Single profile, spaces should be trimmed
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(" dev , test ");
        List<String> expected = Arrays.asList("dev", "test");
        // The constructor reverses the list
        Collections.reverse(expected);
        assertEquals(expected, interceptor.getProfiles());
    }

    @Test
    public void testConstructorWithListReversesOrderAndCreatesPrefixProfiles() {
        List<String> input = Arrays.asList("prod", "stage");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(input);
        // Expected reversed order
        List<String> expected = Arrays.asList("stage", "prod");
        assertEquals(expected, interceptor.getProfiles());

        // Verify prefix profiles are built correctly (indirectly via getProfileValue)
        StubContext ctx = new StubContext();
        ConfigValue cv = ConfigValue.builder()
                .withName("%stage.my.prop")
                .withValue("stageValue")
                .withProfile("stage")
                .build();
        ctx.addValue("%stage.my.prop", cv);

        ConfigValue result = interceptor.getProfileValue(ctx, "my.prop");
        assertNotNull(result);
        assertEquals("stageValue", result.getValue());
        assertEquals("stage", result.getProfile());
    }

    /* ---------------------------------------------------------------------- */
    /* activeName static method tests                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testActiveNameSingleProfileMatch() {
        List<String> profiles = Arrays.asList("prod", "dev");
        String name = "%dev.my.prop";
        String result = ProfileConfigSourceInterceptor.activeName(name, profiles);
        assertEquals("my.prop", result);
    }

    @Test
    public void testActiveNameMultipleProfilesMatch() {
        List<String> profiles = Arrays.asList("prod", "dev", "test");
        String name = "%dev,test.my.prop";
        String result = ProfileConfigSourceInterceptor.activeName(name, profiles);
        assertEquals("my.prop", result);
    }

    @Test
    public void testActiveNameNoMatchingProfileReturnsOriginal() {
        List<String> profiles = Arrays.asList("prod", "dev");
        String name = "%stage.my.prop";
        String result = ProfileConfigSourceInterceptor.activeName(name, profiles);
        assertEquals(name, result);
    }

    @Test
    public void testActiveNameWithoutPercentIsReturnedUnchanged() {
        List<String> profiles = Arrays.asList("prod");
        String name = "regular.prop";
        assertEquals(name, ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    /* ---------------------------------------------------------------------- */
    /* convertProfile static method tests                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConvertProfileTrimsAndSplits() {
        String input = "  prod , dev ,test ";
        List<String> result = ProfileConfigSourceInterceptor.convertProfile(input);
        List<String> expected = Arrays.asList("prod", "dev", "test");
        assertEquals(expected, result);
    }

    @Test
    public void testConvertProfileEmptyStringReturnsEmptyList() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("");
        assertTrue(result.isEmpty());
    }

    /* ---------------------------------------------------------------------- */
    /* getProfileValue tests                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetProfileValueReturnsFirstMatchingProfile() {
        List<String> profiles = Arrays.asList("dev", "prod");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(profiles);
        StubContext ctx = new StubContext();

        // Values for both profiles
        ConfigValue devValue = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withValue("devValue")
                .withProfile("dev")
                .build();
        ConfigValue prodValue = ConfigValue.builder()
                .withName("%prod.my.prop")
                .withValue("prodValue")
                .withProfile("prod")
                .build();

        ctx.addValue("%dev.my.prop", devValue);
        ctx.addValue("%prod.my.prop", prodValue);

        ConfigValue result = interceptor.getProfileValue(ctx, "my.prop");
        // Since "dev" is first in the reversed list (["prod","dev"] after reversal),
        // the interceptor should return the value for "dev".
        assertNotNull(result);
        assertEquals("devValue", result.getValue());
        assertEquals("dev", result.getProfile());
    }

    @Test
    public void testGetProfileValueReturnsNullWhenNoMatch() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev"));
        StubContext ctx = new StubContext(); // empty context
        assertNull(interceptor.getProfileValue(ctx, "missing.prop"));
    }

    /* ---------------------------------------------------------------------- */
    /* getValue tests                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetValueWithProfileValueAndHigherOriginalOrdinal() {
        // Profiles list contains "dev"
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev"));
        StubContext ctx = new StubContext();

        // Profile value (lower ordinal)
        ConfigValue profileValue = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withValue("profileValue")
                .withProfile("dev")
                .withConfigSourceOrdinal(100) // lower ordinal
                .build();

        // Original value (higher ordinal)
        ConfigValue originalValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("originalValue")
                .withConfigSourceOrdinal(200) // higher ordinal
                .build();

        ctx.addValue("%dev.my.prop", profileValue);
        ctx.addValue("my.prop", originalValue);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // Since originalValue has higher source ordinal, it should be returned unchanged
        assertEquals(originalValue, result);
    }

    @Test
    public void testGetValueWithProfileValueAndHigherProfileOrdinal() {
        // Profiles list contains "dev"
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev"));
        StubContext ctx = new StubContext();

        // Profile value (higher ordinal)
        ConfigValue profileValue = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withValue("profileValue")
                .withProfile("dev")
                .withConfigSourceOrdinal(300) // higher ordinal
                .build();

        // Original value (lower ordinal)
        ConfigValue originalValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("originalValue")
                .withConfigSourceOrdinal(100) // lower ordinal
                .build();

        ctx.addValue("%dev.my.prop", profileValue);
        ctx.addValue("my.prop", originalValue);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // Since profile value wins, result should be the profile value but with the *normalized* name
        assertEquals("profileValue", result.getValue());
        assertEquals("my.prop", result.getName()); // name should be normalized (no %dev)
        assertEquals("dev", result.getProfile());
    }

    @Test
    public void testGetValueWhenNoProfileValueFallsBackToOriginal() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev"));
        StubContext ctx = new StubContext();

        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("original")
                .build();

        ctx.addValue("my.prop", original);
        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertEquals(original, result);
    }

    @Test
    public void testGetValueWhenNoProfilesFallsBackDirectly() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.emptyList());
        StubContext ctx = new StubContext();

        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("original")
                .build();
        ctx.addValue("my.prop", original);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertEquals(original, result);
    }

    /* ---------------------------------------------------------------------- */
    /* iterateNames tests                                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIterateNamesAppliesActiveNameTransformation() {
        // Profiles: dev, prod (reversed inside interceptor -> ["prod","dev"])
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev", "prod"));
        StubContext ctx = new StubContext();

        // Names the underlying context will provide
        ctx.addValue("simple.prop", ConfigValue.builder().withName("simple.prop").withValue("v1").build());
        ctx.addValue("%dev.specific.prop", ConfigValue.builder().withName("%dev.specific.prop").withValue("v2").build());
        ctx.addValue("%prod.other.prop", ConfigValue.builder().withName("%prod.other.prop").withValue("v3").build());

        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }

        // Expected transformation:
        // "simple.prop" -> unchanged
        // "%dev.specific.prop" -> "specific.prop" (dev is present)
        // "%prod.other.prop"   -> "other.prop"   (prod is present)
        List<String> expected = Arrays.asList("simple.prop", "specific.prop", "other.prop");
        assertEquals(expected, collected);
    }

    /* ---------------------------------------------------------------------- */
    /* getProfiles test (simple accessor)                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetProfilesReturnsReversedList() {
        List<String> input = Arrays.asList("a", "b", "c");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(input);
        List<String> expected = new ArrayList<>(input);
        Collections.reverse(expected);
        assertEquals(expected, interceptor.getProfiles());
    }
}
