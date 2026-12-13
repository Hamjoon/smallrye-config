package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.List;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link PropertiesConfigSourceProvider}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>All public methods (including static factory methods) – basic happy‑path usage.</li>
 *   <li>Edge‑case handling such as non‑existent locations, {@code null} arguments and the
 *       {@code includeFileSystem} flag.</li>
 *   <li>Exception scenarios (e.g. {@code NullPointerException} when a required argument is {@code null}).</li>
 * </ul>
 *
 * <p>Only the public API of {@code PropertiesConfigSourceProvider} and the
 * {@code AbstractLocationConfigSourceLoader} contract are used – no mocks or
 * subclassing of library types are performed.
 */
public class PropertiesConfigSourceProviderTest {

    /**
     * Helper that creates a temporary {@code .properties} file with a single key/value pair.
     */
    private File createTempPropertiesFile() throws IOException {
        File temp = File.createTempFile("test", ".properties");
        temp.deleteOnExit();
        try (FileWriter writer = new FileWriter(temp)) {
            writer.write("sample.key=sampleValue\n");
        }
        return temp;
    }

    // ----------------------------------------------------------------------
    //  Public constructor & basic loading behaviour
    // ----------------------------------------------------------------------

    @Test
    public void constructorLoadsExistingFileSystemResource() throws IOException {
        File propsFile = createTempPropertiesFile();

        // location is supplied as a URI string – the loader understands the "file:" scheme
        String location = propsFile.toURI().toString();

        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(location, getClass().getClassLoader(), true);

        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());
        assertFalse("ConfigSources list should not be empty when the file exists", sources.isEmpty());

