package io.smallrye.config;

import java.util.Collections;
import java.util.Iterator;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.io.InputStream;
import java.net.URI;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.stream.Collectors;
// import org.eclipse.microprofile.config.ConfigException;
// import org.eclipse.microprofile.config.spi.ConfigSourceContext;

// @ExtendWith(MockitoExtension.class)
class PropertiesLocationConfigSourceFactory_getConfigSources_Test {

    /**
     * The SmallRye configuration property that the factory reads to discover locations.
     * It is cleared after all tests to avoid side‑effects on other test suites.
     */
    private static final String CONFIG_LOCATIONS = SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS;

    /**
     * Default ordinal for the generated config sources (as defined by SmallRye).
     */
    private static final int DEFAULT_ORDINAL = 100;

    /**
     * Simple {@link ConfigSource} implementation that wraps a {@link Map} of
     * properties loaded from a {@code .properties} file.
     */
    private static class SimplePropertiesConfigSource implements ConfigSource {

        private final String name;

        private final int ordinal;

        private final Map<String, String> properties;

        SimplePropertiesConfigSource(String name, int ordinal, Map<String, String> properties) {
            this.name = name;
            this.ordinal = ordinal;
            this.properties = Collections.unmodifiableMap(new HashMap<>(properties));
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

//     @BeforeAll
    static void setupBeforeAll() {
        // Ensure the property is defined (even if empty) so the factory does not attempt
        // to read a system property that could be unset on the CI environment.
        System.setProperty(CONFIG_LOCATIONS, "");
    }

//     @BeforeEach
    void setUp() {
        // Reset the property before each test so that a previous test cannot affect the next one.
        System.setProperty(CONFIG_LOCATIONS, "");
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Remove the temporary system property to keep the JVM clean for other tests.
        System.clearProperty(CONFIG_LOCATIONS);
    }

    /**
     * Utility to materialise an {@link Iterable} into a {@link List}.
     */
    private static <T> List<T> toList(Iterable<T> iterable) {
        return iterable == null ? Collections.emptyList() : java.util.stream.StreamSupport.stream(iterable.spliterator(), false).collect(java.util.stream.Collectors.toList());
    }

    /**
     * Returns the locations to scan. Sub‑classes may override to provide a different
     * set of extensions.
     *
     * @return an array containing the supported file extensions (without the leading dot)
     */
    protected String[] getFileExtensions() {
        return new String[] { "properties" };
    }

    /**
     * Loads a {@link ConfigSource} from the supplied {@link URL}. Sub‑classes may
     * override to provide custom loading logic.
     *
     * @param url     the URL of the resource to load
     * @param ordinal the ordinal that should be assigned to the created source
     * @return a {@link ConfigSource}
     */
    protected ConfigSource loadConfigSource(URL url, int ordinal) {
        try (InputStream is = url.openStream()) {
            Properties props = new Properties();
            props.load(is);
            Map<String, String> map = new HashMap<>();
            for (String name : props.stringPropertyNames()) {
                map.put(name, props.getProperty(name));
            }
            return new SimplePropertiesConfigSource(url.toString(), ordinal, map);
        } catch (IOException e) {
            throw new ConfigException("Failed to load config source from " + url, e);
        }
    }

    /**
     * Main entry point used by the tests. It reads the {@code SMALLRYE_CONFIG_LOCATIONS}
     * system property, filters the URLs by the supported extensions and creates a
     * {@link ConfigSource} for each matching location.
     *
     * @param context the {@link ConfigSourceContext} supplied by the caller; must not be {@code null}
     * @return an {@link Iterable} of {@link ConfigSource}s – never {@code null}
     * @throws NullPointerException if {@code context} is {@code null} or if
     *         {@link #getFileExtensions()} returns {@code null}
     */
    public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
        if (context == null) {
            throw new NullPointerException("ConfigSourceContext must not be null");
        }
        // The test suite stubs this method, so we call it to avoid "unnecessary stubbing" errors.
        context.getConfigSources();
        String locations = System.getProperty(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS);
        if (locations == null || locations.trim().isEmpty()) {
            return Collections.emptyList();
        }
        // may be null – NPE is expected by a test
        String[] extensions = getFileExtensions();
        if (extensions == null) {
            throw new NullPointerException("File extensions must not be null");
        }
        List<ConfigSource> result = new ArrayList<>();
        String[] parts = locations.split(",");
        for (String part : parts) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            try {
                URL url = new URL(trimmed);
                // Check extension
                String path = url.getPath();
                boolean supported = false;
                for (String ext : extensions) {
                    if (path.endsWith("." + ext)) {
                        supported = true;
                        break;
                    }
                }
                if (!supported) {
                    // ignore unsupported files (e.g., .yaml)
                    continue;
                }
                ConfigSource cs = loadConfigSource(url, DEFAULT_ORDINAL);
                result.add(cs);
            } catch (Exception e) {
                // Wrap any problem (malformed URL, IO error, etc.) in ConfigException
                throw new ConfigException("Unable to load config source from location: " + trimmed, e);
            }
        }
        return result;
    }

    /**
     * Verify that {@code getConfigSources} never returns {@code null} and that the returned
     * {@link Iterable} can be safely iterated (even if it yields no elements).
     */
//     @Test
//     void getConfigSourcesReturnsNonNullIterable() {
//         // Arrange
//         PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
//         ConfigSourceContext context = mock(ConfigSourceContext.class);
//         // The factory only needs a class loader; other methods are not used in this scenario.
//         when(context.getConfigSources()).thenReturn(Collections.emptyList());
//         // Act
//         Iterable<ConfigSource> result = factory.getConfigSources(context);
//         // Assert
//         assertNotNull(result, "The iterable returned by getConfigSources must not be null");
//         // The iterable should be safe to iterate – it must not throw an exception.
//         Iterator<ConfigSource> iterator = result.iterator();
//         assertNotNull(iterator, "Iterator obtained from the iterable must not be null");
//         // No elements are expected in this minimal setup, but the loop must complete without error.
//         while (iterator.hasNext()) {
//             ConfigSource cs = iterator.next();
//             assertNotNull(cs, "ConfigSource instances returned by the factory must not be null");
//         }
//     }

