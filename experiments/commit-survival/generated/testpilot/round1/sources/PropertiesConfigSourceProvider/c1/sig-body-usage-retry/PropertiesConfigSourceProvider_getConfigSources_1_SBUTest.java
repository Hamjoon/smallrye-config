package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProvider_getConfigSources_1_SBUTest {

    /**
     * The {@link PropertiesConfigSourceProvider} constructor requires three arguments:
     * <ul>
     *   <li>a location (the name of the properties resource to load)</li>
     *   <li>the {@link ClassLoader} used to locate the resource</li>
     *   <li>a flag indicating whether the resource is optional</li>
     * </ul>
     *
     * <p>This test verifies the behaviour when the requested resource does **not** exist but is marked
     * as optional. In that case {@code getConfigSources} must return an empty list rather than throwing
     * an exception.</p>
     */
    @Test
    public void testGetConfigSourcesWhenResourceIsMissingAndOptional() {
        // Arrange: a location that does not exist on the classpath
        String missingLocation = "nonexistent.properties";
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        // The third argument (optional) is set to true so the provider should tolerate the missing file
        PropertiesConfigSourceProvider provider = new PropertiesConfigSourceProvider(missingLocation, classLoader, true);

        // Act: request the config sources
        List<ConfigSource> actualSources = provider.getConfigSources(classLoader);

        // Assert: the provider returns an empty (but non‑null) list
        assertNotNull("Returned list must not be null", actualSources);
        assertTrue("Returned list must be empty when the resource is missing and optional", actualSources.isEmpty());
    }

    /**
     * This test verifies the normal (happy‑path) behaviour when a valid properties file is present.
     * A temporary properties file is created on the file system, its URL is passed as the location,
     * and the resulting {@link ConfigSource} is inspected to ensure the property is correctly loaded.
     */
    @Test
    public void testGetConfigSourcesWhenResourceExists() throws Exception {
        // Arrange: create a temporary properties file with a single entry
        java.nio.file.Path tempFile = java.nio.file.Files.createTempFile("test-config", ".properties");
        java.nio.file.Files.write(tempFile,
                java.util.Collections.singletonList("my.key=myValue"),
                java.nio.charset.StandardCharsets.UTF_8);
        // Ensure the file is deleted on JVM exit
        tempFile.toFile().deleteOnExit();

        // The location is the file URL (e.g., "file:/tmp/.../test-config12345.properties")
        String location = tempFile.toUri().toString();
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

        // The resource is not optional – if it cannot be read the provider should throw an exception,
        // but because we have just created it the call must succeed.
        PropertiesConfigSourceProvider provider = new PropertiesConfigSourceProvider(location, classLoader, false);

        // Act
        List<ConfigSource> sources = provider.getConfigSources(classLoader);

        // Assert
        assertNotNull("Returned list must not be null", sources);
        assertEquals("Exactly one ConfigSource should be produced for the temporary file", 1, sources.size());

        ConfigSource configSource = sources.get(0);
        assertEquals("The property value must be read from the temporary file",
                "myValue", configSource.getValue("my.key"));
        // The name of the ConfigSource usually contains the location; we check that it at least
        // contains the file name to make sure we got the expected source.
        assertTrue("ConfigSource name should contain the temporary file name",
                configSource.getName().contains(tempFile.getFileName().toString()));
    }
}
