package io.smallrye.config;

import io.smallrye.config.AbstractMappingConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.util.*;
import java.util.function.Function;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AbstractMappingConfigSourceInterceptorTest {

    /** Simple concrete subclass required to instantiate the abstract class. */
    private static class ConcreteInterceptor extends AbstractMappingConfigSourceInterceptor {
        ConcreteInterceptor(Function<String, String> mapping) {
            super(mapping);
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // Not needed for the tests that focus on iterateNames / getMapping
            return null;
        }
    }

    /** Minimal Context implementation that only supplies an iterator of names. */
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

    /* -------------------------------------------------------------
     *  Public method list (extracted from the class):
     *   - AbstractMappingConfigSourceInterceptor(Function<String,String> mapping)
     *   - AbstractMappingConfigSourceInterceptor(Map<String,String> mappings)
     *   - Iterator<String> iterateNames(ConfigSourceInterceptorContext context)
     *   - Function<String,String> getMapping()
     * ------------------------------------------------------------- */

    @Test
    public void constructorWithNullFunctionUsesIdentityMapping() {
        ConcreteInterceptor interceptor = new ConcreteInterceptor(null);
        Function<String, String> fn = interceptor.getMapping();

        assertNotNull("Mapping function must not be null", fn);
        assertEquals("Identity mapping should return the same key", "someKey", fn.apply("someKey"));
    }

    @Test
    public void constructorWithMapCreatesCorrectMappingFunction() {
        Map<String, String> map = new HashMap<>();
        map.put("original", "mapped");
        map.put("unchanged", "unchanged");

        ConcreteInterceptor interceptor = new ConcreteInterceptor(map);
        Function<String, String> fn = interceptor.getMapping();

        assertEquals("mapped", fn.apply("original"));
        assertEquals("unchanged", fn.apply("unchanged"));
        assertEquals("notInMap", fn.apply("notInMap")); // default to original key
    }

    @Test
    public void iterateNamesAddsMappedNamesWhenMappingIsPresent() {
        Map<String, String> map = new HashMap<>();
        map.put("a", "b");               // a -> b
        map.put("c", "c");               // c maps to itself (no new entry)
        ConcreteInterceptor interceptor = new ConcreteInterceptor(map);

        List<String> sourceNames = Arrays.asList("a", "c", "d");
        SimpleContext context = new SimpleContext(sourceNames);

        Iterator<String> resultIter = interceptor.iterateNames(context);
        Set<String> result = new HashSet<>();
        resultIter.forEachRemaining(result::add);

        // Expected: original names + mapped name for "a"
        assertThat(result, containsInAnyOrder("a", "b", "c", "d"));
    }

    @Test
    public void iterateNamesHandlesMappingReturningNull() {
        Function<String, String> fn = name -> {
            if ("skip".equals(name)) {
                return null; // simulate a mapping that intentionally drops the name
            }
            return name.toUpperCase();
        };
        ConcreteInterceptor interceptor = new ConcreteInterceptor(fn);

        List<String> sourceNames = Arrays.asList("keep", "skip");
        SimpleContext context = new SimpleContext(sourceNames);

        Iterator<String> resultIter = interceptor.iterateNames(context);
        Set<String> result = new HashSet<>();
        resultIter.forEachRemaining(result::add);

        // "keep" -> "KEEP" added, "skip" only original name added because mapping is null
        assertThat(result, containsInAnyOrder("keep", "KEEP", "skip"));
    }

    @Test
    public void iterateNamesWithEmptyContextReturnsEmptyIterator() {
        ConcreteInterceptor interceptor = new ConcreteInterceptor(Function.identity());
        SimpleContext emptyContext = new SimpleContext(Collections.emptyList());

        Iterator<String> resultIter = interceptor.iterateNames(emptyContext);
        assertNotNull("Result iterator must not be null", resultIter);
        assertFalse("Iterator should have no elements", resultIter.hasNext());
    }

    @Test
    public void getMappingReturnsTheExactFunctionInstanceProvided() {
        Function<String, String> customFn = s -> "prefix-" + s;
        ConcreteInterceptor interceptor = new ConcreteInterceptor(customFn);
        assertSame("getMapping should return the same instance passed to the constructor", customFn, interceptor.getMapping());
    }
}
