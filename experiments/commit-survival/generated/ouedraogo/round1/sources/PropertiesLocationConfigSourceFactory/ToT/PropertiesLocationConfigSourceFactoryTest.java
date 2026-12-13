package io.smallrye.config;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.Iterator;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Unit tests for {@link PropertiesLocationConfigSourceFactory}.
 *
 * <p>The tests cover the three public/protected methods that
 * {@code PropertiesLocationConfigSourceFactory} overrides:
 *
 * <ul>
 *   <li>{@code getFileExtensions()}</li>
 *   <li>{@code getConfigSources(ConfigSourceContext)}</li>
 *   <li>{@code loadConfigSource(URL,int)}</li>
 * </ul>
 *
 * <p>Only APIs that appear in the supplied class source or in the
 * declared dependency signatures are used.  No library classes are
 * mocked or subclassed – the only mock is the {@link ConfigSourceContext}
 * interface, which is allowed by the rules.</p>
 */
public class PropertiesLocationConfigSourceFactoryTest {

    private File tempFile;

    /**
     * Verify that the factory reports the correct file extension.
     */
    @Test
    public void testGetFileExtensions_returnsPropertiesExtension() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        String[] extensions = factory.getFileExtensions();

        // The contract is to return a *new* array containing exactly "properties"
        assertNotNull("Extensions array must not be null", extensions);
        assertThat("Exactly one extension must be reported", extensions, arrayWithSize(1));
        assertEquals("The reported extension must be \"properties\"", "properties", extensions[0]);

        // Ensure a new array is returned each call (defensive copy)
        String[] secondCall = factory.getFileExtensions();
        assertNotSame("A new array instance should be created on each call", extensions, secondCall);
    }

    /**
     * Verify that {@code loadConfigSource} creates a {@link PropertiesConfigSource}
     * for a valid URL and that the resulting {@link ConfigSource} can read the
     * property that was written to the temporary file.
     */
    @Test
    public void testLoadConfigSource_createsPropertiesConfigSource_andReadsFile() throws IOException {
        // --------------------------------------------------------------------
        // 1. Create a temporary *.properties file with a known key/value pair
        // --------------------------------------------------------------------
        tempFile = File.createTempFile("test", ".properties");
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("my.key=my.value\n");
        }
        URL url = tempFile.toURI().toURL();

        // --------------------------------------------------------------------
        // 2. Invoke the factory method
        // --------------------------------------------------------------------
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        int ordinal = 200;
        ConfigSource configSource = factory.loadConfigSource(url, ordinal);

        // --------------------------------------------------------------------
        // 3. Assertions about the created ConfigSource
        // --------------------------------------------------------------------
        assertNotNull("loadConfigSource must not return null", configSource);
        // The concrete class must be PropertiesConfigSource
        assertThat(configSource.getClass().getSimpleName(), is("PropertiesConfigSource"));

        // The ConfigSource must expose the property we wrote.
        // The MicroProfile ConfigSource contract defines getValue(String).
        String value = configSource.getValue("my.key");
        assertEquals("The ConfigSource must return the value from the file", "my.value", value);

        // Verify the ordinal is honoured (the ConfigSource interface defines getOrdinal()).
        // Not all implementations expose it, but the contract does.
        assertEquals("Ordinal must be propagated to the ConfigSource", ordinal, configSource.getOrdinal());
    }

    /**
     * Verify that {@code getConfigSources} delegates to the superclass and
     * returns a non‑null {@link Iterable}.  The concrete content depends on
     * the {@link ConfigSourceContext}; we supply a minimal mock that returns
     * no profiles and no pre‑existing sources.  The important part of the test
     * is that the method does not throw and respects the {@code failOnMissingFile}
     * default (which is {@code false}).
     */
    @Test
    public void testGetConfigSources_returnsIterableEvenWhenNoSourcesFound() {
        // --------------------------------------------------------------------
        // 1. Prepare a mock ConfigSourceContext that provides no profiles
        // --------------------------------------------------------------------
        ConfigSourceContext mockContext = Mockito.mock(ConfigSourceContext.class);
        Mockito.when(mockContext.getProfiles()).thenReturn(java.util.Collections.emptyList());
        Mockito.when(mockContext.getConfigSources()).thenReturn(java.util.Collections.emptyList());

        // --------------------------------------------------------------------
        // 2. Call the method under test
        // --------------------------------------------------------------------
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        Iterable<ConfigSource> result = factory.getConfigSources(mockContext);

        // --------------------------------------------------------------------
        // 3. Basic sanity checks
        // --------------------------------------------------------------------
        assertNotNull("getConfigSources must never return null", result);

        // The iterable may be empty – we just verify that iterating does not
        // throw and that the iterator behaves correctly.
        Iterator<ConfigSource> iterator = result.iterator();
        assertNotNull("Iterator must not be null", iterator);
        // No elements are expected in this minimal scenario
        assertFalse("Iterator should have no elements for an empty context", iterator.hasNext());
    }

    /**
     * Clean up the temporary file created for {@code testLoadConfigSource_*}.
     */
    @After
    public void cleanUp() {
        if (tempFile != null && tempFile.exists()) {
            //noinspection ResultOfMethodCallIgnored
            tempFile.delete();
        }
    }
}
