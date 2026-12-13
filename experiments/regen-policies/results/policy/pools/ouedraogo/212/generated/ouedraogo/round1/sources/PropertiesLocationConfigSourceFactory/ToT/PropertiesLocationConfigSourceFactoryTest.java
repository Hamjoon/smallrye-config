package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Unit tests for {@link PropertiesLocationConfigSourceFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>{@link PropertiesLocationConfigSourceFactory#getFileExtensions()}</li>
 *   <li>{@link PropertiesLocationConfigSourceFactory#loadConfigSource(java.net.URL,int)}</li>
 *   <li>{@link PropertiesLocationConfigSourceFactory#getConfigSources(ConfigSourceContext)}</li>
 * </ul>
 *
 * No mocking of SmallRye‑Config classes is performed; simple stub implementations are used
 * for {@link ConfigSourceContext} and {@link ConfigValue} where required.
 */
public class PropertiesLocationConfigSourceFactoryTest {

    /** Simple stub for {@link ConfigValue}. All methods return {@code null}. */
    private static class StubConfigValue implements ConfigValue {
        @Override public String getName() { return null; }
        @Override public String getValue() { return null; }
        @Override public String getRawValue() { return null; }
        @Override public String getSourceName() { return null; }
        @Override public int getSourceOrdinal() { return 0; }
        @Override public String getConfigSourceName() { return null; }
    }

    /** Minimal {@link ConfigSourceContext} implementation used by the tests. */
    private static class StubConfigSourceContext implements ConfigSourceContext {
        @Override public ConfigValue getValue(String name) { return null; }

        @Override public Iterator<String> iterateNames() { return Collections.emptyIterator(); }

        @Override public List<String> getProfiles() { return Collections.emptyList(); }

        @Override public List<ConfigSource> getConfigSources() { return Collections.emptyList(); }
    }

    /**
     * Verify that the factory reports exactly one supported file extension
     * and that the returned array is a fresh copy each time.
     */
    @Test
    public void testGetFileExtensions() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        String[] extensions1 = factory.getFileExtensions();
        assertNotNull("Extensions array must not be null", extensions1);
        assertThat("Exactly one extension is supported", extensions1, arrayWithSize(1));
        assertEquals("The supported extension must be \"properties\"", "properties", extensions1[0]);

        // Mutate the returned array and ensure a subsequent call is unaffected
        extensions1[0] = "changed";
        String[] extensions2 = factory.getFileExtensions();
        assertEquals("Factory must return a fresh copy on each call", "properties", extensions2[0]);
    }

    /**
     * Exercise {@link PropertiesLocationConfigSourceFactory#loadConfigSource(URL,int)}.
     * The method is {@code protected}, therefore we invoke it via reflection.
     *
     * The test creates a temporary *.properties file, loads it and checks that
     * a non‑null {@link ConfigSource} instance whose concrete class is
     * {@code PropertiesConfigSource} is returned.
     */
    @Test
    public void testLoadConfigSource_success() throws Exception {
        // Create a temporary properties file with a single entry
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();
        java.nio.file.Files.write(tempFile.toPath(),
                Collections.singletonList("my.key=myValue"));

        URL fileUrl = tempFile.toURI().toURL();
        int ordinal = 100;

        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        // Use reflection to access the protected method
        java.lang.reflect.Method method = PropertiesLocationConfigSourceFactory.class
                .getDeclaredMethod("loadConfigSource", URL.class, int.class);
        method.setAccessible(true);

        Object result = method.invoke(factory, fileUrl, ordinal);
        assertNotNull("loadConfigSource must not return null", result);
        assertTrue("Result must implement ConfigSource", result instanceof ConfigSource);

        // Verify that the concrete implementation is the expected one
        assertEquals("Concrete class should be PropertiesConfigSource",
                "io.smallrye.config.PropertiesConfigSource",
                result.getClass().getName());
    }

    /**
     * The {@code loadConfigSource} method propagates {@link IOException}
     * thrown by the {@code PropertiesConfigSource} constructor.
     *
     * To simulate this situation we supply a {@code URL} whose protocol
     * handler deliberately throws an {@link IOException} when a connection
     * is opened.  The handler is created via an anonymous {@code URLStreamHandler}.
     */
    @Test(expected = IOException.class)
    public void testLoadConfigSource_ioException() throws Exception {
        // URL with a custom handler that throws IOException on openConnection()
        URL badUrl = new URL(null, "bad://nonexistent", new java.net.URLStreamHandler() {
            @Override protected java.net.URLConnection openConnection(URL u) throws IOException {
                throw new IOException("forced failure");
            }
        });

        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        java.lang.reflect.Method method = PropertiesLocationConfigSourceFactory.class
                .getDeclaredMethod("loadConfigSource", URL.class, int.class);
        method.setAccessible(true);

        // The invocation must result in an IOException bubbling up
        method.invoke(factory, badUrl, 0);
    }

    /**
     * Verify that {@link PropertiesLocationConfigSourceFactory#getConfigSources(ConfigSourceContext)}
     * delegates to the superclass implementation and returns an empty iterable when the
     * context does not provide any configuration locations.
     */
    @Test
    public void testGetConfigSources_empty() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        ConfigSourceContext emptyContext = new StubConfigSourceContext();

        Iterable<ConfigSource> sources = factory.getConfigSources(emptyContext);
        assertNotNull("Returned iterable must not be null", sources);

        // Convert to a list for easier assertions
        java.util.List<ConfigSource> sourceList = new java.util.ArrayList<>();
        for (ConfigSource cs : sources) {
            sourceList.add(cs);
        }
        assertTrue("When no locations are present the iterable should be empty", sourceList.isEmpty());
    }
}
