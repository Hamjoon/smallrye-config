package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_loadConfigSources_5_STest {

    /**
     * A minimal {@link ConfigSource} implementation that matches the constructor
     * signature expected by {@link AbstractLocationConfigSourceLoader}
     * (String name, int ordinal, Map<String,String> properties).
     */
    public static class DummyConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        public DummyConfigSource(String name, int ordinal, Map<String, String> properties) {
            this.name = name;
            this.ordinal = ordinal;
            this.properties = properties;
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }

    /**
     * Concrete loader that supplies the {@link DummyConfigSource} class to the
     * abstract base implementation and implements the required {@code loadConfigSource}
     * method.
     */
    public static class TestLoader extends AbstractLocationConfigSourceLoader {
        @Override
        protected Class<? extends ConfigSource> getConfigSourceClass() {
            return DummyConfigSource.class;
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws Exception {
            try (InputStream is = url.openStream()) {
                Properties props = new Properties();
                props.load(is);
                Map<String, String> map = new HashMap<>();
                for (String name : props.stringPropertyNames()) {
                    map.put(name, props.getProperty(name));
                }
                // Use the URL path (e.g., "test.properties") as the ConfigSource name
                return new DummyConfigSource(url.getPath(), ordinal, map);
            }
        }
    }

    /**
     * Tests that {@link AbstractLocationConfigSourceLoader#loadConfigSources(String[], int, ClassLoader)}
     * correctly loads a properties resource located via a custom {@link ClassLoader}.
     *
     * The custom class loader returns a single URL for the location
     * {@code "test.properties"} whose content is the property {@code foo=bar}.
     * The test verifies that a {@link ConfigSource} is produced, that its name,
     * ordinal and property values match the expectations.
     */
    @Test
    public void testLoadConfigSources() throws Exception {
        // --- arrange ---------------------------------------------------------
        final String location = "test.properties";
        final int ordinal = 123;

        // a ClassLoader that pretends the above location exists and returns
        // an InputStream containing a single property.
        ClassLoader testClassLoader = new ClassLoader() {
            @Override
            public Enumeration<URL> getResources(String name) {
                if (location.equals(name)) {
                    try {
                        URL fakeUrl = new URL(null, "memory:" + name, new URLStreamHandler() {
                            @Override
                            protected URLConnection openConnection(URL u) {
                                return new URLConnection(u) {
                                    @Override
                                    public void connect() {
                                        // no real connection needed
                                    }

                                    @Override
                                    public InputStream getInputStream() {
                                        // property file content: foo=bar
                                        return new ByteArrayInputStream(
                                                "foo=bar".getBytes(StandardCharsets.UTF_8));
                                    }
                                };
                            }
                        });
                        return Collections.enumeration(Collections.singletonList(fakeUrl));
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
                return Collections.emptyEnumeration();
            }
        };

        TestLoader loader = new TestLoader();

        // --- act -------------------------------------------------------------
        List<ConfigSource> sources = loader.loadConfigSources(
                new String[]{location},
                ordinal,
                testClassLoader);

        // --- assert -----------------------------------------------------------
        assertNotNull("Resulting list must not be null", sources);
        assertEquals("Exactly one ConfigSource should be loaded", 1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals("ConfigSource name must match the location", location, cs.getName());
        assertEquals("ConfigSource ordinal must be the one supplied", ordinal, cs.getOrdinal());
        assertEquals("Property value must be read correctly", "bar", cs.getValue("foo"));
        assertEquals("Properties map must contain the expected entry",
                "bar", cs.getProperties().get("foo"));
    }
}
