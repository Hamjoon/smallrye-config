package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.function.Function;

/**
 * Comprehensive JUnit‑4 test suite for {@link AbstractMappingConfigSourceInterceptor}.
 *
 * The tests cover:
 * <ul>
 *   <li>Both public constructors (Function‑based and Map‑based)</li>
 *   <li>Behaviour of {@code iterateNames}</li>
 *   <li>Edge cases such as null arguments, empty iterators and mapping functions that return {@code null}</li>
 *   <li>Visibility of the internal mapping via {@code getMapping()}</li>
 * </ul>
 */
public class AbstractMappingConfigSourceInterceptorTest {

    /** Simple concrete subclass so we can instantiate the abstract class. */
    private static class TestInterceptor extends AbstractMappingConfigSourceInterceptor {
        TestInterceptor(Function<String, String> mapping) {
            super(mapping);
        }

        TestInterceptor(Map<String, String> mappings) {
            super(mappings);
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // Not needed for these tests
            return null;
        }
    }

    /** Minimal {@link ConfigSourceInterceptorContext} implementation used by the iterator tests. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Iterator<String> namesIter;

        SimpleContext(Collection<String> names) {
            this.namesIter = names.iterator();
        }

        @Override
        public ConfigValue proceed(String name) {
            return null;
        }

        @Override
        public ConfigValue restart(String name) {
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return namesIter;
        }
    }

    /** --------------------------------------------------------------
     *  Constructor tests
     *  -------------------------------------------------------------- */

    @Test
    public void constructor_WithNullFunction_UsesIdentityMapping() {
        TestInterceptor interceptor = new TestInterceptor((Function<String, String>) null);
        Function<String, String> mapping = interceptor.getMapping();

        // Identity mapping should return the same string
        assertEquals("foo", mapping.apply("foo"));
        assertEquals("bar", mapping.apply("bar"));
    }

    @Test
    public void constructor_WithCustomFunction_UsesProvidedMapping() {
        Function<String, String> upper = String::toUpperCase;
        TestInterceptor interceptor = new TestInterceptor(upper);
        Function<String, String> mapping = interceptor.getMapping();

        assertEquals("HELLO", mapping.apply("hello"));
        assertEquals("WORLD", mapping.apply("world"));
    }

    @Test
    public void constructor_WithMap_AppliesMapEntries() {
        Map<String, String> map = new HashMap<>();
        map.put("key1", "value1");
        map.put("key2", "value2");

        TestInterceptor interceptor = new TestInterceptor(map);
        Function<String, String> mapping = interceptor.getMapping();

        // Existing key – should be replaced
        assertEquals("value1", mapping.apply("key1"));
        assertEquals("value2", mapping.apply("key2"));

        // Missing key – should be returned unchanged
        assertEquals("unknown", mapping.apply("unknown"));
    }

    @Test(expected = NullPointerException.class)
    public void constructor_WithNullMap_ThrowsNPE() {
        // The constructor does not guard against a null map, so a NPE is expected
        new TestInterceptor((Map<String, String>) null);
    }

    @Test(expected = NullPointerException.class)
    public void constructor_WithMappingReturningNull_ThrowsNPEOnIterate() {
        // Mapping that deliberately returns null – this will cause a NPE when the iterator
        // tries to call name.equals(mappedName)
        Function<String, String> badMapping = s -> null;
        TestInterceptor interceptor = new TestInterceptor(badMapping);
        SimpleContext ctx = new SimpleContext(Arrays.asList("a"));
        Iterator<String> it = interceptor.iterateNames(ctx);
        it.next(); // first call returns "a"
        it.next(); // second call triggers NPE
    }

    /** --------------------------------------------------------------
     *  iterateNames() tests – normal behaviour
     *  -------------------------------------------------------------- */

    @Test
    public void iterateNames_WithMapping_ProducesOriginalThenMapped() {
        // Mapping: "a" -> "alpha", everything else unchanged
        Function<String, String> mapFn = name -> "a".equals(name) ? "alpha" : name;
        TestInterceptor interceptor = new TestInterceptor(mapFn);

        SimpleContext ctx = new SimpleContext(Arrays.asList("a", "b"));
        Iterator<String> it = interceptor.iterateNames(ctx);

        // Expected order: "a", "alpha", "b"
        assertTrue(it.hasNext());
        assertEquals("a", it.next());

        assertTrue(it.hasNext());
        assertEquals("alpha", it.next());

        assertTrue(it.hasNext());
        assertEquals("b", it.next());

        assertFalse(it.hasNext());
    }

    @Test
    public void iterateNames_WithIdentityMapping_NoDuplicates() {
        TestInterceptor interceptor = new TestInterceptor(Function.identity());

        SimpleContext ctx = new SimpleContext(Arrays.asList("x", "y"));
        Iterator<String> it = interceptor.iterateNames(ctx);

        // Since mapping does not change the name, iterator should return exactly the underlying names
        assertEquals("x", it.next());
        assertEquals("y", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void iterateNames_WithEmptyUnderlyingIterator() {
        TestInterceptor interceptor = new TestInterceptor(Function.identity());
        SimpleContext ctx = new SimpleContext(Collections.emptyList());

        Iterator<String> it = interceptor.iterateNames(ctx);
        assertFalse(it.hasNext());
    }

    @Test
    public void iterateNames_HasNextBehaviourWhenMappedNameIsPending() {
        // Mapping that changes "first" -> "mapped"
        Function<String, String> mapFn = name -> "first".equals(name) ? "mapped" : name;
        TestInterceptor interceptor = new TestInterceptor(mapFn);
        SimpleContext ctx = new SimpleContext(Arrays.asList("first", "second"));
        Iterator<String> it = interceptor.iterateNames(ctx);

        // First call – original name
        assertTrue(it.hasNext());
        assertEquals("first", it.next());

        // At this point a mapped name is pending. hasNext() must still be true.
        assertTrue(it.hasNext());
        assertEquals("mapped", it.next());

        // Continue with the rest
        assertTrue(it.hasNext());
        assertEquals("second", it.next());
        assertFalse(it.hasNext());
    }

    /** --------------------------------------------------------------
     *  getMapping() visibility test
     *  -------------------------------------------------------------- */

    @Test
    public void getMapping_ReturnsExactFunctionInstance() {
        Function<String, String> custom = s -> s + "-suffix";
        TestInterceptor interceptor = new TestInterceptor(custom);
        assertSame("The returned mapping should be the same instance supplied to the constructor",
                custom, interceptor.getMapping());
    }
}
