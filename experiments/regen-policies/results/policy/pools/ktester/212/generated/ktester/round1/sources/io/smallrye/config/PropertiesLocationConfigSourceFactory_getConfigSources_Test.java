package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.junit.jupiter.api.*;

@ExtendWith(MockitoExtension.class)
class PropertiesLocationConfigSourceFactory_getConfigSources_Test {

    private PropertiesLocationConfigSourceFactory factory;

    @BeforeEach
    void setUp() {
        factory = new PropertiesLocationConfigSourceFactory();
    }

    /* -------------------------------------------------------
     *  Helper utilities
     * ------------------------------------------------------- */
    private static List<ConfigSource> toList(Iterable<ConfigSource> iterable) {
        List<ConfigSource> list = new ArrayList<>();
        iterable.forEach(list::add);
        return list;
    }

    /**
     * Verify that a class‑path location defined via {@code SMALLRYE_CONFIG_LOCATIONS}
     * results in a {@link PropertiesConfigSource} being produced and that the
     * property defined in {@code additional.properties} can be read.
     */
//     @Test
//     void getConfigSources_whenLocationProvided_returnsPropertiesConfigSource() {
//         // -------------------------------------------------
//         // given: a SmallRyeConfig containing a location property
//         // -------------------------------------------------
//         SmallRyeConfig config = new SmallRyeConfigBuilder().addDiscoveredSources().addDefaultInterceptors().withDefaultValue(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, "additional.properties").build();
//         ConfigSourceContext context = mock(ConfigSourceContext.class);
//         when(context.getClassLoader()).thenReturn(Thread.currentThread().getContextClassLoader());
//         when(context.getConfig()).thenReturn(config);
//         // -------------------------------------------------
//         // when: the factory is asked for config sources
//         // -------------------------------------------------
//         Iterable<ConfigSource> sources = factory.getConfigSources(context);
//         // -------------------------------------------------
//         // then: a PropertiesConfigSource is present and contains the expected key/value
//         // -------------------------------------------------
//         assertNotNull(sources, "The returned Iterable must not be null");
//         boolean found = false;
//         for (ConfigSource cs : sources) {
//             // The factory may return several sources; we look for the one that originates from the test file
//             if (cs.getName().contains("additional")) {
//                 assertEquals("1234", cs.getValue("my.prop"), "The property defined in additional.properties should be visible");
//                 found = true;
//             }
//         }
//         assertTrue(found, "Expected a ConfigSource loaded from additional.properties");
//     }

    /**
     * Verify that when no location is configured the factory returns an empty
     * {@code Iterable}.
     */
//     @Test
//     void getConfigSources_withoutLocation_returnsEmpty() {
//         // -------------------------------------------------
//         // given: a SmallRyeConfig without any location configuration
//         // -------------------------------------------------
//         SmallRyeConfig config = new SmallRyeConfigBuilder().addDiscoveredSources().addDefaultInterceptors().build();
//         ConfigSourceContext context = mock(ConfigSourceContext.class);
//         when(context.getClassLoader()).thenReturn(Thread.currentThread().getContextClassLoader());
//         when(context.getConfig()).thenReturn(config);
//         // -------------------------------------------------
//         // when: the factory is asked for config sources
//         // -------------------------------------------------
//         Iterable<ConfigSource> sources = factory.getConfigSources(context);
//         // -------------------------------------------------
//         // then: the iterable is empty
//         // -------------------------------------------------
//         assertNotNull(sources, "The returned Iterable must not be null");
//         Iterator<ConfigSource> iterator = sources.iterator();
//         assertFalse(iterator.hasNext(), "No ConfigSource should be produced when no locations are configured");
//     }

