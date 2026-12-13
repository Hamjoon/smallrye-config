package io.smallrye.config;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Iterator;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class AbstractMappingConfigSourceInterceptor_getMapping_Test {

    private AbstractMappingConfigSourceInterceptor interceptor;

    /**
     * The mapping function used to translate a configuration name.
     * It is never {@code null}; when no mapping is supplied an identity
     * function is used.
     */
    private final Function<String, String> mapping;

    /**
     * Concrete subclass used only for testing the protected {@code getMapping()} method.
     * The abstract methods are given dummy implementations because they are irrelevant
     * for the tests of {@code getMapping()}.
     */
    private static class TestInterceptor extends AbstractMappingConfigSourceInterceptor {

        TestInterceptor(Function<String, String> mapping) {
            super(mapping);
        }

        TestInterceptor(Map<String, String> map) {
            super(map);
        }

        // Dummy implementation – not used in these tests
        @Override
        public Iterator<String> iterateNames(ConfigSourceInterceptorContext context) {
            return Collections.emptyIterator();
        }

        // Dummy implementation – not used in these tests
        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the reference to avoid accidental reuse between tests.
        interceptor = null;
    }

    /**
     * Returns the mapping function that was supplied (or the identity function
     * when none was supplied).  Sub‑classes use this to translate configuration
     * names.
     *
     * @return a non‑null mapping function
     */
    protected Function<String, String> getMapping() {
        return mapping;
    }

    @Test
    void getMapping_returnsIdentityWhenNullProvided() {
        // Arrange: construct the interceptor with a null mapping
        interceptor = new TestInterceptor((Function<String, String>) null);
        // Act: retrieve the mapping function
        Function<String, String> fn = interceptor.getMapping();
        // Assert: the function should behave as the identity function
        assertNotNull(fn, "Mapping function should never be null");
        assertEquals("someKey", fn.apply("someKey"), "When null is supplied the mapping should return the original name");
    }

    @Test
    void getMapping_returnsSuppliedFunction() {
        // Arrange: a custom mapping that prefixes every key with "prefixed."
        Function<String, String> custom = name -> "prefixed." + name;
        interceptor = new TestInterceptor(custom);
        // Act
        Function<String, String> fn = interceptor.getMapping();
        // Assert
        assertSame(custom, fn, "The mapping function returned must be the same instance passed to the constructor");
        assertEquals("prefixed.test", fn.apply("test"));
    }

    @Test
    void getMapping_fromMapConstructor_behavesAsExpected() {
        // Arrange: a map with a single explicit mapping
        Map<String, String> map = new HashMap<>();
        map.put("original", "mapped");
        // uses the Map‑based constructor
        interceptor = new TestInterceptor(map);
        // Act
        Function<String, String> fn = interceptor.getMapping();
        // Assert
        assertEquals("mapped", fn.apply("original"), "The function should return the value from the supplied map");
        assertEquals("unmapped", fn.apply("unmapped"), "If the key is not present, the function should return the original name");
    }

    /**
     * Verify that the map‑based mapping function is immune to subsequent
     * modifications of the original map (i.e., the function captures a snapshot).
     */
    @Test
    void getMapping_mapConstructor_isImmutableAfterConstruction() {
        // Arrange
        Map<String, String> mutableMap = new HashMap<>();
        mutableMap.put("key1", "value1");
        interceptor = new TestInterceptor(mutableMap);
        // Act & Assert – before mutation
        Function<String, String> fn = interceptor.getMapping();
        assertEquals("value1", fn.apply("key1"));
        assertEquals("key2", fn.apply("key2"));
        // Mutate the original map after the interceptor has been created
        mutableMap.put("key1", "newValue");
        mutableMap.put("key2", "value2");
        // The mapping function should still reflect the original snapshot
        assertEquals("value1", fn.apply("key1"), "Mapping function should not be affected by later changes to the source map");
        assertEquals("key2", fn.apply("key2"), "Mapping function should still return the original name for unknown keys");
    }

    /**
     * Returns an iterator over the configuration names that this interceptor
     * can produce.  The default implementation is not relevant for the mapping
     * tests, so subclasses provide a concrete implementation.
     *
     * @param context the interceptor context
     * @return an iterator of configuration names
     */
//     @Override
//     public abstract java.util.Iterator<String> iterateNames(ConfigSourceInterceptorContext context);

    /**
     * Retrieves the {@link ConfigValue} for a given name after applying the
     * mapping.  The default implementation is not relevant for the mapping
     * tests, so subclasses provide a concrete implementation.
     *
     * @param context the interceptor context
     * @param name    the original configuration name
     * @return the mapped {@link ConfigValue} or {@code null}
     */
//     @Override
//     public abstract ConfigValue getValue(ConfigSourceInterceptorContext context, String name);
}