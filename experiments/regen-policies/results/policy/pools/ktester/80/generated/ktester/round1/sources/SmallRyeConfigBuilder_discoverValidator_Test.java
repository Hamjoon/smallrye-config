package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
// <-- added for mock, when, mockStatic, etc.
import static org.mockito.Mockito.*;
// <-- added
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_discoverValidator_Test {

    @Test
    void discoverValidator_whenServiceLoaderProvidesValidator_returnsFirstValidator() {
        // Arrange
        ConfigValidator expectedValidator = mock(ConfigValidator.class);
        @SuppressWarnings("unchecked")
        ServiceLoader<ConfigValidator> mockedLoader = mock(ServiceLoader.class);
        @SuppressWarnings("unchecked")
        Iterator<ConfigValidator> mockedIterator = mock(Iterator.class);
        when(mockedLoader.iterator()).thenReturn(mockedIterator);
        when(mockedIterator.hasNext()).thenReturn(true);
        when(mockedIterator.next()).thenReturn(expectedValidator);
        try (MockedStatic<ServiceLoader> staticMock = mockStatic(ServiceLoader.class)) {
            // use eq for the first argument, any for the second
            staticMock.when(() -> ServiceLoader.load(eq(ConfigValidator.class), any(ClassLoader.class))).thenReturn(mockedLoader);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            // Act
            ConfigValidator actual = builder.discoverValidator();
            // Assert
            assertSame(expectedValidator, actual, "discoverValidator should return the validator supplied by ServiceLoader");
        }
    }

    @Test
    void discoverValidator_whenServiceLoaderIsEmpty_returnsEmptyValidator() {
        // Arrange
        @SuppressWarnings("unchecked")
        ServiceLoader<ConfigValidator> mockedLoader = mock(ServiceLoader.class);
        @SuppressWarnings("unchecked")
        Iterator<ConfigValidator> mockedIterator = mock(Iterator.class);
        when(mockedLoader.iterator()).thenReturn(mockedIterator);
        when(mockedIterator.hasNext()).thenReturn(false);
        try (MockedStatic<ServiceLoader> staticMock = mockStatic(ServiceLoader.class)) {
            staticMock.when(() -> ServiceLoader.load(eq(ConfigValidator.class), any(ClassLoader.class))).thenReturn(mockedLoader);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            // Act
            ConfigValidator actual = builder.discoverValidator();
            // Assert
            assertSame(ConfigValidator.EMPTY, actual, "discoverValidator should return ConfigValidator.EMPTY when no validator is discovered");
        }
    }

    @Test
    void discoverValidator_multipleValidators_returnsFirst() {
        // Arrange – two validators, iterator returns them in order
        ConfigValidator first = mock(ConfigValidator.class);
        ConfigValidator second = mock(ConfigValidator.class);
        @SuppressWarnings("unchecked")
        ServiceLoader<ConfigValidator> mockedLoader = mock(ServiceLoader.class);
        @SuppressWarnings("unchecked")
        Iterator<ConfigValidator> mockedIterator = mock(Iterator.class);
        when(mockedLoader.iterator()).thenReturn(mockedIterator);
        // hasNext true twice, then false
        when(mockedIterator.hasNext()).thenReturn(true, true, false);
        // next returns first then second
        when(mockedIterator.next()).thenReturn(first, second);
        try (MockedStatic<ServiceLoader> staticMock = mockStatic(ServiceLoader.class)) {
            staticMock.when(() -> ServiceLoader.load(eq(ConfigValidator.class), any(ClassLoader.class))).thenReturn(mockedLoader);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            ConfigValidator actual = builder.discoverValidator();
            assertSame(first, actual, "When multiple ConfigValidator services are present, the first one should be returned");
        }
    }

    @Test
    void discoverValidator_customClassLoader_isUsed() {
        // Arrange – a custom class loader that we can identify
        ClassLoader customCL = new ClassLoader() {
        };
        ConfigValidator expected = mock(ConfigValidator.class);
        @SuppressWarnings("unchecked")
        ServiceLoader<ConfigValidator> mockedLoader = mock(ServiceLoader.class);
        @SuppressWarnings("unchecked")
        Iterator<ConfigValidator> mockedIterator = mock(Iterator.class);
        when(mockedLoader.iterator()).thenReturn(mockedIterator);
        when(mockedIterator.hasNext()).thenReturn(true);
        when(mockedIterator.next()).thenReturn(expected);
        // Capture the ClassLoader argument passed to ServiceLoader.load
        AtomicReference<ClassLoader> capturedCL = new AtomicReference<>();
        try (MockedStatic<ServiceLoader> staticMock = mockStatic(ServiceLoader.class)) {
            staticMock.when(() -> ServiceLoader.load(eq(ConfigValidator.class), any(ClassLoader.class))).thenAnswer(invocation -> {
                capturedCL.set(invocation.getArgument(1));
                return mockedLoader;
            });
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().forClassLoader(customCL);
            ConfigValidator actual = builder.discoverValidator();
            assertSame(expected, actual, "Validator discovered with custom class loader should be returned");
            assertSame(customCL, capturedCL.get(), "ServiceLoader.load must be invoked with the builder's custom ClassLoader");
        }
    }

    @Test
    void discoverValidator_serviceLoaderIteratorThrowsServiceConfigurationError_returnsEmpty() {
        // Arrange – iterator() throws ServiceConfigurationError
        @SuppressWarnings("unchecked")
        ServiceLoader<ConfigValidator> mockedLoader = mock(ServiceLoader.class);
        when(mockedLoader.iterator()).thenThrow(new ServiceConfigurationError("bad config"));
        try (MockedStatic<ServiceLoader> staticMock = mockStatic(ServiceLoader.class)) {
            staticMock.when(() -> ServiceLoader.load(eq(ConfigValidator.class), any(ClassLoader.class))).thenReturn(mockedLoader);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            ConfigValidator actual = builder.discoverValidator();
            assertSame(ConfigValidator.EMPTY, actual, "When ServiceLoader.iterator throws ServiceConfigurationError, EMPTY should be returned");
        }
    }

    @Test
    void discoverValidator_nullClassLoader_propagatesNullPointerException() {
        // Arrange – configure builder with a null ClassLoader and expect NPE during discovery
        assertThrows(NullPointerException.class, () -> new SmallRyeConfigBuilder().forClassLoader(null).discoverValidator(), "discoverValidator should propagate NullPointerException when ClassLoader is null");
    }

    @Test
    void discoverValidator_serviceLoaderLoadThrowsServiceConfigurationError_returnsEmpty() {
        // Arrange – ServiceLoader.load itself throws ServiceConfigurationError
        try (MockedStatic<ServiceLoader> staticMock = mockStatic(ServiceLoader.class)) {
            staticMock.when(() -> ServiceLoader.load(eq(ConfigValidator.class), any(ClassLoader.class))).thenThrow(new ServiceConfigurationError("malformed provider"));
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            ConfigValidator actual = builder.discoverValidator();
            assertSame(ConfigValidator.EMPTY, actual, "If ServiceLoader.load throws ServiceConfigurationError, EMPTY should be returned");
        }
    }

    @Test
    void discoverValidator_iteratorHasNextThrowsServiceConfigurationError_returnsEmpty() {
        // Arrange – iterator.hasNext throws ServiceConfigurationError
        @SuppressWarnings("unchecked")
        ServiceLoader<ConfigValidator> mockedLoader = mock(ServiceLoader.class);
        @SuppressWarnings("unchecked")
        Iterator<ConfigValidator> mockedIterator = mock(Iterator.class);
        when(mockedLoader.iterator()).thenReturn(mockedIterator);
        when(mockedIterator.hasNext()).thenThrow(new ServiceConfigurationError("hasNext failure"));
        try (MockedStatic<ServiceLoader> staticMock = mockStatic(ServiceLoader.class)) {
            staticMock.when(() -> ServiceLoader.load(eq(ConfigValidator.class), any(ClassLoader.class))).thenReturn(mockedLoader);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            ConfigValidator actual = builder.discoverValidator();
            assertSame(ConfigValidator.EMPTY, actual, "If iterator.hasNext throws ServiceConfigurationError, EMPTY should be returned");
        }
    }

    @Test
    void discoverValidator_iteratorNextThrowsServiceConfigurationError_returnsEmpty() {
        // Arrange – iterator.hasNext true, but next throws ServiceConfigurationError
        @SuppressWarnings("unchecked")
        ServiceLoader<ConfigValidator> mockedLoader = mock(ServiceLoader.class);
        @SuppressWarnings("unchecked")
        Iterator<ConfigValidator> mockedIterator = mock(Iterator.class);
        when(mockedLoader.iterator()).thenReturn(mockedIterator);
        when(mockedIterator.hasNext()).thenReturn(true);
        when(mockedIterator.next()).thenThrow(new ServiceConfigurationError("next failure"));
        try (MockedStatic<ServiceLoader> staticMock = mockStatic(ServiceLoader.class)) {
            staticMock.when(() -> ServiceLoader.load(eq(ConfigValidator.class), any(ClassLoader.class))).thenReturn(mockedLoader);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            ConfigValidator actual = builder.discoverValidator();
            assertSame(ConfigValidator.EMPTY, actual, "If iterator.next throws ServiceConfigurationError, EMPTY should be returned");
        }
    }

    @Test
    void discoverValidator_iteratorNextThrowsNoSuchElementException_returnsEmpty() {
        // Arrange – iterator.hasNext true, but next throws NoSuchElementException
        @SuppressWarnings("unchecked")
        ServiceLoader<ConfigValidator> mockedLoader = mock(ServiceLoader.class);
        @SuppressWarnings("unchecked")
        Iterator<ConfigValidator> mockedIterator = mock(Iterator.class);
        when(mockedLoader.iterator()).thenReturn(mockedIterator);
        when(mockedIterator.hasNext()).thenReturn(true);
        when(mockedIterator.next()).thenThrow(new NoSuchElementException("concurrent modification"));
        try (MockedStatic<ServiceLoader> staticMock = mockStatic(ServiceLoader.class)) {
            staticMock.when(() -> ServiceLoader.load(eq(ConfigValidator.class), any(ClassLoader.class))).thenReturn(mockedLoader);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            ConfigValidator actual = builder.discoverValidator();
            assertSame(ConfigValidator.EMPTY, actual, "If iterator.next throws NoSuchElementException, EMPTY should be returned");
        }
    }

    @Test
    void discoverValidator_securityExceptionWhileLoading_returnsEmpty() {
        // Arrange – ServiceLoader.load throws SecurityException
        try (MockedStatic<ServiceLoader> staticMock = mockStatic(ServiceLoader.class)) {
            staticMock.when(() -> ServiceLoader.load(eq(ConfigValidator.class), any(ClassLoader.class))).thenThrow(new SecurityException("access denied"));
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            ConfigValidator actual = builder.discoverValidator();
            assertSame(ConfigValidator.EMPTY, actual, "If a SecurityException occurs while loading, EMPTY should be returned");
        }
    }
}
