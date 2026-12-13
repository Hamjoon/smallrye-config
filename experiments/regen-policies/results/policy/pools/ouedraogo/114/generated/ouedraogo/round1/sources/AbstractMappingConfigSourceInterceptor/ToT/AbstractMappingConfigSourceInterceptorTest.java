package io.smallrye.config;

import io.smallrye.config.AbstractMappingConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.util.*;
import java.util.function.Function;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link AbstractMappingConfigSourceInterceptor}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction with a {@code null} {@link Function} (identity mapping).</li>
 *   <li>Construction with a {@link Map} and the resulting mapping behaviour.</li>
 *   <li>The iterator returned by {@link #iterateNames(ConfigSourceInterceptorContext)}
 *       – especially the handling of a pending mapped name, {@code hasNext()} and {@code next()}.</li>
 *   <li>The {@link #getMapping()} accessor.</li>
 * </ul>
 *
 * No external mocking framework is used; a minimal concrete implementation of
 * {@link ConfigSourceInterceptorContext} is provided inside the test class.
 */
public class AbstractMappingConfigSourceInterceptorTest {

    /** Simple {@link ConfigSourceInterceptorContext} implementation used by the tests. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final List<String> names;

        SimpleContext(List<String> names) {
            this.names = new ArrayList<>(names);
        }

        @Override
        public ConfigValue proceed(String name) {
            // Not used in these tests.
            return null;
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used in these tests.
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return names.iterator();
        }
    }

    /**
     * Helper method to create a concrete instance of the abstract class.
     * The anonymous subclass does not add any behaviour – we only need an
     * instantiable object.
     */
    private AbstractMappingConfigSourceInterceptor createInterceptor(Function<String, String> fn) {
        return new AbstractMappingConfigSourceInterceptor(fn) {
            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                // Not required for iterator tests.
                return null;
            }
        };
    }

    /** --------------------------------------------------------------------- *
     *  Test 1 – construction with a {@code null} mapping function.
     *  The interceptor must fall back to {@link Function#identity()}.
     *  --------------------------------------------------------------------- */
    @Test
    public void testNullFunctionFallsBackToIdentity() {
        AbstractMappingConfigSourceInterceptor interceptor = createInterceptor(null);
        // The stored mapping must be the identity function.
        Function<String, String> mapping = interceptor.getMapping();
        assertNotNull("Mapping function must not be null", mapping);
        assertEquals("Identity mapping should return the same value",
                "anyKey", mapping.apply("anyKey"));
    }

    /** --------------------------------------------------------------------- *
     *  Test 2 – construction with a {@link Map} and iteration behaviour.
     *  The map supplies a custom mapping for a subset of names.
     *  --------------------------------------------------------------------- */
    @Test
    public void testMapConstructorAndIterateNames() {
        Map<String, String> map = new HashMap<>();
        map.put("foo", "bar");   // foo is renamed to bar
        map.put("hello", "world"); // hello -> world

        AbstractMappingConfigSourceInterceptor interceptor = createInterceptor(map);

        // Context returns three names, two of which are remapped.
        List<String> originalNames = Arrays.asList("foo", "baz", "hello");
        ConfigSourceInterceptorContext ctx = new SimpleContext(originalNames);

        Iterator<String> it = interceptor.iterateNames(ctx);

        // Expected order:
        // 1. "foo" (original)
        // 2. "bar" (mapped from foo)
        // 3. "baz" (no mapping)
        // 4. "hello" (original)
        // 5. "world" (mapped from hello)
        List<String> expected = Arrays.asList("foo", "bar", "baz", "hello", "world");
        List<String> actual = new ArrayList<>();

        while (it.hasNext()) {
            actual.add(it.next());
        }

        assertEquals("Iterated names must follow the mapping rules", expected, actual);
    }

    /** --------------------------------------------------------------------- *
     *  Test 3 – iterator internal state: pending mapped name handling.
     *  Ensures {@code hasNext()} reports true when a mapped name is pending
     *  even if the underlying iterator is exhausted.
     *  --------------------------------------------------------------------- */
    @Test
    public void testHasNextHandlesPendingMappedName() {
        // Mapping only the first element.
        Function<String, String> fn = name -> "foo".equals(name) ? "FOO" : name;
        AbstractMappingConfigSourceInterceptor interceptor = createInterceptor(fn);

        // Context supplies a single name that will be remapped.
        ConfigSourceInterceptorContext ctx = new SimpleContext(Collections.singletonList("foo"));

        Iterator<String> it = interceptor.iterateNames(ctx);

        // First call to next() returns the original name.
        assertTrue("Iterator must have a first element", it.hasNext());
        assertEquals("foo", it.next());

        // At this point a mapped name ("FOO") is pending.
        assertTrue("hasNext() must be true while a mapped name is pending", it.hasNext());

        // Retrieve the pending mapped name.
        assertEquals("FOO", it.next());

        // No more elements are left.
        assertFalse("Iterator must be exhausted after consuming pending name", it.hasNext());
    }

    /** --------------------------------------------------------------------- *
     *  Test 4 – verify that {@link #getMapping()} returns the exact function
     *  supplied via the constructor (including a map‑based function).
     *  --------------------------------------------------------------------- */
    @Test
    public void testGetMappingReturnsSuppliedFunction() {
        Map<String, String> map = Collections.singletonMap("a", "b");
        AbstractMappingConfigSourceInterceptor interceptor = createInterceptor(map);

        Function<String, String> mapping = interceptor.getMapping();

        assertEquals("Mapping must return the mapped value for known keys",
                "b", mapping.apply("a"));
        assertEquals("Mapping must return the original key for unknown keys",
                "c", mapping.apply("c"));
    }

    /** --------------------------------------------------------------------- *
     *  Test 5 – ensure that when the mapping function returns the same name,
     *  the iterator does **not** emit a duplicate entry.
     *  --------------------------------------------------------------------- */
    @Test
    public void testIdentityMappingDoesNotDuplicateEntries() {
        // Identity mapping (explicitly supplied)
        AbstractMappingConfigSourceInterceptor interceptor = createInterceptor(Function.identity());

        ConfigSourceInterceptorContext ctx = new SimpleContext(Arrays.asList("x", "y"));
        Iterator<String> it = interceptor.iterateNames(ctx);

        List<String> result = new ArrayList<>();
        while (it.hasNext()) {
            result.add(it.next());
        }

        // Should be exactly the original list, no duplicates.
        assertEquals(Arrays.asList("x", "y"), result);
    }
}
