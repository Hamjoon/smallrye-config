package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.Function;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicReference;
// import org.eclipse.microprofile.config.spi.ConfigValue;

@ExtendWith(MockitoExtension.class)
class AbstractMappingConfigSourceInterceptor_getMapping_Test {

    @Mock
    Function<String, String> // used in one of the tests
    mockFunction;

    /**
     * Simple concrete subclass that only needs to expose the protected {@code getMapping()} method.
     */
    private static class TestInterceptor extends AbstractMappingConfigSourceInterceptor {

        TestInterceptor(Function<String, String> mapping) {
            super(mapping);
        }

        TestInterceptor(Map<String, String> mappings) {
            super(mappings);
        }

        // The abstract method from ConfigSourceInterceptor – not needed for these tests.
        @Override
        public Iterator<String> iterateNames(ConfigSourceInterceptorContext context) {
            return Collections.emptyIterator();
        }

        // Required abstract method from ConfigSourceInterceptor; not used in the tests.
        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }
    }

    @Test
    void getMapping_returnsProvidedFunction_whenNonNullFunctionGiven() {
        // GIVEN
        when(mockFunction.apply("key")).thenReturn("value");
        TestInterceptor interceptor = new TestInterceptor(mockFunction);
        // WHEN
        Function<String, String> mapping = interceptor.getMapping();
        // THEN
        assertSame(mockFunction, mapping, "The mapping function returned should be the same instance that was supplied");
        assertEquals("value", mapping.apply("key"));
        verify(mockFunction, times(1)).apply("key");
    }

    @Test
    void getMapping_returnsIdentityFunction_whenNullFunctionGiven() {
        // GIVEN
        TestInterceptor interceptor = new TestInterceptor((Function<String, String>) null);
        // WHEN
        Function<String, String> mapping = interceptor.getMapping();
        // THEN
        assertNotNull(mapping, "Mapping should never be null");
        String input = "someName";
        assertEquals(input, mapping.apply(input), "Identity function should return the input unchanged");
    }

    @Test
    void getMapping_behavesAccordingToMapConstructor() {
        // GIVEN
        Map<String, String> map = new HashMap<>();
        map.put("original", "mapped");
        map.put("foo", "bar");
        TestInterceptor interceptor = new TestInterceptor(map);
        // WHEN
        Function<String, String> mapping = interceptor.getMapping();
        // THEN
        assertEquals("mapped", mapping.apply("original"));
        assertEquals("bar", mapping.apply("foo"));
        // key not present in the map should be returned unchanged
        assertEquals("unknown", mapping.apply("unknown"));
    }

    @Test
    void getMapping_isImmutableField_whenAttemptToReplaceViaReflection() throws Exception {
        // GIVEN
        TestInterceptor interceptor = new TestInterceptor(mockFunction);
        Function<String, String> original = interceptor.getMapping();
        // WHEN / THEN
        Field mappingField = AbstractMappingConfigSourceInterceptor.class.getDeclaredField("mapping");
        mappingField.setAccessible(true);
        // Attempt to replace the final field – should throw IllegalAccessException
        assertThrows(IllegalAccessException.class, () -> mappingField.set(interceptor, (Function<String, String>) s -> "new"), "Replacing the final 'mapping' field via reflection must fail");
        // Ensure the original function is still intact
        assertSame(original, interceptor.getMapping(), "The mapping function instance should remain unchanged after the failed reflection attempt");
    }

    @Test
    void getMapping_multipleCallsReturnSameInstance() {
        // GIVEN
        TestInterceptor interceptor = new TestInterceptor(mockFunction);
        // WHEN
        Function<String, String> firstCall = interceptor.getMapping();
        Function<String, String> secondCall = interceptor.getMapping();
        // THEN
        assertSame(firstCall, secondCall, "Subsequent calls to getMapping() must return the same Function instance");
    }

    @Test
    void getMapping_mutableCapturedStateReflectedInSubsequentCalls() {
        // GIVEN: mutable holder with initial value "A"
        AtomicReference<String> holder = new AtomicReference<>("A");
        Function<String, String> mutableFunction = key -> holder.get();
        TestInterceptor interceptor = new TestInterceptor(mutableFunction);
        Function<String, String> mapping = interceptor.getMapping();
        // THEN: initial state
        assertEquals("A", mapping.apply("anyKey"), "Mapping should reflect the holder's initial value");
        // WHEN: change holder's value
        holder.set("B");
        // THEN: updated state is visible
        assertEquals("B", mapping.apply("anyKey"), "Mapping should reflect the holder's updated value");
    }

    @Test
    void getMapping_functionMayReturnNull() {
        // GIVEN: function that returns null for a specific key
        Function<String, String> nullReturningFunction = key -> "nullKey".equals(key) ? null : key;
        TestInterceptor interceptor = new TestInterceptor(nullReturningFunction);
        Function<String, String> mapping = interceptor.getMapping();
        // THEN
        assertNull(mapping.apply("nullKey"), "Mapping should return null for the designated key");
        assertEquals("other", mapping.apply("other"), "Mapping should behave normally for other keys");
    }

    @Test
    void getMapping_functionExceptionPropagates() {
        // GIVEN: function that throws IllegalStateException for key "boom"
        Function<String, String> explodingFunction = key -> {
            if ("boom".equals(key)) {
                throw new IllegalStateException("boom!");
            }
            return key;
        };
        TestInterceptor interceptor = new TestInterceptor(explodingFunction);
        Function<String, String> mapping = interceptor.getMapping();
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> mapping.apply("boom"), "Exception from the underlying function must propagate unchanged");
        assertEquals("boom!", thrown.getMessage());
    }

    @Test
    void getMapping_identityBehaviorWhenKeyNotMapped() {
        // GIVEN: function that maps "foo" → "bar" and otherwise returns the key unchanged
        Function<String, String> identityWithMapping = key -> "foo".equals(key) ? "bar" : key;
        TestInterceptor interceptor = new TestInterceptor(identityWithMapping);
        Function<String, String> mapping = interceptor.getMapping();
        // THEN: known mapping
        assertEquals("bar", mapping.apply("foo"), "Mapped key should return its mapped value");
        // THEN: unknown key should be returned unchanged (identity)
        assertEquals("unknown", mapping.apply("unknown"), "Unmapped key should be returned unchanged");
    }

    @Test
    void getMapping_returnsExactSameFunctionInstanceProvided() {
        // GIVEN
        Function<String, String> specificFunction = s -> s.toUpperCase();
        TestInterceptor interceptor = new TestInterceptor(specificFunction);
        // WHEN
        Function<String, String> returned = interceptor.getMapping();
        // THEN
        assertSame(specificFunction, returned, "The Function instance returned by getMapping() must be the exact same object supplied at construction");
    }
}