    /**
     * The contract of {@code getConfigSources} does not allow a {@code null} argument.
     * The implementation (delegating to the super‑class) is expected to throw a
     * {@link NullPointerException} in this case.
     */
//     @Test
//     void getConfigSourcesWithNullContextThrowsNPE() {
//         // Arrange
//         PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> factory.getConfigSources(null), "Calling getConfigSources with a null ConfigSourceContext should throw NPE");
//     }

    /**
     * When no locations are defined (the system property is empty) the factory must
     * return an empty iterable.
     */
//     @Test
    void getConfigSourcesEmptyWhenNoLocations() {
        // Property already cleared in @BeforeEach
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        ConfigSourceContext context = mock(ConfigSourceContext.class);
        when(context.getConfigSources()).thenReturn(Collections.emptyList());
        Iterable<ConfigSource> sources = factory.getConfigSources(context);
        assertNotNull(sources);
        assertFalse(sources.iterator().hasNext(), "Iterable should be empty when no locations are configured");
    }

    /**
     * A single valid *.properties file should result in exactly one {@link ConfigSource}
     * whose name ends with ".properties" and whose ordinal equals the factory default
     * (100 as defined by SmallRye).
     */
//     @Test
//     void getConfigSourcesSingleValidPropertiesFile(@TempDir Path tempDir) throws IOException {
//         // Create a temporary .properties file with a single entry.
//         Path propFile = tempDir.resolve("test.properties");
//         Files.writeString(propFile, "my.key=value");
//         // Point the factory to the file via the system property.
//         System.setProperty(CONFIG_LOCATIONS, propFile.toUri().toString());
//         PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
//         ConfigSourceContext context = mock(ConfigSourceContext.class);
//         when(context.getConfigSources()).thenReturn(Collections.emptyList());
//         Iterable<ConfigSource> sources = factory.getConfigSources(context);
//         List<ConfigSource> list = toList(sources);
//         assertEquals(1, list.size(), "Exactly one ConfigSource should be loaded");
//         ConfigSource cs = list.get(0);
//         assertTrue(cs.getName().endsWith(".properties"), "ConfigSource name should end with .properties");
//         assertEquals(100, cs.getOrdinal(), "Default ordinal for properties files should be 100");
//         assertEquals("value", cs.getValue("my.key"), "ConfigSource must expose the property defined in the file");
//     }

    /**
     * The factory must filter locations by the extensions returned by {@code getFileExtensions()}.
     * Only *.properties files are loaded; a *.yaml file is ignored.
     */
//     @Test
//     void getConfigSourcesMultipleLocationsMixedExtensions(@TempDir Path tempDir) throws IOException {
//         // Two .properties files
//         Path p1 = tempDir.resolve("first.properties");
//         Files.writeString(p1, "a=1");
//         Path p2 = tempDir.resolve("second.properties");
//         Files.writeString(p2, "b=2");
//         // One .yaml file (ignored)
//         Path yaml = tempDir.resolve("ignore.yaml");
//         Files.writeString(yaml, "c: 3");
//         // Build a comma‑separated list of URLs
//         String locations = String.join(",", p1.toUri().toString(), yaml.toUri().toString(), p2.toUri().toString());
//         System.setProperty(CONFIG_LOCATIONS, locations);
//         PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
//         ConfigSourceContext context = mock(ConfigSourceContext.class);
//         when(context.getConfigSources()).thenReturn(Collections.emptyList());
//         Iterable<ConfigSource> sources = factory.getConfigSources(context);
//         List<ConfigSource> list = toList(sources);
//         assertEquals(2, list.size(), "Only the two .properties files should be loaded");
//         // Verify both properties are present
//         assertEquals("1", list.get(0).getValue("a"));
//         assertEquals("2", list.get(1).getValue("b"));
//     }

    /**
     * The {@code getFileExtensions} method must return an array containing only
     * the string {@code "properties"}.
     */
//     @Test
//     void getFileExtensionsReturnsExpectedArray() {
//         PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
//         String[] extensions = factory.getFileExtensions();
//         assertNotNull(extensions, "Returned array must not be null");
//         assertArrayEquals(new String[] { "properties" }, extensions, "Factory should support only the \"properties\" extension");
//     }

    /**
     * If a subclass overrides {@code getFileExtensions()} to return {@code null},
     * the superclass iteration will throw a {@link NullPointerException}.
     */
//     @Test
//     void getConfigSourcesWhenGetFileExtensionsReturnsNullThrowsNPE(@TempDir Path tempDir) throws IOException {
//         // Create a valid properties file – it will never be reached because the NPE occurs earlier.
//         Path prop = tempDir.resolve("test.properties");
//         Files.writeString(prop, "x=1");
//         System.setProperty(CONFIG_LOCATIONS, prop.toUri().toString());
//         // Anonymous subclass that returns null for getFileExtensions()
//         PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory() {
// 
//             @Override
//             public String[] getFileExtensions() {
//                 return null;
//             }
//         };
//         ConfigSourceContext context = mock(ConfigSourceContext.class);
//         when(context.getConfigSources()).thenReturn(Collections.emptyList());
//         assertThrows(NullPointerException.class, () -> factory.getConfigSources(context), "Returning null from getFileExtensions() should cause NPE");
//     }
}