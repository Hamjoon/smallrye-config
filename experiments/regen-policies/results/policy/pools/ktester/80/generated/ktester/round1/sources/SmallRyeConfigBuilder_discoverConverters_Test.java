package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.spi.Converter;
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_discoverConverters_Test {

    /* ----------------------------------------------------------------------
     *  Helper converter implementations used by the various test cases.
     * ---------------------------------------------------------------------- */
    static class DummyStringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            // identity conversion – sufficient for the test
            return value;
        }
    }

    static class ConverterA implements Converter<String> {

        @Override
        public String convert(String value) {
            return "A:" + value;
        }
    }

    static class ConverterB implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    /**
     * Converter used to verify that duplicate instances are kept.
     */
    static class ConverterX implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Converter whose {@code toString()} deliberately returns {@code null}.
     */
    static class ConverterWithNullToString implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }

        @Override
        public String toString() {
            return null;
        }
    }

    /**
     * ----------------------------------------------------------------------
     *  Helper that creates a mock ServiceLoader returning the supplied converters.
     *  ------------------------------------------------------------------- **
     */
    private static ServiceLoader<Converter<?>> mockServiceLoader(Converter<?>... converters) {
        // ServiceLoader implements Iterable, so we can return a simple Iterable wrapper.
        List<Converter<?>> list = Arrays.asList(converters);
        @SuppressWarnings("unchecked")
        ServiceLoader<Converter<?>> loader = (ServiceLoader<Converter<?>>) mock(ServiceLoader.class);
        when(loader.iterator()).thenReturn(list.iterator());
        return loader;
    }

    /**
     * Returns a mock {@link ServiceLoader} whose {@code iterator()} throws the given exception.
     */
    private static ServiceLoader<Converter<?>> mockServiceLoaderThrowing(RuntimeException ex) {
        @SuppressWarnings("unchecked")
        ServiceLoader<Converter<?>> loader = (ServiceLoader<Converter<?>>) mock(ServiceLoader.class);
        when(loader.iterator()).thenThrow(ex);
        return loader;
    }

    /**
     * ----------------------------------------------------------------------
     *  Test that `discoverConverters()` returns the converters that are provided
     *  by `ServiceLoader.load(...)`.
     *  ------------------------------------------------------------------- **
     */
    @Test
    void discoverConverters_returnsConvertersProvidedByServiceLoader() {
        // GIVEN – a SmallRyeConfigBuilder instance and a mocked ServiceLoader
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        DummyStringConverter dummy = new DummyStringConverter();
        ServiceLoader<Converter<?>> mockedLoader = mockServiceLoader(dummy);
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            // ServiceLoader.load(Class, ClassLoader) should return our mocked loader
            mockedStatic.when(() -> ServiceLoader.load(Converter.class, any(ClassLoader.class))).thenReturn(mockedLoader);
            // WHEN – the method under test is invoked
            List<Converter<?>> result = builder.discoverConverters();
            // THEN – the result contains exactly the dummy converter
            assertNotNull(result, "Result must not be null");
            assertEquals(1, result.size(), "Exactly one converter should be discovered");
            assertSame(dummy, result.get(0), "The discovered converter must be the dummy instance");
        }
    }

    /**
     * ----------------------------------------------------------------------
     *  Test that `discoverConverters()` returns an empty list when the ServiceLoader
     *  yields no converters.
     *  ------------------------------------------------------------------- **
     */
    @Test
    void discoverConverters_returnsEmptyListWhenNoConvertersFound() {
        // GIVEN – a builder and a ServiceLoader that yields nothing
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // no converters
        ServiceLoader<Converter<?>> emptyLoader = mockServiceLoader();
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(Converter.class, any(ClassLoader.class))).thenReturn(emptyLoader);
            // WHEN
            List<Converter<?>> result = builder.discoverConverters();
            // THEN
            assertNotNull(result, "Result must not be null");
            assertTrue(result.isEmpty(), "Result should be empty when no converters are discovered");
        }
    }

    /* ----------------------------------------------------------------------
     *  New test – multiple distinct converters (order must be preserved).
     * ---------------------------------------------------------------------- */
    @Test
    void discoverConverters_multipleDistinctConverters_preservesOrder() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ConverterA a = new ConverterA();
        ConverterB b = new ConverterB();
        ServiceLoader<Converter<?>> loader = mockServiceLoader(a, b);
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(Converter.class, any(ClassLoader.class))).thenReturn(loader);
            List<Converter<?>> result = builder.discoverConverters();
            assertEquals(2, result.size(), "Two converters should be discovered");
            assertSame(a, result.get(0), "First discovered converter should be ConverterA");
            assertSame(b, result.get(1), "Second discovered converter should be ConverterB");
        }
    }

    /* ----------------------------------------------------------------------
     *  New test – duplicate converter instances are not filtered.
     * ---------------------------------------------------------------------- */
    @Test
    void discoverConverters_duplicateConverterInstances_areBothReturned() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ConverterX x1 = new ConverterX();
        // a second instance of the same class
        ConverterX x2 = new ConverterX();
        ServiceLoader<Converter<?>> loader = mockServiceLoader(x1, x2);
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(Converter.class, any(ClassLoader.class))).thenReturn(loader);
            List<Converter<?>> result = builder.discoverConverters();
            assertEquals(2, result.size(), "Both duplicate instances should be present");
            assertSame(x1, result.get(0), "First instance should be the first supplied");
            assertSame(x2, result.get(1), "Second instance should be the second supplied");
        }
    }

    /* ----------------------------------------------------------------------
     *  New test – verify that the default (non‑null) class loader is used when
     *  the builder's class loader is not overridden.
     * ---------------------------------------------------------------------- */
    @Test
    void discoverConverters_usesDefaultClassLoaderWhenNotOverridden() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // empty list is fine
        ServiceLoader<Converter<?>> loader = mockServiceLoader();
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            // Capture the ClassLoader argument passed to ServiceLoader.load
            mockedStatic.when(() -> ServiceLoader.load(eq(Converter.class), any(ClassLoader.class))).thenAnswer(invocation -> {
                ClassLoader passed = invocation.getArgument(1);
                assertNotNull(passed, "ClassLoader passed to ServiceLoader.load must not be null");
                // Return the mocked loader so the method can continue.
                return loader;
            });
            List<Converter<?>> result = builder.discoverConverters();
            // Result should be empty because the mocked loader yields nothing.
            assertTrue(result.isEmpty(), "Result should be empty with the mocked loader");
        }
    }

    /* ----------------------------------------------------------------------
     *  New test – ServiceLoader iterator throws ServiceConfigurationError.
     * ---------------------------------------------------------------------- */
