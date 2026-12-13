package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.function.Function;

import org.junit.Test;

/**
 * Unit tests for {@link RelocateConfigSourceInterceptor}.
 *
 * The tests cover:
 * <ul>
 *   <li>Identity mapping (no relocation)</li>
 *   <li>Relocation where the relocated value has a higher source ordinal</li>
 *   <li>Relocation where the original value has a higher source ordinal</li>
 *   <li>Cases where one of the looked‑up values is {@code null}</li>
 *   <li>Both values {@code null}</li>
 *   <li>Construction via the {@code Map<String,String>} constructor</li>
 * </ul>
 *
 * A tiny in‑test implementation of {@link ConfigSourceInterceptorContext}
 * is used – it simply looks up values from a supplied {@code Map<String,ConfigValue>}.
 * This keeps the tests free from any external library dependencies while still
 * exercising the real {@code RelocateConfigSourceInterceptor#getValue(...)} logic.
 */
public class RelocateConfigSourceInterceptorTest {

    /** Simple {@link ConfigSourceInterceptorContext} implementation used only for testing. */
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
            // Not needed for the current tests
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.unmodifiableSet(values.keySet()).iterator();
        }
    }

    /** Helper to build a {@link ConfigValue} with the required fields. */
    private static ConfigValue buildConfigValue(String name, String value, int sourceOrdinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    @Test
    public void identityMappingReturnsProceededValue() {
        // Mapping function that returns the name unchanged
        Function<String, String> identity = Function.identity();
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(identity);

        ConfigValue original = buildConfigValue("foo", "bar", 100);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("foo", original));

        ConfigValue result = interceptor.getValue(ctx, "foo");

        // Because the name is unchanged, the interceptor should return the value obtained
        // from the first call (relocated) without any transformation.
        assertSame("Result should be the same instance as the value returned by context.proceed(name)",
                original, result);
    }

    @Test
    public void relocatedValueHasHigherOrdinalIsReturned() {
        // Mapping "original" -> "relocated"
        Function<String, String> mapping = name -> "relocated";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocated = buildConfigValue("relocated", "value1", 200); // higher ordinal
        ConfigValue original   = buildConfigValue("original",   "value2", 100);

        Map<String, ConfigValue> data = new HashMap<>();
        data.put("relocated", relocated);
        data.put("original", original);
        SimpleContext ctx = new SimpleContext(data);

        ConfigValue result = interceptor.getValue(ctx, "original");

        // The higher‑ordinal relocated value should win and be returned unchanged.
        assertSame(relocated, result);
        assertEquals("relocated", result.getName());
        assertEquals("value1", result.getValue());
    }

    @Test
    public void originalValueHasHigherOrdinalIsReturnedWithRelocatedName() {
        // Mapping "original" -> "relocated"
        Function<String, String> mapping = name -> "relocated";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocated = buildConfigValue("relocated", "value1", 100); // lower ordinal
        ConfigValue original   = buildConfigValue("original",   "value2", 300); // higher ordinal

        Map<String, ConfigValue> data = new HashMap<>();
        data.put("relocated", relocated);
        data.put("original", original);
        SimpleContext ctx = new SimpleContext(data);

        ConfigValue result = interceptor.getValue(ctx, "original");

        // The higher‑ordinal original value should win but its name must be changed
        // to the relocated name.
        assertNotSame(original, result);
        assertEquals("relocated", result.getName());
        assertEquals(original.getValue(), result.getValue());
        assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal());
    }

    @Test
    public void relocatedIsNullOriginalIsReturnedWithRelocatedName() {
        // Mapping "original" -> "relocated"
        Function<String, String> mapping = name -> "relocated";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        // No entry for "relocated"
        ConfigValue original = buildConfigValue("original", "value", 150);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("original", original));

        ConfigValue result = interceptor.getValue(ctx, "original");

        // Since the relocated lookup yields null, the interceptor must return the
        // original value with its name rewritten to the mapped name.
        assertNotSame(original, result);
        assertEquals("relocated", result.getName());
        assertEquals(original.getValue(), result.getValue());
    }

    @Test
    public void originalIsNullRelocatedIsReturned() {
        // Mapping "original" -> "relocated"
        Function<String, String> mapping = name -> "relocated";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocated = buildConfigValue("relocated", "relocatedValue", 120);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("relocated", relocated));

        ConfigValue result = interceptor.getValue(ctx, "original");

        // When only the relocated value exists, it should be returned unchanged.
        assertSame(relocated, result);
    }

    @Test
    public void bothValuesNullReturnsNull() {
        Function<String, String> mapping = name -> "relocated";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "anyName");
        assertNull(result);
    }

    @Test
    public void mapConstructorWorksIdenticallyToFunctionConstructor() {
        // Provide a map with the same mapping as the function test above.
        Map<String, String> map = new HashMap<>();
        map.put("original", "relocated");
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(map);

        ConfigValue relocated = buildConfigValue("relocated", "v1", 250);
        ConfigValue original   = buildConfigValue("original",   "v2", 150);

        Map<String, ConfigValue> data = new HashMap<>();
        data.put("relocated", relocated);
        data.put("original", original);
        SimpleContext ctx = new SimpleContext(data);

        ConfigValue result = interceptor.getValue(ctx, "original");

        // The relocated value has the higher ordinal, therefore it should be returned.
        assertSame(relocated, result);
    }

    @Test
    public void mapConstructorNullMappingFallsBackToIdentity() {
        // An empty map means the mapping function will return the same name
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(Collections.emptyMap());

        ConfigValue foo = buildConfigValue("foo", "bar", 77);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("foo", foo));

        ConfigValue result = interceptor.getValue(ctx, "foo");

        // With an empty mapping the interceptor behaves like an identity interceptor.
        assertSame(foo, result);
    }
}
