package io.smallrye.config;

import io.smallrye.config.AbstractMappingConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.util.*;
import java.util.function.Function;

import static org.junit.Assert.*;

public class AbstractMappingConfigSourceInterceptorTest {

    /** Simple concrete subclass needed to instantiate the abstract class. */
    private static class TestInterceptor extends AbstractMappingConfigSourceInterceptor {
        TestInterceptor(Function<String, String> mapping) {
            super(mapping);
        }

        TestInterceptor(Map<String, String> mappings) {
            super(mappings);
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // Not used in these tests
            throw new UnsupportedOperationException("getValue not required for this test");
        }
    }

    /** Minimal implementation of ConfigSourceInterceptorContext used only for iterateNames(). */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Collection<String> names;

        SimpleContext(Collection<String> names) {
            this.names = names;
        }

        @Override
        public ConfigValue proceed(String name) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ConfigValue restart(String name) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Iterator<String> iterateNames() {
            return names.iterator();
        }
    }

    @Test
    public void testConstructorWithNullFunctionUsesIdentityMapping() {
        TestInterceptor interceptor = new TestInterceptor((Function<String, String>) null);
        Function<String, String> mapping = interceptor.getMapping();

        assertEquals("same string should be returned", "testValue", mapping.apply("testValue"));
        assertEquals("null should be returned unchanged", null, mapping.apply(null));
    }

    @Test
    public void testConstructorWithCustomFunction() {
        Function<String, String> prefixer = s -> s == null ? null : "prefixed-" + s;
        TestInterceptor interceptor = new TestInterceptor(prefixer);
        Function<String, String> mapping = interceptor.getMapping();

        assertEquals("prefixed-hello", mapping.apply("hello"));
        assertEquals("prefixed-", mapping.apply(""));
        assertNull(mapping.apply(null));
    }

    @Test
    public void testMapConstructorCreatesLookupMapping() {
        Map<String, String> map = new HashMap<>();
        map.put("key1", "value1");
        map.put("key2", "value2");
        // key3 is intentionally missing to test default behaviour

        TestInterceptor interceptor = new TestInterceptor(map);
        Function<String, String> mapping = interceptor.getMapping();

        // existing key
        assertEquals("value1", mapping.apply("key1"));
        // another existing key
        assertEquals("value2", mapping.apply("key2"));
        // missing key – should return the original name (getOrDefault)
        assertEquals("key3", mapping.apply("key3"));
        // null key – map.getOrDefault returns null, identity fallback also null
        assertNull(mapping.apply(null));
    }

    @Test
    public void testIterateNamesAddsMappedNamesAndHandlesNullMapping() {
        // Mapping: "foo" -> "bar", "baz" -> null, others unchanged
        Function<String, String> mapping = name -> {
            if ("foo".equals(name)) return "bar";
            if ("baz".equals(name)) return null;
            return name;
        };
        TestInterceptor interceptor = new TestInterceptor(mapping);

        List<String> originalNames = Arrays.asList("foo", "baz", "qux");
        SimpleContext context = new SimpleContext(originalNames);

        Iterator<String> resultIter = interceptor.iterateNames(context);
        Set<String> resultSet = new HashSet<>();
        resultIter.forEachRemaining(resultSet::add);

        // Expected: original names plus "bar" (mapped from "foo")
        Set<String> expected = new HashSet<>(Arrays.asList("foo", "bar", "baz", "qux"));
        assertEquals(expected, resultSet);
        // Ensure null is never present
        assertFalse(resultSet.contains(null));
    }

    @Test
    public void testIterateNamesWithIdentityMappingDoesNotDuplicate() {
        TestInterceptor interceptor = new TestInterceptor((Function<String, String>) null); // identity

        List<String> originalNames = Arrays.asList("alpha", "beta", "alpha"); // duplicate "alpha"
        SimpleContext context = new SimpleContext(originalNames);

        Iterator<String> resultIter = interceptor.iterateNames(context);
        Set<String> resultSet = new HashSet<>();
        resultIter.forEachRemaining(resultSet::add);

        // Identity mapping should not add extra entries; set eliminates duplicates
        Set<String> expected = new HashSet<>(Arrays.asList("alpha", "beta"));
        assertEquals(expected, resultSet);
    }

    @Test
    public void testIterateNamesWhenMappingReturnsSameName() {
        // Mapping returns the same name for all inputs (explicitly)
        Function<String, String> sameName = s -> s;
        TestInterceptor interceptor = new TestInterceptor(sameName);

        List<String> originalNames = Arrays.asList("one", "two");
        SimpleContext context = new SimpleContext(originalNames);

        Iterator<String> resultIter = interceptor.iterateNames(context);
        Set<String> resultSet = new HashSet<>();
        resultIter.forEachRemaining(resultSet::add);

        // Result should be exactly the original names, no duplicates
        Set<String> expected = new HashSet<>(originalNames);
        assertEquals(expected, resultSet);
    }

    @Test
    public void testIterateNamesWithEmptyContext() {
        TestInterceptor interceptor = new TestInterceptor((Function<String, String>) null);
        SimpleContext emptyContext = new SimpleContext(Collections.emptyList());

        Iterator<String> resultIter = interceptor.iterateNames(emptyContext);
        assertNotNull(resultIter);
        assertFalse("Iterator should have no elements", resultIter.hasNext());
    }
}