    /* -------------------------------------------------------
     *  Delegation to superclass
     * ------------------------------------------------------- */
//     @Test
//     void getConfigSources_delegatesToSuperclass_singleSource() {
//         // a context that points to a single valid .properties location
//         ConfigSourceContext ctx = mock(ConfigSourceContext.class);
//         when(ctx.getClassLoader()).thenReturn(Thread.currentThread().getContextClassLoader());
//         // the factory reads the SMALLRYE_CONFIG_LOCATIONS property
//         SmallRyeConfig config = new SmallRyeConfigBuilder().addDiscoveredSources().addDefaultInterceptors().withDefaultValue(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, "test-config.properties").build();
//         when(ctx.getConfig()).thenReturn(config);
//         Iterable<ConfigSource> result = factory.getConfigSources(ctx);
//         assertNotNull(result, "Result must not be null");
//         // The superclass should have produced exactly one source for the given file
//         List<ConfigSource> list = toList(result);
//         assertEquals(1, list.size(), "Exactly one ConfigSource should be returned");
//         ConfigSource cs = list.get(0);
//         assertTrue(cs.getName().contains("test-config.properties"), "ConfigSource name should contain the file name");
//     }

//     @Test
//     void getConfigSources_delegatesToSuperclass_multipleSources() {
//         // Simulate two locations via the config property (comma‑separated)
//         ConfigSourceContext ctx = mock(ConfigSourceContext.class);
//         when(ctx.getClassLoader()).thenReturn(Thread.currentThread().getContextClassLoader());
//         SmallRyeConfig config = new SmallRyeConfigBuilder().addDiscoveredSources().addDefaultInterceptors().withDefaultValue(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, "test-config.properties,empty.properties").build();
//         when(ctx.getConfig()).thenReturn(config);
//         Iterable<ConfigSource> result = factory.getConfigSources(ctx);
//         List<ConfigSource> list = toList(result);
//         assertEquals(2, list.size(), "Two ConfigSource instances should be returned");
//     }

    /* -------------------------------------------------------
     *  Null context handling
     * ------------------------------------------------------- */
    @Test
    void getConfigSources_nullContext_throwsNPE() {
        assertThrows(NullPointerException.class, () -> factory.getConfigSources(null), "Passing null should result in NPE (delegated to superclass)");
    }

    /* -------------------------------------------------------
     *  Empty iterable handling
     * ------------------------------------------------------- */
//     @Test
//     void getConfigSources_superReturnsEmpty_iterableIsEmpty() {
//         ConfigSourceContext ctx = mock(ConfigSourceContext.class);
//         when(ctx.getClassLoader()).thenReturn(Thread.currentThread().getContextClassLoader());
//         // No location configured → superclass returns empty iterable
//         SmallRyeConfig config = new SmallRyeConfigBuilder().addDiscoveredSources().addDefaultInterceptors().build();
//         when(ctx.getConfig()).thenReturn(config);
//         Iterable<ConfigSource> result = factory.getConfigSources(ctx);
//         assertNotNull(result);
//         assertFalse(result.iterator().hasNext(), "Iterable should be empty when no locations are configured");
//     }

    /* -------------------------------------------------------
     *  Exception propagation (checked)
     * ------------------------------------------------------- */
//     @Test
//     void getConfigSources_ioExceptionFromSuperclass_isPropagated() throws Exception {
//         // We create a spy of the factory and force the protected loadConfigSource to throw IOException
//         PropertiesLocationConfigSourceFactory spy = spy(factory);
//         URL badUrl = new URL("file:/nonexistent/missing.properties");
//         doThrow(new IOException("forced")).when(spy).loadConfigSource(badUrl, 0);
//         ConfigSourceContext ctx = mock(ConfigSourceContext.class);
//         when(ctx.getClassLoader()).thenReturn(Thread.currentThread().getContextClassLoader());
//         // Force the superclass to attempt loading the bad URL by providing the location directly
//         SmallRyeConfig config = new SmallRyeConfigBuilder().addDiscoveredSources().addDefaultInterceptors().withDefaultValue(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, "/nonexistent/missing.properties").build();
//         when(ctx.getConfig()).thenReturn(config);
//         assertThrows(IOException.class, () -> spy.getConfigSources(ctx), "IOException from loadConfigSource must propagate");
//     }

