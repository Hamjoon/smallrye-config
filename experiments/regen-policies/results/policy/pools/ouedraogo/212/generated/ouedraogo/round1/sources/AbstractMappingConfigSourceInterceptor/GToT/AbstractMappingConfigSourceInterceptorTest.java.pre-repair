package io.smallrye.config;

import io.smallrye.config.AbstractMappingConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.util.*;
import java.util.function.Function;

import static org.junit.Assert.*;

public class AbstractMappingConfigSourceInterceptorTest {

    /** Simple concrete implementation of the abstract class for testing purposes. */
    private static class TestInterceptor extends AbstractMappingConfigSourceInterceptor {
        TestInterceptor(Function<String, String> mapping) {
            super(mapping);
        }

        TestInterceptor(Map<String, String> map) {
            super(map);
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // Not needed for the tests of mapping/iteration.
            return null;
        }
    }

    /** Minimal ConfigSourceInterceptorContext implementation – only iterateNames is required for the tests. */
    private static class TestContext implements ConfigSourceInterceptorContext {
        private final Iterator<String> iterator;

        TestContext(List<String> names) {
            this.iterator = names.iterator();
        }

        @Override
        public Iterator<String> iterateNames() {
            return iterator;
        }

        @Override
        public ConfigValue proceed(String name) {
            throw new UnsupportedOperationException("Not used in these tests");
        }

        @Override
        public ConfigValue restart(String name) {
            throw new UnsupportedOperationException("Not used in these tests");
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Constructor tests                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void constructorWithNonNullFunctionKeepsFunction() {
        Function<String, String> upper = String::toUpperCase;
        TestInterceptor interceptor = new TestInterceptor(upper);
        assertSame("The mapping function should be stored unchanged", upper, interceptor.getMapping());
    }

    @Test
    public void constructorWithNullFunctionUsesIdentity() {
        TestInterceptor interceptor = new TestInterceptor((Function<String, String>) null);
        // identity mapping should return the same value
        assertEquals("identity", interceptor.getMapping().apply("identity"));
    }

    @Test
    public void constructorWithMapCreatesCorrectMapping() {
        Map<String, String> map = new HashMap<>();
        map.put("foo", "bar");
        map.put("hello", "world");
        TestInterceptor interceptor = new TestInterceptor(map);

        Function<String, String> fn = interceptor.getMapping();
        assertEquals("bar", fn.apply("foo"));
        assertEquals("world", fn.apply("hello"));
        // key not present → should return original name
        assertEquals("unchanged", fn.apply("unchanged"));
    }

    /* ---------------------------------------------------------------------- */
    /*  getMapping() tests                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getMappingReturnsSameInstanceProvidedInConstructor() {
        Function<String, String> fn = s -> s + "X";
        TestInterceptor interceptor = new TestInterceptor(fn);
        assertSame(fn, interceptor.getMapping());
    }

    /* ---------------------------------------------------------------------- */
    /*  iterateNames() basic functionality                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void iterateNamesWithIdentityMappingReturnsSameSequence() {
        List<String> names = Arrays.asList("a", "b", "c");
        TestContext context = new TestContext(names);
        TestInterceptor interceptor = new TestInterceptor((Function<String, String>) null); // identity

        Iterator<String> it = interceptor.iterateNames(context);
        List<String> result = new ArrayList<>();
        while (it.hasNext()) {
            result.add(it.next());
        }
        assertEquals(names, result);
    }

    @Test
    public void iterateNamesWithMappingEmitsOriginalThenMappedValue() {
        Map<String, String> map = new HashMap<>();
        map.put("foo", "bar");
        TestInterceptor interceptor = new TestInterceptor(map);

        List<String> names = Arrays.asList("foo", "baz");
        TestContext context = new TestContext(names);

        Iterator<String> it = interceptor.iterateNames(context);
        List<String> result = new ArrayList<>();
        while (it.hasNext()) {
            result.add(it.next());
        }

        // Expected order: original "foo", then its mapped "bar", then "baz" (no mapping)
        List<String> expected = Arrays.asList("foo", "bar", "baz");
        assertEquals(expected, result);
    }

    @Test
    public void iterateNamesHasNextReflectsPendingMappedName() {
        Map<String, String> map = Collections.singletonMap("x", "y");
        TestInterceptor interceptor = new TestInterceptor(map);
        TestContext context = new TestContext(Collections.singletonList("x"));

        Iterator<String> it = interceptor.iterateNames(context);
        // First call to hasNext should be true (original element present)
        assertTrue(it.hasNext());
        // Retrieve original name
        assertEquals("x", it.next());
        // After consuming original, a mapped name is pending, so hasNext must still be true
        assertTrue(it.hasNext());
        // Retrieve mapped name
        assertEquals("y", it.next());
        // No more elements
        assertFalse(it.hasNext());
    }

    @Test
    public void iterateNamesWithEmptyUnderlyingIteratorHasNoElements() {
        TestContext context = new TestContext(Collections.emptyList());
        TestInterceptor interceptor = new TestInterceptor((Function<String, String>) null); // identity

        Iterator<String> it = interceptor.iterateNames(context);
        assertFalse(it.hasNext());
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge case: mapping function returns null (should cause NPE)           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void iterateNamesMappingReturningNullThrowsNullPointerException() {
        Function<String, String> nullReturning = s -> null;
        TestInterceptor interceptor = new TestInterceptor(nullReturning);
        TestContext context = new TestContext(Collections.singletonList("any"));

        Iterator<String> it = interceptor.iterateNames(context);
        assertTrue(it.hasNext()); // original element is present

        // First next() returns the original name without issue
        assertEquals("any", it.next());

        // The next call will attempt name.equals(mappedName) where mappedName is null → NPE
        try {
            it.hasNext(); // this will trigger the internal check when next() is called later
            it.next();
            fail("Expected NullPointerException because mapping returned null");
        } catch (NullPointerException expected) {
            // Expected outcome
        }
    }
}
