package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.Iterator;

/**
 * Unit tests for {@link PropertiesLocationConfigSourceFactory}.
 *
 * The tests focus on the public contract of the class and on the protected
 * {@code loadConfigSource} method (accessed via reflection because it is
 * protected).  Real {@link PropertiesConfigSource} instances are created – no
 * mocking or subclassing of library types is performed.
 */
public class PropertiesLocationConfigSourceFactoryTest {

    /**
     * Verifies that {@code getFileExtensions()} returns a single element array
     * containing the string {@code "properties"}.
     */
    @Test
    public void testGetFileExtensions() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        String[] extensions = factory.getFileExtensions();

        assertNotNull("The returned array must not be null", extensions);
        assertEquals("Exactly one extension should be reported", 1, extensions.length);
        assertEquals("The extension must be \"properties\"", "properties", extensions[0]);
    }

    /**
     * Exercises the protected {@code loadConfigSource(URL,int)} method.
     *
     * <p>The test creates a temporary {@code .properties} file, obtains its URL,
     * invokes the method via reflection and checks that the returned object
     * is an instance of {@code PropertiesConfigSource} and that the ordinal
     * supplied to the method is stored (the {@code PropertiesConfigSource}
     * class provides a {@code getOrdinal()} method in the real library – we
     * access it reflectively to keep the test independent of the concrete
     * implementation details).</p>
     */
    @Test
    public void testLoadConfigSourceCreatesPropertiesConfigSource() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a temporary .properties file with a simple key/value pair.
        // --------------------------------------------------------------------
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();

        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("myKey=myValue\n");
        }

        URL fileUrl = tempFile.toURI().toURL();

        // --------------------------------------------------------------------
        // 2. Obtain the protected method via reflection.
        // --------------------------------------------------------------------
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        Method loadMethod = PropertiesLocationConfigSourceFactory.class
                .getDeclaredMethod("loadConfigSource", URL.class, int.class);
        loadMethod.setAccessible(true);

        // --------------------------------------------------------------------
        // 3. Invoke the method.
        // --------------------------------------------------------------------
        int expectedOrdinal = 123;
        Object result = loadMethod.invoke(factory, fileUrl, expectedOrdinal);

        // --------------------------------------------------------------------
        // 4. Assertions about the returned ConfigSource.
        // --------------------------------------------------------------------
        assertNotNull("loadConfigSource must not return null", result);
        // The concrete class name is expected to be io.smallrye.config.PropertiesConfigSource
        assertEquals("Returned ConfigSource must be of type PropertiesConfigSource",
                "io.smallrye.config.PropertiesConfigSource",
                result.getClass().getName());

        // --------------------------------------------------------------------
        // 5. Verify that the ordinal supplied is stored in the ConfigSource.
        //    The real PropertiesConfigSource has a getOrdinal() method; we use
        //    reflection to avoid a compile‑time dependency on that method.
        // --------------------------------------------------------------------
        Method getOrdinalMethod = result.getClass().getMethod("getOrdinal");
        Object ordinalValue = getOrdinalMethod.invoke(result);
        assertTrue("Ordinal must be an Integer", ordinalValue instanceof Integer);
        assertEquals("Ordinal must match the value passed to loadConfigSource",
                expectedOrdinal, ((Integer) ordinalValue).intValue());

        // --------------------------------------------------------------------
        // 6. Verify that the ConfigSource can read the property we wrote.
        //    PropertiesConfigSource implements the ConfigSource interface,
        //    which defines getValue(String).  We call it reflectively.
        // --------------------------------------------------------------------
        Method getValueMethod = result.getClass().getMethod("getValue", String.class);
        Object configValue = getValueMethod.invoke(result, "myKey");
        assertNotNull("ConfigValue for existing key must not be null", configValue);
        // ConfigValue has a getValue() method returning the raw string.
        Method getValueString = configValue.getClass().getMethod("getValue");
        String actualValue = (String) getValueString.invoke(configValue);
        assertEquals("The value read from the ConfigSource must match the file content",
                "myValue", actualValue);
    }

    /**
     * Simple stub implementation of {@link ConfigSourceContext} that returns
     * no values and an empty iterator.  This is sufficient for exercising
     * {@code getConfigSources()} because the default implementation of the
     * abstract factory does not depend on any context data for the basic
     * behaviour we are testing.
     */
    private static class EmptyConfigSourceContext implements ConfigSourceContext {
        @Override
        public ConfigValue getValue(String name) {
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return new Iterator<String>() {
                @Override public boolean hasNext() { return false; }
                @Override public String next() { return null; }
            };
        }
    }

    /**
     * Verifies that {@code getConfigSources(ConfigSourceContext)} does not
     * throw and returns a non‑null {@link Iterable}.  The concrete contents of
     * the iterable depend on the runtime environment (e.g., files on the
     * classpath); therefore the test only checks structural expectations.
     */
    @Test
    public void testGetConfigSourcesReturnsIterable() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        ConfigSourceContext emptyContext = new EmptyConfigSourceContext();

        Iterable<ConfigSource> iterable = factory.getConfigSources(emptyContext);
        assertNotNull("getConfigSources must never return null", iterable);
        // The iterable itself should be traversable without throwing.
        for (ConfigSource cs : iterable) {
            assertNotNull("Each ConfigSource in the iterable must be non‑null", cs);
            // As a sanity check, each source should report a name.
            assertNotNull("ConfigSource name must not be null", cs.getName());
        }
    }
}
