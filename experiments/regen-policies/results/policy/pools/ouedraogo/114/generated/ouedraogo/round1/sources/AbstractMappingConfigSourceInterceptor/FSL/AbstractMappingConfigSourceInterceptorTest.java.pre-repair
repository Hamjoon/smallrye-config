package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.function.Function;

/**
 * Tests for {@link AbstractMappingConfigSourceInterceptor}.
 *
 * The tests instantiate a concrete subclass (since the class under test is abstract)
 * and provide a simple {@link ConfigSourceInterceptorContext} implementation that
 * supplies a deterministic list of names. The behaviour of the iterator returned by
 * {@code iterateNames} is verified for the following scenarios:
 *
 * <ul>
 *   <li>Identity mapping (null mapping function) – the iterator should return the
 *       original names unchanged and never produce a “mapped” name.</li>
 *   <li>Explicit map‑based mapping where some names are transformed – the iterator
 *       must return the original name followed by the mapped name for each transformed
 *       entry, while leaving unchanged entries untouched.</li>
 *   <li>Verification that {@code getMapping()} returns the function supplied to the
 *       constructor.</li>
 * </ul>
 *
 * No mocking of SmallRye interfaces is performed; instead minimal concrete
 * implementations are used in the test code.
 */
public class AbstractMappingConfigSourceInterceptorTest {

    /** Simple concrete implementation of the abstract class, only {@code getValue} is required. */
    private static final class TestInterceptor extends AbstractMappingConfigSourceInterceptor {
        TestInterceptor(Function<String, String> mapping) {
            super(mapping);
        }

        TestInterceptor(Map<String, String> mappings) {
            super(mappings);
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // Not needed for iterator tests – return null.
            return null;
        }
    }

    /** Minimal {@link ConfigSourceInterceptorContext} needed for iterator tests. */
    private static final class SimpleContext implements ConfigSourceInterceptorContext {
        private final List<String> names;

        SimpleContext(List<String> names) {
            this.names = new ArrayList<>(names);
        }

        @Override
        public ConfigValue proceed(String name) {
            throw new UnsupportedOperationException("Not used in these tests");
        }

        @Override
        public ConfigValue restart(String name) {
            throw new UnsupportedOperationException("Not used in these tests");
        }

        @Override
        public Iterator<String> iterateNames() {
            // Return a fresh iterator each call – matches the contract of the real context.
            return names.iterator();
        }
    }

    @Test
    public void iterateNames_identityMapping_returnsOriginalNamesOnly() {
        // Arrange – a context that yields three names.
        List<String> original = List.of("alpha", "beta", "gamma");
        ConfigSourceInterceptorContext ctx = new SimpleContext(original);

        // Use the constructor that receives a null mapping (should fall back to identity).
        AbstractMappingConfigSourceInterceptor interceptor = new TestInterceptor((Function<String, String>) null);

        // Act – collect the iterator output.
        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        while (it.hasNext()) {
            result.add(it.next());
        }

        // Assert – the result must be exactly the original list, order preserved.
        assertEquals("Iterator should return the original names unchanged", original, result);
        // Also verify that the mapping function is indeed identity.
        assertSame("Mapping function should be identity when null is supplied",
                Function.identity(), interceptor.getMapping());
    }

    @Test
    public void iterateNames_mapBasedMapping_transformsSelectedNames() {
        // Arrange – underlying names and a map that changes two of them.
        List<String> underlying = List.of("a", "b", "c");
        Map<String, String> map = new HashMap<>();
        map.put("a", "alpha");
        // "b" is intentionally left unmapped (identity)
        map.put("c", "charlie");

        ConfigSourceInterceptorContext ctx = new SimpleContext(underlying);
        AbstractMappingConfigSourceInterceptor interceptor = new TestInterceptor(map);

        // Act – iterate and collect.
        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> observed = new ArrayList<>();
        while (it.hasNext()) {
            observed.add(it.next());
        }

        // Expected order:
        // for "a" -> original "a" then mapped "alpha"
        // for "b" -> unchanged "b"
        // for "c" -> original "c" then mapped "charlie"
        List<String> expected = List.of("a", "alpha", "b", "c", "charlie");
        assertEquals("Iterator should emit original name followed by mapped name when mapping differs",
                expected, observed);
    }

    @Test
    public void iterateNames_mapFunctionReturnsSameValue_noExtraElements() {
        // Arrange – a mapping function that always returns the input unchanged.
        Function<String, String> identityFn = Function.identity();
        List<String> names = List.of("x", "y", "z");
        ConfigSourceInterceptorContext ctx = new SimpleContext(names);
        AbstractMappingConfigSourceInterceptor interceptor = new TestInterceptor(identityFn);

        // Act
        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        while (it.hasNext()) {
            result.add(it.next());
        }

        // Assert – result must be identical to the source list.
        assertEquals("When mapping function returns the same value, iterator should not produce extra entries",
                names, result);
    }

    @Test
    public void getMapping_returnsSuppliedFunction() {
        // Arrange – a custom mapping function.
        Function<String, String> upper = String::toUpperCase;
        AbstractMappingConfigSourceInterceptor interceptor = new TestInterceptor(upper);

        // Act & Assert
        assertSame("getMapping should return the exact function supplied to the constructor",
                upper, interceptor.getMapping());
    }

    @Test
    public void iterateNames_multipleConsecutiveMappedNames_behavesCorrectly() {
        // Arrange – underlying names where each maps to a distinct new name.
        List<String> underlying = List.of("one", "two", "three");
        Map<String, String> map = Map.of(
                "one", "uno",
                "two", "dos",
                "three", "tres"
        );
        ConfigSourceInterceptorContext ctx = new SimpleContext(underlying);
        AbstractMappingConfigSourceInterceptor interceptor = new TestInterceptor(map);

        // Act
        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> observed = new ArrayList<>();
        while (it.hasNext()) {
            observed.add(it.next());
        }

        // Expected: each original name followed by its mapped counterpart.
        List<String> expected = List.of("one", "uno", "two", "dos", "three", "tres");
        assertEquals("Iterator must correctly interleave original and mapped names for consecutive mappings",
                expected, observed);
    }
}
