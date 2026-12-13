package io.smallrye.config;

import io.smallrye.config.AbstractMappingConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.util.*;
import java.util.function.Function;

import static org.junit.Assert.*;

public class AbstractMappingConfigSourceInterceptorTest {

    /**
     * Simple concrete implementation of the abstract class, only to allow instantiation.
     */
    private static class TestInterceptor extends AbstractMappingConfigSourceInterceptor {
        TestInterceptor(Function<String, String> mapping) {
            super(mapping);
        }

        TestInterceptor(Map<String, String> mappings) {
            super(mappings);
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // Not needed for the tests that focus on iterateNames / mapping logic.
            return null;
        }
    }

    /**
     * Minimal stub of ConfigSourceInterceptorContext that only implements the methods required for the tests.
     */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Iterator<String> iterator;

        SimpleContext(Collection<String> names) {
            this.iterator = names.iterator();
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
            return iterator;
        }
    }

    // -----------------------------------------------------------------------
    //  Public method extraction (constructors and iterateNames)
    // -----------------------------------------------------------------------
    // 1. AbstractMappingConfigSourceInterceptor(Function<String,String> mapping)
    // 2. AbstractMappingConfigSourceInterceptor(Map<String,String> mappings)
    // 3. Iterator<String> iterateNames(ConfigSourceInterceptorContext context)

    // -----------------------------------------------------------------------
    //  Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testConstructorWithNullFunctionUsesIdentityMapping() {
        TestInterceptor interceptor = new TestInterceptor((Function<String, String>) null);
        Function<String, String> fn = interceptor.getMapping();
        assertNotNull("Mapping function should never be null", fn);
        assertEquals("Identity mapping should return the same value", "someKey", fn.apply("someKey"));
    }

    @Test
    public void testConstructorWithMapCreatesCorrectMapping() {
        Map<String, String> map = new HashMap<>();
        map.put("original", "mapped");
        map.put("unchanged", "unchanged");
        TestInterceptor interceptor = new TestInterceptor(map);

        Function<String, String> fn = interceptor.getMapping();
        assertEquals("mapped", fn.apply("original"));
        assertEquals("unchanged", fn.apply("unchanged"));
        // default behaviour – key not present → returns the key itself
        assertEquals("absent", fn.apply("absent"));
    }

    @Test
    public void testIterateNamesWithoutMappingChanges() {
        List<String> names = Arrays.asList("a", "b", "c");
        SimpleContext context = new SimpleContext(names);
        TestInterceptor interceptor = new TestInterceptor(Function.identity());

        Iterator<String> it = interceptor.iterateNames(context);
        List<String> result = new ArrayList<>();
        while (it.hasNext()) {
            result.add(it.next());
        }

        assertEquals(names, result);
    }

    @Test
    public void testIterateNamesWithMappingAddsExtraElements() {
        List<String> names = Arrays.asList("one", "two");
        SimpleContext context = new SimpleContext(names);
        Map<String, String> map = new HashMap<>();
        map.put("one", "ONE");
        TestInterceptor interceptor = new TestInterceptor(map);

        Iterator<String> it = interceptor.iterateNames(context);
        List<String> result = new ArrayList<>();
        while (it.hasNext()) {
            result.add(it.next());
        }

        // Expected order: original name, then its mapped version (if different), then next original, etc.
        List<String> expected = Arrays.asList("one", "ONE", "two");
        assertEquals(expected, result);
    }

    @Test
    public void testIterateNamesEmptyUnderlyingIterator() {
        SimpleContext context = new SimpleContext(Collections.emptyList());
        TestInterceptor interceptor = new TestInterceptor(Function.identity());

        Iterator<String> it = interceptor.iterateNames(context);
        assertFalse("Iterator should have no elements", it.hasNext());
    }

    // -----------------------------------------------------------------------
    //  Edge‑case / exception handling tests
    // -----------------------------------------------------------------------

    @Test
    public void testIterateNamesMappingReturnsNull() {
        List<String> names = Collections.singletonList("key");
        SimpleContext context = new SimpleContext(names);
        // Mapping that deliberately returns null for a specific key
        Function<String, String> mapping = s -> s.equals("key") ? null : s;
        TestInterceptor interceptor = new TestInterceptor(mapping);

        Iterator<String> it = interceptor.iterateNames(context);
        assertTrue("First element (original name) must be present", it.hasNext());
        assertEquals("key", it.next());

        // The next element should be the mapped value (null)
        assertTrue("Mapped (null) element should be present", it.hasNext());
        assertNull("Mapped value is expected to be null", it.next());

        // No more elements
        assertFalse(it.hasNext());
    }

    @Test
    public void testIterateNamesHasNextBehaviourWhenMappedNamePending() {
        // Underlying iterator returns two names, first one will be mapped to a different value.
        List<String> names = Arrays.asList("x", "y");
        SimpleContext context = new SimpleContext(names);
        Map<String, String> map = new HashMap<>();
        map.put("x", "X");
        TestInterceptor interceptor = new TestInterceptor(map);

        Iterator<String> it = interceptor.iterateNames(context);

        // Before any call to next(), hasNext should be true (mappedName is null but underlying hasNext)
        assertTrue(it.hasNext());

        // First call to next() returns original "x"
        assertEquals("x", it.next());

        // After consuming original, a mapped name is pending, so hasNext must still be true
        assertTrue(it.hasNext());

        // Next call returns the mapped value "X"
        assertEquals("X", it.next());

        // Now iterator should continue with the second original name "y"
        assertTrue(it.hasNext());
        assertEquals("y", it.next());

        // No more elements
        assertFalse(it.hasNext());
    }
}
