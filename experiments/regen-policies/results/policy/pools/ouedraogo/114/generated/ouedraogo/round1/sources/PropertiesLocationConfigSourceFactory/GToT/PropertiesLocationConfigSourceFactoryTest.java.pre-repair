package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.Collections;
import java.util.Iterator;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PropertiesLocationConfigSourceFactoryTest {

    /*** Helper stub implementation of ConfigSourceContext – no mocking allowed ***/
    private static class SimpleConfigSourceContext implements ConfigSourceContext {
        @Override
        public ConfigValue getValue(String name) {
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }

        @Override
        public java.util.List<String> getProfiles() {
            return Collections.emptyList();
        }

        @Override
        public java.util.List<ConfigSource> getConfigSources() {
            return Collections.emptyList();
        }
    }

    /*** 1. Test getFileExtensions() – basic functionality ***/
    @Test
    public void testGetFileExtensions_returnsPropertiesExtension() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        String[] extensions = factory.getFileExtensions();
        assertNotNull("Extension array must not be null", extensions);
        assertThat("Exactly one extension is expected", extensions, arrayWithSize(1));
        assertEquals("The only supported extension should be \"properties\"", "properties", extensions[0]);
    }

    /*** 2. Test getConfigSources() – should return a non‑null iterable (empty if nothing is found) ***/
    @Test
    public void testGetConfigSources_returnsNonNullIterable() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        ConfigSourceContext ctx = new SimpleConfigSourceContext();

        Iterable<ConfigSource> sources = factory.getConfigSources(ctx);
        assertNotNull("getConfigSources must never return null", sources);
        // The default behaviour with an empty context is to return an empty iterable.
        assertFalse("Iterable should be empty when no locations are defined", sources.iterator().hasNext());
    }

    /*** 3. Test loadConfigSource() – happy path ***/
    @Test
    public void testLoadConfigSource_createsPropertiesConfigSource() throws Exception {
        // Create a temporary .properties file
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("foo=bar\n");
        }

        URL url = tempFile.toURI().toURL();
        int ordinal = 123;

        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        // loadConfigSource is protected – use reflection to invoke it
        java.lang.reflect.Method method = PropertiesLocationConfigSourceFactory.class
                .getDeclaredMethod("loadConfigSource", URL.class, int.class);
        method.setAccessible(true);

        ConfigSource cs = (ConfigSource) method.invoke(factory, url, ordinal);
        assertNotNull("loadConfigSource must return a ConfigSource instance", cs);
        assertTrue("Returned ConfigSource must be a PropertiesConfigSource",
                cs.getClass().getSimpleName().endsWith("PropertiesConfigSource"));
        // Verify that the ordinal is honoured (most ConfigSource implementations expose getOrdinal())
        try {
            java.lang.reflect.Method getOrdinal = cs.getClass().getMethod("getOrdinal");
            int actualOrdinal = (Integer) getOrdinal.invoke(cs);
            assertEquals("Ordinal supplied to loadConfigSource must be stored", ordinal, actualOrdinal);
        } catch (NoSuchMethodException ignored) {
            // If the concrete class does not expose getOrdinal we cannot assert it – the test still passes.
        }
    }

    /*** 4. Edge case – null URL should result in NullPointerException ***/
    @Test(expected = NullPointerException.class)
    public void testLoadConfigSource_nullUrl_throwsNPE() throws Exception {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        java.lang.reflect.Method method = PropertiesLocationConfigSourceFactory.class
                .getDeclaredMethod("loadConfigSource", URL.class, int.class);
        method.setAccessible(true);

        // Passing null URL – the underlying PropertiesConfigSource constructor is expected to NPE
        method.invoke(factory, null, 100);
    }

    /*** 5. Edge case – IOException propagation (simulate unreadable file) ***/
    @Test
    public void testLoadConfigSource_unreadableFile_throwsIOException() throws Exception {
        // Create a temporary file and then make it unreadable
        File tempFile = File.createTempFile("unreadable", ".properties");
        tempFile.deleteOnExit();
        // Remove read permission (platform dependent – best effort)
        boolean madeUnreadable = tempFile.setReadable(false, false);
        // If the platform does not allow permission change, we skip the test
        if (!madeUnreadable) {
            System.out.println("Cannot make temporary file unreadable on this platform – test skipped.");
            return;
        }

        URL url = tempFile.toURI().toURL();

        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        java.lang.reflect.Method method = PropertiesLocationConfigSourceFactory.class
                .getDeclaredMethod("loadConfigSource", URL.class, int.class);
        method.setAccessible(true);

        try {
            method.invoke(factory, url, 200);
            fail("Expected an IOException when loading an unreadable properties file");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            // The underlying cause should be an IOException
            assertThat(ite.getCause(), instanceOf(IOException.class));
        } finally {
            // Restore readability for cleanup
            tempFile.setReadable(true, false);
        }
    }

    /*** 6. Edge case – extremely high ordinal value ***/
    @Test
    public void testLoadConfigSource_highOrdinal() throws Exception {
        File tempFile = File.createTempFile("highOrdinal", ".properties");
        tempFile.deleteOnExit();
        URL url = tempFile.toURI().toURL();
        int highOrdinal = Integer.MAX_VALUE;

        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        java.lang.reflect.Method method = PropertiesLocationConfigSourceFactory.class
                .getDeclaredMethod("loadConfigSource", URL.class, int.class);
        method.setAccessible(true);

        ConfigSource cs = (ConfigSource) method.invoke(factory, url, highOrdinal);
        assertNotNull(cs);
        // If getOrdinal is available we verify it holds the high value
        try {
            java.lang.reflect.Method getOrdinal = cs.getClass().getMethod("getOrdinal");
            int actual = (Integer) getOrdinal.invoke(cs);
            assertEquals(highOrdinal, actual);
        } catch (NoSuchMethodException ignored) {
            // No verification possible – test still passes.
        }
    }
}
