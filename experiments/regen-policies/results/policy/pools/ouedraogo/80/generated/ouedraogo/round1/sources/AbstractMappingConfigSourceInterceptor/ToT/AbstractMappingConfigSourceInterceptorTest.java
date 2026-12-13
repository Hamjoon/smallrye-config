package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.function.Function;

/**
 * Comprehensive JUnit‑4 test suite for {@link AbstractMappingConfigSourceInterceptor}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction with a {@code null} {@link Function} (identity mapping).</li>
 *   <li>Construction with a {@link Map} and the resulting mapping behaviour,
 *       including {@code null} values and unmapped keys.</li>
 *   <li>Behaviour of {@link #iterateNames(ConfigSourceInterceptorContext)} for
 *       normal, empty and edge‑case inputs.</li>
 *   <li>Correct exposure of the mapping via {@link #getMapping()}.</li>
 * </ul>
 *
 * No mocking frameworks are used – a simple concrete implementation of
 * {@link ConfigSourceInterceptorContext} is provided for the tests.
 */
public class AbstractMappingConfigSourceInterceptorTest {

    /** Simple concrete {@link ConfigSourceInterceptorContext} for testing purposes. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Iterable<String> names;

        SimpleContext(Iterable<String> names) {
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

    /** Helper to collect iterator contents into a {@link Set}. */
    private static Set<String> toSet(Iterator<String> it) {
        Set<String> set = new HashSet<>();
        while (it.hasNext()) {
            set.add(it.next());
        }
        return set;
    }

    /**
     * Test that a {@code null} {@link Function} supplied to the constructor is
     * replaced by {@link Function#identity()} and that {@link #iterateNames}
     * simply returns the original names (no extra mapping entries are added).
     */
    @Test
    public void testConstructorWithNullFunction_andIterateNamesIdentity() {
        // Arrange
        Function<String, String> nullFunction = null;
        AbstractMappingConfigSourceInterceptor interceptor =
                new AbstractMappingConfigSourceInterceptor(nullFunction) {
                    @Override
                    public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                        return null; // not used in this test
                    }
                };

        // Verify that the mapping function is indeed the identity function
        assertThat(interceptor.getMapping().apply("testKey"), is("testKey"));

        // Prepare a context that yields a known set of names
        List<String> originalNames = Arrays.asList("alpha", "beta", "gamma");
        ConfigSourceInterceptorContext ctx = new SimpleContext(originalNames);

        // Act
        Set<String> result = toSet(interceptor.iterateNames(ctx));

        // Assert – the result must contain exactly the original names, no duplicates
        assertThat(result, containsInAnyOrder("alpha", "beta", "gamma"));
        assertEquals(originalNames.size(), result.size());
    }

    /**
     * Test construction with a {@link Map} mapping and the resulting behaviour of
     * {@link #iterateNames}. The map contains:
     * <ul>
     *   <li>a normal mapping ("key1" → "mapped1")</li>
     *   <li>a key mapped to {@code null} ("key2" → null)</li>
     *   <li>no entry for "key3" (should map to itself)</li>
     * </ul>
     * Expected iterator output:
     * <ul>
     *   <li>"key1" and "mapped1"</li>
     *   <li>"key2" only (null mapping ignored)</li>
     *   <li>"key3"</li>
     * </ul>
     */
    @Test
    public void testConstructorWithMap_andIterateNamesMappingBehaviour() {
        // Arrange
        Map<String, String> map = new HashMap<>();
        map.put("key1", "mapped1");
        map.put("key2", null); // explicit null mapping
        // "key3" is intentionally left out

        AbstractMappingConfigSourceInterceptor interceptor =
                new AbstractMappingConfigSourceInterceptor(map) {
                    @Override
                    public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                        return null; // not used in this test
                    }
                };

        // Verify mapping function works as expected
        assertThat(interceptor.getMapping().apply("key1"), is("mapped1"));
        assertThat(interceptor.getMapping().apply("key2"), nullValue());
        assertThat(interceptor.getMapping().apply("key3"), is("key3"));

        // Context that returns the three keys
        List<String> originalNames = Arrays.asList("key1", "key2", "key3");
        ConfigSourceInterceptorContext ctx = new SimpleContext(originalNames);

        // Act
        Set<String> result = toSet(interceptor.iterateNames(ctx));

        // Assert – expected set contains original names plus the non‑null mapped name
        assertThat(result, containsInAnyOrder(
                "key1", "mapped1", // both original and mapped
                "key2",           // only original, because mapping is null
                "key3"            // only original, identity mapping
        ));
        // Size check: 5 distinct entries
        assertEquals(5, result.size());
    }

    /**
     * Edge‑case test: empty map and empty name iterator.
     * The resulting iterator must also be empty and must not throw.
     */
    @Test
    public void testEmptyMapAndEmptyIterator() {
        // Arrange: empty mapping map
        Map<String, String> emptyMap = Collections.emptyMap();

        AbstractMappingConfigSourceInterceptor interceptor =
                new AbstractMappingConfigSourceInterceptor(emptyMap) {
                    @Override
                    public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                        return null; // not used
                    }
                };

        // Context with no names
        ConfigSourceInterceptorContext ctx = new SimpleContext(Collections.emptyList());

        // Act
        Iterator<String> it = interceptor.iterateNames(ctx);

        // Assert – iterator has no elements
        assertFalse(it.hasNext());
    }
}
