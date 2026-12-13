package io.smallrye.config;

import io.smallrye.config.RelocateConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.function.Function;

/**
 * Comprehensive JUnit‑4 tests for {@link RelocateConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 *
 * <p>
 * The tests use a tiny concrete implementation of {@link ConfigSourceInterceptorContext}
 * that records the calls to {@code proceed(String)} and returns {@link ConfigValue}
 * instances supplied via a map.  No mocking of library interfaces is performed,
 * satisfying the constraint “construct real objects … instead of mocking”.
 * </p>
 */
public class RelocateConfigSourceInterceptorTest {

    /** Simple {@link ConfigSourceInterceptorContext} implementation used by the tests. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;
        private final List<String> proceededNames = new ArrayList<>();

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = new HashMap<>(values);
        }

        @Override
        public ConfigValue proceed(String name) {
            proceededNames.add(name);
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used in these tests
            throw new UnsupportedOperationException("restart not supported in test context");
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }

        /** Returns the ordered list of names that {@code proceed} has been called with. */
        List<String> getProceededNames() {
            return Collections.unmodifiableList(proceededNames);
        }
    }

    /** Helper to create a {@link ConfigValue} with the essential fields. */
    private static ConfigValue cv(String name, String value, int ordinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceOrdinal(ordinal)
                .build();
    }

    /** --------------------------------------------------------------------- */
    /** 1. Identity mapping – the interceptor must return the value obtained
     *      from the first (and only) {@code proceed} call. */
    @Test
    public void identityMappingReturnsRelocatedValueOnlyOneProceedCall() {
        Function<String, String> identity = Function.identity();
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(identity);

        ConfigValue expected = cv("my.prop", "value1", 100);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("my.prop", expected));

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        assertSame("Result must be the same instance returned by the context", expected, result);
        assertEquals("Only one call to proceed should have been made",
                Collections.singletonList("my.prop"),
                ctx.getProceededNames());
    }

    /** --------------------------------------------------------------------- */
    /** 2. Relocation where the relocated value has a higher source ordinal.
     *      The interceptor must pick the higher‑ordinal value. */
    @Test
    public void relocationHigherOrdinalPrefersRelocatedValue() {
        Function<String, String> mapper = name -> "relocated." + name;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapper);

        ConfigValue relocated = cv("relocated.prop", "relocatedValue", 300);
        ConfigValue original   = cv("prop", "originalValue", 100);

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("relocated.prop", relocated);
        map.put("prop", original);
        SimpleContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, "prop");

        assertSame("Higher ordinal (relocated) must be chosen", relocated, result);
        assertEquals("Both names must have been proceeded",
                Arrays.asList("relocated.prop", "prop"),
                ctx.getProceededNames());
    }

    /** --------------------------------------------------------------------- */
    /** 3. Relocation where the original name has a higher source ordinal.
     *      The interceptor must return the original (non‑relocated) value. */
    @Test
    public void relocationHigherOrdinalPrefersOriginalValue() {
        Function<String, String> mapper = name -> "alt." + name;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapper);

        ConfigValue relocated = cv("alt.setting", "relocated", 150);
        ConfigValue original   = cv("setting", "original", 400);

        SimpleContext ctx = new SimpleContext(
                new HashMap<String, ConfigValue>() {{
                    put("alt.setting", relocated);
                    put("setting", original);
                }}
        );

        ConfigValue result = interceptor.getValue(ctx, "setting");

        assertSame("Higher ordinal (original) must be chosen", original, result);
        assertEquals("Both names must have been proceeded",
                Arrays.asList("alt.setting", "setting"),
                ctx.getProceededNames());
    }

    /** --------------------------------------------------------------------- */
    /** 4. One side of the comparison is {@code null}. The non‑null value must be returned. */
    @Test
    public void relocationWhenOneSideIsNullReturnsTheOther() {
        Function<String, String> mapper = name -> "missing." + name;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapper);

        ConfigValue original = cv("present", "presentValue", 200);
        SimpleContext ctx = new SimpleContext(
                Collections.singletonMap("present", original)   // no entry for "missing.present"
        );

        ConfigValue result = interceptor.getValue(ctx, "present");

        assertSame("When relocated value is null, original must be returned", original, result);
        assertEquals("Both names must have been proceeded",
                Arrays.asList("missing.present", "present"),
                ctx.getProceededNames());
    }

    /** --------------------------------------------------------------------- */
    /** 5. Both {@code proceed} calls return {@code null}. The method must return {@code null}. */
    @Test
    public void bothValuesNullReturnsNull() {
        Function<String, String> mapper = name -> "unknown." + name;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapper);

        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "any.prop");

        assertNull("When both values are null, result must be null", result);
        assertEquals("Both names must have been proceeded",
                Arrays.asList("unknown.any.prop", "any.prop"),
                ctx.getProceededNames());
    }

    /** --------------------------------------------------------------------- */
    /** 6. Constructor that receives a {@code Map<String,String>} must build a mapping
     *      function that performs the supplied key‑to‑value translation. */
    @Test
    public void constructorWithMapCreatesCorrectMapping() {
        Map<String, String> map = new HashMap<>();
        map.put("srcKey", "dstKey");
        map.put("unchanged", "unchanged"); // identity entry

        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(map);

        ConfigValue dstValue = cv("dstKey", "dstValue", 123);
        ConfigValue unchanged = cv("unchanged", "same", 456);

        SimpleContext ctx = new SimpleContext(
                new HashMap<String, ConfigValue>() {{
                    put("dstKey", dstValue);
                    put("unchanged", unchanged);
                }}
        );

        // 6a – key that is mapped to a different name
        ConfigValue resultMapped = interceptor.getValue(ctx, "srcKey");
        assertSame("Mapped key must resolve to the destination value", dstValue, resultMapped);
        assertEquals(Arrays.asList("dstKey", "srcKey"), ctx.getProceededNames());

        // reset call history for the next assertion
        ctx = new SimpleContext(
                new HashMap<String, ConfigValue>() {{
                    put("unchanged", unchanged);
                }}
        );

        // 6b – key that maps to itself (identity)
        ConfigValue resultIdentity = interceptor.getValue(ctx, "unchanged");
        assertSame("Identity mapping must return the value directly", unchanged, resultIdentity);
        assertEquals(Collections.singletonList("unchanged"), ctx.getProceededNames());
    }

    /** --------------------------------------------------------------------- */
    /** 7. Verify that the interceptor correctly handles a mapping function that
     *      returns the original name for some inputs and a different name for others. */
    @Test
    public void mixedMappingBehaviour() {
        Function<String, String> mapper = name -> {
            if (name.startsWith("old.")) {
                return name.replaceFirst("old\\.", "new.");
            }
            return name; // identity for the rest
        };
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapper);

        ConfigValue newValue = cv("new.setting", "newVal", 300);
        ConfigValue originalValue = cv("setting", "origVal", 200);
        SimpleContext ctx = new SimpleContext(
                new HashMap<String, ConfigValue>() {{
                    put("new.setting", newValue);
                    put("setting", originalValue);
                }}
        );

        // a) name that is relocated
        ConfigValue resultRelocated = interceptor.getValue(ctx, "old.setting");
        assertSame("Relocated name should yield the relocated value", newValue, resultRelocated);
        assertEquals(Arrays.asList("new.setting", "old.setting"), ctx.getProceededNames());

        // b) name that is not relocated (identity)
        ctx = new SimpleContext(
                Collections.singletonMap("setting", originalValue)
        );
        ConfigValue resultIdentity = interceptor.getValue(ctx, "setting");
        assertSame("Identity name should yield its own value", originalValue, resultIdentity);
        assertEquals(Collections.singletonList("setting"), ctx.getProceededNames());
    }
}
