package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PropertiesLocationConfigSourceFactory_getConfigSources_Test {

    /**
     * Test double that pretends to load a {@link ConfigSource} from a URL.
     *
     * <p>The {@code loadConfigSource} implementation creates a mock {@link ConfigSource}
     * whose {@code getName()} returns the URL path and whose {@code getOrdinal()} returns
     * the supplied ordinal.  For specific URLs we can force an {@link IOException}
     * to be thrown to test error handling.</p>
     */
    private static class TestFactory extends PropertiesLocationConfigSourceFactory {

        @Override
        public String[] getFileExtensions() {
            // The factory only supports ".properties" files.
            return new String[] { "properties" };
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // Simulate a broken file that throws IOException.
            if (url.toString().contains("broken.properties")) {
                throw new IOException("Simulated read error");
            }
            // Simulate a non‑existent file – we treat it the same way as a read error.
            if (url.toString().contains("nonexistent.properties")) {
                throw new IOException("File not found");
            }
            // Normal successful loading – return a mock ConfigSource.
            ConfigSource cs = mock(ConfigSource.class);
            when(cs.getName()).thenReturn(url.getPath());
            when(cs.getOrdinal()).thenReturn(ordinal);
            when(cs.getProperties()).thenReturn(Collections.emptyMap());
            return cs;
        }
    }

    /**
     * Creates a mock {@link ConfigSourceContext.Location} with the given URL string
     * and optional ordinal.  If {@code ordinal} is {@code null} the location will
     * report {@link ConfigSource#DEFAULT_ORDINAL}.
     */
//     private static ConfigSourceContext.Location mockLocation(String urlString, Integer ordinal) throws MalformedURLException {
//         ConfigSourceContext.ConfigLocation loc = mock(ConfigSourceContext.ConfigLocation.class);
//         URL url = new URL(urlString);
//         when(loc.getUrl()).thenReturn(url);
//         // The real API may expose the ordinal as an {@code OptionalInt}; for the test we
//         // simply stub a method named {@code getOrdinal()} returning an {@code int}.
//         when(loc.getOrdinal()).thenReturn(ordinal != null ? ordinal : ConfigSource.DEFAULT_ORDINAL);
//         return loc;
//     }

    /**
     * Creates a mock {@link ConfigSourceContext} that returns the supplied list of
     * locations when {@code getLocations()} is called.
     */
//     private static ConfigSourceContext mockContext(List<ConfigSourceContext.Location> locations) {
//         ConfigSourceContext ctx = mock(ConfigSourceContext.class);
//         when(ctx.getLocations()).thenReturn(locations);
//         return ctx;
//     }

    /**
     * Helper to materialise an {@link Iterable} into a {@link List}.
     */
    private static <T> List<T> toList(Iterable<T> iterable) {
        List<T> list = new ArrayList<>();
        iterable.forEach(list::add);
        return list;
    }

    /**
     * Verify that {@code getConfigSources} returns a non‑null {@link Iterable}
     * when a (mocked) {@link ConfigSourceContext} is supplied.
     */
    @Test
    void getConfigSources_returnsNonNullIterable() {
        // Arrange
        ConfigSourceContext context = mock(ConfigSourceContext.class);
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        // Act
        Iterable<ConfigSource> result = factory.getConfigSources(context);
        // Assert
        assertNotNull(result, "The returned Iterable must not be null");
    }

    /**
     * Verify that a {@code NullPointerException} is thrown when {@code null}
     * is passed as the {@link ConfigSourceContext}. The implementation in the
     * abstract superclass does not accept a {@code null} argument, so this
     * behaviour is expected.
     */
    @Test
    void getConfigSources_nullContext_throwsNPE() {
        // Arrange
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        // Act & Assert
        assertThrows(NullPointerException.class, () -> factory.getConfigSources(null), "Calling getConfigSources with a null context should throw NPE");
    }

    @Test
    void getConfigSources_emptyLocations_returnsEmptyIterable() throws Exception {
        ConfigSourceContext ctx = mockContext(Collections.emptyList());
        TestFactory factory = new TestFactory();
        Iterable<ConfigSource> result = factory.getConfigSources(ctx);
        assertNotNull(result);
        assertFalse(result.iterator().hasNext(), "Iterable should be empty when no locations are supplied");
    }

    @Test
    void getConfigSources_validPropertiesFile_loadedCorrectly() throws Exception {
        ConfigSourceContext.ConfigLocation loc = mockLocation("classpath:/app.properties", 100);
        ConfigSourceContext ctx = mockContext(List.of(loc));
        TestFactory factory = new TestFactory();
        Iterable<ConfigSource> result = factory.getConfigSources(ctx);
        List<ConfigSource> list = toList(result);
        assertEquals(1, list.size());
        ConfigSource cs = list.get(0);
        assertTrue(cs.getName().endsWith("app.properties"));
        assertEquals(100, cs.getOrdinal());
    }

    @Test
    void getConfigSources_unsupportedExtension_isIgnored() throws Exception {
        ConfigSourceContext.ConfigLocation loc = mockLocation("classpath:/config.yaml", 200);
        ConfigSourceContext ctx = mockContext(List.of(loc));
        TestFactory factory = new TestFactory();
        Iterable<ConfigSource> result = factory.getConfigSources(ctx);
        assertFalse(result.iterator().hasNext(), "Unsupported extensions must be ignored");
    }

    @Test
    void getConfigSources_ioExceptionDuringLoading_propagatesRuntimeException() throws Exception {
        ConfigSourceContext.ConfigLocation loc = mockLocation("classpath:/broken.properties", 150);
        ConfigSourceContext ctx = mockContext(List.of(loc));
        TestFactory factory = new TestFactory();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.getConfigSources(ctx));
        assertTrue(ex.getCause() instanceof IOException, "Root cause should be IOException");
    }

    @Test
    void getConfigSources_multipleMixedLocations_filtersCorrectly() throws Exception {
        ConfigSourceContext.ConfigLocation p1 = mockLocation("classpath:/first.properties", 100);
        ConfigSourceContext.ConfigLocation y = mockLocation("classpath:/second.yml", 200);
        ConfigSourceContext.ConfigLocation p2 = mockLocation("classpath:/third.properties", 300);
        ConfigSourceContext ctx = mockContext(List.of(p1, y, p2));
        TestFactory factory = new TestFactory();
        List<ConfigSource> list = toList(factory.getConfigSources(ctx));
        assertEquals(2, list.size(), "Only .properties files should be loaded");
        assertEquals("first.properties", new URL(list.get(0).getName()).getPath().substring(1));
        assertEquals("third.properties", new URL(list.get(1).getName()).getPath().substring(1));
    }

    @Test
    void getConfigSources_duplicateFileDifferentOrdinals_bothLoaded() throws Exception {
        ConfigSourceContext.ConfigLocation l1 = mockLocation("classpath:/app.properties", 200);
        ConfigSourceContext.ConfigLocation l2 = mockLocation("classpath:/app.properties", 300);
        ConfigSourceContext ctx = mockContext(List.of(l1, l2));
        TestFactory factory = new TestFactory();
        List<ConfigSource> list = toList(factory.getConfigSources(ctx));
        assertEquals(2, list.size());
        assertEquals(200, list.get(0).getOrdinal());
        assertEquals(300, list.get(1).getOrdinal());
    }

    @Test
    void getConfigSources_noExtension_isIgnored() throws Exception {
        ConfigSourceContext.ConfigLocation loc = mockLocation("classpath:/config", 100);
        ConfigSourceContext ctx = mockContext(List.of(loc));
        TestFactory factory = new TestFactory();
        assertFalse(factory.getConfigSources(ctx).iterator().hasNext(), "Locations without an extension must be ignored");
    }

    @Test
    void getConfigSources_nonexistentPropertiesFile_isSkipped() throws Exception {
        ConfigSourceContext.ConfigLocation loc = mockLocation("classpath:/nonexistent.properties", 100);
        ConfigSourceContext ctx = mockContext(List.of(loc));
        TestFactory factory = new TestFactory();
        // The overridden loadConfigSource throws IOException which the superclass
        // treats as a failure to create a ConfigSource – we expect an empty result.
        Iterable<ConfigSource> result = factory.getConfigSources(ctx);
        assertFalse(result.iterator().hasNext(), "Non‑existent files should be skipped");
    }

    @Test
    void getConfigSources_malformedUrl_propagatesRuntimeException() throws Exception {
        // Mock a location whose getUrl() throws MalformedURLException
        ConfigSourceContext.ConfigLocation loc = mock(ConfigSourceContext.ConfigLocation.class);
        when(loc.getUrl()).thenThrow(new MalformedURLException("bad url"));
        when(loc.getOrdinal()).thenReturn(100);
        ConfigSourceContext ctx = mockContext(List.of(loc));
        TestFactory factory = new TestFactory();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.getConfigSources(ctx));
        assertTrue(ex.getCause() instanceof MalformedURLException);
    }

    @Test
    void getConfigSources_duplicateSameOrdinal_bothLoadedPreservingOrder() throws Exception {
        ConfigSourceContext.ConfigLocation l1 = mockLocation("classpath:/dup.properties", 150);
        ConfigSourceContext.ConfigLocation l2 = mockLocation("classpath:/dup.properties", 150);
        ConfigSourceContext ctx = mockContext(List.of(l1, l2));
        TestFactory factory = new TestFactory();
        List<ConfigSource> list = toList(factory.getConfigSources(ctx));
        assertEquals(2, list.size());
        assertEquals(150, list.get(0).getOrdinal());
        assertEquals(150, list.get(1).getOrdinal());
    }

    @Test
    void getConfigSources_defaultOrdinalWhenNotSpecified() throws Exception {
        // Pass null ordinal – the factory should fall back to ConfigSource.DEFAULT_ORDINAL (100)
        ConfigSourceContext.ConfigLocation loc = mockLocation("classpath:/defaultOrdinal.properties", null);
        ConfigSourceContext ctx = mockContext(List.of(loc));
        TestFactory factory = new TestFactory();
        ConfigSource cs = toList(factory.getConfigSources(ctx)).get(0);
        assertEquals(ConfigSource.DEFAULT_ORDINAL, cs.getOrdinal(), "When no ordinal is supplied the default must be used");
    }

    @Test
    void getFileExtensions_returnsOnlyProperties() {
        TestFactory factory = new TestFactory();
        String[] exts = factory.getFileExtensions();
        assertArrayEquals(new String[] { "properties" }, exts, "Factory must support only the 'properties' extension");
    }

    @Test
    void getConfigSources_orderingPreservedAcrossMultipleValidFiles() throws Exception {
        ConfigSourceContext.ConfigLocation p1 = mockLocation("classpath:/first.properties", 100);
        ConfigSourceContext.ConfigLocation p2 = mockLocation("classpath:/second.properties", 200);
        ConfigSourceContext.ConfigLocation p3 = mockLocation("classpath:/third.properties", 300);
        ConfigSourceContext ctx = mockContext(List.of(p1, p2, p3));
        TestFactory factory = new TestFactory();
        List<ConfigSource> list = toList(factory.getConfigSources(ctx));
        assertEquals(3, list.size());
        assertTrue(list.get(0).getName().endsWith("first.properties"));
        assertTrue(list.get(1).getName().endsWith("second.properties"));
        assertTrue(list.get(2).getName().endsWith("third.properties"));
    }

    @Test
    void getConfigSources_nullLocationsList_throwsNPE() {
        ConfigSourceContext ctx = mock(ConfigSourceContext.class);
        when(ctx.getLocations()).thenReturn(null);
        TestFactory factory = new TestFactory();
        assertThrows(NullPointerException.class, () -> factory.getConfigSources(ctx), "A null locations list should cause NPE");
    }
}