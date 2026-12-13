package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Type;
import java.util.*;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.Config;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_discoverValidator_Test {

    /**
     * Temporary directory used for the service‑loader test.
     */
    private Path tempDir;

    /**
     * ClassLoader that points to {@code tempDir}.
     */
    private URLClassLoader testClassLoader;

    /**
     * Minimal {@code ConfigValidator} implementation used for the service‑loader test.
     */
    public static class TestValidator implements ConfigValidator {

        public void validate(Config config) {
            // No‑op – test validator does nothing.
        }

        public void validateMapping(Class<?> type, String propertyName, Object value) {
            // No‑op – test validator does nothing for mapping validation.
        }
    }

    /**
     * A second test implementation to verify ordering when multiple validators exist.
     */
    public static class AnotherTestValidator implements ConfigValidator {

        public void validate(Config config) {
            // No‑op – second test validator.
        }

        public void validateMapping(Class<?> type, String propertyName, Object value) {
            // No‑op – second test validator for mapping validation.
        }
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a fresh temporary directory for each test that needs it.
        tempDir = Files.createTempDirectory("validator-service");
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Close the custom class loader if it was created.
        if (testClassLoader != null) {
            testClassLoader.close();
        }
        // Recursively delete the temporary directory.
        if (tempDir != null && Files.exists(tempDir)) {
            deleteRecursively(tempDir);
        }
    }

    /**
     * Helper: recursively delete a directory tree.
     */
    private static void deleteRecursively(Path path) throws IOException {
        if (Files.notExists(path)) {
            return;
        }
        Files.walk(path).sorted(Comparator.reverseOrder()).forEach(p -> {
            try {
                Files.deleteIfExists(p);
            } catch (IOException ignored) {
            }
        });
    }

    /**
     * When no {@code ConfigValidator} implementation is discovered,
     * {@code discoverValidator()} must return {@link ConfigValidator#EMPTY}.
     */
    @Test
    void testDiscoverValidatorWhenNonePresent() {
        // Builder uses the default class loader – no service file is present.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ConfigValidator validator = builder.discoverValidator();
        assertSame(ConfigValidator.EMPTY, validator, "When no validator is available the method should return ConfigValidator.EMPTY");
    }

    /**
     * When a {@code ConfigValidator} implementation is provided via the
     * {@code ServiceLoader} mechanism, the builder must return that instance.
     */
    @Test
    void testDiscoverValidatorWhenPresent() throws Exception {
        // 1. Write a service definition file that points to TestValidator.
        Path servicesDir = Files.createDirectories(tempDir.resolve("META-INF/services"));
        Path serviceFile = servicesDir.resolve("io.smallrye.config.ConfigValidator");
        Files.writeString(serviceFile, TestValidator.class.getName(), StandardOpenOption.CREATE);
        // 2. Build a URLClassLoader that points to the temporary directory.
        testClassLoader = new URLClassLoader(new URL[] { tempDir.toUri().toURL() }, getClass().getClassLoader());
        // 3. Builder that uses the custom class loader.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().forClassLoader(testClassLoader);
        // 4. Invoke the method under test.
        ConfigValidator validator = builder.discoverValidator();
        // 5. Verify that the discovered validator is our test implementation.
        assertNotNull(validator, "Validator should not be null when a service is present");
        assertTrue(validator instanceof TestValidator, "Discovered validator should be an instance of the test implementation");
    }

    @Test
    void testDiscoverValidatorReturnsFirstWhenMultiplePresent() {
        // Mock ServiceLoader and its iterator to return two validators.
        ServiceLoader<ConfigValidator> mockLoader = mock(ServiceLoader.class);
        Iterator<ConfigValidator> mockIterator = mock(Iterator.class);
        when(mockLoader.iterator()).thenReturn(mockIterator);
        // hasNext() will be true twice, then false.
        when(mockIterator.hasNext()).thenReturn(true, true, false);
        // next() returns two different validator instances.
        ConfigValidator first = new TestValidator();
        ConfigValidator second = new AnotherTestValidator();
        when(mockIterator.next()).thenReturn(first, second);
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            mocked.when(() -> ServiceLoader.load(any(Class.class), any(ClassLoader.class))).thenReturn(mockLoader);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().forClassLoader(Thread.currentThread().getContextClassLoader());
            ConfigValidator result = builder.discoverValidator();
            assertSame(first, result, "The method must return the first validator discovered");
        }
    }

    @Test
    void testDiscoverValidatorPropagatesServiceConfigurationError() {
        ServiceConfigurationError error = new ServiceConfigurationError("bad provider");
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            mocked.when(() -> ServiceLoader.load(any(Class.class), any(ClassLoader.class))).thenThrow(error);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().forClassLoader(Thread.currentThread().getContextClassLoader());
            ServiceConfigurationError thrown = assertThrows(ServiceConfigurationError.class, builder::discoverValidator, "ServiceConfigurationError should propagate unchanged");
            assertSame(error, thrown);
        }
    }

    @Test
    void testDiscoverValidatorPropagatesSecurityException() {
        SecurityException secEx = new SecurityException("not allowed");
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            mocked.when(() -> ServiceLoader.load(any(Class.class), any(ClassLoader.class))).thenThrow(secEx);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().forClassLoader(Thread.currentThread().getContextClassLoader());
            SecurityException thrown = assertThrows(SecurityException.class, builder::discoverValidator, "SecurityException should propagate unchanged");
            assertSame(secEx, thrown);
        }
    }

    @Test
    void testDiscoverValidatorPropagatesRuntimeExceptionFromHasNext() {
        ServiceLoader<ConfigValidator> mockLoader = mock(ServiceLoader.class);
        Iterator<ConfigValidator> mockIterator = mock(Iterator.class);
        when(mockLoader.iterator()).thenReturn(mockIterator);
        when(mockIterator.hasNext()).thenThrow(new RuntimeException("boom"));
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            mocked.when(() -> ServiceLoader.load(any(Class.class), any(ClassLoader.class))).thenReturn(mockLoader);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().forClassLoader(Thread.currentThread().getContextClassLoader());
            RuntimeException thrown = assertThrows(RuntimeException.class, builder::discoverValidator, "RuntimeException from iterator.hasNext() should propagate");
            assertEquals("boom", thrown.getMessage());
        }
    }

    @Test
    void testDiscoverValidatorReturnsNullWhenIteratorNextReturnsNull() {
        ServiceLoader<ConfigValidator> mockLoader = mock(ServiceLoader.class);
        Iterator<ConfigValidator> mockIterator = mock(Iterator.class);
        when(mockLoader.iterator()).thenReturn(mockIterator);
        when(mockIterator.hasNext()).thenReturn(true);
        // simulate null provider
        when(mockIterator.next()).thenReturn(null);
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            mocked.when(() -> ServiceLoader.load(any(Class.class), any(ClassLoader.class))).thenReturn(mockLoader);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().forClassLoader(Thread.currentThread().getContextClassLoader());
            ConfigValidator result = builder.discoverValidator();
            assertNull(result, "When iterator.next() yields null, the method should return null");
        }
    }
}
