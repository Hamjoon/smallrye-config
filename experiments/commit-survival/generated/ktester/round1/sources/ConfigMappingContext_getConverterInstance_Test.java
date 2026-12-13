package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Map;
import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_getConverterInstance_Test {

    /**
     * Mocked configuration – the context does not interact with it for the tested method.
     */
    @Mock
    SmallRyeConfig mockConfig;

    /**
     * The context under test.
     */
    ConfigMappingContext context;

    /**
     * Simple {@link Converter} implementation used for the test.
     * It has a public no‑arg constructor as required by {@code getConverterInstance}.
     */
    public static class DummyStringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Simple converter with a public no‑arg constructor – happy path.
     */
    public static class SuccessfulConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Abstract converter – instantiation should fail with {@link InstantiationError}.
     */
    public static abstract class AbstractConverter implements Converter<String> {

        public AbstractConverter() {
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Converter with a private constructor – should trigger {@link IllegalAccessError}.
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
     * Converter that only defines a parameterised constructor – no default constructor.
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
     * Constructor throws a {@link RuntimeException}.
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
     * Constructor throws an {@link Error}.
     */
    public static class ErrorThrowingConverter implements Converter<String> {

        public ErrorThrowingConverter() {
            throw new Error("fatal");
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Constructor throws a checked exception (IOException).
     */
    public static class CheckedExceptionThrowingConverter implements Converter<String> {

        public CheckedExceptionThrowingConverter() throws IOException {
            throw new IOException("checked");
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Constructor throws a {@link SecurityException}.
     */
    public static class SecurityExceptionThrowingConverter implements Converter<String> {

        public SecurityExceptionThrowingConverter() {
            throw new SecurityException("security");
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Empty root and name maps are enough for the constructor.
        Map<String, List<Class<?>>> emptyRoots = Collections.emptyMap();
        Map<String, Map<String, Set<String>>> emptyNames = Collections.emptyMap();
        context = new ConfigMappingContext(mockConfig, emptyRoots, emptyNames);
    }

    @Test
    @DisplayName("getConverterInstance creates a new instance for a converter class")
    void testGetConverterInstanceCreatesInstance() {
        // WHEN
        Converter<String> converter = context.getConverterInstance(DummyStringConverter.class);
        // THEN
        assertNotNull(converter, "Converter instance should not be null");
        assertTrue(converter instanceof DummyStringConverter, "Returned instance should be of the requested converter type");
    }

    @Test
    @DisplayName("getConverterInstance caches the created instance")
    void testGetConverterInstanceCachesInstance() {
        // GIVEN
        Converter<String> first = context.getConverterInstance(DummyStringConverter.class);
        // WHEN
        Converter<String> second = context.getConverterInstance(DummyStringConverter.class);
        // THEN
        assertSame(first, second, "Subsequent calls should return the same cached instance");
    }

    @Test
    @DisplayName("Successful instance creation")
    void testSuccessfulInstanceCreation() {
        Converter<String> converter = context.getConverterInstance(SuccessfulConverter.class);
        assertNotNull(converter, "Converter instance must not be null");
        assertTrue(converter instanceof SuccessfulConverter, "Returned instance should be of the requested type");
    }

    @Test
    @DisplayName("Caching – subsequent calls return the same instance")
    void testCachingBehavior() {
        Converter<String> first = context.getConverterInstance(SuccessfulConverter.class);
        Converter<String> second = context.getConverterInstance(SuccessfulConverter.class);
        assertSame(first, second, "The second call must return the cached instance");
    }

    @Test
    @DisplayName("InstantiationException is translated to InstantiationError")
    void testInstantiationExceptionHandling() {
        assertThrows(InstantiationError.class, () -> context.getConverterInstance(AbstractConverter.class), "Abstract converter should cause InstantiationError");
    }

    @Test
    @DisplayName("IllegalAccessException is translated to IllegalAccessError")
    void testIllegalAccessExceptionHandling() {
        assertThrows(IllegalAccessError.class, () -> context.getConverterInstance(PrivateConstructorConverter.class), "Private constructor should cause IllegalAccessError");
    }

    @Test
    @DisplayName("NoSuchMethodException is translated to NoSuchMethodError")
    void testNoSuchMethodExceptionHandling() {
        assertThrows(NoSuchMethodError.class, () -> context.getConverterInstance(NoDefaultConstructorConverter.class), "Missing public no‑arg constructor should cause NoSuchMethodError");
    }

    @Test
    @DisplayName("InvocationTargetException with RuntimeException cause is re‑thrown")
    void testInvocationTargetExceptionRuntimeExceptionCause() {
        RuntimeException ex = assertThrows(RuntimeException.class, () -> context.getConverterInstance(RuntimeExceptionThrowingConverter.class), "RuntimeException thrown by constructor must be re‑thrown");
        assertEquals("boom", ex.getMessage(), "Exception message must match the original");
    }

    @Test
    @DisplayName("InvocationTargetException with Error cause is re‑thrown")
    void testInvocationTargetExceptionErrorCause() {
        Error err = assertThrows(Error.class, () -> context.getConverterInstance(ErrorThrowingConverter.class), "Error thrown by constructor must be re‑thrown");
        assertEquals("fatal", err.getMessage(), "Error message must match the original");
    }

    @Test
    @DisplayName("InvocationTargetException with checked exception cause is wrapped in UndeclaredThrowableException")
    void testInvocationTargetExceptionCheckedExceptionCause() {
        assertThrows(java.lang.reflect.UndeclaredThrowableException.class, () -> context.getConverterInstance(CheckedExceptionThrowingConverter.class), "Checked exception should be wrapped in UndeclaredThrowableException");
    }

    @Test
    @DisplayName("SecurityException propagates unchanged")
    void testSecurityExceptionPropagation() {
        SecurityException secEx = assertThrows(SecurityException.class, () -> context.getConverterInstance(SecurityExceptionThrowingConverter.class), "SecurityException should propagate without translation");
        assertEquals("security", secEx.getMessage(), "SecurityException message must be preserved");
    }

    @Test
    @DisplayName("Null converter type results in NullPointerException")
    void testNullConverterType() {
        assertThrows(NullPointerException.class, () -> context.getConverterInstance(null), "Passing null should cause NullPointerException");
    }
}
