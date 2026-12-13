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
     * Simple concrete implementation of {@link AbstractMappingConfigSourceInterceptor}
     * that returns {@code null} for {@code getValue}. This is sufficient for the
     * {@code iterateNames} tests because the method under test does not depend on
     * {@code getValue}.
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
            // Not needed for the tests – return null.
            return null;
        }
    }

    /**
     * Minimal {@link ConfigSourceInterceptorContext} implementation that supplies
     * a configurable list of names to iterate over. The {@code proceed} and
     * {@code restart} methods are irrelevant for the current test suite and
     * therefore return {@code null}.
     */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final List<String> names;

        SimpleContext(List<String> names) {
            this.names = new ArrayList<>(names);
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
            return names.iterator();
        }
    }

    @Test
    public void testConstructorWithNullFunctionUsesIdentityMapping() {
        DummyInterceptor interceptor = new DummyInterceptor((Function<String, String>) null);
        Function<String, String> mapping = interceptor.getMapping();

        // Identity mapping should return the same value it receives.
        assertEquals("foo", mapping.apply("foo"));
        assertEquals("bar", mapping.apply("bar"));
    }

    @Test
    public void testMapConstructorCreatesCorrectMapping() {
        Map<String, String> map = new HashMap<>();
        map.put("one", "1");
        map.put("two", "2");

        DummyInterceptor interceptor = new DummyInterceptor(map);
        Function<String, String> mapping = interceptor.getMapping();

        // Values present in the map are replaced.
        assertEquals("1", mapping.apply("one"));
        assertEquals("2", mapping.apply("two"));
        // Values not present are returned unchanged.
        assertEquals("three", mapping.apply("three"));
    }

    @Test
    public void testIterateNamesWithMappingAddsMappedNamesInCorrectOrder() {
        // Underlying names: a, b, c
        List<String> underlying = Arrays.asList("a", "b", "c");
        SimpleContext context = new SimpleContext(underlying);

        // Mapping: b -> B2, c -> C3
        Map<String, String> map = new HashMap<>();
        map.put("b", "B2");
        map.put("c", "C3");

        DummyInterceptor interceptor = new DummyInterceptor(map);
        Iterator<String> iterator = interceptor.iterateNames(context);

        List<String> collected = new ArrayList<>();
        while (iterator.hasNext()) {
            collected.add(iterator.next());
        }

        // Expected order: a (unchanged), b (original), B2 (mapped), c (original), C3 (mapped)
        List<String> expected = Arrays.asList("a", "b", "B2", "c", "C3");
        assertEquals(expected, collected);
    }

    @Test
    public void testIterateNamesWhenMappingIsIdentityDoesNotDuplicate() {
        List<String> underlying = Arrays.asList("x", "y", "z");
        SimpleContext context = new SimpleContext(underlying);

        // Identity mapping (null -> identity)
        DummyInterceptor interceptor = new DummyInterceptor((Function<String, String>) null);
        Iterator<String> iterator = interceptor.iterateNames(context);

        List<String> collected = new ArrayList<>();
        while (iterator.hasNext()) {
            collected.add(iterator.next());
        }

        // Should be exactly the underlying list, no duplicates.
        assertEquals(underlying, collected);
    }

    @Test
    public void testHasNextBehaviourWithPendingMappedName() {
        // Underlying names: only "key"
        SimpleContext context = new SimpleContext(Collections.singletonList("key"));

        // Mapping changes "key" -> "mappedKey"
        Map<String, String> map = Collections.singletonMap("key", "mappedKey");
        DummyInterceptor interceptor = new DummyInterceptor(map);
        Iterator<String> iterator = interceptor.iterateNames(context);

        // First call to hasNext should be true (original element present)
        assertTrue(iterator.hasNext());

        // First next() returns original "key"
        assertEquals("key", iterator.next());

        // After returning original, a mapped name is pending.
        // hasNext should still be true even though the underlying iterator is exhausted.
        assertTrue(iterator.hasNext());

        // The next call should return the mapped name.
        assertEquals("mappedKey", iterator.next());

        // Now both underlying and pending mapped name are consumed.
        assertFalse(iterator.hasNext());
    }

    @Test
    public void testIterateNamesWhenMappingProducesExistingNameDoesNotSkipOriginal() {
        // Underlying names: a, b
        List<String> underlying = Arrays.asList("a", "b");
        SimpleContext context = new SimpleContext(underlying);

        // Mapping: a -> b (i.e., maps first element to the same name as the second)
        Map<String, String> map = Collections.singletonMap("a", "b");
        DummyInterceptor interceptor = new DummyInterceptor(map);
        Iterator<String> iterator = interceptor.iterateNames(context);

        List<String> collected = new ArrayList<>();
        while (iterator.hasNext()) {
            collected.add(iterator.next());
        }

        // Expected order: a (original), b (mapped from a), b (original second element)
        List<String> expected = Arrays.asList("a", "b", "b");
        assertEquals(expected, collected);
    }
}