        // verify that the loaded ConfigSource actually contains the property we wrote
        ConfigSource cs = sources.get(0);
        assertEquals("sampleValue", cs.getValue("sample.key"));
    }

    @Test
    public void constructorWithNonExistingLocationReturnsEmptyList() {
        // a location that certainly does not exist
        String bogusLocation = "file:/non/existent/path/does-not-exist.properties";

        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(bogusLocation, getClass().getClassLoader(), true);

        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());
        assertTrue("ConfigSources list should be empty for a non‑existent location", sources.isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullLocationThrowsNPE() {
        // the AbstractLocationConfigSourceLoader implementation uses the location string
        // without a null‑check, therefore a NPE is expected
        new PropertiesConfigSourceProvider(null, getClass().getClassLoader(), true);
    }

    // ----------------------------------------------------------------------
    //  getConfigSources – simple pass‑through
    // ----------------------------------------------------------------------

    @Test
    public void getConfigSourcesReturnsTheSameInstance() throws IOException {
        File propsFile = createTempPropertiesFile();
        String location = propsFile.toURI().toString();

        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(location, getClass().getClassLoader(), true);

        List<ConfigSource> firstCall = provider.getConfigSources(getClass().getClassLoader());
        List<ConfigSource> secondCall = provider.getConfigSources(getClass().getClassLoader());

        // The provider keeps a single internal list – both calls should return the same object
        assertSame("Subsequent calls to getConfigSources should return the same list instance",
                firstCall, secondCall);
    }

    // ----------------------------------------------------------------------
    //  Static factory methods
    // ----------------------------------------------------------------------

    @Test
    public void resourceFactoryCreatesProviderWithFileSystemEnabled() throws IOException {
        File propsFile = createTempPropertiesFile();
        String location = propsFile.toURI().toString();

        PropertiesConfigSourceProvider provider = PropertiesConfigSourceProvider.resource(
                location, getClass().getClassLoader());

        // The provider created via the factory must have includeFileSystem == true
        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());
        assertFalse("Factory 'resource' should load the file system resource", sources.isEmpty());
    }

    @Test
    public void classPathResourceFactoryCreatesProviderWithFileSystemDisabled() throws IOException {
        File propsFile = createTempPropertiesFile();
        String location = propsFile.toURI().toString();

        PropertiesConfigSourceProvider provider = PropertiesConfigSourceProvider.classPathResource(
                location, getClass().getClassLoader());

        // Because includeFileSystem == false, the same location (a file system URI) must be ignored
        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());
        assertTrue("Factory 'classPathResource' should NOT load a file‑system URI", sources.isEmpty());
    }

    @Test
    public void propertiesSourcesConvenienceMethodReturnsLoadedSources() throws IOException {
        File propsFile = createTempPropertiesFile();
        String location = propsFile.toURI().toString();

        List<ConfigSource> sources = PropertiesConfigSourceProvider.propertiesSources(
                location, getClass().getClassLoader());

        assertFalse("propertiesSources should delegate to resource() and return loaded sources",
                sources.isEmpty());
    }

    @Test
    public void classPathSourcesConvenienceMethodReturnsEmptyWhenFileSystemIsDisabled() throws IOException {
        File propsFile = createTempPropertiesFile();
        String location = propsFile.toURI().toString();

        List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources(
                location, getClass().getClassLoader());

        assertTrue("classPathSources should delegate to classPathResource() and return empty list",
                sources.isEmpty());
    }

    // ----------------------------------------------------------------------
    //  Protected tryFileSystem – exercised via reflection
    // ----------------------------------------------------------------------

    @Test
    public void tryFileSystemReturnsResultWhenIncludeFileSystemIsTrue() throws Exception {
        File propsFile = createTempPropertiesFile();
        String location = propsFile.toURI().toString();

        PropertiesConfigSourceProvider provider = new PropertiesConfigSourceProvider(
                location, getClass().getClassLoader(), true);

        Method tryFileSystem = PropertiesConfigSourceProvider.class
                .getDeclaredMethod("tryFileSystem", URI.class, int.class);
        tryFileSystem.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<ConfigSource> result = (List<ConfigSource>) tryFileSystem.invoke(
                provider, propsFile.toURI(), ConfigSource.DEFAULT_ORDINAL);

        assertFalse("tryFileSystem should load the file when includeFileSystem == true", result.isEmpty());
    }

    @Test
    public void tryFileSystemReturnsEmptyWhenIncludeFileSystemIsFalse() throws Exception {
        File propsFile = createTempPropertiesFile();
        String location = propsFile.toURI().toString();

        PropertiesConfigSourceProvider provider = new PropertiesConfigSourceProvider(
                location, getClass().getClassLoader(), false);

        Method tryFileSystem = PropertiesConfigSourceProvider.class
                .getDeclaredMethod("tryFileSystem", URI.class, int.class);
        tryFileSystem.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<ConfigSource> result = (List<ConfigSource>) tryFileSystem.invoke(
                provider, propsFile.toURI(), ConfigSource.DEFAULT_ORDINAL);

        assertTrue("tryFileSystem should return empty list when includeFileSystem == false", result.isEmpty());
    }

    // ----------------------------------------------------------------------
    //  Edge case: ordinal handling (negative ordinal)
    // ----------------------------------------------------------------------

    @Test
    public void loadConfigSourceAcceptsNegativeOrdinal() throws IOException {
        // The protected loadConfigSource method is exercised indirectly through the constructor.
        // We verify that providing a negative ordinal does not break loading.
        File propsFile = createTempPropertiesFile();
        String location = propsFile.toURI().toString();

        // Use reflection to call the protected loadConfigSource directly
        PropertiesConfigSourceProvider provider = new PropertiesConfigSourceProvider(
                location, getClass().getClassLoader(), true);

        Method loadConfigSource = PropertiesConfigSourceProvider.class
                .getDeclaredMethod("loadConfigSource", java.net.URL.class, int.class);
        loadConfigSource.setAccessible(true);

        ConfigSource cs = (ConfigSource) loadConfigSource.invoke(
                provider, propsFile.toURI().toURL(), -10);

        assertNotNull("loadConfigSource should return a ConfigSource even with a negative ordinal", cs);
        // The ordinal is exposed via getOrdinal()
        assertEquals("Ordinal of the created ConfigSource must match the supplied value", -10, cs.getOrdinal());
    }
}
