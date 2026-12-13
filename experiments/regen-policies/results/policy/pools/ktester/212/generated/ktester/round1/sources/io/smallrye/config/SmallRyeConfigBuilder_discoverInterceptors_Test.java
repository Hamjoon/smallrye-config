package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.lang.reflect.Field;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_discoverInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    public static class DummyInterceptor implements ConfigSourceInterceptor {

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }
    }

    public static class DummyFactory implements ConfigSourceInterceptorFactory {

        @Override
        public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
            return new DummyInterceptor();
        }
    }

    public static class InterceptorA implements ConfigSourceInterceptor {

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }
    }

    public static class InterceptorB implements ConfigSourceInterceptor {

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }
    }

    public static class FactoryC implements ConfigSourceInterceptorFactory {

        @Override
        public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
            return new InterceptorA();
        }
    }

    /**
     * Constructor throws a RuntimeException – used to test loading failures.
     */
    public static class BadInterceptor implements ConfigSourceInterceptor {

        public BadInterceptor() {
            throw new RuntimeException("Constructor failure");
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }
    }

    /**
     * Static initializer throws an ExceptionInInitializerError.
     */
    public static class BadInitInterceptor implements ConfigSourceInterceptor {

        static {
            if (true) {
                throw new ExceptionInInitializerError("Static init failure");
            }
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        builder = null;
    }

    /**
     * Writes a service descriptor for the given {@code serviceInterface}
     * containing the supplied implementation class names (one per line).
     */
    private static void writeServiceFile(Path root, Class<?> serviceInterface, String... implementationClassNames) throws IOException {
        Path metaInf = root.resolve("META-INF/services");
        Files.createDirectories(metaInf);
        Path file = metaInf.resolve(serviceInterface.getName());
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            for (String impl : implementationClassNames) {
                writer.write(impl);
                writer.newLine();
            }
        }
    }

    /**
     * Creates a {@link URLClassLoader} that loads classes from {@code dir}
     * and contains a service descriptor for {@code serviceInterface}
     * pointing to {@code implementationClassNames}.
     */
    private static ClassLoader createClassLoaderWithServices(Path dir, Class<?> serviceInterface, String... implementationClassNames) throws IOException {
        writeServiceFile(dir, serviceInterface, implementationClassNames);
        return new URLClassLoader(new URL[] { dir.toUri().toURL() }, SmallRyeConfigBuilder_discoverInterceptors_Test.class.getClassLoader());
    }

    /**
     * Retrieves the wrapped object (interceptor or factory) from an
     * {@link InterceptorWithPriority} instance via reflection.
     */
    private static Object unwrapInterceptor(InterceptorWithPriority iwp) {
        try {
            // The actual field name may vary between implementations; try the common ones.
            for (String name : List.of("interceptor", "factory", "delegate")) {
                try {
                    Field f = InterceptorWithPriority.class.getDeclaredField(name);
                    f.setAccessible(true);
                    return f.get(iwp);
                } catch (NoSuchFieldException ignored) {
                }
            }
            fail("Unable to locate wrapped interceptor/factory field inside InterceptorWithPriority");
            // unreachable
            return null;
        } catch (IllegalAccessException e) {
            throw new AssertionError(e);
        }
    }

    @Test
    void discoverInterceptors_shouldReturnEmptyListWhenNoServiceProviders() {
        // When no service files are present, ServiceLoader finds nothing.
        List<InterceptorWithPriority> interceptors = builder.discoverInterceptors();
        assertNotNull(interceptors, "The returned list must never be null");
        assertTrue(interceptors.isEmpty(), "With no ConfigSourceInterceptor or ConfigSourceInterceptorFactory services present, the list should be empty");
    }

    @Test
    void discoverInterceptors_NoServices() {
        // No META‑INF/services entries → ServiceLoader finds nothing.
        List<InterceptorWithPriority> result = builder.discoverInterceptors();
        assertNotNull(result, "Result must never be null");
        assertTrue(result.isEmpty(), "Expected an empty list when no services are present");
    }

    @Test
    void discoverInterceptors_SingleInterceptor(@TempDir Path tmp) throws Exception {
        // Prepare a ClassLoader that knows only DummyInterceptor.
        ClassLoader cl = createClassLoaderWithServices(tmp, ConfigSourceInterceptor.class, DummyInterceptor.class.getName());
        builder = builder.forClassLoader(cl);
        List<InterceptorWithPriority> result = builder.discoverInterceptors();
        assertEquals(1, result.size(), "Exactly one interceptor should be discovered");
        Object wrapped = unwrapInterceptor(result.get(0));
        assertTrue(wrapped instanceof DummyInterceptor, "The wrapped object must be an instance of DummyInterceptor");
    }

    @Test
    void discoverInterceptors_SingleFactory(@TempDir Path tmp) throws Exception {
        // Prepare a ClassLoader that knows only DummyFactory.
        ClassLoader cl = createClassLoaderWithServices(tmp, ConfigSourceInterceptorFactory.class, DummyFactory.class.getName());
        builder = builder.forClassLoader(cl);
        List<InterceptorWithPriority> result = builder.discoverInterceptors();
        assertEquals(1, result.size(), "Exactly one factory should be discovered");
        Object wrapped = unwrapInterceptor(result.get(0));
        assertTrue(wrapped instanceof DummyFactory, "The wrapped object must be an instance of DummyFactory");
    }

    @Test
    void discoverInterceptors_MultipleMixed(@TempDir Path tmp) throws Exception {
        // Two interceptors and one factory.
        ClassLoader cl = createClassLoaderWithServices(tmp, ConfigSourceInterceptor.class, InterceptorA.class.getName(), InterceptorB.class.getName());
        // Append a second service file for the factories.
        writeServiceFile(tmp, ConfigSourceInterceptorFactory.class, FactoryC.class.getName());
        builder = builder.forClassLoader(cl);
        List<InterceptorWithPriority> result = builder.discoverInterceptors();
        assertEquals(3, result.size(), "Three providers (2 interceptors + 1 factory) should be discovered");
        // Verify each expected type is present (order is not guaranteed).
        Set<Class<?>> found = new HashSet<>();
        for (InterceptorWithPriority iwp : result) {
            found.add(unwrapInterceptor(iwp).getClass());
        }
        assertTrue(found.containsAll(Set.of(InterceptorA.class, InterceptorB.class, FactoryC.class)), "Result must contain InterceptorA, InterceptorB and FactoryC");
    }

    @Test
    void discoverInterceptors_ExceptionDuringLoading(@TempDir Path tmp) throws Exception {
        // BadInterceptor throws RuntimeException from its constructor.
        ClassLoader cl = createClassLoaderWithServices(tmp, ConfigSourceInterceptor.class, BadInterceptor.class.getName());
        builder = builder.forClassLoader(cl);
        // ServiceLoader wraps constructor failures in ServiceConfigurationError.
        assertThrows(ServiceConfigurationError.class, () -> builder.discoverInterceptors(), "A ServiceConfigurationError should propagate when a provider's constructor throws");
    }

    @Test
    void discoverInterceptors_NullClassLoader() {
        // forClassLoader(null) should fallback to the thread‑context loader.
        builder = builder.forClassLoader(null);
        List<InterceptorWithPriority> result = builder.discoverInterceptors();
        assertNotNull(result, "Result must not be null even when classLoader is null");
        // In the test environment we have not added any services → empty list.
        assertTrue(result.isEmpty(), "Expected empty list when no services are visible to the context loader");
    }

    @Test
    void discoverInterceptors_ServiceConfigurationError_MissingClass(@TempDir Path tmp) throws Exception {
        // Service file references a class that does not exist.
        ClassLoader cl = createClassLoaderWithServices(tmp, ConfigSourceInterceptor.class, "com.example.MissingInterceptor");
        builder = builder.forClassLoader(cl);
        ServiceConfigurationError error = assertThrows(ServiceConfigurationError.class, () -> builder.discoverInterceptors(), "Missing class should cause ServiceConfigurationError");
        assertTrue(error.getCause() instanceof ClassNotFoundException, "Cause of the error must be ClassNotFoundException");
    }

    @Test
    void discoverInterceptors_ServiceConfigurationError_InitializerFailure(@TempDir Path tmp) throws Exception {
        // BadInitInterceptor has a static initializer that throws.
        ClassLoader cl = createClassLoaderWithServices(tmp, ConfigSourceInterceptor.class, BadInitInterceptor.class.getName());
        builder = builder.forClassLoader(cl);
        ServiceConfigurationError error = assertThrows(ServiceConfigurationError.class, () -> builder.discoverInterceptors(), "Static initializer failure should result in ServiceConfigurationError");
        assertTrue(error.getCause() instanceof ExceptionInInitializerError, "Cause must be ExceptionInInitializerError");
    }

    @Test
    void discoverInterceptors_SecurityExceptionDuringLoading(@TempDir Path tmp) throws Exception {
        // Custom ClassLoader that throws SecurityException when reading resources.
        ClassLoader cl = new URLClassLoader(new URL[] { tmp.toUri().toURL() }) {

            @Override
            public Enumeration<URL> getResources(String name) throws IOException {
                throw new SecurityException("Access denied to " + name);
            }
        };
        // Still need a valid service file so that ServiceLoader attempts to read it.
        writeServiceFile(tmp, ConfigSourceInterceptorFactory.class, DummyFactory.class.getName());
        builder = builder.forClassLoader(cl);
        SecurityException se = assertThrows(SecurityException.class, () -> builder.discoverInterceptors(), "SecurityException should propagate out of discoverInterceptors");
        assertEquals("Access denied to META-INF/services/" + ConfigSourceInterceptorFactory.class.getName(), se.getMessage());
    }

    @Test
    void discoverInterceptors_IOExceptionDuringResourceAccess(@TempDir Path tmp) throws Exception {
        // Custom ClassLoader that throws IOException when reading resources.
        ClassLoader cl = new URLClassLoader(new URL[] { tmp.toUri().toURL() }) {

            @Override
            public Enumeration<URL> getResources(String name) throws IOException {
                throw new IOException("I/O failure for " + name);
            }
        };
        // Service file entry (its content will never be read because getResources fails).
        writeServiceFile(tmp, ConfigSourceInterceptor.class, DummyInterceptor.class.getName());
        builder = builder.forClassLoader(cl);
        ServiceConfigurationError sce = assertThrows(ServiceConfigurationError.class, () -> builder.discoverInterceptors(), "IOException while reading service configuration should be wrapped in ServiceConfigurationError");
        assertTrue(sce.getCause() instanceof IOException, "Cause must be the original IOException");
    }
}
