package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link PropertiesConfigSourceProvider}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>All public methods (including static factory methods)</li>
 *   <li>Basic functional expectations (a {@code ConfigSource} is loaded and the property can be read)</li>
 *   <li>Edge‑case handling such as {@code null} or empty locations and the {@code includeFileSystem} flag</li>
 * </ul>
 *
 * <p>Only the public API of the class under test and the abstract superclass
 * {@code AbstractLocationConfigSourceLoader} are used – no mocking of library
 * interfaces is performed, in accordance with the requirements.</p>
 */
public class PropertiesConfigSourceProviderTest {

    private static final ClassLoader CTX_CL = Thread.currentThread().getContextClassLoader();

    /* -------------------------------------------------------------
     *  Public method list (extracted from the source)
     * -------------------------------------------------------------
     *
     *  1. PropertiesConfigSourceProvider(String location,
     *                                   ClassLoader classLoader,
     *                                   boolean includeFileSystem)
     *
     *  2. List<ConfigSource> getConfigSources(ClassLoader forClassLoader)
     *
     *  3. static PropertiesConfigSourceProvider resource(String location,
     *                                                    ClassLoader classLoader)
     *
     *  4. static PropertiesConfigSourceProvider classPathResource(String location,
     *                                                            ClassLoader classLoader)
     *
     *  5. static List<ConfigSource> propertiesSources(String location,
     *                                                ClassLoader classLoader)
     *
     *  6. static List<ConfigSource> classPathSources(String location,
     *                                                ClassLoader classLoader)
     *
     * ------------------------------------------------------------- */

    /* -------------------------------------------------------------
     *  Helper utilities
     * ------------------------------------------------------------- */

    /**
     * Creates a temporary {@code .properties} file containing a single
     * {@code key=value} pair and returns the absolute {@code file:} URI.
     */
    private static String createTempPropertiesFile(String key, String value) throws IOException {
        File tmp = File.createTempFile("test-", ".properties");
        tmp.deleteOnExit();
        try (FileWriter writer = new FileWriter(tmp)) {
            writer.write(key + "=" + value + System.lineSeparator());
        }
        return tmp.toURI().toString();
    }

    /**
     * Loads a properties file that lives on the test class‑path
     * (src/test/resources). The file must be present in the test resources.
     */
    private static String classPathLocation(String fileName) {
        // Resources on the class‑path are addressed by a plain name, not a URI.
        return fileName;
    }

    /* -------------------------------------------------------------
     *  Basic functional tests
     * ------------------------------------------------------------- */

    @Test
    public void testConstructorWithFileSystem_IncludesFileSystem() throws Exception {
        String key = "fs.key";
        String value = "fs.value";
        String location = createTempPropertiesFile(key, value); // e.g. file:/tmp/xxxx.properties

        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(location, CTX_CL, true);

        List<ConfigSource> sources = provider.getConfigSources(CTX_CL);
        assertFalse("ConfigSources list should not be empty when file system is included", sources.isEmpty());

        // At least one source must contain the property we just wrote.
        boolean found = sources.stream()
                .anyMatch(cs -> value.equals(cs.getValue(key)));
        assertTrue("The loaded ConfigSource must contain the key/value pair from the file system", found);
    }

    @Test
    public void testConstructorWithFileSystem_ExcludesFileSystem() throws Exception {
        String key = "fs.excluded.key";
        String value = "fs.excluded.value";
        String location = createTempPropertiesFile(key, value); // file URI

        // includeFileSystem = false → the provider must ignore the file‑system location
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(location, CTX_CL, false);

        List<ConfigSource> sources = provider.getConfigSources(CTX_CL);
        // No source should be loaded because the location is a file system URI and we disabled that path.
        assertTrue("ConfigSources list should be empty when file system is excluded", sources.isEmpty());
    }

    @Test
    public void testClassPathResourceLoadsFromClassPath() {
        // The test resource `classpath-test.properties` must be placed under src/test/resources
        String fileName = "classpath-test.properties";
        String key = "cp.key";
        String value = "cp.value";

        // Ensure the resource exists – if it does not, the test will fail early.
        URL resourceUrl = CTX_CL.getResource(fileName);
        assertNotNull("Test resource '" + fileName + "' must be present on the classpath", resourceUrl);

        PropertiesConfigSourceProvider provider =
                PropertiesConfigSourceProvider.classPathResource(classPathLocation(fileName), CTX_CL);

        List<ConfigSource> sources = provider.getConfigSources(CTX_CL);
        assertFalse("ConfigSources list should not be empty for a class‑path resource", sources.isEmpty());

        boolean found = sources.stream()
                .anyMatch(cs -> value.equals(cs.getValue(key)));
        assertTrue("The loaded ConfigSource must contain the key/value pair from the class‑path resource", found);
    }

