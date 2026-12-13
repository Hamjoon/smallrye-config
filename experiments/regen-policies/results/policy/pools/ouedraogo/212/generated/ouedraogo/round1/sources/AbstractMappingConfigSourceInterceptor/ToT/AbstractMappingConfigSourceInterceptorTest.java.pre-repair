package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.function.Function;

/**
 * Comprehensive JUnit‑4 test suite for {@link AbstractMappingConfigSourceInterceptor}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Construction with {@code null} {@link Function} (identity mapping)</li>
 *   <li>Construction with a {@link Map} of mappings</li>
 *   <li>Behaviour of {@link #iterateNames(ConfigSourceInterceptorContext)}</li>
 *   <li>Correctness of {@link #getMapping()}</li>
 *   <li>Edge cases such as empty source, no‑op mappings and chained mappings</li>
 * </ul>
 *
 * <p>Only the public API of the library and standard JDK classes are used.
 * No mocking of library interfaces is performed – a lightweight concrete
 * implementation of {@link ConfigSourceInterceptorContext} is provided locally.
 */
public class AbstractMappingConfigSourceInterceptorTest {

    /**
     * Minimal {@link ConfigSourceInterceptorContext} implementation used only for
     * {@code iterateNames}.  All other methods throw {@link UnsupportedOperationException}
     * because they are not needed for the tests.
     */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Iterator<String> nameIterator;

        SimpleContext(Collection<String> names) {
            this.nameIterator = names.iterator();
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
            return nameIterator;
        }
    }

    /**
     * Helper method that consumes an {@link Iterator} into a {@link List}.
     */
    private static List<String> collect(Iterator<String> it) {
        List<String> result = new ArrayList<>();
        while (it.hasNext()) {
            result.add(it.next());
        }
        return result;
    }

    /**
     * Test that the constructor receiving a {@code null} {@link Function}
     * falls back to the identity function.
     */
    @Test
    public void constructor_nullFunction_usesIdentityMapping() {
        // given
        Function<String, String> nullFunction = null;
        AbstractMappingConfigSourceInterceptor interceptor =
                new AbstractMappingConfigSourceInterceptor(nullFunction) {
                    @Override
                    public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                        return null; // not used in this test
                    }
                };

        // when – iterate over a few names
        SimpleContext ctx = new SimpleContext(Arrays.asList("alpha", "beta", "gamma"));
        Iterator<String> it = interceptor.iterateNames(ctx);

        // then – the iterator returns the original names unchanged
        List<String> actual = collect(it);
        assertThat(actual, contains("alpha", "beta", "gamma"));

        // also verify that the mapping function exposed by getMapping() is indeed identity
        Function<String, String> mapping = interceptor.getMapping();
        assertSame(Function.identity(), mapping);
    }

    /**
     * Test that the {@link Map}-based constructor creates a mapping that
     * replaces known keys and leaves unknown keys untouched.
     */
    @Test
    public void constructor_mapMapping_replacesKnownKeysOnly() {
        // given a map with a single entry
        Map<String, String> map = new HashMap<>();
        map.put("foo", "bar");
        AbstractMappingConfigSourceInterceptor interceptor =
                new AbstractMappingConfigSourceInterceptor(map) {
                    @Override
                    public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                        return null;
                    }
                };

        // when iterating over a source that contains a mapped and an unmapped name
        SimpleContext ctx = new SimpleContext(Arrays.asList("foo", "baz"));
        Iterator<String> it = interceptor.iterateNames(ctx);

        // then the iterator yields: original name, then its mapped counterpart, then the unchanged name
        List<String> actual = collect(it);
        assertThat(actual, contains("foo", "bar", "baz"));
    }

    /**
     * Verify that a mapping that does not change the supplied name does not
     * produce an extra element in the iterator.
     */
    @Test
    public void iterateNames_noOpMapping_noExtraElements() {
        // mapping that returns the same value for everything
        Function<String, String> identity = Function.identity();
        AbstractMappingConfigSourceInterceptor interceptor =
                new AbstractMappingConfigSourceInterceptor(identity) {
                    @Override
                    public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                        return null;
                    }
                };

        SimpleContext ctx = new SimpleContext(Arrays.asList("one", "two"));
        List<String> actual = collect(interceptor.iterateNames(ctx));

        // expect exactly the original names, no duplicates
        assertThat(actual, contains("one", "two"));
    }

    /**
     * Ensure that when a name is mapped to a different name, the mapped name
     * is emitted *after* the original name, but the mapping is not applied
     * recursively to the already‑mapped name.
     */
    @Test
    public void iterateNames_chainedMapping_notAppliedRecursively() {
        // Map that defines a chain: a -> b, b -> c
        Map<String, String> map = new HashMap<>();
        map.put("a", "b");
        map.put("b", "c");
        AbstractMappingConfigSourceInterceptor interceptor =
                new AbstractMappingConfigSourceInterceptor(map) {
                    @Override
                    public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                        return null;
                    }
                };

        SimpleContext ctx = new SimpleContext(Collections.singletonList("a"));
        List<String> actual = collect(interceptor.iterateNames(ctx));

        // Expected order: original "a", then its direct mapping "b". The second mapping (b->c) is NOT applied.
        assertThat(actual, contains("a", "b"));
    }

    /**
     * Verify that {@link #getMapping()} returns the exact function that was
     * supplied (or built from the map) and that it behaves as expected.
     */
    @Test
    public void getMapping_returnsSuppliedFunction() {
        // custom function
        Function<String, String> custom = s -> s.toUpperCase();
        AbstractMappingConfigSourceInterceptor interceptor =
                new AbstractMappingConfigSourceInterceptor(custom) {
                    @Override
                    public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                        return null;
                    }
                };

        // The mapping exposed by the interceptor should be the same instance
        assertSame(custom, interceptor.getMapping());

        // Behaviour check
        assertEquals("HELLO", interceptor.getMapping().apply("hello"));
    }

    /**
     * Edge case: an empty source iterator should result in an empty iterator
     * from {@code iterateNames}.
     */
    @Test
    public void iterateNames_emptySource_returnsEmptyIterator() {
        AbstractMappingConfigSourceInterceptor interceptor =
                new AbstractMappingConfigSourceInterceptor(Function.identity()) {
                    @Override
                    public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                        return null;
                    }
                };

        SimpleContext ctx = new SimpleContext(Collections.emptyList());
        Iterator<String> it = interceptor.iterateNames(ctx);
        assertFalse(it.hasNext());
    }

    /**
     * Verify that the {@code hasNext()} contract works correctly when a
     * mapped name is pending (i.e., {@code mappedName != null}).
     */
    @Test
    public void hasNext_respectsPendingMappedName() {
        Map<String, String> map = Collections.singletonMap("x", "y");
        AbstractMappingConfigSourceInterceptor interceptor =
                new AbstractMappingConfigSourceInterceptor(map) {
                    @Override
                    public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                        return null;
                    }
                };

        SimpleContext ctx = new SimpleContext(Collections.singletonList("x"));
        Iterator<String> it = interceptor.iterateNames(ctx);

        // Before any call to next(), hasNext() must be true (original name)
        assertTrue(it.hasNext());

        // After consuming the original name, a mapped name is pending;
        // hasNext() must still be true even though the underlying context iterator is exhausted.
        assertEquals("x", it.next());
        assertTrue(it.hasNext());

        // Consuming the mapped name should now exhaust the iterator.
        assertEquals("y", it.next());
        assertFalse(it.hasNext());
    }
}
