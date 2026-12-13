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

    /** Simple in‑memory implementation of {@link ConfigSourceInterceptorContext}. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;
        private final StringBuilder callLog = new StringBuilder();

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = values != null ? values : Collections.emptyMap();
        }

        @Override
        public ConfigValue proceed(String name) {
            callLog.append("proceed(").append(name).append(");");
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // not used in the tests
            throw new UnsupportedOperationException("restart not needed for this test");
        }

        @Override
        public Iterator<String> iterateNames() {
            // not used in the tests
            throw new UnsupportedOperationException("iterateNames not needed for this test");
        }

        /** Returns a textual log of the calls made to this context – useful for assertions. */
        String getCallLog() {
            return callLog.toString();
        }
    }

    /** Helper to build a ConfigValue with the supplied name and source ordinal. */
    private static ConfigValue buildValue(String name, String value, int ordinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(ordinal)
                .withConfigSourceName("source-" + ordinal)
                .build();
    }

    /** --------------------------------------------------------------------- *
     *  PUBLIC CONSTRUCTORS                                                   *
     *  --------------------------------------------------------------------- */

    @Test
    public void constructor_withFunction_shouldStoreMapping() {
        Function<String, String> mapping = s -> "mapped-" + s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        // the mapping is protected – expose it via a subclass that delegates to the protected method
        class Exposer extends RelocateConfigSourceInterceptor {
            Exposer(Function<String, String> m) { super(m); }
            String apply(String name) { return getMapping().apply(name); }
        }

        Exposer exposer = new Exposer(mapping);
        assertEquals("mapped-test", exposer.apply("test"));
    }

    @Test
    public void constructor_withMap_shouldCreateEquivalentFunction() {
        Map<String, String> map = new HashMap<>();
        map.put("a", "alpha");
        map.put("b", "beta");

        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(map);

        class Exposer extends RelocateConfigSourceInterceptor {
            Exposer(Map<String, String> m) { super(m); }
            String apply(String name) { return getMapping().apply(name); }
        }

        Exposer exposer = new Exposer(map);
        assertEquals("alpha", exposer.apply("a"));
        assertEquals("beta", exposer.apply("b"));
        // unmapped key → identity
        assertEquals("c", exposer.apply("c"));
    }

    /** --------------------------------------------------------------------- *
     *  getValue – identity mapping (no relocation)                           *
     *  --------------------------------------------------------------------- */

    @Test
    public void getValue_identityMapping_returnsOriginalValue() {
        // identity mapping – the name is unchanged
        Function<String, String> identity = Function.identity();
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(identity);

        ConfigValue original = buildValue("my.prop", "original", 100);
        SimpleContext context = new SimpleContext(Collections.singletonMap("my.prop", original));

        ConfigValue result = interceptor.getValue(context, "my.prop");

        // because name == map, the method returns the value obtained from the first proceed call
        assertSame(original, result);
        // only one call to proceed should have been made
        assertEquals("proceed(my.prop);", context.getCallLog());
    }

    /** --------------------------------------------------------------------- *
     *  getValue – relocation where relocated value has higher ordinal        *
     *  --------------------------------------------------------------------- */

    @Test
    public void getValue_relocation_relocateHigherOrdinal_returnsRelocatedValue() {
        Function<String, String> mapping = s -> "old." + s; // e.g. "my.prop" → "old.my.prop"
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocated = buildValue("old.my.prop", "relocated", 200); // higher ordinal
        ConfigValue original  = buildValue("my.prop",    "original", 100);

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("old.my.prop", relocated);
        store.put("my.prop", original);
        SimpleContext context = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(context, "my.prop");

        // relocated has higher ordinal → should be returned unchanged
        assertSame(relocated, result);
        // two proceed calls: first with mapped name, second with original name
        assertEquals("proceed(old.my.prop);proceed(my.prop);", context.getCallLog());
    }

    /** --------------------------------------------------------------------- *
     *  getValue – relocation where original value has higher ordinal          *
     *  --------------------------------------------------------------------- */

    @Test
    public void getValue_relocation_originalHigherOrdinal_returnsOriginalWithMappedName() {
        Function<String, String> mapping = s -> "old." + s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocated = buildValue("old.my.prop", "relocated", 100); // lower ordinal
        ConfigValue original  = buildValue("my.prop",    "original", 200); // higher ordinal

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("old.my.prop", relocated);
        store.put("my.prop", original);
        SimpleContext context = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(context, "my.prop");

        // original wins, but its name must be changed to the mapped name
        assertEquals("old.my.prop", result.getName());
        assertEquals("original", result.getValue());
        // two proceed calls should have occurred
        assertEquals("proceed(old.my.prop);proceed(my.prop);", context.getCallLog());
    }

    /** --------------------------------------------------------------------- *
     *  getValue – relocation where only the relocated value exists            *
     *  --------------------------------------------------------------------- */

    @Test
    public void getValue_relocation_onlyRelocatedExists_returnsRelocatedValue() {
        Function<String, String> mapping = s -> "old." + s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue relocated = buildValue("old.my.prop", "onlyRelocated", 150);

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("old.my.prop", relocated);
        // note: no entry for "my.prop"
        SimpleContext context = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(context, "my.prop");

        assertSame(relocated, result);
        assertEquals("proceed(old.my.prop);proceed(my.prop);", context.getCallLog());
    }

    /** --------------------------------------------------------------------- *
     *  getValue – relocation where only the original value exists            *
     *  --------------------------------------------------------------------- */

    @Test
    public void getValue_relocation_onlyOriginalExists_returnsOriginalWithMappedName() {
        Function<String, String> mapping = s -> "old." + s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue original = buildValue("my.prop", "onlyOriginal", 150);

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("my.prop", original);
        // note: no entry for "old.my.prop"
        SimpleContext context = new SimpleContext(store);

        ConfigValue result = interceptor.getValue(context, "my.prop");

        // original is returned, but name must be changed to the mapped name
        assertEquals("old.my.prop", result.getName());
        assertEquals("onlyOriginal", result.getValue());
        assertEquals("proceed(old.my.prop);proceed(my.prop);", context.getCallLog());
    }

    /** --------------------------------------------------------------------- *
     *  getValue – both values missing → null                                 *
     *  --------------------------------------------------------------------- */

    @Test
    public void getValue_relocation_bothMissing_returnsNull() {
        Function<String, String> mapping = s -> "old." + s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        SimpleContext context = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(context, "my.prop");

        assertNull(result);
        assertEquals("proceed(old.my.prop);proceed(my.prop);", context.getCallLog());
    }

    /** --------------------------------------------------------------------- *
     *  getValue – mapping function returns the same name (explicit test)   *
     *  --------------------------------------------------------------------- */

    @Test
    public void getValue_explicitSameNameMapping_behavesAsIdentity() {
        // mapping that returns the original name for a specific key, otherwise changes it
        Function<String, String> mapping = s -> "my.prop".equals(s) ? s : "other." + s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapping);

        ConfigValue value = buildValue("my.prop", "value", 100);
        SimpleContext context = new SimpleContext(Collections.singletonMap("my.prop", value));

        ConfigValue result = interceptor.getValue(context, "my.prop");

        // because the mapping returned the same name, the interceptor returns the value directly
        assertSame(value, result);
        assertEquals("proceed(my.prop);", context.getCallLog());
    }
}
