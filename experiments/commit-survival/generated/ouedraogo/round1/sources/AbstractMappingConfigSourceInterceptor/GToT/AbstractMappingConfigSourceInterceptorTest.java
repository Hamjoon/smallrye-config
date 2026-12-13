package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.function.Function;

/**
 * Comprehensive JUnit‑4 test suite for {@link AbstractMappingConfigSourceInterceptor}.
 *
 * <p>This test class covers:
 * <ul>
 *   <li>Both public constructors (Function‑based and Map‑based)</li>
 *   <li>The {@code iterateNames} method – normal behaviour, handling of {@code null}
 *       mappings and duplicate elimination</li>
 *   <li>The protected {@code getMapping()} accessor</li>
 * </ul>
 *
 * <p>No external mocking frameworks are used; a minimal concrete subclass and a
 * simple {@link ConfigSourceInterceptorContext} implementation are provided
 * directly in the test file.
 */
public class AbstractMappingConfigSourceInterceptorTest {

    /** Minimal concrete subclass – only {@code getValue} is required for the
     *  {@link ConfigSourceInterceptor} contract but is not used in the tests. */
    private static class TestInterceptor extends AbstractMappingConfigSourceInterceptor {
        TestInterceptor(Function<String, String> mapping) {
            super(mapping);
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // Not needed for the current test suite.
            return null;
        }
    }

    /** Simple {@link ConfigSourceInterceptorContext} that supplies a fixed set of
     *  configuration names. All other methods are no‑ops because they are not
     *  exercised by the interceptor under test. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final List<String> names;

        SimpleContext(Collection<String> names) {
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

    /* ----------------------------------------------------------------------
     *  Constructor tests
     * ---------------------------------------------------------------------- */

    @Test
    public void constructor_withNonNullFunction_usesProvidedFunction() {
        Function<String, String> upper = String::toUpperCase;
        TestInterceptor interceptor = new TestInterceptor(upper);

        // Verify that the stored mapping is exactly the one we supplied.
        assertThat(interceptor.getMapping(), is(sameInstance(upper)));
    }

    @Test
    public void constructor_withNullFunction_usesIdentityFunction() {
        TestInterceptor interceptor = new TestInterceptor(null);

        // The identity function should return its input unchanged.
        assertThat(interceptor.getMapping().apply("anyName"), is("anyName"));
    }

    @Test
    public void constructor_withMap_createsMappingFunction() {
        Map<String, String> map = new HashMap<>();
        map.put("foo", "bar");
        map.put("hello", "world");

        // Use the Map‑based constructor.
        AbstractMappingConfigSourceInterceptor interceptor =
                new AbstractMappingConfigSourceInterceptor(map) {
                    @Override
                    public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                        return null;
                    }
                };

        Function<String, String> f = interceptor.getMapping();
        assertThat(f.apply("foo"), is("bar"));
        assertThat(f.apply("hello"), is("world"));
        // Keys not present in the map should map to themselves.
        assertThat(f.apply("unknown"), is("unknown"));
    }

    @Test
    public void constructor_withMapContainingNullValue_ignoresNullMapping() {
        Map<String, String> map = new HashMap<>();
        map.put("keyWithNull", null); // explicit null mapping

        AbstractMappingConfigSourceInterceptor interceptor =
                new AbstractMappingConfigSourceInterceptor(map) {
                    @Override
                    public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                        return null;
                    }
                };

        // The mapping function returns null for the key.
        assertNull(interceptor.getMapping().apply("keyWithNull"));
    }

    /* ----------------------------------------------------------------------
     *  iterateNames tests – normal behaviour
     * ---------------------------------------------------------------------- */

    @Test
    public void iterateNames_addsMappedNamesAndOriginalNames() {
        Function<String, String> mapper = name -> name + "_mapped";
        TestInterceptor interceptor = new TestInterceptor(mapper);

        SimpleContext context = new SimpleContext(Arrays.asList("a", "b", "c"));
        Iterator<String> resultIter = interceptor.iterateNames(context);

        Set<String> result = new HashSet<>();
        resultIter.forEachRemaining(result::add);

        // Expect original names + their mapped counterparts.
        Set<String> expected = new HashSet<>(Arrays.asList(
                "a", "a_mapped",
                "b", "b_mapped",
                "c", "c_mapped"
        ));
        assertEquals(expected, result);
    }

    @Test
    public void iterateNames_doesNotDuplicateWhenMappingReturnsSameName() {
        // Mapping function returns the original name (identity).
        TestInterceptor interceptor = new TestInterceptor(Function.identity());

        SimpleContext context = new SimpleContext(Arrays.asList("x", "y"));
        Set<String> result = new HashSet<>();
        interceptor.iterateNames(context).forEachRemaining(result::add);

        // Only original names should appear once.
        Set<String> expected = new HashSet<>(Arrays.asList("x", "y"));
        assertEquals(expected, result);
    }

    @Test
    public void iterateNames_ignoresNullMappedNames() {
        // Mapping returns null for a specific key.
        Function<String, String> mapper = name -> "skip".equals(name) ? null : name + "_mapped";
        TestInterceptor interceptor = new TestInterceptor(mapper);

        SimpleContext context = new SimpleContext(Arrays.asList("keep", "skip"));
        Set<String> result = new HashSet<>();
        interceptor.iterateNames(context).forEachRemaining(result::add);

        // "skip" should appear only as the original name; its null mapping is ignored.
        Set<String> expected = new HashSet<>(Arrays.asList("keep", "keep_mapped", "skip"));
        assertEquals(expected, result);
    }

    @Test
    public void iterateNames_handlesEmptyContext() {
        TestInterceptor interceptor = new TestInterceptor(Function.identity());
        SimpleContext emptyContext = new SimpleContext(Collections.emptyList());

        Iterator<String> iter = interceptor.iterateNames(emptyContext);
        assertFalse(iter.hasNext()); // No names at all.
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case & exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void constructor_withMap_nullArgument_throws_NullPointerException() {
        // The Map‑based constructor expects a non‑null map; passing null should NPE.
        try {
            new AbstractMappingConfigSourceInterceptor((Map<String, String>) null) {
                @Override
                public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                    return null;
                }
            };
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // Expected path.
        }
    }

    @Test
    public void iterateNames_contextReturnsNullIterator_throws_NullPointerException() {
        // Build a context that deliberately returns null from iterateNames().
        ConfigSourceInterceptorContext brokenContext = new ConfigSourceInterceptorContext() {
            @Override public ConfigValue proceed(String name) { return null; }
            @Override public ConfigValue restart(String name) { return null; }
            @Override public Iterator<String> iterateNames() { return null; }
        };
        TestInterceptor interceptor = new TestInterceptor(Function.identity());

        try {
            interceptor.iterateNames(brokenContext);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // Expected because the implementation dereferences the iterator.
        }
    }

    @Test
    public void iterateNames_contextWithDuplicateNames_resultsInUniqueSet() {
        // Context returns duplicate names; the resulting set must still be unique.
        SimpleContext dupContext = new SimpleContext(Arrays.asList("dup", "dup"));
        TestInterceptor interceptor = new TestInterceptor(name -> name + "_m");

        Set<String> result = new HashSet<>();
        interceptor.iterateNames(dupContext).forEachRemaining(result::add);

        Set<String> expected = new HashSet<>(Arrays.asList("dup", "dup_m"));
        assertEquals(expected, result);
    }
}
