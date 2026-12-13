package io.smallrye.config;

import io.smallrye.config.AbstractMappingConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import java.util.*;
import java.util.function.Function;

import static org.junit.Assert.*;

public class AbstractMappingConfigSourceInterceptorTest {

    /** Simple concrete subclass exposing the protected getMapping() method. */
    private static class TestInterceptor extends AbstractMappingConfigSourceInterceptor {
        TestInterceptor(Function<String, String> mapping) {
            super(mapping);
        }

        TestInterceptor(Map<String, String> mappings) {
            super(mappings);
        }

        /** Expose protected mapping for assertions. */
        Function<String, String> exposeMapping() {
            return super.getMapping();
        }
    }

    /** Minimal ConfigSourceInterceptorContext implementation needed for iterator tests. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final List<String> names;

        SimpleContext(List<String> names) {
            this.names = names;
        }

        @Override
        public ConfigValue proceed(String name) {
            throw new UnsupportedOperationException("Not needed for these tests");
        }

        @Override
        public ConfigValue restart(String name) {
            throw new UnsupportedOperationException("Not needed for these tests");
        }

        @Override
        public Iterator<String> iterateNames() {
            return names.iterator();
        }
    }

    // -------------------------------------------------------------------------
    //  Public method signatures extracted from AbstractMappingConfigSourceInterceptor
    // -------------------------------------------------------------------------
    // 1. AbstractMappingConfigSourceInterceptor(Function<String,String> mapping)
    // 2. AbstractMappingConfigSourceInterceptor(Map<String,String> mappings)
    // 3. Iterator<String> iterateNames(ConfigSourceInterceptorContext context)
    // 4. protected Function<String,String> getMapping()
    // -------------------------------------------------------------------------

    // ------------------------------
    //  Basic functionality tests
    // ------------------------------

    @Test
    public void testConstructorWithNullMappingUsesIdentity() {
        TestInterceptor interceptor = new TestInterceptor((Function<String, String>) null);
        Function<String, String> fn = interceptor.exposeMapping();
        assertEquals("identity should return the same value", "testKey", fn.apply("testKey"));
    }

    @Test
    public void testConstructorWithMapMapping() {
        Map<String, String> map = new HashMap<>();
        map.put("alpha", "beta");
        map.put("gamma", "delta");
        TestInterceptor interceptor = new TestInterceptor(map);

        Function<String, String> fn = interceptor.exposeMapping();
        assertEquals("beta", fn.apply("alpha"));
        assertEquals("delta", fn.apply("gamma"));
        // unmapped key should be returned unchanged
        assertEquals("unchanged", fn.apply("unchanged"));
    }

    @Test
    public void testIterateNamesWithIdentityMapping() {
        List<String> sourceNames = Arrays.asList("one", "two", "three");
        SimpleContext context = new SimpleContext(sourceNames);
        TestInterceptor interceptor = new TestInterceptor((Function<String, String>) Function.identity());

        Iterator<String> it = interceptor.iterateNames(context);
        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        assertEquals(sourceNames, collected);
    }

    @Test
    public void testIterateNamesWithMappingChanges() {
        Map<String, String> map = new HashMap<>();
        map.put("a", "b");
        map.put("c", "d");
        TestInterceptor interceptor = new TestInterceptor(map);

        List<String> sourceNames = Arrays.asList("a", "c", "e");
        SimpleContext context = new SimpleContext(sourceNames);

        Iterator<String> it = interceptor.iterateNames(context);
        List<String> expected = Arrays.asList("a", "b", "c", "d", "e");
        List<String> actual = new ArrayList<>();
        while (it.hasNext()) {
            actual.add(it.next());
        }
        assertEquals(expected, actual);
    }

    @Test
    public void testIterateNamesEmptyContext() {
        SimpleContext emptyContext = new SimpleContext(Collections.emptyList());
        TestInterceptor interceptor = new TestInterceptor((Function<String, String>) Function.identity());

        Iterator<String> it = interceptor.iterateNames(emptyContext);
        assertFalse("Iterator should have no elements", it.hasNext());
    }

    // ------------------------------------
    //  Edge cases & exception handling
    // ------------------------------------

    @Test
    public void testIterateNamesMappingReturnsSameValueDoesNotDuplicate() {
        // Mapping that returns the same value for a given key should not produce an extra element.
        Map<String, String> map = new HashMap<>();
        map.put("x", "x"); // explicit same mapping
        TestInterceptor interceptor = new TestInterceptor(map);

        SimpleContext context = new SimpleContext(Collections.singletonList("x"));
        Iterator<String> it = interceptor.iterateNames(context);
        List<String> result = new ArrayList<>();
        while (it.hasNext()) {
            result.add(it.next());
        }
        // Should contain only one occurrence of "x"
        assertEquals(Collections.singletonList("x"), result);
    }

    @Test
    public void testIterateNamesMappingReturnsNullThrowsNPE() {
        // Mapping that returns null should cause a NullPointerException when name.equals(mappedName) is evaluated.
        Function<String, String> nullReturningMapping = new Function<String, String>() {
            @Override
            public String apply(String s) {
                return null;
            }
        };
        TestInterceptor interceptor = new TestInterceptor(nullReturningMapping);
        SimpleContext context = new SimpleContext(Collections.singletonList("any"));

        Iterator<String> it = interceptor.iterateNames(context);
        try {
            it.next(); // this call triggers the NPE inside the iterator implementation
            fail("Expected NullPointerException due to mapping returning null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    @Test
    public void testHasNextBehaviourWhenMappedNameIsPending() {
        // Ensure that hasNext() reports true when a mapped name is stored but the underlying iterator is exhausted.
        Map<String, String> map = new HashMap<>();
        map.put("first", "second");
        TestInterceptor interceptor = new TestInterceptor(map);

        SimpleContext context = new SimpleContext(Collections.singletonList("first"));
        Iterator<String> it = interceptor.iterateNames(context);

        // First call returns the original name
        assertTrue(it.hasNext());
        assertEquals("first", it.next());

        // Underlying iterator is now exhausted, but mappedName ("second") is pending
        assertTrue("hasNext should be true because a mapped name is pending", it.hasNext());
        assertEquals("second", it.next());

        // Now everything is consumed
        assertFalse(it.hasNext());
    }

    @Test
    public void testConstructorWithMapNullArgumentBehavesAsIdentity() {
        // Passing a null map to the map‑based constructor should behave like the identity function.
        TestInterceptor interceptor = new TestInterceptor((Map<String, String>) null);
        Function<String, String> fn = interceptor.exposeMapping();
        assertEquals("identity should return the same value", "someKey", fn.apply("someKey"));
    }
}
