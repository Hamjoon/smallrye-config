package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.Collections;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.net.URL;
import java.net.URLClassLoader;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#addDiscoveredValidator()}.
 */
public class SmallRyeConfigBuilder_addDiscoveredValidator_6_STest {

    /**
     * A simple {@link ConfigValidator} implementation that will be discovered via
     * {@code ServiceLoader} when the context class loader points to a temporary
     * {@code META-INF/services} directory.
     */
    public static class TestValidator implements ConfigValidator {
        @Override
        public void validate(SmallRyeConfig config) {
            // no‑op for test purposes
        }

        @Override
        public void validateMapping(Class<?> type, String name, Object value) {
            // no‑op for test purposes
        }
    }

    @Test
    public void testAddDiscoveredValidator() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a temporary class‑loader that contains a ServiceLoader file
        //    for {@code io.smallrye.config.ConfigValidator}
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("validator-spi");
        try {
            // Create the META‑INF/services directory hierarchy
            Path servicesDir = tempDir.resolve("META-INF/services");
            Files.createDirectories(servicesDir);

            // Write the provider configuration file
            Path providerFile = servicesDir.resolve(ConfigValidator.class.getName());
            Files.write(providerFile,
                    Collections.singletonList(TestValidator.class.getName()),
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

            // Build a URLClassLoader that loads from the temporary directory
            URLClassLoader urlClassLoader = new URLClassLoader(
                    new URL[] { tempDir.toUri().toURL() },
                    Thread.currentThread().getContextClassLoader());

            // -----------------------------------------------------------------
            // 2. Switch the thread context class loader to the one we just built
            // -----------------------------------------------------------------
            ClassLoader originalCl = Thread.currentThread().getContextClassLoader();
            Thread.currentThread().setContextClassLoader(urlClassLoader);
            try {
                // -----------------------------------------------------------------
                // 3. Create the builder and invoke addDiscoveredValidator()
                // -----------------------------------------------------------------
                SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
                builder.addDiscoveredValidator();

                // -----------------------------------------------------------------
                // 4. Use reflection to obtain the private 'validators' list
                // -----------------------------------------------------------------
                Field validatorsField = SmallRyeConfigBuilder.class.getDeclaredField("validators");
                validatorsField.setAccessible(true);
                @SuppressWarnings("unchecked")
                List<ConfigValidator> validators = (List<ConfigValidator>) validatorsField.get(builder);

                // -----------------------------------------------------------------
                // 5. Verify that our TestValidator instance has been added
                // -----------------------------------------------------------------
                assertNotNull("Validators list should not be null", validators);
                assertFalse("Validators list should contain at least one element", validators.isEmpty());

                boolean found = validators.stream()
                        .anyMatch(v -> v.getClass().equals(TestValidator.class));

                assertTrue("Discovered validators should include TestValidator", found);
            } finally {
                // Restore the original context class loader
                Thread.currentThread().setContextClassLoader(originalCl);
            }
        } finally {
            // Clean up the temporary directory
            // (best‑effort – failures are ignored as they do not affect the test outcome)
            try {
                Files.walk(tempDir)
                        .sorted((a, b) -> b.compareTo(a)) // delete children before parents
                        .forEach(p -> {
                            try {
                                Files.deleteIfExists(p);
                            } catch (Exception ignored) {
                            }
                        });
            } catch (Exception ignored) {
            }
        }
    }
}
