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

    /**
     * Simple concrete implementation of {@link AbstractMappingConfigSourceInterceptor}
     * that provides a dummy {@code getValue} implementation and exposes the protected
     * {@code getMapping()} method for verification.
     */
    private static class TestMappingInterceptor extends AbstractMappingConfigSourceInterceptor {
        TestMappingInterceptor(Function<String, String> mapping) {
            super(mapping);
        }

        TestMappingInterceptor(Map<String, String> mappings) {
            super(mappings);
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // Not needed for the tests of {@code iterateNames}
            return null;
        }

        /** Expose the protected mapping for assertions. */
        Function<String, String> exposedMapping() {
            return super.getMapping();
        }
    }

    /**
     * Minimal {@link ConfigSourceInterceptorContext} implementation that only
     * supplies the {@code iterateNames()} method. The other methods return {@code null}
     * because they are not used by the code under test.
     */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Iterable<String> names;

        SimpleContext(Iterable<String> names) {
            this.names = names;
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
    public void testIterateNamesWithIdentityMappingWhenMappingIsNull() {
        // mapping == null -> identity function
        TestMappingInterceptor interceptor = new TestMappingInterceptor((Function<String, String>) null);
        List<String> sourceNames = Arrays.asList("alpha", "beta", "gamma");
        SimpleContext context = new SimpleContext(sourceNames);

        Set<String> result = collectIterator(interceptor.iterateNames(context));

        // Identity mapping should return exactly the source names, no duplicates.
        assertEquals(new HashSet<>(sourceNames), result);
    }

    @Test
    public void testIterateNamesWithCustomFunctionMapping() {
        // Custom mapping: "a" -> "alpha", "b" -> null, everything else -> identity
        Function<String, String> mapping = name -> {
            switch (name) {
                case "a":
                    return "alpha";
                case "b":
                    return null;
                default:
                    return name;
            }
        };
        TestMappingInterceptor interceptor = new TestMappingInterceptor(mapping);
        List<String> sourceNames = Arrays.asList("a", "b", "c");
        SimpleContext context = new SimpleContext(sourceNames);

        Set<String> result = collectIterator(interceptor.iterateNames(context));

        Set<String> expected = new HashSet<>(Arrays.asList("a", "alpha", "b", "c"));
        assertEquals(expected, result);
    }

    @Test
    public void testIterateNamesWithMapConstructor() {
        // Map based mapping: "x" -> "ex", "y" -> "why"
        Map<String, String> map = new HashMap<>();
        map.put("x", "ex");
        map.put("y", "why");
        TestMappingInterceptor interceptor = new TestMappingInterceptor(map);

        List<String> sourceNames = Arrays.asList("x", "y", "z");
        SimpleContext context = new SimpleContext(sourceNames);

        Set<String> result = collectIterator(interceptor.iterateNames(context));

        Set<String> expected = new HashSet<>(Arrays.asList("x", "ex", "y", "why", "z"));
        assertEquals(expected, result);
    }

    @Test
    public void testIterateNamesDoesNotDuplicateWhenMappingReturnsSameName() {
        // Mapping that returns the same name for every input (identity)
        Function<String, String> identity = Function.identity();
        TestMappingInterceptor interceptor = new TestMappingInterceptor(identity);
        List<String> sourceNames = Arrays.asList("dup", "dup", "unique");
        SimpleContext context = new SimpleContext(sourceNames);

        Set<String> result = collectIterator(interceptor.iterateNames(context));

        // Even though "dup" appears twice, the Set should contain it only once.
        Set<String> expected = new HashSet<>(Arrays.asList("dup", "unique"));
        assertEquals(expected, result);
    }

    @Test
    public void testGetMappingReturnsProvidedFunction() {
        Function<String, String> custom = s -> s.toUpperCase();
        TestMappingInterceptor interceptor = new TestMappingInterceptor(custom);
        assertSame("The exposed mapping should be the same instance passed to the constructor",
                custom, interceptor.exposedMapping());
    }

    @Test
    public void testGetMappingWhenConstructedWithMapUsesMapLookup() {
        Map<String, String> map = new HashMap<>();
        map.put("k1", "v1");
        TestMappingInterceptor interceptor = new TestMappingInterceptor(map);
        Function<String, String> mapping = interceptor.exposedMapping();

        assertEquals("v1", mapping.apply("k1"));
        assertEquals("unknown", mapping.apply("unknown")); // default to the key itself
    }

    /** Helper that consumes an {@link Iterator} into a {@link Set}. */
    private static Set<String> collectIterator(Iterator<String> iterator) {
        Set<String> set = new HashSet<>();
        while (iterator.hasNext()) {
            set.add(iterator.next());
        }
        return set;
    }
}
