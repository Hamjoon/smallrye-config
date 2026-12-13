package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.io.IOException;
import java.lang.reflect.UndeclaredThrowableException;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_getConverterInstance_Test {

    // -----------------------------------------------------------------------
    @Mock
    SmallRyeConfig // the config passed to the context – behaviour is not needed
    mockConfig;

    @Mock
    SmallRyeConfigBuilder.MappingBuilder // used only in the constructor
    mockMappingBuilder;

    // -----------------------------------------------------------------------
    ConfigMappingContext context;

    /**
     * A very small {@link Converter} implementation used for the happy‑path test.
     */
    public static class DummyStringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            // identity conversion – the logic is irrelevant for this test
            return value;
        }
    }

    /**
     * Simple, public no‑arg converter – used for the happy‑path test.
     */
    public static class SimpleStringConverter implements Converter<String> {

        public SimpleStringConverter() {
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Abstract class – instantiation via reflection throws {@link InstantiationException}.
     */
    public static abstract class ThrowingInstantiationConverter implements Converter<String> {
        // No constructor – reflection will hit InstantiationException.
    }

    /**
     * No public no‑arg constructor – causes {@link NoSuchMethodException}.
     */
    public static class NoDefaultConstructorConverter implements Converter<String> {

        public NoDefaultConstructorConverter(String dummy) {
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Constructor throws a {@link RuntimeException}; it will be wrapped in
     *  {@link java.lang.reflect.InvocationTargetException} and then unwrapped by the method.
     */
    public static class RuntimeCauseConverter implements Converter<String> {

        public RuntimeCauseConverter() {
            throw new IllegalStateException("runtime cause");
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Constructor throws an {@link Error}; it should be re‑thrown directly.
     */
    public static class ErrorCauseConverter implements Converter<String> {

        public ErrorCauseConverter() {
            throw new AssertionError("error cause");
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Constructor throws a checked exception; the method must wrap it in
     *  {@link UndeclaredThrowableException}.
     */
    public static class CheckedCauseConverter implements Converter<String> {

        public CheckedCauseConverter() throws IOException {
            throw new IOException("checked cause");
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Constructor throws an unchecked exception directly (no wrapping needed).
     */
    public static class DirectRuntimeExceptionConverter implements Converter<String> {

        public DirectRuntimeExceptionConverter() {
            throw new IllegalArgumentException("direct runtime");
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Constructor throws an {@link Error} directly.
     */
    public static class DirectErrorConverter implements Converter<String> {

        public DirectErrorConverter() {
            throw new AssertionError("direct error");
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Converter that succeeds – used to verify that a previous failure is not cached.
     */
    public static class FlakyConverter implements Converter<String> {

        private static int attempts = 0;

        public FlakyConverter() {
            attempts++;
            if (attempts == 1) {
                // Simulate a failure that results in InstantiationError (abstract class trick)
                throw new RuntimeException("first attempt fails");
            }
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor of ConfigMappingContext iterates over two collections
        // obtained from the MappingBuilder.  Supplying empty collections prevents any
        // side‑effects while still exercising the code path we want to test.
        when(mockMappingBuilder.getMappingsInstances()).thenReturn(Collections.emptyMap());
        when(mockMappingBuilder.getMappings()).thenReturn(Collections.emptySet());
        // Create the context that will be used by each test method.
        context = new ConfigMappingContext(mockConfig, mockMappingBuilder);
    }

    // -----------------------------------------------------------------------
    @Test
    void getConverterInstance_shouldCreateAndCacheInstance() {
        // GIVEN – a fresh ConfigMappingContext (created in @BeforeEach)
        // WHEN – we request a converter instance for the first time
        Converter<String> firstInstance = context.getConverterInstance(DummyStringConverter.class);
        // THEN – an instance is returned and it is of the expected type
        assertNotNull(firstInstance, "Converter instance must not be null");
        assertTrue(firstInstance instanceof DummyStringConverter, "Returned instance should be of type DummyStringConverter");
        // WHEN – we request the same converter type again
        Converter<String> secondInstance = context.getConverterInstance(DummyStringConverter.class);
        // THEN – the same (cached) instance is returned, not a new one
        assertSame(firstInstance, secondInstance, "Subsequent calls must return the cached converter instance");
    }

    @Test
    void getConverterInstance_shouldCacheAcrossGenericParameters() {
        // First call with String generic type
        Converter<String> stringConv = context.getConverterInstance(SimpleStringConverter.class);
        // Second call with Integer generic type (raw class is the same)
        @SuppressWarnings("unchecked")
        Converter<Integer> intConv = (Converter<Integer>) (Converter<?>) context.getConverterInstance(SimpleStringConverter.class);
        assertSame(stringConv, intConv, "Cache key is the raw class, generic type is ignored");
    }

    @Test
    void getConverterInstance_shouldTranslateInstantiationException() {
        // The class is abstract → reflection throws InstantiationException
        assertThrows(InstantiationError.class, () -> context.getConverterInstance(ThrowingInstantiationConverter.class), "Expected InstantiationError when the class cannot be instantiated");
    }

    @Test
    void getConverterInstance_shouldTranslateNoSuchMethodException() {
        // No public no‑arg constructor → getConstructor() throws NoSuchMethodException
        assertThrows(NoSuchMethodError.class, () -> context.getConverterInstance(NoDefaultConstructorConverter.class), "Expected NoSuchMethodError when no default constructor is present");
    }

    @Test
    void getConverterInstance_shouldUnwrapRuntimeExceptionFromInvocationTargetException() {
        // Constructor throws IllegalStateException → should be re‑thrown directly
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> context.getConverterInstance(RuntimeCauseConverter.class));
        assertEquals("runtime cause", ex.getMessage());
    }

    @Test
    void getConverterInstance_shouldUnwrapErrorFromInvocationTargetException() {
        // Constructor throws AssertionError → should be re‑thrown directly
        AssertionError err = assertThrows(AssertionError.class, () -> context.getConverterInstance(ErrorCauseConverter.class));
        assertEquals("error cause", err.getMessage());
    }

    @Test
    void getConverterInstance_shouldWrapCheckedExceptionInUndeclaredThrowableException() {
        UndeclaredThrowableException ute = assertThrows(UndeclaredThrowableException.class, () -> context.getConverterInstance(CheckedCauseConverter.class));
        assertTrue(ute.getUndeclaredThrowable() instanceof IOException);
        assertEquals("checked cause", ute.getUndeclaredThrowable().getMessage());
    }

    @Test
    void getConverterInstance_shouldPropagateDirectRuntimeException() {
        // The constructor throws IllegalArgumentException directly (wrapped then unwrapped)
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> context.getConverterInstance(DirectRuntimeExceptionConverter.class));
        assertEquals("direct runtime", ex.getMessage());
    }

    @Test
    void getConverterInstance_shouldPropagateDirectError() {
        AssertionError err = assertThrows(AssertionError.class, () -> context.getConverterInstance(DirectErrorConverter.class));
        assertEquals("direct error", err.getMessage());
    }

    @Test
    void getConverterInstance_shouldThrowNullPointerExceptionForNullKey() {
        assertThrows(NullPointerException.class, () -> context.getConverterInstance(null), "IdentityHashMap does not accept null keys");
    }

    @Test
    void getConverterInstance_nonConverterClassShouldCauseClassCastException() {
        // String has a public no‑arg constructor; after instantiation the cast fails.
        @SuppressWarnings("unchecked")
        Class<? extends Converter<?>> stringAsConverter = (Class<? extends Converter<?>>) (Class<?>) String.class;
        assertThrows(ClassCastException.class, () -> context.getConverterInstance(stringAsConverter));
    }

    @Test
    void getConverterInstance_failureIsNotCached() {
        // First call – simulate failure (here we use a converter that throws RuntimeException)
        assertThrows(RuntimeException.class, () -> context.getConverterInstance(DirectRuntimeExceptionConverter.class));
        // Second call – should create a *new* instance (different identity) for the same class
        // because the previous attempt threw an exception and therefore was not cached.
        Converter<String> second = context.getConverterInstance(DirectRuntimeExceptionConverter.class);
        assertNotNull(second);
        assertTrue(second instanceof DirectRuntimeExceptionConverter);
    }
}
