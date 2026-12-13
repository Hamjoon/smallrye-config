package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Iterator;
import java.util.function.Function;

/**
 * Unit tests for {@link RelocateConfigSourceInterceptor}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction using a {@code Function} and a {@code Map}</li>
 *   <li>Normal behaviour of {@code getValue}</li>
 *   <li>All edge‑cases regarding null values and ordinal comparison</li>
 *   <li>Exception scenario when the mapping function returns {@code null}</li>
 * </ul>
 */
public class RelocateConfigSourceInterceptorTest {

    /* ----------------------------------------------------------------------
     * Helper implementation of ConfigSourceInterceptorContext used in the tests.
     * ---------------------------------------------------------------------- */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> store;

        SimpleContext(Map<String, ConfigValue> store) {
            this.store = store;
        }

        @Override
        public ConfigValue proceed(String name) {
            // Simulate the real behaviour – return the value associated with the name,
            // possibly null if the name is unknown.
            return store.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            throw new UnsupportedOperationException("restart not needed for these tests");
        }

        @Override
        public Iterator<String> iterateNames() {
            return store.keySet().iterator();
        }
    }

    /* ----------------------------------------------------------------------
     * 1. Public constructors
     * ---------------------------------------------------------------------- */

    @Test
    public void constructorWithFunction_shouldCreateInstance() {
        Function<String, String> identity = Function.identity();
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(identity);
        assertNotNull(interceptor);
    }

    @Test
    public void constructorWithMap_shouldCreateInstance() {
        Map<String, String> map = new HashMap<>();
        map.put("old", "new");
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(map);
        assertNotNull(interceptor);
    }

    /* ----------------------------------------------------------------------
     * 2. getValue – basic scenarios
     * ---------------------------------------------------------------------- */

    @Test
    public void getValue_whenMappingReturnsSameName_shouldReturnRelocatedValue() {
        // mapping is identity – no relocation
        RelocateConfigSourceInterceptor interceptor =
                new RelocateConfigSourceInterceptor(Function.identity());

        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("original")
                .withConfigSourceName("sourceA")
                .withConfigSourceOrdinal(100)
                .build();

        Map<String, ConfigValue> values = new HashMap<>();
        values.put("my.prop", original);
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame("When name is not relocated the interceptor must return the value from the relocated lookup",
                original, result);
    }

    @Test
    public void getValue_whenMappingChangesName_andRelocatedHasHigherOrdinal_shouldReturnRelocated() {
        Function<String, String> mapper = name -> "relocated." + name;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapper);

        ConfigValue relocated = ConfigValue.builder()
                .withName("relocated.my.prop")
                .withValue("relocated")
                .withConfigSourceName("highOrdinal")
                .withConfigSourceOrdinal(200)   // higher ordinal
                .build();

        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("original")
                .withConfigSourceName("lowOrdinal")
                .withConfigSourceOrdinal(100)
                .build();

        Map<String, ConfigValue> values = new HashMap<>();
        values.put("relocated.my.prop", relocated);
        values.put("my.prop", original);
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame("Higher ordinal (relocated) should win", relocated, result);
    }

    @Test
    public void getValue_whenMappingChangesName_andOriginalHasHigherOrdinal_shouldReturnOriginal() {
        Function<String, String> mapper = name -> "relocated." + name;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapper);

        ConfigValue relocated = ConfigValue.builder()
                .withName("relocated.my.prop")
                .withValue("relocated")
                .withConfigSourceName("lowOrdinal")
                .withConfigSourceOrdinal(100)   // lower ordinal
                .build();

        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("original")
                .withConfigSourceName("highOrdinal")
                .withConfigSourceOrdinal(300)
                .build();

        Map<String, ConfigValue> values = new HashMap<>();
        values.put("relocated.my.prop", relocated);
        values.put("my.prop", original);
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame("Higher ordinal (original) should win", original, result);
    }

    @Test
    public void getValue_whenRelocatedIsNull_andOriginalExists_shouldReturnOriginal() {
        Function<String, String> mapper = name -> "does.not.exist";
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapper);

        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("original")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(150)
                .build();

        Map<String, ConfigValue> values = new HashMap<>();
        values.put("my.prop", original);
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame("When relocated value is null, original must be returned", original, result);
    }

    @Test
    public void getValue_whenOriginalIsNull_andRelocatedExists_shouldReturnRelocated() {
        Function<String, String> mapper = name -> "relocated." + name;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapper);

        ConfigValue relocated = ConfigValue.builder()
                .withName("relocated.my.prop")
                .withValue("relocated")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(150)
                .build();

        Map<String, ConfigValue> values = new HashMap<>();
        values.put("relocated.my.prop", relocated);
        SimpleContext ctx = new SimpleContext(values);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame("When original value is null, relocated must be returned", relocated, result);
    }

    @Test
    public void getValue_whenBothValuesAreNull_shouldReturnNull() {
        Function<String, String> mapper = name -> "unknown." + name;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapper);

        SimpleContext ctx = new SimpleContext(new HashMap<>());

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertNull("Both look‑ups returning null must result in null", result);
    }

    /* ----------------------------------------------------------------------
     * 3. Edge case – mapping function returns null
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void getValue_whenMappingReturnsNull_shouldThrowNPE() {
        Function<String, String> mapper = name -> null; // illegal mapping
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(mapper);

        // Context that deliberately throws NPE when proceed receives a null name
        ConfigSourceInterceptorContext ctx = new ConfigSourceInterceptorContext() {
            @Override
            public ConfigValue proceed(String name) {
                if (name == null) {
                    throw new NullPointerException("name is null");
                }
                return null;
            }

            @Override
            public ConfigValue restart(String name) {
                throw new UnsupportedOperationException();
            }

            @Override
            public Iterator<String> iterateNames() {
                return null;
            }
        };

        interceptor.getValue(ctx, "any.name");
        // NPE is expected – test passes
    }

    /* ----------------------------------------------------------------------
     * 4. Public method list (extracted for documentation)
     * ---------------------------------------------------------------------- */
    // The following comment documents the public API extracted from the class.
    //
    // public RelocateConfigSourceInterceptor(Function<String,String> mapping)
    // public RelocateConfigSourceInterceptor(Map<String,String> mappings)
    // public ConfigValue getValue(ConfigSourceInterceptorContext context, String name)

}