//     @Test
//     void discoverConverters_serviceConfigurationErrorIsPropagated() {
//         SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
//         ServiceConfigurationError error = new ServiceConfigurationError("malformed provider");
//         ServiceLoader<Converter<?>> loader = mockServiceLoaderThrowing(error);
//         try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
//             mockedStatic.when(() -> ServiceLoader.load(Converter.class, any(ClassLoader.class))).thenReturn(loader);
//             ServiceConfigurationError thrown = assertThrows(ServiceConfigurationError.class, builder::discoverConverters, "discoverConverters should propagate ServiceConfigurationError");
//             assertSame(error, thrown, "The same error instance should be propagated");
//         }
//     }

    /* ----------------------------------------------------------------------
     *  New test – a converter with a null toString() does not cause NPE.
     * ---------------------------------------------------------------------- */
    @Test
    void discoverConverters_converterWithNullToString_isHandledGracefully() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ConverterWithNullToString conv = new ConverterWithNullToString();
        ServiceLoader<Converter<?>> loader = mockServiceLoader(conv);
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(Converter.class, any(ClassLoader.class))).thenReturn(loader);
            List<Converter<?>> result = builder.discoverConverters();
            assertEquals(1, result.size(), "One converter should be discovered");
            assertSame(conv, result.get(0), "The discovered converter must be the one with null toString()");
        }
    }

    /* ----------------------------------------------------------------------
     *  New test – builder's class loader explicitly set to null results in NPE.
     * ---------------------------------------------------------------------- */
    @Test
    void discoverConverters_nullClassLoaderThrowsNullPointerException() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // Explicitly set the class loader to null via the public API.
        builder.forClassLoader(null);
        // Do NOT mock ServiceLoader.load – we want the real JDK behaviour.
        assertThrows(NullPointerException.class, builder::discoverConverters, "When classLoader is null, ServiceLoader.load should throw NullPointerException");
    }

    /* ----------------------------------------------------------------------
     *  New test – ServiceLoader.load throws SecurityException and it propagates.
     * ---------------------------------------------------------------------- */
    @Test
    void discoverConverters_securityExceptionIsPropagated() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(Converter.class, any(ClassLoader.class))).thenThrow(new SecurityException("access denied"));
            SecurityException thrown = assertThrows(SecurityException.class, builder::discoverConverters, "SecurityException should propagate from ServiceLoader.load");
            assertEquals("access denied", thrown.getMessage());
        }
    }
}