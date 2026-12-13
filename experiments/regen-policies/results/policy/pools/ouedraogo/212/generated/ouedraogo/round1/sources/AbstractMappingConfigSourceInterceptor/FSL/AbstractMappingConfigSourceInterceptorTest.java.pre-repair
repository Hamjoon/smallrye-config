package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.function.Function;

/**
 * Test suite for {@link AbstractMappingConfigSourceInterceptor}.
 * The tests cover:
 * <ul>
 *   <li>Construction with a {@code Function} (including {@code null} handling).</li>
 *   <li>Construction with a {@code Map} of mappings.</li>
 *   <li>The iterator returned by {@link AbstractMappingConfigSourceInterceptor#iterateNames(ConfigSourceInterceptorContext)}
 *       – especially the handling of mapped vs. unmapped names and the internal {@code mappedName} buffer.</li>
 * </ul>
 */
public class AbstractMappingConfigSourceInterceptorTest {

    /**
     * Minimal concrete implementation of {@link ConfigSourceInterceptorContext}
     * required for the tests. It only implements {@link #iterateNames()} because
     * {@link AbstractMappingConfigSourceInterceptor} does not use the other
     * methods in the current test scenarios.
     */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Iterator<String> iterator;

        SimpleContext(Collection<String> names) {
            this.iterator = names.iterator();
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
            return iterator;
        }
    }

    /**
     * Concrete subclass of {@link AbstractMappingConfigSourceInterceptor}
     * that provides a dummy implementation of {@link ConfigSourceInterceptor#getValue}.
     * The {@code getValue} method is irrelevant for the iterator tests,
     * but we need a concrete class to instantiate.
     */
    private static class DummyInterceptor extends AbstractMappingConfigSourceInterceptor {
        DummyInterceptor(Function<String, String> mapping) {
            super(mapping);
        }

        DummyInterceptor(Map<String, String> mappings) {
            super(mappings);
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // Not used in iterator tests.
            return null;
        }
    }

    @Test
    public void testIdentityMappingWhenFunctionIsNull() {
        // Passing a null Function should result in identity mapping.
        DummyInterceptor interceptor = new DummyInterceptor((Function<String, String>) null);

        List<String> sourceNames = Arrays.asList("alpha", "beta");
        SimpleContext context = new SimpleContext(sourceNames);

        Iterator<String> it = interceptor.iterateNames(context);
        List<String> result = new ArrayList<>();
        while (it.hasNext()) {
            result.add(it.next());
        }

        // No extra mapped names should appear.
        assertEquals(sourceNames, result);
    }

    @Test
    public void testCustomFunctionMappingAddsMappedNames() {
        // Mapping function: prepend "mapped-" to the name "x", leave others unchanged.
        Function<String, String> mapping = name -> "x".equals(name) ? "mapped-x" : name;
        DummyInterceptor interceptor = new DummyInterceptor(mapping);

        List<String> sourceNames = Arrays.asList("a", "x", "b");
        SimpleContext context = new SimpleContext(sourceNames);

        Iterator<String> it = interceptor.iterateNames(context);
        List<String> result = new ArrayList<>();
        while (it.hasNext()) {
            result.add(it.next());
        }

        // Expected order: "a" (unchanged), "x" (original), "mapped-x" (mapped), "b"
        List<String> expected = Arrays.asList("a", "x", "mapped-x", "b");
        assertEquals(expected, result);
    }

    @Test
    public void testMapConstructorCreatesProperMapping() {
        Map<String, String> map = new HashMap<>();
        map.put("foo", "bar");
        map.put("hello", "world");

        DummyInterceptor interceptor = new DummyInterceptor(map);

        List<String> sourceNames = Arrays.asList("foo", "unmapped", "hello");
        SimpleContext context = new SimpleContext(sourceNames);

        Iterator<String> it = interceptor.iterateNames(context);
        List<String> result = new ArrayList<>();
        while (it.hasNext()) {
            result.add(it.next());
        }

        // Expected order: original "foo", its mapped "bar", "unmapped", original "hello", mapped "world"
        List<String> expected = Arrays.asList("foo", "bar", "unmapped", "hello", "world");
        assertEquals(expected, result);
    }

    @Test
    public void testIteratorHasNextReflectsBufferedMappedName() {
        // Mapping function that changes only the first element.
        Function<String, String> mapping = name -> "first".equals(name) ? "mapped-first" : name;
        DummyInterceptor interceptor = new DummyInterceptor(mapping);

        List<String> sourceNames = Arrays.asList("first", "second");
        SimpleContext context = new SimpleContext(sourceNames);

        Iterator<String> it = interceptor.iterateNames(context);

        // At start, hasNext should be true (underlying iterator has elements)
        assertTrue(it.hasNext());

        // First call returns "first" and buffers "mapped-first"
        assertEquals("first", it.next());

        // Now hasNext must still be true because a buffered name exists
        assertTrue(it.hasNext());

        // Next call should return the buffered mapped name
        assertEquals("mapped-first", it.next());

        // After consuming the buffer, iterator should continue with the remaining element
        assertTrue(it.hasNext());
        assertEquals("second", it.next());

        // No more elements
        assertFalse(it.hasNext());
    }

    @Test
    public void testEmptyUnderlyingIteratorReturnsNoElements() {
        DummyInterceptor interceptor = new DummyInterceptor(name -> "ignored");

        List<String> emptyList = Collections.emptyList();
        SimpleContext context = new SimpleContext(emptyList);

        Iterator<String> it = interceptor.iterateNames(context);
        assertFalse(it.hasNext());
        // next() should throw NoSuchElementException as per Iterator contract
        try {
            it.next();
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }

    @Test
    public void testMultipleConsecutiveMappingsDoNotInterfere() {
        // Mapping: "a" -> "A", "b" -> "B"
        Map<String, String> map = new HashMap<>();
        map.put("a", "A");
        map.put("b", "B");
        DummyInterceptor interceptor = new DummyInterceptor(map);

        List<String> sourceNames = Arrays.asList("a", "b", "c");
        SimpleContext context = new SimpleContext(sourceNames);

        Iterator<String> it = interceptor.iterateNames(context);
        List<String> result = new ArrayList<>();
        while (it.hasNext()) {
            result.add(it.next());
        }

        // Expected order: a, A, b, B, c
        List<String> expected = Arrays.asList("a", "A", "b", "B", "c");
        assertEquals(expected, result);
    }
}
