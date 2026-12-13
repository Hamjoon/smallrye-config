package io.smallrye.config;

import io.smallrye.config.RelocateConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Function;

import static org.junit.Assert.*;

public class RelocateConfigSourceInterceptorTest {

    /** Simple concrete implementation of {@link ConfigSourceInterceptorContext}
     *  that returns pre‑configured {@link ConfigValue} instances for {@code proceed(name)}.
     */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;
        private int proceedCalls = 0;

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = values;
        }

        @Override
        public ConfigValue proceed(String name) {
            proceedCalls++;
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // For the purpose of these tests a restart behaves like a proceed.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }

        int getProceedCalls() {
            return proceedCalls;
        }
    }

    /** Helper to build a {@link ConfigValue} with the given name and source ordinal. */
    private static ConfigValue cv(String name, String value, int sourceOrdinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    /** 1️⃣ Test the constructor that receives a {@link Function} and the identity mapping
     *   – the interceptor should return exactly the value obtained from the context
     *   – only a single call to {@code proceed} must be performed. */
    @Test
    public void testIdentityMappingReturnsRelocatedValue() {
        ConfigValue expected = cv("my.key", "value1", 100);
        Map<String, ConfigValue> store = new HashMap<>();
        store.put("my.key", expected);
        SimpleContext ctx = new SimpleContext(store);

        RelocateConfigSourceInterceptor interceptor =
                new RelocateConfigSourceInterceptor(Function.identity());

        ConfigValue result = interceptor.getValue(ctx, "my.key");

        assertSame("Result must be the exact ConfigValue returned by context.proceed", expected, result);
        assertEquals("Only one call to proceed should have been made for identity mapping", 1, ctx.getProceedCalls());
    }

    /** 2️⃣ Test the constructor that receives a {@link Map} of mappings.
     *   – a mapping that changes the key name.
     *   – both relocated and original values are present and the relocated one has the higher
     *     source ordinal, therefore it must win. */
    @Test
    public void testMapConstructorHigherRelocatedOrdinalWins() {
        // mapping: "orig.key" -> "relocated.key"
        Map<String, String> mappings = Collections.singletonMap("orig.key", "relocated.key");
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mappings);

        ConfigValue relocated = cv("relocated.key", "relocatedValue", 200); // higher ordinal
        ConfigValue original   = cv("orig.key", "originalValue", 100);

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("relocated.key", relocated);
        store.put("orig.key", original);
        SimpleContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "orig.key");

        assertSame("Relocated value with higher ordinal should be returned unchanged", relocated, result);
        assertEquals("Proceed should have been called twice (once for map, once for original)", 2, ctx.getProceedCalls());
    }

    /** 3️⃣ When both values exist but the original value has a higher source ordinal,
     *   the interceptor must return the original value **with its name replaced** by the
     *   mapped name. */
    @Test
    public void testMapConstructorHigherOriginalOrdinalWins() {
        Map<String, String> mappings = Collections.singletonMap("orig.key", "relocated.key");
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mappings);

        ConfigValue relocated = cv("relocated.key", "relocatedValue", 100);
        ConfigValue original   = cv("orig.key", "originalValue", 300); // higher ordinal

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("relocated.key", relocated);
        store.put("orig.key", original);
        SimpleContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "orig.key");

        // The returned value must be a new instance (original.withName(map))
        assertNotSame("Result must be a new ConfigValue instance (original.withName)", original, result);
        assertEquals("Name must be the mapped name", "relocated.key", result.getName());
        assertEquals("Value must stay the same as the original's value", "originalValue", result.getValue());
        assertEquals("Source ordinal must stay the same as the original's ordinal", 300, result.getSourceOrdinal());
    }

    /** 4️⃣ Relocated value present, original value absent – the relocated value is returned. */
    @Test
    public void testOnlyRelocatedValuePresent() {
        RelocateConfigSourceInterceptor interceptor =
                new RelocateConfigSourceInterceptor(name -> "new." + name);

        ConfigValue relocated = cv("new.key", "relocatedOnly", 150);
        Map<String, ConfigValue> store = new HashMap<>();
        store.put("new.key", relocated);
        SimpleContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "key");

        assertSame("When only relocated value exists it must be returned", relocated, result);
    }

    /** 5️⃣ Original value present, relocated value absent – the original value must be returned
     *   **with its name replaced** by the mapped name. */
    @Test
    public void testOnlyOriginalValuePresent() {
        RelocateConfigSourceInterceptor interceptor =
                new RelocateConfigSourceInterceptor(name -> "new." + name);

        ConfigValue original = cv("key", "originalOnly", 180);
        Map<String, ConfigValue> store = new HashMap<>();
        store.put("key", original);
        SimpleContext ctx = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(ctx, "key");

        assertNotSame("Result must be a new ConfigValue instance (original.withName)", original, result);
        assertEquals("Name must be the mapped name", "new.key", result.getName());
        assertEquals("Value must be unchanged", "originalOnly", result.getValue());
        assertEquals("Source ordinal must be unchanged", 180, result.getSourceOrdinal());
    }

    /** 6️⃣ Neither the relocated nor the original value exist – the method must return {@code null}. */
    @Test
    public void testBothValuesMissingReturnsNull() {
        RelocateConfigSourceInterceptor interceptor =
                new RelocateConfigSourceInterceptor(name -> "does.not.exist." + name);
        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "missing.key");

        assertNull("When neither value is found the result must be null", result);
    }
}
