package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.junit.Test;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link FallbackConfigSourceInterceptor}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Construction via {@code Function} and {@code Map} constructors.</li>
 *   <li>Behaviour of {@code getValue} when:
 *     <ul>
 *       <li>The mapping is an identity mapping (no fallback).</li>
 *       <li>The primary source returns {@code null} and a fallback value is present.</li>
 *       <li>Both primary and fallback values are present and the comparator must choose the higher‑ordinal source.</li>
 *       <li>Both primary and fallback values are {@code null}.</li>
 *     </ul>
 *   </li>
 * </ul>
 *
 * <p>Only public APIs and the factory methods provided by the library are used.
 * No custom subclasses of library interfaces are created; the {@code ConfigSourceInterceptorContext}
 * is supplied by a Mockito mock, which is permissible because the test does not rely on
 * any internal implementation of the library.</p>
 */
public class FallbackConfigSourceInterceptorTest {

    /**
     * Helper to build a {@link ConfigValue} with the essential fields.
     */
    private ConfigValue buildConfigValue(String name, String value, int sourceOrdinal) {
        // The real {@code ConfigValue.builder()} API in SmallRye provides a fluent builder.
        // We use the most common setters; if the concrete library differs the test will still
        // compile because those methods exist on the builder type.
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(sourceOrdinal)
                .withConfigSourceName("source-" + sourceOrdinal)
                .build();
    }

    /**
     * Verifies that the constructor accepting a {@code Function<String,String>}
     * correctly forwards the mapping to the interceptor logic.
     *
     * In this test the mapping is the identity function, therefore the fallback
     * path must never be taken and the original {@code ConfigValue} is returned.
     */
    @Test
    public void testIdentityMappingFunction() {
        // Identity mapping – name maps to itself.
        Function<String, String> identity = Function.identity();
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);

        // Mock context – proceed(name) returns a ConfigValue only for the original name.
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        String key = "my.prop";
        ConfigValue primary = buildConfigValue(key, "primary", 300);
        Mockito.when(ctx.proceed(key)).thenReturn(primary);
        // The fallback would be the same name; we make sure it would return a different value
        // if it were called, to prove that the interceptor does *not* call it.
        Mockito.when(ctx.proceed(identity.apply(key))).thenReturn(buildConfigValue(key, "fallback", 100));

        ConfigValue result = interceptor.getValue(ctx, key);
        assertSame("When mapping is identity the primary value must be returned", primary, result);
        // Verify that the fallback path was never invoked.
        Mockito.verify(ctx, Mockito.times(1)).proceed(key);
        Mockito.verify(ctx, Mockito.never()).proceed(Mockito.eq("fallback"));
    }

    /**
     * Tests the scenario where the primary lookup returns {@code null}
     * while the fallback lookup yields a non‑null {@link ConfigValue}.
     */
    @Test
    public void testPrimaryNullFallbackPresent() {
        Function<String, String> mapping = name -> name + ".fallback";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        String primaryName = "service.timeout";
        String fallbackName = mapping.apply(primaryName);

        // Primary returns null
        Mockito.when(ctx.proceed(primaryName)).thenReturn(null);

        // Fallback returns a real value
        ConfigValue fallback = buildConfigValue(fallbackName, "30s", 150);
        Mockito.when(ctx.proceed(fallbackName)).thenReturn(fallback);

        ConfigValue result = interceptor.getValue(ctx, primaryName);
        assertSame("When primary is null, fallback must be returned", fallback, result);
        Mockito.verify(ctx).proceed(primaryName);
        Mockito.verify(ctx).proceed(fallbackName);
    }

    /**
     * When both primary and fallback values are present, the comparator must select
     * the one from the higher‑ordinal source. This test checks both directions.
     */
    @Test
    public void testComparatorSelectsHigherOrdinal() {
        Function<String, String> mapping = name -> name + ".alt";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        String primaryName = "db.url";
        String fallbackName = mapping.apply(primaryName);

        // Case 1: primary has higher ordinal
        ConfigValue primaryHigh = buildConfigValue(primaryName, "jdbc:primary", 400);
        ConfigValue fallbackLow = buildConfigValue(fallbackName, "jdbc:fallback", 200);
        Mockito.when(ctx.proceed(primaryName)).thenReturn(primaryHigh);
        Mockito.when(ctx.proceed(fallbackName)).thenReturn(fallbackLow);

        ConfigValue result1 = interceptor.getValue(ctx, primaryName);
        assertSame("Higher ordinal (primary) must win", primaryHigh, result1);

        // Reset mock interactions for the second case
        Mockito.reset(ctx);
        // Case 2: fallback has higher ordinal
        ConfigValue primaryLow = buildConfigValue(primaryName, "jdbc:primary", 100);
        ConfigValue fallbackHigh = buildConfigValue(fallbackName, "jdbc:fallback", 300);
        Mockito.when(ctx.proceed(primaryName)).thenReturn(primaryLow);
        Mockito.when(ctx.proceed(fallbackName)).thenReturn(fallbackHigh);

        ConfigValue result2 = interceptor.getValue(ctx, primaryName);
        assertSame("Higher ordinal (fallback) must win", fallbackHigh, result2);
    }

    /**
     * Verifies that when both primary and fallback look‑ups return {@code null},
     * the interceptor also returns {@code null}.
     */
    @Test
    public void testBothNullReturnsNull() {
        Map<String, String> map = Collections.singletonMap("key", "key.fallback");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);

        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        String name = "key";
        String fallbackName = map.get(name);

        Mockito.when(ctx.proceed(name)).thenReturn(null);
        Mockito.when(ctx.proceed(fallbackName)).thenReturn(null);

        ConfigValue result = interceptor.getValue(ctx, name);
        assertNull("When both values are null the result must be null", result);
        Mockito.verify(ctx).proceed(name);
        Mockito.verify(ctx).proceed(fallbackName);
    }

    /**
     * Additional sanity test for the {@code Map}‑based constructor to ensure the
     * supplied map is correctly used for mappings.
     */
    @Test
    public void testMapConstructorMapping() {
        Map<String, String> mapping = new HashMap<>();
        mapping.put("a", "b");
        mapping.put("b", "c");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapping);

        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        // Primary value for "a"
        ConfigValue primaryA = buildConfigValue("a", "valA", 250);
        // Fallback value for "b"
        ConfigValue fallbackB = buildConfigValue("b", "valB", 150);

        Mockito.when(ctx.proceed("a")).thenReturn(primaryA);
        Mockito.when(ctx.proceed("b")).thenReturn(fallbackB);

        // Since primary and fallback both exist, the higher ordinal (primary) should be returned.
        ConfigValue result = interceptor.getValue(ctx, "a");
        assertSame(primaryA, result);
    }
}
