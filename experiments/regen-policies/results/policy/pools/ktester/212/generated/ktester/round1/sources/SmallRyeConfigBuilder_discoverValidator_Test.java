package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Iterator;
import java.util.ServiceLoader;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.List;
import java.util.ServiceConfigurationError;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_discoverValidator_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    @Test
    void discoverValidator_returnsFoundValidator() {
        // Arrange
        ConfigValidator expectedValidator = mock(ConfigValidator.class);
        @SuppressWarnings("unchecked")
        ServiceLoader<ConfigValidator> mockedLoader = mock(ServiceLoader.class);
        Iterator<ConfigValidator> iterator = Collections.singletonList(expectedValidator).iterator();
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(ConfigValidator.class, builder.getClassLoader())).thenReturn(mockedLoader);
            when(mockedLoader.iterator()).thenReturn(iterator);
            // Act
            ConfigValidator actual = builder.discoverValidator();
            // Assert
            assertSame(expectedValidator, actual, "The discovered validator should be the one provided by ServiceLoader");
        }
    }

    @Test
    void discoverValidator_returnsEmptyWhenNoProvider() {
        // Arrange
        @SuppressWarnings("unchecked")
        ServiceLoader<ConfigValidator> mockedLoader = mock(ServiceLoader.class);
        Iterator<ConfigValidator> emptyIterator = Collections.emptyIterator();
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(ConfigValidator.class, builder.getClassLoader())).thenReturn(mockedLoader);
            when(mockedLoader.iterator()).thenReturn(emptyIterator);
            // Act
            ConfigValidator actual = builder.discoverValidator();
            // Assert
            assertSame(ConfigValidator.EMPTY, actual, "When no ConfigValidator implementation is discovered, EMPTY should be returned");
        }
    }

    @Test
    void discoverValidator_returnsFirstOfMultipleValidators() {
        // Arrange: two validators, only the first should be returned
        ConfigValidator first = mock(ConfigValidator.class);
        ConfigValidator second = mock(ConfigValidator.class);
        @SuppressWarnings("unchecked")
        ServiceLoader<ConfigValidator> mockedLoader = mock(ServiceLoader.class);
        Iterator<ConfigValidator> iterator = List.of(first, second).iterator();
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(ConfigValidator.class, builder.getClassLoader())).thenReturn(mockedLoader);
            when(mockedLoader.iterator()).thenReturn(iterator);
            // Act
            ConfigValidator actual = builder.discoverValidator();
            // Assert
            assertSame(first, actual, "Only the first discovered validator should be returned");
        }
    }

    @Test
    void discoverValidator_returnsExplicitEmptyValidator() {
        // Arrange: a validator instance that is exactly ConfigValidator.EMPTY
        ConfigValidator emptyValidator = ConfigValidator.EMPTY;
        @SuppressWarnings("unchecked")
        ServiceLoader<ConfigValidator> mockedLoader = mock(ServiceLoader.class);
        Iterator<ConfigValidator> iterator = Collections.singletonList(emptyValidator).iterator();
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(ConfigValidator.class, builder.getClassLoader())).thenReturn(mockedLoader);
            when(mockedLoader.iterator()).thenReturn(iterator);
            // Act
            ConfigValidator actual = builder.discoverValidator();
            // Assert
            assertSame(ConfigValidator.EMPTY, actual, "When the discovered validator is the explicit EMPTY instance, it must be returned unchanged");
        }
    }

    @Test
    void discoverValidator_customClassLoader_findsValidator() {
        // Arrange: custom class loader and a validator discovered via it
        ClassLoader customLoader = mock(ClassLoader.class);
        builder.forClassLoader(customLoader);
        ConfigValidator expected = mock(ConfigValidator.class);
        @SuppressWarnings("unchecked")
        ServiceLoader<ConfigValidator> mockedLoader = mock(ServiceLoader.class);
        Iterator<ConfigValidator> iterator = Collections.singletonList(expected).iterator();
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(ConfigValidator.class, customLoader)).thenReturn(mockedLoader);
            when(mockedLoader.iterator()).thenReturn(iterator);
            // Act
            ConfigValidator actual = builder.discoverValidator();
            // Assert
            assertSame(expected, actual, "Validator should be discovered using the custom ClassLoader provided to the builder");
        }
    }

    @Test
    void discoverValidator_customClassLoader_noValidator() {
        // Arrange: custom class loader that yields no providers
        ClassLoader customLoader = mock(ClassLoader.class);
        builder.forClassLoader(customLoader);
        @SuppressWarnings("unchecked")
        ServiceLoader<ConfigValidator> mockedLoader = mock(ServiceLoader.class);
        Iterator<ConfigValidator> emptyIterator = Collections.emptyIterator();
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(ConfigValidator.class, customLoader)).thenReturn(mockedLoader);
            when(mockedLoader.iterator()).thenReturn(emptyIterator);
            // Act
            ConfigValidator actual = builder.discoverValidator();
            // Assert
            assertSame(ConfigValidator.EMPTY, actual, "When the custom ClassLoader finds no validators, EMPTY should be returned");
        }
    }

    @Test
    void discoverValidator_nullClassLoader_throwsNullPointerException() {
        // Arrange: explicitly set null class loader
        builder.forClassLoader(null);
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(ConfigValidator.class, null)).thenThrow(new NullPointerException("ClassLoader is null"));
            // Act & Assert
            assertThrows(NullPointerException.class, () -> builder.discoverValidator(), "A null ClassLoader should cause ServiceLoader.load to throw NullPointerException");
        }
    }

    @Test
    void discoverValidator_customClassLoader_throwsSecurityException() {
        // Arrange: custom class loader that triggers a SecurityException when used
        ClassLoader customLoader = mock(ClassLoader.class);
        builder.forClassLoader(customLoader);
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(ConfigValidator.class, customLoader)).thenThrow(new SecurityException("Access denied"));
            // Act & Assert
            assertThrows(SecurityException.class, () -> builder.discoverValidator(), "SecurityException from ServiceLoader should propagate");
        }
    }

    @Test
    void discoverValidator_serviceLoaderLoadThrowsServiceConfigurationError() {
        // Arrange: ServiceLoader.load throws ServiceConfigurationError
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(ConfigValidator.class, builder.getClassLoader())).thenThrow(new ServiceConfigurationError("Malformed provider config"));
            // Act & Assert
            assertThrows(ServiceConfigurationError.class, () -> builder.discoverValidator(), "ServiceConfigurationError from ServiceLoader.load must propagate");
        }
    }

    @Test
    void discoverValidator_iteratorHasNextThrowsServiceConfigurationError() {
        // Arrange: iterator.hasNext() throws ServiceConfigurationError
        @SuppressWarnings("unchecked")
        ServiceLoader<ConfigValidator> mockedLoader = mock(ServiceLoader.class);
        Iterator<ConfigValidator> iterator = mock(Iterator.class);
        when(iterator.hasNext()).thenThrow(new ServiceConfigurationError("Bad hasNext"));
        when(mockedLoader.iterator()).thenReturn(iterator);
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(ConfigValidator.class, builder.getClassLoader())).thenReturn(mockedLoader);
            // Act & Assert
            assertThrows(ServiceConfigurationError.class, () -> builder.discoverValidator(), "ServiceConfigurationError from iterator.hasNext() must propagate");
        }
    }

    @Test
    void discoverValidator_iteratorNextThrowsServiceConfigurationError() {
        // Arrange: iterator.hasNext() true, iterator.next() throws ServiceConfigurationError
        @SuppressWarnings("unchecked")
        ServiceLoader<ConfigValidator> mockedLoader = mock(ServiceLoader.class);
        Iterator<ConfigValidator> iterator = mock(Iterator.class);
        when(iterator.hasNext()).thenReturn(true);
        when(iterator.next()).thenThrow(new ServiceConfigurationError("Bad next"));
        when(mockedLoader.iterator()).thenReturn(iterator);
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(ConfigValidator.class, builder.getClassLoader())).thenReturn(mockedLoader);
            // Act & Assert
            assertThrows(ServiceConfigurationError.class, () -> builder.discoverValidator(), "ServiceConfigurationError from iterator.next() must propagate");
        }
    }

    @Test
    void discoverValidator_iteratorHasNextThrowsIllegalStateException() {
        // Arrange: iterator.hasNext() throws IllegalStateException (runtime exception)
        @SuppressWarnings("unchecked")
        ServiceLoader<ConfigValidator> mockedLoader = mock(ServiceLoader.class);
        Iterator<ConfigValidator> iterator = mock(Iterator.class);
        when(iterator.hasNext()).thenThrow(new IllegalStateException("Iterator broken"));
        when(mockedLoader.iterator()).thenReturn(iterator);
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(ConfigValidator.class, builder.getClassLoader())).thenReturn(mockedLoader);
            // Act & Assert
            assertThrows(IllegalStateException.class, () -> builder.discoverValidator(), "Runtime exception from iterator.hasNext() must propagate");
        }
    }

    @Test
    void discoverValidator_iteratorNextThrowsNullPointerException() {
        // Arrange: iterator.hasNext() true, iterator.next() throws NullPointerException
        @SuppressWarnings("unchecked")
        ServiceLoader<ConfigValidator> mockedLoader = mock(ServiceLoader.class);
        Iterator<ConfigValidator> iterator = mock(Iterator.class);
        when(iterator.hasNext()).thenReturn(true);
        when(iterator.next()).thenThrow(new NullPointerException("Provider instantiation failed"));
        when(mockedLoader.iterator()).thenReturn(iterator);
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(ConfigValidator.class, builder.getClassLoader())).thenReturn(mockedLoader);
            // Act & Assert
            assertThrows(NullPointerException.class, () -> builder.discoverValidator(), "Runtime exception from iterator.next() must propagate");
        }
    }
}
