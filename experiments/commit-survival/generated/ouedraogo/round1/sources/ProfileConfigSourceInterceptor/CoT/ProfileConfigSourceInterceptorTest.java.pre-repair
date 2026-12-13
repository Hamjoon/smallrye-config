package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.junit.Before;
import org.mockito.Mockito;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ProfileConfigSourceInterceptorTest {

    // -------------------------------------------------------------------------
    //  Public methods extracted from ProfileConfigSourceInterceptor
    // -------------------------------------------------------------------------
    // 1) ProfileConfigSourceInterceptor(String profile)
    // 2) ProfileConfigSourceInterceptor(List<String> profiles)
    // 3) ConfigValue getValue(ConfigSourceInterceptorContext context, String name)
    // 4) ConfigValue getProfileValue(ConfigSourceInterceptorContext context, String normalizeName)
    // 5) Iterator<String> iterateNames(ConfigSourceInterceptorContext context)
    // 6) String[] getProfiles()
    // 7) static String activeName(String name, String[] profiles)
    // 8) static List<String> convertProfile(String profile)

    // -------------------------------------------------------------------------
    //  Basic constructor / utility tests
    // -------------------------------------------------------------------------

    @Test
    public void testConstructorWithNullStringCreatesEmptyProfiles() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor((String) null);
        assertNotNull(interceptor.getProfiles());
        assertEquals(0, interceptor.getProfiles().length);
    }

    @Test
    public void testConstructorWithCommaSeparatedStringCreatesProfilesInReverseOrder() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev,prod");
        // convertProfile returns ["dev","prod"]; constructor reverses them → ["prod","dev"]
        assertArrayEquals(new String[] { "prod", "dev" }, interceptor.getProfiles());
    }

    @Test
    public void testConvertProfileTrimsAndSplits() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("  dev , prod ,  test ");
        assertThat(result, contains("dev", "prod", "test"));
    }

    @Test
    public void testConvertProfileEmptyStringReturnsEmptyList() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("");
        assertTrue(result.isEmpty());
    }

    // -------------------------------------------------------------------------
    //  activeName tests – edge cases and multiple‑profile handling
    // -------------------------------------------------------------------------

    @Test
    public void testActiveNameWithoutPercentIsReturnedUnchanged() {
        String[] profiles = { "dev", "prod" };
        assertEquals("my.prop", ProfileConfigSourceInterceptor.activeName("my.prop", profiles));
    }

    @Test
    public void testActiveNameSingleProfileMatchIsStripped() {
        String[] profiles = { "dev", "prod" };
        assertEquals("my.prop", ProfileConfigSourceInterceptor.activeName("%dev.my.prop", profiles));
    }

    @Test
    public void testActiveNameSingleProfileNoMatchIsReturnedUnchanged() {
        String[] profiles = { "dev", "prod" };
        assertEquals("%other.my.prop", ProfileConfigSourceInterceptor.activeName("%other.my.prop", profiles));
    }

    @Test
    public void testActiveNameMultipleProfilesMatchFirstProfile() {
        // profiles order is the order supplied to the interceptor (already reversed)
        String[] profiles = { "prod", "dev" };
        // Name contains both prod and dev, but the algorithm stops at the first matching profile
        assertEquals("my.prop", ProfileConfigSourceInterceptor.activeName("%dev,prod.my.prop", profiles));
    }

    @Test
    public void testActiveNameMultipleProfilesMatchSecondProfile() {
        String[] profiles = { "prod", "dev" };
        // The first token (dev) does not match any profile, second token (prod) does.
        assertEquals("my.prop", ProfileConfigSourceInterceptor.activeName("%dev,prod.my.prop", profiles));
    }

    @Test
    public void testActiveNameMultipleProfilesNoMatchReturnsOriginal() {
        String[] profiles = { "dev", "prod" };
        assertEquals("%other,another.my.prop", ProfileConfigSourceInterceptor.activeName("%other,another.my.prop", profiles));
    }

    // -------------------------------------------------------------------------
    //  getProfileValue tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetProfileValueReturnsFirstMatchingProfileValueWithProfileSet() {
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue devValue = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withValue("devValue")
                .withConfigSourceOrdinal(100)
                .build();

        // first call for %dev.my.prop returns a value, second call for %prod.my.prop returns null
        Mockito.when(ctx.proceed("%dev.my.prop")).thenReturn(devValue);
        Mockito.when(ctx.proceed("%prod.my.prop")).thenReturn(null);

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev", "prod"));
        ConfigValue result = interceptor.getProfileValue(ctx, "my.prop");

        assertNotNull(result);
        assertEquals("dev", result.getProfile());
        assertEquals("devValue", result.getValue());
    }

    @Test
    public void testGetProfileValueReturnsNullWhenNoProfileMatches() {
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        Mockito.when(ctx.proceed(Mockito.anyString())).thenReturn(null);

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev"));
        ConfigValue result = interceptor.getProfileValue(ctx, "my.prop");
        assertNull(result);
    }

    // -------------------------------------------------------------------------
    //  getValue tests – covering priority comparison logic
    // -------------------------------------------------------------------------

    @Test
    public void testGetValueReturnsOriginalWhenOriginalHasHigherPriority() {
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Profile value (lower ordinal)
        ConfigValue profileValue = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withValue("profile")
                .withConfigSourceOrdinal(100)
                .build();

        // Original value (higher ordinal)
        ConfigValue originalValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("original")
                .withConfigSourceOrdinal(200)
                .build();

        // Mock the two look‑ups performed by getValue()
        Mockito.when(ctx.proceed("%dev.my.prop")).thenReturn(profileValue);
        Mockito.when(ctx.proceed("my.prop")).thenReturn(originalValue);

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.singletonList("dev"));
        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        // Original has higher priority → should be returned unchanged
        assertSame(originalValue, result);
    }

    @Test
    public void testGetValueReturnsProfileWhenProfileHasHigherPriority() {
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Profile value (higher ordinal)
        ConfigValue profileValue = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withValue("profile")
                .withConfigSourceOrdinal(300)
                .build();

        // Original value (lower ordinal)
        ConfigValue originalValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("original")
                .withConfigSourceOrdinal(100)
                .build();

        // Mock the two look‑ups performed by getValue()
        Mockito.when(ctx.proceed("%dev.my.prop")).thenReturn(profileValue);
        Mockito.when(ctx.proceed("my.prop")).thenReturn(originalValue);

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.singletonList("dev"));
        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        // Profile wins → name should be normalized (no %dev.) and profile retained
        assertEquals("my.prop", result.getName());
        assertEquals("profile", result.getValue());
        assertEquals("dev", result.getProfile());
    }

    @Test
    public void testGetValueFallsBackToProceedWhenNoProfilesConfigured() {
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue value = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withConfigSourceOrdinal(100)
                .build();

        Mockito.when(ctx.proceed("my.prop")).thenReturn(value);

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.emptyList());
        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        assertSame(value, result);
    }

    @Test
    public void testGetValueWhenProfileValueIsNullFallsBackToOriginal() {
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("orig")
                .withConfigSourceOrdinal(100)
                .build();

        // No profile value found
        Mockito.when(ctx.proceed("%dev.my.prop")).thenReturn(null);
        Mockito.when(ctx.proceed("my.prop")).thenReturn(original);

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.singletonList("dev"));
        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        assertSame(original, result);
    }

    // -------------------------------------------------------------------------
    //  iterateNames tests
    // -------------------------------------------------------------------------

    @Test
    public void testIterateNamesTransformsNamesAccordingToActiveName() {
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        List<String> originalNames = Arrays.asList("%dev.foo", "bar", "%prod.baz");
        Mockito.when(ctx.iterateNames()).thenReturn(originalNames.iterator());

        // Profiles order: prod, dev (reversed from constructor list)
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev", "prod"));

        Iterator<String> resultIter = interceptor.iterateNames(ctx);
        Set<String> resultSet = new HashSet<>();
        resultIter.forEachRemaining(resultSet::add);

        // Expected transformation:
        // "%dev.foo"  → "foo"   (dev is present)
        // "bar"       → "bar"   (no prefix)
        // "%prod.baz" → "baz"   (prod is present)
        assertThat(resultSet, containsInAnyOrder("foo", "bar", "baz"));
    }

    // -------------------------------------------------------------------------
    //  Edge‑case tests for activeName (empty string, leading % but no dot)
    // -------------------------------------------------------------------------

    @Test
    public void testActiveNameEmptyStringReturnsEmpty() {
        String[] profiles = { "dev" };
        assertEquals("", ProfileConfigSourceInterceptor.activeName("", profiles));
    }

    @Test
    public void testActiveNamePercentWithoutDotIsReturnedUnchanged() {
        String[] profiles = { "dev" };
        assertEquals("%dev", ProfileConfigSourceInterceptor.activeName("%dev", profiles));
    }
}
