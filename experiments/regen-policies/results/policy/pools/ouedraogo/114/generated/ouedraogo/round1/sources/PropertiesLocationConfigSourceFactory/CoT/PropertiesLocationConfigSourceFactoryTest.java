package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.net.URL;
import java.util.Iterator;

import org.mockito.Mockito;

/**
 * Unit tests for {@link PropertiesLocationConfigSourceFactory}.
 */
public class PropertiesLocationConfigSourceFactoryTest {

    /**
     * Verify that {@code getFileExtensions()} returns an array containing only
     * the {@code "properties"} extension.
     */
    @Test
    public void testGetFileExtensions_basic() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        String[] extensions = factory.getFileExtensions();

        assertNotNull("Extensions array must not be null", extensions);
        assertEquals("Exactly one extension should be reported", 1, extensions.length);
        assertEquals("The reported extension must be \"properties\"", "properties", extensions[0]);
    }

    /**
     * Verify that each call to {@code getFileExtensions()} returns a new array
     * (i.e. callers cannot modify the internal state of the factory by changing
     * the returned array).
     */
    @Test
    public void testGetFileExtensions_immutability() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        String[] first = factory.getFileExtensions();
        first[0] = "tampered";

        String[] second = factory.getFileExtensions();
        assertEquals("Subsequent calls must not be affected by modifications to previous arrays",
                "properties", second[0]);
    }

    /**
     * Verify that {@code getConfigSources(context)} does not throw and returns
     * a non‑null {@link Iterable}. With a minimal {@link ConfigSourceContext}
     * implementation (no profiles, no config sources) the result is expected to
     * be empty.
     */
    @Test
    public void testGetConfigSources_basic() {
        // Create a mock ConfigSourceContext that behaves like an empty context
        ConfigSourceContext mockContext = Mockito.mock(ConfigSourceContext.class);
        Mockito.when(mockContext.iterateNames()).thenReturn(Mockito.mock(Iterator.class));
        Mockito.when(mockContext.getProfiles()).thenReturn(java.util.Collections.emptyList());

        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        Iterable<ConfigSource> sources = factory.getConfigSources(mockContext);

        assertNotNull("The returned Iterable must not be null", sources);
        // The default implementation of AbstractLocationConfigSourceFactory returns an empty iterable
        // when no locations are discovered, so we simply verify that we can iterate without error.
        int count = 0;
        for (ConfigSource cs : sources) {
            count++;
        }
        assertEquals("With an empty context we expect no ConfigSource instances", 0, count);
    }

    /**
     * Verify that {@code loadConfigSource(URL, int)} creates a {@link PropertiesConfigSource}
     * with the supplied URL and ordinal.
     */
    @Test
    public void testLoadConfigSource_success() throws IOException {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        URL testUrl = new URL("file:/tmp/dummy.properties");
        int testOrdinal = 123;

        ConfigSource source = factory.loadConfigSource(testUrl, testOrdinal);

        assertNotNull("loadConfigSource must return a non‑null ConfigSource", source);
        assertThat("The returned ConfigSource must be an instance of PropertiesConfigSource",
                source, instanceOf(PropertiesConfigSource.class));

        // Verify that the ordinal is propagated – PropertiesConfigSource implements ConfigSource,
        // which defines getOrdinal(). Use reflection to avoid compile‑time dependency on the method.
        try {
            java.lang.reflect.Method getOrdinalMethod = source.getClass().getMethod("getOrdinal");
            Object ordinalValue = getOrdinalMethod.invoke(source);
            assertEquals("Ordinal must match the value passed to loadConfigSource", testOrdinal, ordinalValue);
        } catch (NoSuchMethodException e) {
            fail("PropertiesConfigSource does not expose a getOrdinal() method");
        } catch (Exception e) {
            fail("Unable to invoke getOrdinal() on the created ConfigSource: " + e);
        }
    }

    /**
     * Edge case: passing a {@code null} URL should result in a {@link NullPointerException}
     * (the underlying {@link PropertiesConfigSource} constructor is expected to reject null).
     */
    @Test(expected = NullPointerException.class)
    public void testLoadConfigSource_nullUrl() throws IOException {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        factory.loadConfigSource(null, 0);
    }

    /**
     * Edge case: using a negative ordinal should still create a ConfigSource.
     * The implementation does not validate the ordinal value.
     */
    @Test
    public void testLoadConfigSource_negativeOrdinal() throws IOException {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        URL testUrl = new URL("file:/tmp/negativeOrdinal.properties");
        int negativeOrdinal = -5;

        ConfigSource source = factory.loadConfigSource(testUrl, negativeOrdinal);

        assertNotNull("ConfigSource must be created even with a negative ordinal", source);
        // Verify ordinal via reflection as in the success test
        try {
            java.lang.reflect.Method getOrdinalMethod = source.getClass().getMethod("getOrdinal");
            Object ordinalValue = getOrdinalMethod.invoke(source);
            assertEquals("Ordinal must be the negative value supplied", negativeOrdinal, ordinalValue);
        } catch (Exception e) {
            fail("Reflection failed while checking ordinal for negative value: " + e);
        }
    }
}