    @Test
    public void testResourceFactoryMethod() throws Exception {
        String key = "factory.fs.key";
        String value = "factory.fs.value";
        String location = createTempPropertiesFile(key, value);

        PropertiesConfigSourceProvider provider = PropertiesConfigSourceProvider.resource(location, CTX_CL);
        assertNotNull("Factory method 'resource' must return a non‑null provider", provider);

        List<ConfigSource> sources = provider.getConfigSources(CTX_CL);
        assertFalse("ConfigSources loaded via factory method should not be empty", sources.isEmpty());

        boolean found = sources.stream()
                .anyMatch(cs -> value.equals(cs.getValue(key)));
        assertTrue("Factory‑created provider must expose the property from the file", found);
    }

    @Test
    public void testClassPathResourceFactoryMethod() {
        String fileName = "classpath-test.properties";
        String key = "cp.key";
        String value = "cp.value";

        // sanity check – the resource is present
        assertNotNull("Classpath test resource must exist", CTX_CL.getResource(fileName));

        PropertiesConfigSourceProvider provider =
                PropertiesConfigSourceProvider.classPathResource(classPathLocation(fileName), CTX_CL);
        assertNotNull("Factory method 'classPathResource' must return a non‑null provider", provider);

        List<ConfigSource> sources = provider.getConfigSources(CTX_CL);
        assertFalse("ConfigSources loaded via classPathResource must not be empty", sources.isEmpty());

        boolean found = sources.stream()
                .anyMatch(cs -> value.equals(cs.getValue(key)));
        assertTrue("Provider created by classPathResource must expose the expected property", found);
    }

    @Test
    public void testPropertiesSourcesStaticMethod() throws Exception {
        String key = "static.fs.key";
        String value = "static.fs.value";
        String location = createTempPropertiesFile(key, value);

        List<ConfigSource> sources = PropertiesConfigSourceProvider.propertiesSources(location, CTX_CL);
        assertNotNull("Static method propertiesSources must not return null", sources);
        assertFalse("Static method propertiesSources must return a non‑empty list for a valid file", sources.isEmpty());

        boolean found = sources.stream()
                .anyMatch(cs -> value.equals(cs.getValue(key)));
        assertTrue("The property must be reachable through the list returned by propertiesSources", found);
    }

    @Test
    public void testClassPathSourcesStaticMethod() {
        String fileName = "classpath-test.properties";
        String key = "cp.key";
        String value = "cp.value";

        List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources(classPathLocation(fileName), CTX_CL);
        assertNotNull("Static method classPathSources must not return null", sources);
        assertFalse("Static method classPathSources must return a non‑empty list for a valid class‑path resource", sources.isEmpty());

        boolean found = sources.stream()
                .anyMatch(cs -> value.equals(cs.getValue(key)));
        assertTrue("The property must be reachable through the list returned by classPathSources", found);
    }

    /* -------------------------------------------------------------
     *  Edge‑case / exception handling tests
     * ------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullLocationThrowsNPE() {
        // The AbstractLocationConfigSourceLoader implementation will try to split the location,
        // which results in a NPE when the argument itself is null.
        new PropertiesConfigSourceProvider(null, CTX_CL, true);
    }

    @Test
    public void testConstructor_EmptyLocationReturnsEmptyList() {
        // An empty location string results in no resources being found.
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider("", CTX_CL, true);

        List<ConfigSource> sources = provider.getConfigSources(CTX_CL);
        assertTrue("Empty location should lead to an empty ConfigSource list", sources.isEmpty());
    }

    @Test
    public void testTryFileSystemFlagBehaviourViaPublicAPI() throws Exception {
        // 1️⃣ includeFileSystem = true → file system location is honoured
        String key = "flag.fs.key";
        String value = "flag.fs.value";
        String fileLocation = createTempPropertiesFile(key, value);
        PropertiesConfigSourceProvider withFs = new PropertiesConfigSourceProvider(fileLocation, CTX_CL, true);
        assertFalse("When includeFileSystem=true the provider must load the file", withFs.getConfigSources(CTX_CL).isEmpty());

        // 2️⃣ includeFileSystem = false → same file location is ignored
        PropertiesConfigSourceProvider withoutFs = new PropertiesConfigSourceProvider(fileLocation, CTX_CL, false);
        assertTrue("When includeFileSystem=false the provider must ignore the file system location",
                withoutFs.getConfigSources(CTX_CL).isEmpty());
    }

    /**
     * Verify that a non‑existent location does not cause an exception but simply yields an empty list.
     */
    @Test
    public void testNonExistentLocationProducesEmptyList() {
        String bogusLocation = "file:/nonexistent/path/does/not/exist.properties";
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(bogusLocation, CTX_CL, true);

        List<ConfigSource> sources = provider.getConfigSources(CTX_CL);
        assertTrue("Non‑existent location should result in an empty ConfigSource list", sources.isEmpty());
    }
}
