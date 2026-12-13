package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;

public class SmallRyeConfigBuilder_addDiscoveredInterceptors_4_SUTest {

    /**
     * Verifies that {@code SmallRyeConfigBuilder#addDiscoveredInterceptors()} discovers a
     * {@link ConfigSourceInterceptorFactory} registered via the ServiceLoader mechanism and
     * that the discovered interceptor is actually applied to configuration values.
     *
     * <p>The test creates a temporary {@code META-INF/services} file that registers a
     * custom {@code TestInterceptorFactory}. The interceptor simply prefixes every
     * configuration value with {@code "intercepted:"}. After building the configuration
     * with {@code addDiscoveredInterceptors()}, the test checks that the prefix is
     * present, proving that the interceptor was discovered and invoked.</p>
     */
    @Test
    public void testAddDiscoveredInterceptors() throws Exception {
        // ---------------------------------------------------------------------
        // 1. Prepare a system property that will be read by the default
        //    SystemPropertiesConfigSource (added by addDefaultSources()).
        // ---------------------------------------------------------------------
        final String key = "test.intercepted.key";
        final String originalValue = "original";
        System.setProperty(key, originalValue);

        // ---------------------------------------------------------------------
        // 2. Create a temporary service provider file for
        //    ConfigSourceInterceptorFactory.
        // ---------------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("smallrye-config-test");
        Path servicesDir = Files.createDirectories(tempDir.resolve("META-INF/services"));
        Path serviceFile = servicesDir.resolve(ConfigSourceInterceptorFactory.class.getName());

        // Write the fully‑qualified name of the test factory (inner class) into the file.
        String factoryClassName = SmallRyeConfigBuilder_addDiscoveredInterceptors_4_SUTest.TestInterceptorFactory.class.getName();
        Files.write(serviceFile, Collections.singleton(factoryClassName), StandardOpenOption.CREATE);

        // ---------------------------------------------------------------------
        // 3. Build a URLClassLoader that points to the temporary directory and set it
        //    as the thread‑context class loader (the builder uses this loader for
        //    ServiceLoader discovery).
        // ---------------------------------------------------------------------
        ClassLoader originalCl = Thread.currentThread().getContextClassLoader();
        URLClassLoader testCl = new URLClassLoader(new URL[] { tempDir.toUri().toURL() }, originalCl);
        Thread.currentThread().setContextClassLoader(testCl);

        try {
            // -----------------------------------------------------------------
            // 4. Build the configuration using the builder under test.
            // -----------------------------------------------------------------
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()          // brings in the system‑property source
                    .addDiscoveredInterceptors() // should discover our TestInterceptorFactory
                    .build();

            // -----------------------------------------------------------------
            // 5. Verify that the interceptor was applied: the value should be
            //    prefixed with "intercepted:".
            // -----------------------------------------------------------------
            String intercepted = config.getValue(key, String.class);
            assertEquals("intercepted:" + originalValue, intercepted);
        } finally {
            // -----------------------------------------------------------------
            // 6. Clean‑up: restore original class loader and delete temporary files.
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(originalCl);
            System.clearProperty(key);
            // Delete temporary directory recursively
            deleteRecursively(tempDir);
        }
    }

    // -------------------------------------------------------------------------
    // Helper: recursive delete of a directory tree.
    // -------------------------------------------------------------------------
    private static void deleteRecursively(Path path) throws IOException {
        if (Files.notExists(path)) {
            return;
        }
        Files.walk(path)
                .sorted(Comparator.reverseOrder())
                .forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignored) {
                    }
                });
    }

    // -------------------------------------------------------------------------
    // Test interceptor factory – discovered via ServiceLoader.
    // -------------------------------------------------------------------------
    public static class TestInterceptorFactory implements ConfigSourceInterceptorFactory {
        @Override
        public ConfigSourceInterceptor getInterceptor(ConfigSource configSource) {
            return new ConfigSourceInterceptor() {
                @Override
                public String getValue(ConfigSourceInterceptorContext context, String name) {
                    // Obtain the original value from the delegate chain.
                    String original = context.proceed(name);
                    // If the original value is null we simply return null (no interception).
                    return original == null ? null : "intercepted:" + original;
                }

                @Override
                public Iterable<String> getValueNames(ConfigSourceInterceptorContext context) {
                    // Delegate without modification.
                    return context.proceedNames();
                }
            };
        }
    }
}
