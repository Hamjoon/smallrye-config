package io.smallrye.config;

import io.smallrye.config.AbstractMappingConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;

import java.util.*;
import java.util.function.Function;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link AbstractMappingConfigSourceInterceptor}.
 */
public class AbstractMappingConfigSourceInterceptorTest {

    /**
     * Minimal {@link ConfigSourceInterceptorContext} implementation that only
     * supplies an {@code Iterator<String>} for {@link #iterateNames()}.
     */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Collection<String> names;

        SimpleContext(Collection<String> names) {
            this.names = names;
        }

        @Override
        public ConfigValue proceed(String name) {
            throw new UnsupportedOperationException("Not needed for these tests");
        }

        @Override
        public ConfigValue restart(String name) {
            throw new UnsupportedOperationException("Not needed for these tests");
        }

        @Override
        public Iterator<String> iterateNames() {
            return names.iterator();
        }
    }

    /**
     * Helper method that materialises the {@code Iterator<String>} returned by
     * {@link AbstractMappingConfigSourceInterceptor#iterateNames(ConfigSourceInterceptorContext)}
     * into a {@link Set}.
     */
    private static Set<String> toSet(Iterator<String> iterator) {
        Set<String> set = new HashSet<>();
        iterator.forEachRemaining(set::add);
        return set;
    }

    @Test
    public void iterateNames_withIdentityMapping_returnsOriginalNamesOnly() {
        // Mapping is the identity function (null mapping argument -> identity)
        AbstractMappingConfigSourceInterceptor interceptor =
                new AbstractMappingConfigSourceInterceptor((Function<String, String>) null) {
                    // No need to implement abstract methods for this test – they are never called.
                    @Override
                    public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                        return null;
                    }
                };

        List<String> original = Arrays.asList("alpha", "beta", "gamma");
        ConfigSourceInterceptorContext ctx = new SimpleContext(original);

        Set<String> result = toSet(interceptor.iterateNames(ctx));

        // Expect exactly the original names, no duplicates.
        assertThat(result, containsInAnyOrder("alpha", "beta", "gamma"));
    }

    @Test
    public void iterateNames_withMapConstructor_addsMappedAndOriginalNames() {
        Map<String, String> map = new HashMap<>();
        map.put("a", "x");
        map.put("b", "y");
        // 'c' is intentionally omitted to test fallback to original name.

        AbstractMappingConfigSourceInterceptor interceptor =
                new AbstractMappingConfigSourceInterceptor(map) {
                    @Override
                    public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                        return null;
                    }
                };

        List<String> original = Arrays.asList("a", "b", "c");
        ConfigSourceInterceptorContext ctx = new SimpleContext(original);

        Set<String> result = toSet(interceptor.iterateNames(ctx));

        // 'a' maps to 'x', 'b' maps to 'y', 'c' maps to itself.
        assertThat(result, containsInAnyOrder("a", "x", "b", "y", "c"));
        // Ensure there are no unexpected entries.
        assertEquals(5, result.size());
    }

    @Test
    public void iterateNames_mappingReturnsNull_doesNotAddNullEntry() {
        Function<String, String> mapping = name -> {
            if ("skip".equals(name)) {
                return null; // simulate a mapping that removes the name.
            }
            return name; // identity for all other names.
        };

        AbstractMappingConfigSourceInterceptor interceptor =
                new AbstractMappingConfigSourceInterceptor(mapping) {
                    @Override
                    public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                        return null;
                    }
                };

        List<String> original = Arrays.asList("keep", "skip");
        ConfigSourceInterceptorContext ctx = new SimpleContext(original);

        Set<String> result = toSet(interceptor.iterateNames(ctx));

        // 'keep' should appear once, 'skip' should appear once, no null element.
        assertThat(result, containsInAnyOrder("keep", "skip"));
        assertFalse("Result set must not contain null", result.contains(null));
        assertEquals(2, result.size());
    }

    @Test
    public void iterateNames_withEmptyUnderlyingIterator_returnsEmptySet() {
        AbstractMappingConfigSourceInterceptor interceptor =
                new AbstractMappingConfigSourceInterceptor((Function<String, String>) Function.identity()) {
                    @Override
                    public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                        return null;
                    }
                };

        ConfigSourceInterceptorContext emptyCtx = new SimpleContext(Collections.emptyList());

        Set<String> result = toSet(interceptor.iterateNames(emptyCtx));

        assertTrue("Result should be empty when underlying iterator is empty", result.isEmpty());
    }

    @Test
    public void getMapping_returnsExactMappingFunctionProvided() {
        Function<String, String> custom = s -> "prefix-" + s;
        AbstractMappingConfigSourceInterceptor interceptor =
                new AbstractMappingConfigSourceInterceptor(custom) {
                    @Override
                    public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                        return null;
                    }
                };

        // The protected getter should return the same instance we passed in.
        Function<String, String> retrieved = interceptor.getMapping();
        assertSame("getMapping should return the exact Function instance supplied to the constructor", custom, retrieved);

        // Verify behaviour of the retrieved function.
        assertEquals("prefix-test", retrieved.apply("test"));
    }
}