    /* -------------------------------------------------------
     *  Unchecked exception propagation
     * ------------------------------------------------------- */
//     @Test
//     void getConfigSources_contextThrowsIllegalStateException_isPropagated() {
//         ConfigSourceContext ctx = mock(ConfigSourceContext.class);
//         when(ctx.getClassLoader()).thenThrow(new IllegalStateException("illegal state"));
//         assertThrows(IllegalStateException.class, () -> factory.getConfigSources(ctx), "Unchecked IllegalStateException must propagate");
//     }

//     @Test
//     void getConfigSources_contextThrowsSecurityException_isPropagated() {
//         ConfigSourceContext ctx = mock(ConfigSourceContext.class);
//         when(ctx.getClassLoader()).thenThrow(new SecurityException("security"));
//         assertThrows(SecurityException.class, () -> factory.getConfigSources(ctx), "Unchecked SecurityException must propagate");
//     }

    /* -------------------------------------------------------
     *  File extension declaration
     * ------------------------------------------------------- */
    @Test
    void getFileExtensions_returnsPropertiesAndIsImmutable() {
        String[] extensions = factory.getFileExtensions();
        assertArrayEquals(new String[] { "properties" }, extensions, "Factory must report only the 'properties' extension");
        // Attempt to modify the returned array – this must not affect subsequent calls
        extensions[0] = "changed";
        String[] secondCall = factory.getFileExtensions();
        assertEquals("properties", secondCall[0], "Returned array must be a fresh copy (immutable contract)");
    }

    /* -------------------------------------------------------
     *  loadConfigSource – successful load
     * ------------------------------------------------------- */
    @Test
    void loadConfigSource_validClasspathUrl_returnsConfigSource() throws Exception {
        URL url = getClass().getClassLoader().getResource("test-config.properties");
        assertNotNull(url, "test-config.properties must be present on classpath");
        Method m = PropertiesLocationConfigSourceFactory.class.getDeclaredMethod("loadConfigSource", URL.class, int.class);
        m.setAccessible(true);
        ConfigSource cs = (ConfigSource) m.invoke(factory, url, 250);
        assertNotNull(cs, "ConfigSource must not be null");
        assertTrue(cs.getName().endsWith("test-config.properties"));
        assertEquals(250, cs.getOrdinal());
        // Assuming the test file contains a key 'sample.key' with value 'sample.value'
        assertEquals("sample.value", cs.getValue("sample.key"));
    }

    @Test
    void loadConfigSource_existingEmptyFile_returnsEmptyConfigSource() throws Exception {
        Path emptyFile = Files.createTempFile("empty", ".properties");
        emptyFile.toFile().deleteOnExit();
        URL url = emptyFile.toUri().toURL();
        Method m = PropertiesLocationConfigSourceFactory.class.getDeclaredMethod("loadConfigSource", URL.class, int.class);
        m.setAccessible(true);
        ConfigSource cs = (ConfigSource) m.invoke(factory, url, 100);
        assertNotNull(cs);
        assertEquals(0, cs.getProperties().size(), "Empty properties file should result in an empty property map");
        assertEquals(100, cs.getOrdinal());
    }

    /* -------------------------------------------------------
     *  loadConfigSource – error handling
     * ------------------------------------------------------- */
    @Test
    void loadConfigSource_nonexistentUrl_throwsIOException() throws Exception {
        URL url = new URL("file:/nonexistent/missing.properties");
        Method m = PropertiesLocationConfigSourceFactory.class.getDeclaredMethod("loadConfigSource", URL.class, int.class);
        m.setAccessible(true);
        assertThrows(IOException.class, () -> m.invoke(factory, url, 300), "Missing file must cause IOException");
    }

