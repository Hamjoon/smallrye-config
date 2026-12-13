package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URL;
import java.util.Iterator;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertiesLocationConfigSourceFactoryTest {

    private PropertiesLocationConfigSourceFactory factory;

    @Before
    public void setUp() {
        factory = new PropertiesLocationConfigSourceFactory();
    }

    /**
     * Verify that the factory reports the correct file extension.
     */
    @Test
    public void testGetFileExtensions() {
        String[] extensions = factory.getFileExtensions();
        assertNotNull("Extensions array must not be null", extensions);
        assertEquals("Exactly one extension is expected", 1, extensions.length);
        assertEquals("The extension must be 'properties'", "properties", extensions[0]);
    }

    /**
     * The {@code loadConfigSource} method is protected. We invoke it via reflection
     * and verify that it creates a {@link PropertiesConfigSource} instance that can
     * read the supplied properties file.
     */
    @Test
    public void testLoadConfigSourceCreatesPropertiesConfigSource() throws Exception {
        // 1. Create a temporary properties file
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("my.key=hello\n");
            writer.write("another.key=world\n");
        }

        URL url = tempFile.toURI().toURL();
        int ordinal = 200;

        // 2. Use reflection to call the protected method
        Method loadMethod = PropertiesLocationConfigSourceFactory.class
                .getDeclaredMethod("loadConfigSource", URL.class, int.class);
        loadMethod.setAccessible(true);
        ConfigSource configSource = (ConfigSource) loadMethod.invoke(factory, url, ordinal);

        // 3. Basic assertions about the created ConfigSource
        assertNotNull("ConfigSource must not be null", configSource);
        assertThat("ConfigSource should be an instance of PropertiesConfigSource",
                configSource.getClass().getSimpleName(), is("PropertiesConfigSource"));

        // 4. Verify that the properties can be read back through the ConfigSource API
        // The ConfigSource API from MicroProfile defines getValue(String) returning ConfigValue.
        // As we cannot depend on the exact implementation, we just check that the source
        // contains the expected keys via iterator.
        Iterator<String> names = configSource.getPropertyNames().iterator();
        assertTrue("ConfigSource should contain at least one property", names.hasNext());
        // Simple containment check
        boolean containsMyKey = false;
        boolean containsAnotherKey = false;
        while (names.hasNext()) {
            String name = names.next();
            if ("my.key".equals(name)) {
                containsMyKey = true;
            }
            if ("another.key".equals(name)) {
                containsAnotherKey = true;
            }
        }
        assertTrue("ConfigSource must contain 'my.key'", containsMyKey);
        assertTrue("ConfigSource must contain 'another.key'", containsAnotherKey);
    }

    /**
     * Verify that {@code getConfigSources} does not throw and returns a non‑null
     * {@link Iterable}. The actual content depends on the environment (classpath,
     * file system, etc.) so we only assert structural properties.
     */
    @Test
    public void testGetConfigSourcesReturnsNonNullIterable() {
        // Mock a minimal ConfigSourceContext – we do not need any specific behavior
        ConfigSourceContext mockContext = Mockito.mock(ConfigSourceContext.class);
        Mockito.when(mockContext.iterateNames()).thenReturn(Mockito.mock(Iterator.class));
        Mockito.when(mockContext.getValue(Mockito.anyString())).thenReturn(Mockito.mock(ConfigValue.class));

        Iterable<ConfigSource> sources = factory.getConfigSources(mockContext);
        assertNotNull("getConfigSources must never return null", sources);
        // The iterable should be traversable without throwing
        for (ConfigSource cs : sources) {
            assertNotNull("Each ConfigSource in the iterable must be non‑null", cs);
            // Further checks could be added if we had a predictable environment
        }
    }

    /**
     * Ensure that the factory respects the {@code failOnMissingFile} contract.
     * The default implementation in the abstract superclass should return {@code false},
     * meaning missing files are ignored rather than causing an exception.
     */
    @Test
    public void testFailOnMissingFileDefault() throws Exception {
        // The method is protected in the superclass; we use reflection to invoke it.
        Method failMethod = AbstractLocationConfigSourceFactory.class
                .getDeclaredMethod("failOnMissingFile");
        failMethod.setAccessible(true);
        boolean failOnMissing = (boolean) failMethod.invoke(factory);
        assertFalse("Default implementation should not fail on missing files", failOnMissing);
    }
}
