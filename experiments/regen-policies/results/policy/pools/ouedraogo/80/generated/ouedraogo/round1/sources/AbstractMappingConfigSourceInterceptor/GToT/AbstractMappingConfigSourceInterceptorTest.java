package io.smallrye.config;

import io.smallrye.config.AbstractMappingConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.util.*;
import java.util.function.Function;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AbstractMappingConfigSourceInterceptorTest {

    /**
     * Simple concrete implementation of the abstract class so that we can instantiate it.
     * The {@code getValue} method is not used by the tests that target {@code iterateNames}
     * and {@code getMapping}, therefore it can safely return {@code null}.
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
            return null; // not needed for the current tests
        }
    }

    /**
     * Minimal {@link ConfigSourceInterceptorContext} implementation required for
     * {@code iterateNames} tests. It only supplies an iterator over a predefined collection
     * of names; the other methods throw {@link UnsupportedOperationException} because they
     * are not exercised by the interceptor under test.
     */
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

    // -------------------------------------------------------------------------
    // Constructor tests
    // -------------------------------------------------------------------------

    @Test
    public void constructorWithNonNullFunctionShouldStoreMapping() {
        Function<String, String> upper = String::toUpperCase;
        DummyInterceptor interceptor = new DummyInterceptor(upper);
        // access protected getMapping via subclass
        Function<String, String> stored = interceptor.getMapping();
        assertSame("The stored mapping should be the same instance passed to the constructor", upper, stored);
        assertEquals("HELLO", stored.apply("hello"));
    }

    @Test
    public void constructorWithNullFunctionShouldFallbackToIdentity() {
        DummyInterceptor interceptor = new DummyInterceptor((Function<String, String>) null);
        Function<String, String> stored = interceptor.getMapping();
        assertNotNull("Mapping should never be null", stored);
        assertEquals("Identity mapping must return the original value", "test", stored.apply("test"));
    }

    @Test
    public void constructorWithMapShouldCreateCorrectMappingFunction() {
        Map<String, String> map = new HashMap<>();
        map.put("a", "alpha");
        map.put("b", "beta");
        DummyInterceptor interceptor = new DummyInterceptor(map);
        Function<String, String> mapping = interceptor.getMapping();

        assertEquals("alpha", mapping.apply("a"));
        assertEquals("beta", mapping.apply("b"));
        // default behaviour – key not present -> returns the key itself
        assertEquals("c", mapping.apply("c"));
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullMapShouldThrowNPEWhenMappingIsUsed() {
        // The constructor itself does not throw, but the generated mapping will NPE on use.
        DummyInterceptor interceptor = new DummyInterceptor((Map<String, String>) null);
        // trigger the mapping – it will try to call getOrDefault on a null map
        interceptor.getMapping().apply("any");
    }

    // -------------------------------------------------------------------------
    // iterateNames tests – basic functionality
    // -------------------------------------------------------------------------

    @Test
    public void iterateNamesAddsMappedNamesWhenMappingReturnsNonNull() {
        Map<String, String> map = new HashMap<>();
        map.put("one", "uno");
        DummyInterceptor interceptor = new DummyInterceptor(map);
        SimpleContext context = new SimpleContext(Arrays.asList("one", "two"));

        Iterator<String> resultIt = interceptor.iterateNames(context);
        Set<String> result = new HashSet<>();
        resultIt.forEachRemaining(result::add);

        // Expected set: original names + mapped name for "one"
        assertThat(result, containsInAnyOrder("one", "uno", "two"));
    }

    @Test
    public void iterateNamesIgnoresNullMappedNames() {
        Function<String, String> mapping = name -> {
            if ("skip".equals(name)) return null;
            return name + "_mapped";
        };
        DummyInterceptor interceptor = new DummyInterceptor(mapping);
        SimpleContext context = new SimpleContext(Arrays.asList("keep", "skip"));

        Set<String> result = new HashSet<>();
        interceptor.iterateNames(context).forEachRemaining(result::add);

        // "skip" should appear only once (original), no null added
        assertThat(result, containsInAnyOrder("keep", "keep_mapped", "skip"));
        assertFalse("Result should not contain null", result.contains(null));
    }

    @Test
    public void iterateNamesHandlesDuplicateMappedNamesGracefully() {
        Function<String, String> mapping = name -> "duplicate";
        DummyInterceptor interceptor = new DummyInterceptor(mapping);
        SimpleContext context = new SimpleContext(Arrays.asList("a", "b", "c"));

        Set<String> result = new HashSet<>();
        interceptor.iterateNames(context).forEachRemaining(result::add);

        // The set should contain each original name plus the single mapped name "duplicate"
        assertThat(result, containsInAnyOrder("a", "b", "c", "duplicate"));
    }

    @Test
    public void iterateNamesWithEmptyContextReturnsEmptyIterator() {
        DummyInterceptor interceptor = new DummyInterceptor(Function.identity());
        SimpleContext emptyContext = new SimpleContext(Collections.emptyList());

        Iterator<String> it = interceptor.iterateNames(emptyContext);
        assertFalse("Iterator should have no elements for empty context", it.hasNext());
    }

    // -------------------------------------------------------------------------
    // Edge‑case tests for protected getMapping()
    // -------------------------------------------------------------------------

    @Test
    public void getMappingIsProtectedButAccessibleThroughSubclass() {
        Function<String, String> mapping = s -> s + "_suffix";
        DummyInterceptor interceptor = new DummyInterceptor(mapping);
        // Direct call is allowed because we are inside the same package (test resides in same package)
        Function<String, String> retrieved = interceptor.getMapping();
        assertEquals("value_suffix", retrieved.apply("value"));
    }

    // -------------------------------------------------------------------------
    // Additional sanity checks
    // -------------------------------------------------------------------------

    @Test
    public void iterateNamesDoesNotModifyOriginalSetFromContext() {
        List<String> original = new ArrayList<>(Arrays.asList("x", "y"));
        SimpleContext context = new SimpleContext(original);
        DummyInterceptor interceptor = new DummyInterceptor(Function.identity());

        Set<String> before = new HashSet<>(original);
        interceptor.iterateNames(context).forEachRemaining(s -> { /* consume */ });

        // Ensure the original collection hasn't been altered by the interceptor
        assertEquals(before, new HashSet<>(original));
    }
}
