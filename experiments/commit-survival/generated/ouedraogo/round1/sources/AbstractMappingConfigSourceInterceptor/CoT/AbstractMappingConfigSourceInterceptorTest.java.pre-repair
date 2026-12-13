package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.function.Function;

/**
 * Test suite for {@link AbstractMappingConfigSourceInterceptor}.
 * The abstract class is exercised via a minimal concrete subclass that
 * implements the {@code getValue} method (which is not used by the tests).
 */
public class AbstractMappingConfigSourceInterceptorTest {

    /** Simple concrete implementation used only to test the protected behaviour. */
    private static class TestInterceptor extends AbstractMappingConfigSourceInterceptor {
        TestInterceptor(Function<String, String> mapping) {
            super(mapping);
        }

        TestInterceptor(Map<String, String> mappings) {
            super(mappings);
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // Not needed for the current tests
            return null;
        }
    }

    /** Minimal {@link ConfigSourceInterceptorContext} implementation for iteration tests. */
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

    /* -------------------------------------------------
     *  Public methods extracted from AbstractMappingConfigSourceInterceptor
     * -------------------------------------------------
     *
     * 1. AbstractMappingConfigSourceInterceptor(Function<String,String> mapping)
     * 2. AbstractMappingConfigSourceInterceptor(Map<String,String> mappings)
     * 3. Iterator<String> iterateNames(ConfigSourceInterceptorContext context)
     * 4. Function<String,String> getMapping()
     *
     * ------------------------------------------------- */

    /** 1. Constructor with a non‑null mapping function – basic behaviour test */
    @Test
    public void testConstructorWithFunction_NonNull() {
        Function<String, String> upper = String::toUpperCase;
        TestInterceptor interceptor = new TestInterceptor(upper);
        assertSame("The mapping function should be stored unchanged", upper, interceptor.getMapping());
    }

    /** 1. Constructor with a null mapping function – should fallback to identity */
    @Test
    public void testConstructorWithFunction_NullFallsBackToIdentity() {
        TestInterceptor interceptor = new TestInterceptor(null);
        Function<String, String> mapping = interceptor.getMapping();
        assertNotNull("Mapping function must never be null", mapping);
        assertEquals("Identity mapping should return the same value", "test", mapping.apply("test"));
    }

    /** 2. Constructor with a map – normal mapping */
    @Test
    public void testConstructorWithMap_Normal() {
        Map<String, String> map = new HashMap<>();
        map.put("a", "alpha");
        map.put("b", "beta");
        TestInterceptor interceptor = new TestInterceptor(map);
        Function<String, String> fn = interceptor.getMapping();
        assertEquals("alpha", fn.apply("a"));
        assertEquals("beta", fn.apply("b"));
        // unmapped key should return the key itself
        assertEquals("c", fn.apply("c"));
    }

    /** 2. Constructor with a null map – should throw NPE when the mapping is used */
    @Test(expected = NullPointerException.class)
    public void testConstructorWithMap_NullMap_ThrowsWhenUsed() {
        TestInterceptor interceptor = new TestInterceptor((Map<String, String>) null);
        // The mapping function itself is created successfully, but invoking it must fail
        interceptor.getMapping().apply("any");
    }

    /** 3. iterateNames – identity mapping (no additional names) */
    @Test
    public void testIterateNames_IdentityMapping() {
        TestInterceptor interceptor = new TestInterceptor(null); // identity mapping
        SimpleContext context = new SimpleContext(Arrays.asList("one", "two"));
        Set<String> result = toSet(interceptor.iterateNames(context));
        assertEquals("Should contain exactly the original names", new HashSet<>(Arrays.asList("one", "two")), result);
    }

    /** 3. iterateNames – mapping adds a new distinct name */
    @Test
    public void testIterateNames_AddsMappedName() {
        Function<String, String> fn = name -> {
            if (name.equals("a")) return "alpha";
            return null; // no mapping for other names
        };
        TestInterceptor interceptor = new TestInterceptor(fn);
        SimpleContext context = new SimpleContext(Arrays.asList("a", "b"));
        Set<String> result = toSet(interceptor.iterateNames(context));
        Set<String> expected = new HashSet<>(Arrays.asList("a", "alpha", "b"));
        assertEquals("Mapped name should be added when mapping is non‑null", expected, result);
    }

    /** 3. iterateNames – mapping returns the same name (no duplicate) */
    @Test
    public void testIterateNames_MappingReturnsSameName_NoDuplicate() {
        Function<String, String> fn = name -> name; // returns the same name
        TestInterceptor interceptor = new TestInterceptor(fn);
        SimpleContext context = new SimpleContext(Collections.singletonList("x"));
        Set<String> result = toSet(interceptor.iterateNames(context));
        assertEquals("Result should contain only one entry despite mapping returning the same name",
                Collections.singleton("x"), result);
    }

    /** 3. iterateNames – empty underlying iterator */
    @Test
    public void testIterateNames_EmptyUnderlyingIterator() {
        TestInterceptor interceptor = new TestInterceptor(null);
        SimpleContext context = new SimpleContext(Collections.emptyList());
        Set<String> result = toSet(interceptor.iterateNames(context));
        assertTrue("Result should be empty when context provides no names", result.isEmpty());
    }

    /** Helper to collect an Iterator into a Set */
    private static Set<String> toSet(Iterator<String> iterator) {
        Set<String> set = new HashSet<>();
        while (iterator.hasNext()) {
            set.add(iterator.next());
        }
        return set;
    }
}
