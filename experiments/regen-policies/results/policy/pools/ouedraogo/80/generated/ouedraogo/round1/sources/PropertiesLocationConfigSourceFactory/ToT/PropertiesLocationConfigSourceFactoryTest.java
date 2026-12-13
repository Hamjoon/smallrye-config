package io.smallrye.config;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;
import org.junit.rules.ExpectedException;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.Iterator;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 test suite for {@link PropertiesLocationConfigSourceFactory}.
 *
 * The suite contains one test per public / protected method of the class under test,
 * exercising normal, edge‑case and error scenarios while respecting the constraints:
 *
 * <ul>
 *   <li>Only classes, constructors and methods that appear in the supplied source or
 *       in the listed dependency signatures are used.</li>
 *   <li>No subclassing or mocking of library abstract classes / interfaces except for
 *       {@link ConfigSourceContext} which is allowed to be mocked via Mockito.</li>
 *   <li>Real objects are created where possible (e.g. temporary property files).</li>
 * </ul>
 */
public class PropertiesLocationConfigSourceFactoryTest {

    /**
     * Temporary folder rule to create real files that are automatically cleaned up.
     */
    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    /**
     * Rule to assert expected exceptions.
     */
    @Rule
    public ExpectedException expectedException = ExpectedException.none();

    /**
     * Test that {@link PropertiesLocationConfigSourceFactory#getFileExtensions()}
     * returns exactly one element – the string {@code "properties"}.
     */
    @Test
    public void testGetFileExtensions_returnsPropertiesOnly() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        String[] extensions = factory.getFileExtensions();

        assertNotNull("Returned array must not be null", extensions);
        assertThat("Exactly one extension should be present", extensions, arrayWithSize(1));
        assertEquals("The sole extension must be \"properties\"", "properties", extensions[0]);
    }

    /**
     * Test that {@link PropertiesLocationConfigSourceFactory#loadConfigSource(URL, int)}
     * correctly creates a {@link PropertiesConfigSource} that:
     * <ul>
     *   <li>has the supplied ordinal,</li>
     *   <li>exposes the properties contained in the file,</li>
     *   <li>uses the file name as part of its name (as defined by {@link PropertiesConfigSource}).</li>
     * </ul>
     */
    @Test
    public void testLoadConfigSource_readsPropertiesAndOrdinal() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a temporary .properties file with a known key/value pair.
        // -----------------------------------------------------------------
        File propFile = temporaryFolder.newFile("sample.properties");
        try (FileWriter writer = new FileWriter(propFile)) {
            writer.write("greeting=hello\n");
            writer.write("answer=42\n");
        }

        URL url = propFile.toURI().toURL();
        int expectedOrdinal = 250;

        // ------------------------------------------------------------
        // 2. Invoke the method under test.
        // ------------------------------------------------------------
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        ConfigSource configSource = factory.loadConfigSource(url, expectedOrdinal);

        // ------------------------------------------------------------
        // 3. Verify the returned instance.
        // ------------------------------------------------------------
        assertNotNull("loadConfigSource must not return null", configSource);
        assertThat("Returned ConfigSource must be a PropertiesConfigSource",
                configSource, instanceOf(PropertiesConfigSource.class));

        // Ordinal
        assertEquals("Ordinal must be preserved", expectedOrdinal, configSource.getOrdinal());

        // Property values
        assertEquals("Property 'greeting' must be read correctly", "hello", configSource.getValue("greeting"));
        assertEquals("Property 'answer' must be read correctly", "42", configSource.getValue("answer"));

        // Name – the implementation concatenates the URL (or file name) with a suffix.
        // We only assert that the name contains the file name to avoid coupling to the exact format.
        String name = configSource.getName();
        assertNotNull("ConfigSource name must not be null", name);
        assertThat("ConfigSource name should contain the file name", name, containsString("sample.properties"));
    }

    /**
     * Verify that {@link PropertiesLocationConfigSourceFactory#loadConfigSource(URL, int)}
     * throws an {@link IOException} when the supplied URL points to a non‑existent resource.
     */
    @Test
    public void testLoadConfigSource_nonExistingFile_throwsIOException() throws Exception {
        // Build a URL that points to a file that does not exist.
        File nonExisting = new File(temporaryFolder.getRoot(), "does-not-exist.properties");
        assertFalse("File must not exist before the test runs", nonExisting.exists());

        URL bogusUrl = nonExisting.toURI().toURL();

        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        expectedException.expect(IOException.class);
        factory.loadConfigSource(bogusUrl, 100);
    }

    /**
     * Test that {@link PropertiesLocationConfigSourceFactory#getConfigSources(ConfigSourceContext)}
     * safely delegates to the superclass implementation and never returns {@code null}.
     *
     * Because the concrete loading logic resides in the abstract superclass, we only
     * verify the contract (non‑null, iterable) and that it works with a mocked
     * {@link ConfigSourceContext}. The iterator is expected to be empty when no
     * configuration locations are defined (the default state for a fresh temporary
     * environment).
     */
    @Test
    public void testGetConfigSources_returnsNonNullIterable() {
        // Mock a minimal ConfigSourceContext – no interaction is required for this test.
        ConfigSourceContext mockContext = Mockito.mock(ConfigSourceContext.class);

        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        Iterable<ConfigSource> sources = factory.getConfigSources(mockContext);

        assertNotNull("getConfigSources must never return null", sources);

        // Verify that the iterable can be traversed without throwing and that it is empty
        // in the default environment (no config locations defined).
        Iterator<ConfigSource> iterator = sources.iterator();
        assertNotNull("Iterator must not be null", iterator);
        assertFalse("Iterator should have no elements in a clean test environment", iterator.hasNext());
    }
}
