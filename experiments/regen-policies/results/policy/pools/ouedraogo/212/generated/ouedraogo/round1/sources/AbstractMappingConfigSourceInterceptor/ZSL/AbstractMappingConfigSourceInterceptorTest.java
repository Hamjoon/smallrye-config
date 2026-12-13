package io.smallrye.config;

import io.smallrye.config.AbstractMappingConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.*;
import java.util.function.Function;

/**
 * Comprehensive tests for {@link AbstractMappingConfigSourceInterceptor}.
 * <p>
 * The abstract class is exercised through a minimal concrete implementation
 * defined inside the test class. The tests focus on the mapping logic used
 * by {@link #iterateNames(ConfigSourceInterceptorContext)} and on the
 * {@link #getMapping()} accessor.
 */
public class AbstractMappingConfigSourceInterceptorTest {

    /**
     * Minimal concrete subclass that simply returns {@code null} for {@code getValue}.
     * This allows us to instantiate the abstract class without influencing the
     * behaviour under test (the mapping iterator).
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
            // Not relevant for iterator tests.
            return null;
        }
    }

    /**
     * Helper to create a mocked {@link ConfigSourceInterceptorContext}
     * that yields the supplied names via {@link ConfigSourceInterceptorContext#iterateNames()}.
     */
    private ConfigSourceInterceptorContext mockContextWithNames(String... names) {
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        Iterator<String> iterator = Arrays.asList(names).iterator();
        Mockito.when(ctx.iterateNames()).thenReturn(iterator);
        // The other methods are not used in these tests.
        return ctx;
    }

    @Test
    public void testIdentityMappingViaNullFunction() {
        // Mapping function is null → should default to identity.
        DummyInterceptor interceptor = new DummyInterceptor((Function<String, String>) null);
        ConfigSourceInterceptorContext ctx = mockContextWithNames("alpha", "beta", "gamma");

        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        while (it.hasNext()) {
            result.add(it.next());
        }

        // Expect the names unchanged and no duplicates.
        assertEquals(Arrays.asList("alpha", "beta", "gamma"), result);
        // getMapping should be identity – verify by applying it.
        Function<String, String> identity = interceptor.getMapping();
        assertSame("Identity function should return the same instance", Function.identity(), identity);
        assertEquals("alpha", identity.apply("alpha"));
    }

    @Test
    public void testMappingViaMapSingleReplacement() {
        // Map that replaces "foo" with "bar".
        Map<String, String> map = new HashMap<>();
        map.put("foo", "bar");
        DummyInterceptor interceptor = new DummyInterceptor(map);
        ConfigSourceInterceptorContext ctx = mockContextWithNames("foo", "baz");

        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        while (it.hasNext()) {
            result.add(it.next());
        }

        // Expected order: original "foo", then mapped "bar", then untouched "baz".
        assertEquals(Arrays.asList("foo", "bar", "baz"), result);
    }

    @Test
    public void testMappingViaMapMultipleReplacementsAndIdentity() {
        Map<String, String> map = new HashMap<>();
        map.put("one", "uno");
        map.put("two", "dos");
        // "three" is not mapped, should stay as is.
        DummyInterceptor interceptor = new DummyInterceptor(map);
        ConfigSourceInterceptorContext ctx = mockContextWithNames("one", "two", "three");

        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        while (it.hasNext()) {
            result.add(it.next());
        }

        // Order: each original name followed by its mapped counterpart if different.
        assertEquals(Arrays.asList("one", "uno", "two", "dos", "three"), result);
    }

    @Test
    public void testMappingViaCustomFunction() {
        // Function that upper‑cases names starting with 'a', otherwise identity.
        Function<String, String> upperA = name -> name.startsWith("a") ? name.toUpperCase() : name;
        DummyInterceptor interceptor = new DummyInterceptor(upperA);
        ConfigSourceInterceptorContext ctx = mockContextWithNames("apple", "banana", "apricot", "cherry");

        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        while (it.hasNext()) {
            result.add(it.next());
        }

        // Expected: original "apple", then "APPLE", original "banana", original "apricot", then "APRICOT", original "cherry"
        assertEquals(Arrays.asList("apple", "APPLE", "banana", "apricot", "APRICOT", "cherry"), result);
    }

    @Test
    public void testHasNextBehaviourWithPendingMappedName() {
        // Simple map that changes "x" → "y".
        Map<String, String> map = Collections.singletonMap("x", "y");
        DummyInterceptor interceptor = new DummyInterceptor(map);
        ConfigSourceInterceptorContext ctx = mockContextWithNames("x", "z");

        Iterator<String> it = interceptor.iterateNames(ctx);

        // First call – should have next.
        assertTrue(it.hasNext());
        assertEquals("x", it.next()); // returns original, caches "y"

        // After returning original, hasNext must still be true because cached "y" exists.
        assertTrue(it.hasNext());
        assertEquals("y", it.next()); // consumes cached value.

        // Now iterator should move to "z".
        assertTrue(it.hasNext());
        assertEquals("z", it.next());

        // No more elements.
        assertFalse(it.hasNext());
    }

    @Test
    public void testGetMappingReturnsSuppliedFunction() {
        Function<String, String> custom = s -> s + "_suffix";
        DummyInterceptor interceptor = new DummyInterceptor(custom);
        assertSame("The mapping function returned by getMapping should be the same instance supplied to the constructor",
                custom, interceptor.getMapping());
    }
}
