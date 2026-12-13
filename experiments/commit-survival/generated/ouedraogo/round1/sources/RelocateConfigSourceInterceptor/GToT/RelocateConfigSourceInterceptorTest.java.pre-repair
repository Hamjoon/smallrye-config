package io.smallrye.config;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Function;

import org.junit.Test;

/**
 * Comprehensive JUnit‑4 test suite for {@link RelocateConfigSourceInterceptor}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Normal behaviour when the mapping is an identity (no relocation).</li>
 *   <li>Relocation to a different name where both the original and the relocated
 *       values exist – the value with the higher source ordinal must win.</li>
 *   <li>Scenarios where one of the two values is {@code null}.</li>
 *   <li>Mapping that returns {@code null} (edge‑case).</li>
 *   <li>Both constructors (Function‑based and Map‑based).</li>
 * </ul>
 *
 * <p>Only public APIs that appear in the supplied source code are used; no
 * mocking or subclassing of library types is performed.  A minimal concrete
 * implementation of {@link ConfigSourceInterceptorContext} is provided inside
 * the test class.
 */
public class RelocateConfigSourceInterceptorTest {

    /**
     * Simple {@link ConfigSourceInterceptorContext} implementation that returns
     * pre‑configured {@link ConfigValue}s from a map.
     */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = values != null ? values : Collections.emptyMap();
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for these tests.
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /**
     * Helper to create a {@link ConfigValue} with the supplied properties.
     */
    private static ConfigValue configValue(String name, String value, int sourceOrdinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    // -----------------------------------------------------------------------
    // 1️⃣  Constructor tests (just sanity – they must not throw)
    // -----------------------------------------------------------------------

    @Test
    public void constructor_withFunction_shouldCreateInstance() {
        Function<String, String> identity = Function.identity();
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(identity);
        assertNotNull(interceptor);
    }

    @Test
    public void constructor_withMap_shouldCreateInstance() {
        Map<String, String> map = new HashMap<>();
        map.put("a", "b");
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(map);
        assertNotNull(interceptor);
    }

    // -----------------------------------------------------------------------
    // 2️⃣  getValue – identity mapping (no relocation)
    // -----------------------------------------------------------------------

    @Test
    public void getValue_identityMapping_returnsOriginalValue() {
        // mapping returns the same name
        RelocateConfigSourceInterceptor interceptor =
                new RelocateConfigSourceInterceptor(Function.identity());

        ConfigValue original = configValue("my.prop", "original", 100);
        SimpleContext context = new SimpleContext(Collections.singletonMap("my.prop", original));

        ConfigValue result = interceptor.getValue(context, "my.prop");
        assertSame("When mapping is identity the returned ConfigValue must be the original one",
                original, result);
    }

    @Test
    public void getValue_identityMapping_nullValue_returnsNull() {
        RelocateConfigSourceInterceptor interceptor =
                new RelocateConfigSourceInterceptor(Function.identity());

        SimpleContext context = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(context, "missing.prop");
        assertNull("When both proceed calls return null the result must be null", result);
    }

    // -----------------------------------------------------------------------
    // 3️⃣  getValue – relocation where both values exist, relocated has higher ordinal
    // -----------------------------------------------------------------------

    @Test
    public void getValue_relocationBothPresent_relocatedHasHigherOrdinal() {
        // mapping: "old.name" -> "new.name"
        Function<String, String> mapper = name -> "new.name";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapper);

        ConfigValue relocated = configValue("new.name", "relocated", 200); // higher ordinal
        ConfigValue original = configValue("old.name", "original", 100);

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("new.name", relocated);
        store.put("old.name", original);
        SimpleContext context = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(context, "old.name");
        assertSame("When relocated value has higher source ordinal it must win", relocated, result);
    }

    // -----------------------------------------------------------------------
    // 4️⃣  getValue – relocation where both values exist, original has higher ordinal
    // -----------------------------------------------------------------------

    @Test
    public void getValue_relocationBothPresent_originalHasHigherOrdinal() {
        Function<String, String> mapper = name -> "new.name";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapper);

        ConfigValue relocated = configValue("new.name", "relocated", 100);
        ConfigValue original = configValue("old.name", "original", 200); // higher ordinal

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("new.name", relocated);
        store.put("old.name", original);
        SimpleContext context = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(context, "old.name");
        assertSame("When original value has higher source ordinal it must win", original, result);
    }

    // -----------------------------------------------------------------------
    // 5️⃣  getValue – relocation where relocated value is null
    // -----------------------------------------------------------------------

    @Test
    public void getValue_relocationOnlyOriginalPresent_returnsOriginal() {
        Function<String, String> mapper = name -> "new.name";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapper);

        ConfigValue original = configValue("old.name", "original", 150);

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("old.name", original);
        // "new.name" deliberately missing → relocatedValue == null
        SimpleContext context = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(context, "old.name");
        assertSame("When relocated value is null the original must be returned", original, result);
    }

    // -----------------------------------------------------------------------
    // 6️⃣  getValue – relocation where original value is null
    // -----------------------------------------------------------------------

    @Test
    public void getValue_relocationOnlyRelocatedPresent_returnsRelocated() {
        Function<String, String> mapper = name -> "new.name";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapper);

        ConfigValue relocated = configValue("new.name", "relocated", 150);

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("new.name", relocated);
        // "old.name" deliberately missing → original == null
        SimpleContext context = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(context, "old.name");
        assertSame("When original value is null the relocated must be returned", relocated, result);
    }

    // -----------------------------------------------------------------------
    // 7️⃣  getValue – mapping function returns null (edge case)
    // -----------------------------------------------------------------------

    @Test
    public void getValue_mappingReturnsNull_behaviourIsDefined() {
        Function<String, String> mapper = name -> null; // maps everything to null
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapper);

        ConfigValue original = configValue("some.prop", "original", 100);

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("some.prop", original);
        SimpleContext context = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(context, "some.prop");
        // relocateValue = context.proceed(null) -> null
        // configValue = context.proceed("some.prop") -> original
        // result should be original
        assertSame("When mapping returns null the original value must be returned", original, result);
    }

    // -----------------------------------------------------------------------
    // 8️⃣  getValue – map‑based constructor works the same as function‑based
    // -----------------------------------------------------------------------

    @Test
    public void getValue_mapConstructor_behaviourMatchesFunctionConstructor() {
        Map<String, String> map = new HashMap<>();
        map.put("old.key", "new.key");
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(map);

        ConfigValue relocated = configValue("new.key", "relocated", 300);
        ConfigValue original = configValue("old.key", "original", 100);

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("new.key", relocated);
        store.put("old.key", original);
        SimpleContext context = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(context, "old.key");
        assertSame("Map‑based interceptor must pick the value with higher ordinal", relocated, result);
    }
}
