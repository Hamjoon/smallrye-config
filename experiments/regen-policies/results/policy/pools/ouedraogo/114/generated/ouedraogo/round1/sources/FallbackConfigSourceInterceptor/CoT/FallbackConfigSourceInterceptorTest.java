package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Function;

/**
 * Unit tests for {@link FallbackConfigSourceInterceptor}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction via the two public constructors.</li>
 *   <li>Normal behaviour of {@code getValue} for identity mapping.</li>
 *   <li>Behaviour when a fallback name is provided and both original and fallback values exist,
 *       exercising the ordinal‑based comparison.</li>
 *   <li>Scenarios where only one of the values is present or both are {@code null}.</li>
 *   <li>Edge case where the mapping function returns {@code null}.</li>
 * </ul>
 *
 * A minimal in‑test implementation of {@link ConfigSourceInterceptorContext}
 * is used – no mocking frameworks are required, satisfying the constraint
 * to construct real objects only.
 */
public class FallbackConfigSourceInterceptorTest {

    /** Simple mutable context that returns pre‑configured {@link ConfigValue}s. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = new HashMap<>(values);
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // For the purposes of these tests restart behaves like proceed.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Helper to build a {@link ConfigValue} with the given name, value and source ordinal. */
    private static ConfigValue buildConfigValue(String name, String value, int ordinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceName("source-" + name)
                .withConfigSourceOrdinal(ordinal)
                .build();
    }

    /* --------------------------------------------------------------------- */
    /*  Constructor tests                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructorWithFunction() {
        Function<String, String> identity = Function.identity();
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);
        assertNotNull("Interceptor should be created with Function constructor", interceptor);
    }

    @Test
    public void testConstructorWithMap() {
        Map<String, String> map = Collections.singletonMap("key", "mappedKey");
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(map);
        assertNotNull("Interceptor should be created with Map constructor", interceptor);
    }

    /* --------------------------------------------------------------------- */
    /*  getValue – identity mapping (name maps to itself)                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetValue_IdentityMapping_ReturnsOriginal() {
        Function<String, String> identity = Function.identity();
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(identity);

        ConfigValue original = buildConfigValue("my.prop", "original", 100);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("my.prop", original));

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame("When mapping is identity, the original ConfigValue must be returned", original, result);
    }

    /* --------------------------------------------------------------------- */
    /*  getValue – both values present, original has higher ordinal          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetValue_BothPresent_OriginalHigherOrdinal() {
        Function<String, String> mapFn = name -> name + ".fallback";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapFn);

        ConfigValue original = buildConfigValue("prop", "orig", 200); // higher ordinal
        ConfigValue fallback = buildConfigValue("prop.fallback", "fallback", 100);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("prop", original);
        map.put("prop.fallback", fallback);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "prop");
        assertSame("Original ConfigValue with higher ordinal should win", original, result);
    }

    /* --------------------------------------------------------------------- */
    /*  getValue – both values present, fallback has higher ordinal          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetValue_BothPresent_FallbackHigherOrdinal() {
        Function<String, String> mapFn = name -> name + ".fallback";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapFn);

        ConfigValue original = buildConfigValue("prop", "orig", 100); // lower ordinal
        ConfigValue fallback = buildConfigValue("prop.fallback", "fallback", 300);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("prop", original);
        map.put("prop.fallback", fallback);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "prop");
        assertNotNull(result);
        // The returned value must be the fallback value with the original name.
        assertEquals("Name must be rewritten to the original request name", "prop", result.getName());
        assertEquals("Value must come from the higher‑ordinal fallback", "fallback", result.getValue());
        // Ensure the source ordinal is unchanged (still the fallback's ordinal)
        assertEquals(300, result.getConfigSourceOrdinal());
    }

    /* --------------------------------------------------------------------- */
    /*  getValue – only original present (fallback null)                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetValue_OnlyOriginalPresent() {
        Function<String, String> mapFn = name -> "does.not.exist";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapFn);

        ConfigValue original = buildConfigValue("only.original", "value", 150);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("only.original", original));

        ConfigValue result = interceptor.getValue(ctx, "only.original");
        assertSame("When fallback is missing, the original ConfigValue must be returned", original, result);
    }

    /* --------------------------------------------------------------------- */
    /*  getValue – only fallback present (original null)                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetValue_OnlyFallbackPresent() {
        Function<String, String> mapFn = name -> name + ".fallback";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapFn);

        ConfigValue fallback = buildConfigValue("prop.fallback", "fallbackValue", 120);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("prop.fallback", fallback));

        ConfigValue result = interceptor.getValue(ctx, "prop");
        assertNotNull(result);
        assertEquals("Result should be the fallback value with the original name", "prop", result.getName());
        assertEquals("Result value must be taken from fallback", "fallbackValue", result.getValue());
    }

    /* --------------------------------------------------------------------- */
    /*  getValue – both original and fallback are null                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetValue_BothMissing_ReturnsNull() {
        Function<String, String> mapFn = name -> name + ".fallback";
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapFn);

        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "non.existent");
        assertNull("When neither original nor fallback exists, result must be null", result);
    }

    /* --------------------------------------------------------------------- */
    /*  Edge case – mapping function returns null                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetValue_MappingReturnsNull() {
        Function<String, String> mapFn = name -> null; // intentionally returns null
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(mapFn);

        ConfigValue original = buildConfigValue("some.prop", "val", 80);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("some.prop", original));

        ConfigValue result = interceptor.getValue(ctx, "some.prop");
        // Mapping returns null, so fallbackValue = context.proceed(null) == null.
        // The method should therefore return the original value.
        assertSame("When mapping returns null, fallback is null and original should be returned", original, result);
    }
}
