package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.function.Function;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class AbstractMappingConfigSourceInterceptor_getMapping_Test {

    /**
     * Simple concrete implementation for testing purposes.
     */
    private static class TestInterceptor extends AbstractMappingConfigSourceInterceptor {

        TestInterceptor(Function<String, String> mapping) {
            super(mapping);
        }

        TestInterceptor(Map<String, String> mappings) {
            super(mappings);
        }

        // The abstract methods are not needed for the getMapping tests,
        // so we provide minimal (dummy) implementations.
        @Override
        public Iterator<String> iterateNames(ConfigSourceInterceptorContext context) {
            return Collections.emptyIterator();
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }
    }

    private static Stream<Arguments> mappingTransformationProvider() {
        return Stream.of(Arguments.of(// identity
        (Function<String, String>) s -> s, "test", "test", "Identity mapping should return the original string"), Arguments.of(// upper‑case
        (Function<String, String>) String::toUpperCase, "abc", "ABC", "Upper‑case mapping should convert input to upper case"), Arguments.of(// prefix
        (Function<String, String>) s -> "prefix_" + s, "key", "prefix_key", "Prefix mapping should prepend \"prefix_\" to the input"));
    }

    @Test
    void getMapping_returnsProvidedFunction() {
        Function<String, String> upper = s -> s.toUpperCase();
        TestInterceptor interceptor = new TestInterceptor(upper);
        assertEquals("HELLO", interceptor.getMapping().apply("hello"), "The mapping function should convert the input to upper case");
    }

    @Test
    void getMapping_nullFunctionFallsBackToIdentity() {
        // The constructor is expected to replace a null function with Function.identity().
        TestInterceptor interceptor = new TestInterceptor((Function<String, String>) null);
        assertEquals("identity", interceptor.getMapping().apply("identity"), "When a null function is supplied the identity function should be used");
    }

    @Test
    void getMapping_createdFromMapBehavesAccordingToEntries() {
        Map<String, String> map = new HashMap<>();
        map.put("key1", "value1");
        map.put("key2", "value2");
        TestInterceptor interceptor = new TestInterceptor(map);
        assertEquals("value1", interceptor.getMapping().apply("key1"), "Should return the mapped value for an existing key");
        assertEquals("value2", interceptor.getMapping().apply("key2"), "Should return the mapped value for another existing key");
        assertEquals("unknown", interceptor.getMapping().apply("unknown"), "Should return the original name when no mapping exists");
    }

    @Test
    void testGetMappingReturnsProvidedFunction() {
        // A function that always returns the same constant value.
        Function<String, String> constant = s -> "mappedValue";
        TestInterceptor interceptor = new TestInterceptor(constant);
        // Verify that the returned Function is the *same* instance.
        assertSame(constant, interceptor.getMapping(), "getMapping() should return the exact Function instance supplied to the constructor");
        // Verify functional behaviour.
        assertEquals("mappedValue", interceptor.getMapping().apply("originalKey"), "The mapping function should return the expected constant value");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("mappingTransformationProvider")
    void testGetMappingFunctionTransformsInput(Function<String, String> mapping, String input, String expected, String description) {
        TestInterceptor interceptor = new TestInterceptor(mapping);
        assertEquals(expected, interceptor.getMapping().apply(input), description);
    }

    @Test
    void testGetMappingFunctionReturnsNull() {
        Function<String, String> nullReturning = s -> null;
        TestInterceptor interceptor = new TestInterceptor(nullReturning);
        assertNull(interceptor.getMapping().apply("anyKey"), "A mapping function that returns null should yield null for any input");
    }

    @Test
    void testGetMappingFunctionThrowsException() {
        Function<String, String> exceptionThrowing = s -> {
            throw new IllegalArgumentException("Deliberate exception");
        };
        TestInterceptor interceptor = new TestInterceptor(exceptionThrowing);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> interceptor.getMapping().apply("trigger"), "Invoking a mapping function that throws should propagate the exception");
        assertEquals("Deliberate exception", thrown.getMessage(), "Exception message should match the one thrown by the mapping function");
    }

    @Test
    void testGetMappingImmutability() throws Exception {
        Function<String, String> original = s -> "original:" + s;
        TestInterceptor interceptor = new TestInterceptor(original);
        // Capture behaviour before any reflective tampering.
        String before = interceptor.getMapping().apply("value");
        assertEquals("original:value", before, "Behaviour before reflection should be as defined");
        // Attempt to replace the private final field via reflection.
        Field mappingField = AbstractMappingConfigSourceInterceptor.class.getDeclaredField("mapping");
        mappingField.setAccessible(true);
        // Because the field is final, setting a new value may succeed on some JVMs but should not affect
        // the already captured Function reference returned by getMapping(). We deliberately try to set it
        // to a different function and then verify the observable behaviour.
        Function<String, String> malicious = s -> "malicious:" + s;
        try {
            mappingField.set(interceptor, malicious);
        } catch (IllegalAccessException | IllegalArgumentException e) {
            // Expected on strict JVMs – if we cannot modify the field, the test still passes.
        }
        // Retrieve the function again and ensure it is still the original instance.
        Function<String, String> retrieved = interceptor.getMapping();
        assertSame(original, retrieved, "Even after a reflective attempt, getMapping() should still return the original Function instance");
        // Behaviour must remain unchanged.
        String after = retrieved.apply("value");
        assertEquals("original:value", after, "Behaviour after reflective tampering must remain identical to the original mapping");
    }
}