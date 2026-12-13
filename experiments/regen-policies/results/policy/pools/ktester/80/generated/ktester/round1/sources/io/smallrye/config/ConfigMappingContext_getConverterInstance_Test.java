package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_getConverterInstance_Test {

    private ConfigMappingContext context;

    /**
     * Simple, well‑behaved converter with a public no‑arg constructor.
     */
    public static class SimpleStringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Abstract converter – instantiation should fail with InstantiationError.
     */
    public static abstract class AbstractStringConverter implements Converter<String> {
        // No implementation needed
    }

    /**
     * Converter without a public no‑arg constructor – should trigger NoSuchMethodError.
     */
    public static class NoPublicNoArgCtorConverter implements Converter<String> {

        private NoPublicNoArgCtorConverter() {
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Constructor throws a RuntimeException – the method should re‑throw it.
     */
    public static class RuntimeExceptionThrowingConverter implements Converter<String> {

        public RuntimeExceptionThrowingConverter() {
            throw new RuntimeException("boom");
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Constructor throws a checked IOException – should be wrapped in UndeclaredThrowableException.
     */
    public static class CheckedExceptionThrowingConverter implements Converter<String> {

        public CheckedExceptionThrowingConverter() throws java.io.IOException {
            throw new java.io.IOException("checked");
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Converter whose public no‑arg constructor is private – would cause IllegalAccessError
     *  (hard to reach without a security manager).
     */
    public static class PrivateConstructorConverter implements Converter<String> {

        private PrivateConstructorConverter() {
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Constructor throws an Error – the method should re‑throw the Error.
     */
    public static class ErrorThrowingConverter implements Converter<String> {

        public ErrorThrowingConverter() {
            throw new AssertionError("fatal");
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Dummy converter used for successful creation tests.
     */
    public static class DummyConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Another dummy converter to verify distinct caching per type.
     */
    public static class AnotherDummyConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    /**
     * Converter that succeeds once and then throws on any subsequent construction attempt.
     */
    public static class ThrowOnSecondConstructionConverter implements Converter<String> {

        private static final AtomicInteger COUNTER = new AtomicInteger();

        public ThrowOnSecondConstructionConverter() {
            if (COUNTER.incrementAndGet() > 1) {
                throw new RuntimeException("second construction not allowed");
            }
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Converter whose public constructor is blocked by a SecurityManager – used only for a disabled test.
     */
    public static class SecurityExceptionThrowingConverter implements Converter<String> {

        public SecurityExceptionThrowingConverter() {
            // The mere attempt to reflectively obtain this constructor will be blocked
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // SmallRyeConfig is a heavy object – we can safely mock it because the
        // constructor of ConfigMappingContext does not interact with it in the
        // getConverterInstance path.
        SmallRyeConfig mockConfig = org.mockito.Mockito.mock(SmallRyeConfig.class);
        Map<String, Map<String, Set<String>>> names = Collections.emptyMap();
        Map<Class<?>, Set<String>> roots = Collections.emptyMap();
        // Use the package‑private constructor that receives the three arguments.
        // The public constructors delegate to this one, so we can call it directly.
        this.context = new ConfigMappingContext(mockConfig, names, roots);
    }

    /* -------------------------------------------------------------
     *  Successful creation and caching of a converter instance
     * ------------------------------------------------------------- */
    @Test
    void getConverterInstance_createsAndCachesInstance() {
        Converter<String> first = context.getConverterInstance(SimpleStringConverter.class);
        assertNotNull(first, "The converter instance must not be null");
        // second call should return the same (cached) instance
        Converter<String> second = context.getConverterInstance(SimpleStringConverter.class);
        assertSame(first, second, "Subsequent calls must return the cached instance");
    }

    /* -------------------------------------------------------------
     *  InstantiationError when the converter class is abstract
     * ------------------------------------------------------------- */
    @Test
    void getConverterInstance_throwsInstantiationErrorForAbstractClass() {
        assertThrows(InstantiationError.class, () -> context.getConverterInstance(AbstractStringConverter.class));
    }

    /* -------------------------------------------------------------
     *  NoSuchMethodError when there is no public no‑arg constructor
     * ------------------------------------------------------------- */
    @Test
    void getConverterInstance_throwsNoSuchMethodErrorWhenNoPublicNoArgCtor() {
        assertThrows(NoSuchMethodError.class, () -> context.getConverterInstance(NoPublicNoArgCtorConverter.class));
    }

    /* -------------------------------------------------------------
     *  Propagation of a RuntimeException thrown from the constructor
     * ------------------------------------------------------------- */
    @Test
    void getConverterInstance_propagatesRuntimeExceptionFromCtor() {
        RuntimeException cause = assertThrows(RuntimeException.class, () -> context.getConverterInstance(RuntimeExceptionThrowingConverter.class));
        assertEquals("boom", cause.getMessage());
    }

    /* -------------------------------------------------------------
     *  UndeclaredThrowableException when a checked exception is thrown
     * ------------------------------------------------------------- */
    @Test
    void getConverterInstance_wrapsCheckedExceptionInUndeclaredThrowableException() {
        UndeclaredThrowableException ex = assertThrows(UndeclaredThrowableException.class, () -> context.getConverterInstance(CheckedExceptionThrowingConverter.class));
        assertTrue(ex.getCause() instanceof java.io.IOException);
        assertEquals("checked", ex.getCause().getMessage());
    }

    /* -------------------------------------------------------------
     *  IllegalAccessError when the constructor is not accessible
     * ------------------------------------------------------------- */
    @Test
    @Disabled("IllegalAccessError is hard to trigger without a security manager; kept for documentation.")
    void getConverterInstance_throwsIllegalAccessErrorWhenConstructorNotAccessible() {
        assertThrows(IllegalAccessError.class, () -> context.getConverterInstance(PrivateConstructorConverter.class));
    }

    /* -------------------------------------------------------------
     *  Propagation of an Error thrown from the constructor
     * ------------------------------------------------------------- */
    @Test
    void getConverterInstance_propagatesErrorFromCtor() {
        Error err = assertThrows(Error.class, () -> context.getConverterInstance(ErrorThrowingConverter.class));
        assertEquals("fatal", err.getMessage());
    }

    /* -------------------------------------------------------------
     *  Null converter type handling – IdentityHashMap rejects null keys
     * ------------------------------------------------------------- */
    @Test
    void getConverterInstance_nullArgumentThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> context.getConverterInstance(null));
    }

    /* -------------------------------------------------------------
     *  Distinct caching for different converter types
     * ------------------------------------------------------------- */
    @Test
    void getConverterInstance_cachesSeparatelyPerConverterClass() {
        Converter<String> dummy = context.getConverterInstance(DummyConverter.class);
        Converter<Integer> another = context.getConverterInstance(AnotherDummyConverter.class);
        assertNotSame(dummy, another, "Different converter classes must have different cached instances");
    }

    /* -------------------------------------------------------------
     *  Caching survives constructor failure on subsequent calls
     * ------------------------------------------------------------- */
    @Test
    void getConverterInstance_cachingSurvivesConstructorFailure() {
        // First call succeeds and caches the instance
        Converter<String> first = context.getConverterInstance(ThrowOnSecondConstructionConverter.class);
        assertNotNull(first);
        // Second call would throw if the constructor were invoked again,
        // but the cached instance must be returned without exception.
        Converter<String> second = context.getConverterInstance(ThrowOnSecondConstructionConverter.class);
        assertSame(first, second, "The cached instance must be returned even if construction would fail");
    }

    /* -------------------------------------------------------------
     *  SecurityException handling – not caught by the method
     * ------------------------------------------------------------- */
    @Test
    @Disabled("Triggering SecurityException via reflection requires a custom SecurityManager; test kept for completeness.")
    void getConverterInstance_propagatesSecurityException() {
        assertThrows(SecurityException.class, () -> context.getConverterInstance(SecurityExceptionThrowingConverter.class));
    }
}
