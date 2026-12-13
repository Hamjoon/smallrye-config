package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.Iterator;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PropertiesLocationConfigSourceFactoryTest {

    private PropertiesLocationConfigSourceFactory factory;

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Before
    public void setUp() {
        factory = new PropertiesLocationConfigSourceFactory();
    }

    /** -----------------------------------------------------------------------
     *  Public method list (extracted from the class under test)
     *  -----------------------------------------------------------------------
     *  1. public String[] getFileExtensions()
     *  2. public Iterable<ConfigSource> getConfigSources(final ConfigSourceContext context)
     * ----------------------------------------------------------------------- */

    /** -----------------------------------------------------------------------
     *  Basic test for getFileExtensions()
     *  ----------------------------------------------------------------------- */
    @Test
    public void testGetFileExtensionsReturnsPropertiesExtension() {
        String[] extensions = factory.getFileExtensions();
        assertNotNull("Returned array must not be null", extensions);
        assertThat("Array must contain exactly one element", extensions, arrayWithSize(1));
        assertEquals("The only supported extension must be 'properties'", "properties", extensions[0]);
    }

    /** -----------------------------------------------------------------------
     *  Verify that each call returns a new array (no shared mutable state)
     *  ----------------------------------------------------------------------- */
    @Test
    public void testGetFileExtensionsReturnsNewArrayEachCall() {
        String[] first = factory.getFileExtensions();
        String[] second = factory.getFileExtensions();
        assertNotSame("Each call should return a new array instance", first, second);
        // content must be equal
        assertArrayEquals("Content of the arrays must be equal", first, second);
    }

    /** -----------------------------------------------------------------------
     *  Basic test for getConfigSources() – ensure it never returns null
     *  ----------------------------------------------------------------------- */
    @Test
    public void testGetConfigSourcesNeverNull() {
        // Using a minimal stub implementation of ConfigSourceContext
        ConfigSourceContext stubContext = new ConfigSourceContext() {
            @Override public ConfigValue getValue(String name) { return null; }
            @Override public Iterator<String> iterateNames() { return java.util.Collections.emptyIterator(); }
        };
        Iterable<ConfigSource> sources = factory.getConfigSources(stubContext);
        assertNotNull("getConfigSources must never return null", sources);
        // The default implementation may return an empty iterable; ensure we can iterate safely
        Iterator<ConfigSource> it = sources.iterator();
        // No exception should be thrown while iterating
        while (it.hasNext()) {
            ConfigSource cs = it.next();
            assertNotNull("Individual ConfigSource instances must not be null", cs);
        }
    }

    /** -----------------------------------------------------------------------
     *  Edge case: passing null as ConfigSourceContext should result in NPE
     *  ----------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testGetConfigSourcesWithNullContextThrowsNPE() {
        factory.getConfigSources(null);
    }

    /** -----------------------------------------------------------------------
     *  Protected method loadConfigSource – invoked via reflection.
     *  Verify that a PropertiesConfigSource is created with the expected URL and ordinal.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testLoadConfigSourceCreatesPropertiesConfigSource() throws Exception {
        // Create a temporary .properties file
        File tempFile = temporaryFolder.newFile("test.properties");
        // Write a minimal property to make the file non‑empty (optional)
        java.nio.file.Files.write(tempFile.toPath(),
                "key=value".getBytes(java.nio.charset.StandardCharsets.UTF_8));

        URL url = tempFile.toURI().toURL();
        int ordinal = 123;

        // Use reflection to access the protected method
        Method loadMethod = PropertiesLocationConfigSourceFactory.class
                .getDeclaredMethod("loadConfigSource", URL.class, int.class);
        loadMethod.setAccessible(true);

        Object result = loadMethod.invoke(factory, url, ordinal);
        assertNotNull("loadConfigSource must return a ConfigSource instance", result);
        assertTrue("Returned object must implement ConfigSource",
                result instanceof ConfigSource);
        ConfigSource cs = (ConfigSource) result;

        // Verify that the ConfigSource reports the same URL and ordinal if such
        // methods are available. Since we cannot rely on the concrete class API,
        // we check the name contains the file name and the ordinal via reflection.
        // Many ConfigSource implementations expose getName() and getOrdinal().
        Method getNameMethod = cs.getClass().getMethod("getName");
        String name = (String) getNameMethod.invoke(cs);
        assertThat("ConfigSource name should contain the file name",
                name, containsString("test.properties"));

        // Ordinal verification (if method exists)
        try {
            Method getOrdinalMethod = cs.getClass().getMethod("getOrdinal");
            int actualOrdinal = (int) getOrdinalMethod.invoke(cs);
            assertEquals("Ordinal should be as supplied", ordinal, actualOrdinal);
        } catch (NoSuchMethodException ignored) {
            // If the concrete class does not expose getOrdinal, we cannot assert further.
        }
    }

    /** -----------------------------------------------------------------------
     *  Edge case for loadConfigSource – non‑existent URL should trigger IOException.
     *  ----------------------------------------------------------------------- */
    @Test(expected = IOException.class)
    public void testLoadConfigSourceWithInvalidUrlThrowsIOException() throws Exception {
        // Construct a URL that points to a non‑existent file
        File nonexistent = new File(temporaryFolder.getRoot(), "does-not-exist.properties");
        URL badUrl = nonexistent.toURI().toURL();

        Method loadMethod = PropertiesLocationConfigSourceFactory.class
                .getDeclaredMethod("loadConfigSource", URL.class, int.class);
        loadMethod.setAccessible(true);

        // This should throw IOException because the underlying PropertiesConfigSource
        // attempts to read the file.
        loadMethod.invoke(factory, badUrl, 0);
    }

    /** -----------------------------------------------------------------------
     *  Verify that the factory does not claim a custom priority (default OptionalInt.empty())
     *  ----------------------------------------------------------------------- */
    @Test
    public void testDefaultPriorityIsEmpty() {
        // ConfigSourceFactory defines a default getPriority() returning OptionalInt.empty()
        // The concrete factory does not override it, so we expect empty.
        java.util.OptionalInt priority = factory.getPriority();
        assertFalse("Default priority should be empty", priority.isPresent());
    }
}
