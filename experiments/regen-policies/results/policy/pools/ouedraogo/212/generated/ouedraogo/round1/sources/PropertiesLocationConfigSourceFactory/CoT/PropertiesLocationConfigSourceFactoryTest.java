package io.smallrye.config;
import io.smallrye.config.ConfigSourceContext;


import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URL;
import java.util.Iterator;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class PropertiesLocationConfigSourceFactoryTest {

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    /**
     * Verify that the factory reports the correct file extension.
     */
    @Test
    public void testGetFileExtensions() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        String[] extensions = factory.getFileExtensions();
        assertNotNull("Extensions array must not be null", extensions);
        assertThat("Factory must support exactly one extension", extensions, arrayWithSize(1));
        assertEquals("The supported extension must be \"properties\"", "properties", extensions[0]);
    }

    /**
     * Basic sanity check for {@code getConfigSources}. The method is delegated to the
     * super‑class implementation; we only assert that it never returns {@code null}
     * and that it returns an {@link Iterable}.
     */
    @Test
    public void testGetConfigSourcesNotNull() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        // Use a Mockito mock for the context – the concrete behaviour of the
        // super‑class is not the focus of this test.
        ConfigSourceContext mockContext = mock(ConfigSourceContext.class);
        when(mockContext.iterateNames()).thenReturn(mock(Iterator.class));

        Iterable<ConfigSource> sources = factory.getConfigSources(mockContext);
        assertNotNull("getConfigSources must never return null", sources);
        // The iterable may be empty; just ensure we can iterate without exception.
        for (ConfigSource cs : sources) {
            assertNotNull("Each ConfigSource in the iterable must be non‑null", cs);
        }
    }

    /**
     * Verify that {@code loadConfigSource} creates a {@link PropertiesConfigSource}
     * for a valid properties file and that the supplied ordinal is preserved.
     */
    @Test
    public void testLoadConfigSourceValidFile() throws Exception {
        // Create a temporary *.properties file with a single entry.
        File tempFile = temporaryFolder.newFile("test.properties");
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("my.key=myValue\n");
        }

        URL fileUrl = tempFile.toURI().toURL();
        int ordinal = 123;

        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        // Access the protected method via reflection.
        Method loadMethod = PropertiesLocationConfigSourceFactory.class
                .getDeclaredMethod("loadConfigSource", URL.class, int.class);
        loadMethod.setAccessible(true);

        ConfigSource configSource = (ConfigSource) loadMethod.invoke(factory, fileUrl, ordinal);

        assertNotNull("ConfigSource must not be null", configSource);
        assertThat("ConfigSource must be an instance of PropertiesConfigSource",
                configSource.getClass().getSimpleName(), equalTo("PropertiesConfigSource"));
        assertEquals("Ordinal must be propagated correctly", ordinal, configSource.getOrdinal());

        // Verify that the property can be read through the ConfigSource.
        assertEquals("myValue", configSource.getValue("my.key"));
    }

    /**
     * The {@code loadConfigSource} method should propagate an {@link IOException}
     * when the underlying URL cannot be opened (e.g., the file does not exist).
     */
    @Test
    public void testLoadConfigSourceNonExistingFileThrowsIOException() throws Exception {
        // Build a URL that points to a non‑existent file.
        File nonExistent = new File(temporaryFolder.getRoot(), "does-not-exist.properties");
        URL badUrl = nonExistent.toURI().toURL();

        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        Method loadMethod = PropertiesLocationConfigSourceFactory.class
                .getDeclaredMethod("loadConfigSource", URL.class, int.class);
        loadMethod.setAccessible(true);

        try {
            loadMethod.invoke(factory, badUrl, 0);
            fail("Expected an InvocationTargetException wrapping an IOException");
        } catch (InvocationTargetException ite) {
            // The cause should be an IOException.
            assertThat("Root cause must be IOException", ite.getCause(), instanceOf(IOException.class));
        }
    }

    /**
     * Edge case: loading a config source with a negative ordinal. The factory
     * does not validate the ordinal, so the created ConfigSource should retain
     * the negative value.
     */
    @Test
    public void testLoadConfigSourceNegativeOrdinal() throws Exception {
        // Create a minimal properties file.
        File tempFile = temporaryFolder.newFile("neg.properties");
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("a=b\n");
        }

        URL url = tempFile.toURI().toURL();
        int negativeOrdinal = -10;

        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        Method loadMethod = PropertiesLocationConfigSourceFactory.class
                .getDeclaredMethod("loadConfigSource", URL.class, int.class);
        loadMethod.setAccessible(true);

        ConfigSource cs = (ConfigSource) loadMethod.invoke(factory, url, negativeOrdinal);
        assertNotNull(cs);
        assertEquals("Ordinal should be the negative value supplied", negativeOrdinal, cs.getOrdinal());
    }
}
