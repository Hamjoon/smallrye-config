package io.smallrye.config;

import io.smallrye.config.AbstractMappingConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.util.*;
import java.util.function.Function;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link AbstractMappingConfigSourceInterceptor}.
 *
 * <p>
 * The class under test is abstract, therefore a minimal concrete implementation is provided
 * inside the test suite.  The {@link ConfigSourceInterceptorContext} interface is also implemented
 * by a simple test stub that only supplies {@link #iterateNames()} – the other methods are never
 * invoked by the code under test.
 * </p>
 */
public class AbstractMappingConfigSourceInterceptorTest {

    /**
     * Minimal concrete subclass used only to expose the protected {@link #getMapping()} method.
     */
    private static class TestInterceptor extends AbstractMappingConfigSourceInterceptor {
        TestInterceptor(Function<String, String> mapping) {
            super(mapping);
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // Not needed for the tests – return null.
            return null;
        }
    }

    /**
     * Simple {@link ConfigSourceInterceptorContext} implementation that returns a pre‑defined
     * iterator over configuration property names.  The {@code proceed} and {@code restart}
     * methods are not used by the interceptor logic we are testing, so they return {@code null}.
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
    public void testIdentityMappingWhenFunctionIsNull() {
        // Mapping function is null → should fallback to identity.
        TestInterceptor interceptor = new TestInterceptor(null);

        List<String> original = Arrays.asList("alpha", "beta", "gamma");
        SimpleContext ctx = new SimpleContext(original);

        Set<String> result = toSet(interceptor.iterateNames(ctx));

        // Expect exactly the original names, no duplicates, no extra entries.
        assertThat(result, containsInAnyOrder("alpha", "beta", "gamma"));
        assertEquals(original.size(), result.size());
    }

    @Test
    public void testCustomFunctionMappingAddsMappedNames() {
        // Map "a" → "alpha", "b" → "beta", "c" → null (null should be ignored)
        Map<String, String> map = new HashMap<>();
        map.put("a", "alpha");
        map.put("b", "beta");
        map.put("c", null);
        Function<String, String> fn = name -> map.getOrDefault(name, name);

        TestInterceptor interceptor = new TestInterceptor(fn);

        List<String> original = Arrays.asList("a", "b", "c", "d");
        SimpleContext ctx = new SimpleContext(original);

        Set<String> result = toSet(interceptor.iterateNames(ctx));

        // Expected set: original names + mapped names where mapping is non‑null
        Set<String> expected = new HashSet<>(original);
        expected.add("alpha"); // from "a"
        expected.add("beta");  // from "b"
        // "c" maps to null → no extra entry
        // "d" maps to itself (identity) → already present

        assertThat(result, is(expected));
    }

    @Test
    public void testMapConstructorUsesProvidedMappings() {
        // Constructor that receives a Map should behave like the Function version.
        Map<String, String> mappings = new HashMap<>();
        mappings.put("x", "ex");
        mappings.put("y", "why");
        // "z" not present → identity

        TestInterceptor interceptor = new TestInterceptor(mappings);

        List<String> original = Arrays.asList("x", "y", "z");
        SimpleContext ctx = new SimpleContext(original);

        Set<String> result = toSet(interceptor.iterateNames(ctx));

        Set<String> expected = new HashSet<>(original);
        expected.add("ex");
        expected.add("why");

        assertThat(result, is(expected));
    }

    @Test
    public void testDuplicateNamesAreEliminated() {
        // Mapping "dup" → "original". Both appear in the original list.
        Map<String, String> mappings = Collections.singletonMap("dup", "original");
        TestInterceptor interceptor = new TestInterceptor(mappings);

        List<String> original = Arrays.asList("original", "dup");
        SimpleContext ctx = new SimpleContext(original);

        Set<String> result = toSet(interceptor.iterateNames(ctx));

        // The set should contain only "original" and "dup" (no second "original")
        Set<String> expected = new HashSet<>(Arrays.asList("original", "dup"));
        assertThat(result, is(expected));
    }

    @Test
    public void testGetMappingReturnsExactFunctionInstance() {
        Function<String, String> fn = s -> s.toUpperCase();
        TestInterceptor interceptor = new TestInterceptor(fn);

        // The returned function must be the same instance we passed in.
        assertSame(fn, interceptor.getMapping());
    }

    /**
     * Helper that consumes an {@link Iterator} into a {@link Set}.
     */
    private static Set<String> toSet(Iterator<String> iterator) {
        Set<String> set = new HashSet<>();
        while (iterator.hasNext()) {
            set.add(iterator.next());
        }
        return set;
    }
}
