package io.smallrye.config;

import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URL;
import java.net.URLClassLoader;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigProviderResolver_registerConfig_Test {

    private SmallRyeConfigProviderResolver resolver;

    @Mock
    private Config mockConfig;

    private ClassLoader testClassLoader;

    @BeforeEach
    void setupBeforeEach() {
        resolver = new SmallRyeConfigProviderResolver();
        // Use an isolated class loader so the tests do not interfere with each other
        testClassLoader = new URLClassLoader(new URL[0], getClass().getClassLoader());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean the resolver state for the class loader used in the test
        resolver.releaseConfig(testClassLoader);
    }

    /* --------------------------------------------------------------------- */
    private static void setStaticFinalField(Field field, Object newValue) throws Exception {
        // Remove the 'final' modifier
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);
        // Set the new value
        field.set(null, newValue);
    }

    @Test
    @DisplayName("registerConfig throws when config is null")
    void registerConfig_nullConfig_throwsException() {
        Exception exception = assertThrows(RuntimeException.class, () -> resolver.registerConfig(null, testClassLoader));
        // The exact exception type is defined by ConfigMessages; we only assert that an exception is thrown
        assertNotNull(exception);
    }

    @Test
    @DisplayName("registerConfig successfully registers a config")
    void registerConfig_successful() {
        resolver.registerConfig(mockConfig, testClassLoader);
        Config retrieved = resolver.getConfig(testClassLoader);
        assertSame(mockConfig, retrieved, "The config retrieved should be the same instance that was registered");
    }

    @Test
    @DisplayName("registerConfig throws when a config is already registered for the class loader")
    void registerConfig_duplicate_throwsException() {
        resolver.registerConfig(mockConfig, testClassLoader);
        Config anotherMock = mock(Config.class);
        Exception exception = assertThrows(RuntimeException.class, () -> resolver.registerConfig(anotherMock, testClassLoader));
        assertNotNull(exception);
    }

    @Test
    @DisplayName("registerConfig with null ClassLoader resolves to SYSTEM_CL")
    void registerConfig_nullClassLoader_resolvesSystemCl() throws Exception {
        // Obtain the static SYSTEM_CL field via reflection
        Field sysClField = SmallRyeConfigProviderResolver.class.getDeclaredField("SYSTEM_CL");
        sysClField.setAccessible(true);
        ClassLoader systemCl = (ClassLoader) sysClField.get(null);
        assertNotNull(systemCl, "SYSTEM_CL should not be null for this test");
        // Register with a null class loader – the resolver must resolve to SYSTEM_CL
        resolver.registerConfig(mockConfig, null);
        Config retrieved = resolver.getConfig(systemCl);
        assertSame(mockConfig, retrieved, "Config should be stored under SYSTEM_CL when null class loader is supplied");
    }

    @Test
    @DisplayName("registerConfig with explicit custom ClassLoader")
    void registerConfig_explicitCustomClassLoader() {
        ClassLoader customCl = new URLClassLoader(new URL[0], getClass().getClassLoader());
        resolver.registerConfig(mockConfig, customCl);
        Config retrieved = resolver.getConfig(customCl);
        assertSame(mockConfig, retrieved, "Config should be stored for the explicitly supplied ClassLoader");
        // Clean up the custom loader entry
        resolver.releaseConfig(customCl);
    }

    @Test
    @DisplayName("registerConfig registers distinct configs for distinct ClassLoaders")
    void registerConfig_multipleDistinctClassLoaders() {
        ClassLoader clA = new URLClassLoader(new URL[0], getClass().getClassLoader());
        ClassLoader clB = new URLClassLoader(new URL[0], getClass().getClassLoader());
        Config configA = mock(Config.class);
        Config configB = mock(Config.class);
        resolver.registerConfig(configA, clA);
        resolver.registerConfig(configB, clB);
        assertSame(configA, resolver.getConfig(clA), "Config A should be stored for ClassLoader A");
        assertSame(configB, resolver.getConfig(clB), "Config B should be stored for ClassLoader B");
        // Cleanup
        resolver.releaseConfig(clA);
        resolver.releaseConfig(clB);
    }

    @Test
    @DisplayName("registerConfig with explicit SYSTEM_CL works")
    void registerConfig_systemClassLoaderExplicit() throws Exception {
        // Retrieve SYSTEM_CL via reflection
        Field sysClField = SmallRyeConfigProviderResolver.class.getDeclaredField("SYSTEM_CL");
        sysClField.setAccessible(true);
        ClassLoader systemCl = (ClassLoader) sysClField.get(null);
        assertNotNull(systemCl, "SYSTEM_CL must be non‑null");
        resolver.registerConfig(mockConfig, systemCl);
        Config retrieved = resolver.getConfig(systemCl);
        assertSame(mockConfig, retrieved, "Config should be stored for the explicit SYSTEM_CL");
        resolver.releaseConfig(systemCl);
    }

    @Test
    @DisplayName("registerConfig with null ClassLoader resolves to thread‑context ClassLoader")
    void registerConfig_nullClassLoader_resolvesContextClassLoader() {
        // Set a custom thread‑context class loader
        ClassLoader contextCl = new URLClassLoader(new URL[0], getClass().getClassLoader());
        Thread current = Thread.currentThread();
        ClassLoader previous = current.getContextClassLoader();
        current.setContextClassLoader(contextCl);
        try {
            resolver.registerConfig(mockConfig, null);
            Config retrieved = resolver.getConfig(contextCl);
            assertSame(mockConfig, retrieved, "Config should be stored for the thread‑context ClassLoader");
        } finally {
            // Restore original context class loader
            current.setContextClassLoader(previous);
            resolver.releaseConfig(contextCl);
        }
    }

    @Test
    @DisplayName("registerConfig null Config with non‑null ClassLoader throws")
    void registerConfig_nullConfig_andNonNullClassLoader() {
        ClassLoader someCl = new URLClassLoader(new URL[0], getClass().getClassLoader());
        Exception ex = assertThrows(RuntimeException.class, () -> resolver.registerConfig(null, someCl));
        assertNotNull(ex);
        // No need to clean up – registration never succeeded
    }

    @Test
    @DisplayName("registerConfig duplicate registration on same ClassLoader throws")
    void registerConfig_sameClassLoader_differentConfigInstances() {
        ClassLoader sharedCl = new URLClassLoader(new URL[0], getClass().getClassLoader());
        Config first = mock(Config.class);
        Config second = mock(Config.class);
        resolver.registerConfig(first, sharedCl);
        // Second registration must fail
        Exception ex = assertThrows(RuntimeException.class, () -> resolver.registerConfig(second, sharedCl));
        assertNotNull(ex);
        // Verify that the first config is still the one stored
        assertSame(first, resolver.getConfig(sharedCl), "First config should remain registered");
        resolver.releaseConfig(sharedCl);
    }

    @Test
    @DisplayName("registerConfig null real ClassLoader leads to NullPointerException")
    void registerConfig_nullRealClassLoader_NPE() throws Exception {
        // Save original SYSTEM_CL and thread‑context class loader
        Field sysClField = SmallRyeConfigProviderResolver.class.getDeclaredField("SYSTEM_CL");
        sysClField.setAccessible(true);
        ClassLoader originalSystemCl = (ClassLoader) sysClField.get(null);
        Thread thread = Thread.currentThread();
        ClassLoader originalContextCl = thread.getContextClassLoader();
        // Set both to null
        setStaticFinalField(sysClField, null);
        thread.setContextClassLoader(null);
        try {
            // Expect NPE because the resolved ClassLoader key is null
            Executable exec = () -> resolver.registerConfig(mockConfig, null);
            assertThrows(NullPointerException.class, exec, "When both supplied and resolved ClassLoaders are null, putIfAbsent should throw NPE");
        } finally {
            // Restore original values to avoid side‑effects on other tests
            setStaticFinalField(sysClField, originalSystemCl);
            thread.setContextClassLoader(originalContextCl);
        }
    }
}