    @Test
    void loadConfigSource_nullUrl_throwsNPE() throws Exception {
        Method m = PropertiesLocationConfigSourceFactory.class.getDeclaredMethod("loadConfigSource", URL.class, int.class);
        m.setAccessible(true);
        assertThrows(NullPointerException.class, () -> m.invoke(factory, null, 200), "Null URL must cause NPE");
    }

    @Test
    void loadConfigSource_malformedProperties_throwsIOException() throws Exception {
        // create a temporary malformed properties file
        Path malformed = Files.createTempFile("malformed", ".properties");
        malformed.toFile().deleteOnExit();
        try (OutputStream out = Files.newOutputStream(malformed)) {
            out.write("keyWithoutEqualsSign".getBytes());
        }
        URL url = malformed.toUri().toURL();
        Method m = PropertiesLocationConfigSourceFactory.class.getDeclaredMethod("loadConfigSource", URL.class, int.class);
        m.setAccessible(true);
        assertThrows(IOException.class, () -> m.invoke(factory, url, 150), "Malformed properties must cause IOException");
    }

    @Test
    void loadConfigSource_negativeOrdinal_isAccepted() throws Exception {
        URL url = getClass().getClassLoader().getResource("test-config.properties");
        assertNotNull(url);
        Method m = PropertiesLocationConfigSourceFactory.class.getDeclaredMethod("loadConfigSource", URL.class, int.class);
        m.setAccessible(true);
        ConfigSource cs = (ConfigSource) m.invoke(factory, url, -10);
        assertEquals(-10, cs.getOrdinal(), "Factory does not validate ordinal range – negative value should be preserved");
    }

    /* -------------------------------------------------------
     *  Integration with custom extensions
     * ------------------------------------------------------- */
//     @Test
//     void getConfigSources_supportedExtension_returnsConfigSource() {
//         ConfigSourceContext ctx = mock(ConfigSourceContext.class);
//         when(ctx.getClassLoader()).thenReturn(Thread.currentThread().getContextClassLoader());
//         SmallRyeConfig config = new SmallRyeConfigBuilder().addDiscoveredSources().addDefaultInterceptors().withDefaultValue(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, "test-config.properties").build();
//         when(ctx.getConfig()).thenReturn(config);
//         Iterable<ConfigSource> result = factory.getConfigSources(ctx);
//         List<ConfigSource> list = toList(result);
//         assertEquals(1, list.size());
//         assertTrue(list.get(0).getName().endsWith("test-config.properties"));
//     }

//     @Test
//     void getConfigSources_unsupportedExtension_returnsEmpty() {
//         ConfigSourceContext ctx = mock(ConfigSourceContext.class);
//         when(ctx.getClassLoader()).thenReturn(Thread.currentThread().getContextClassLoader());
//         SmallRyeConfig config = new SmallRyeConfigBuilder().addDiscoveredSources().addDefaultInterceptors().withDefaultValue(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, "unsupported.txt").build();
//         when(ctx.getConfig()).thenReturn(config);
//         Iterable<ConfigSource> result = factory.getConfigSources(ctx);
//         assertFalse(result.iterator().hasNext(), "Unsupported extensions must be ignored resulting in an empty iterable");
//     }

    /* -------------------------------------------------------
     *  Invalid URL scheme handling
     * ------------------------------------------------------- */
//     @Test
//     void getConfigSources_invalidUrlScheme_propagatesIOException() throws Exception {
//         ConfigSourceContext ctx = mock(ConfigSourceContext.class);
//         when(ctx.getClassLoader()).thenReturn(Thread.currentThread().getContextClassLoader());
//         SmallRyeConfig config = new SmallRyeConfigBuilder().addDiscoveredSources().addDefaultInterceptors().withDefaultValue(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, "ftp://example.com/config.properties").build();
//         when(ctx.getConfig()).thenReturn(config);
//         // The superclass will attempt to open the URL and fail – we expect an IOException
//         assertThrows(IOException.class, () -> factory.getConfigSources(ctx), "Unsupported URL scheme must result in IOException");
//     }
}