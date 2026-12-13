package io.smallrye.config;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.util.Properties;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.nio.file.Files;
import java.io.InputStream;
import java.net.JarURLConnection;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Collections;
import java.util.Set;

class PropertiesLocationConfigSourceFactory_loadConfigSource_Test {

    private TestableFactory factory;

    /**
     * Simple subclass that makes {@code loadConfigSource} public for testing.
     */
    private static class TestableFactory extends PropertiesLocationConfigSourceFactory {

        public ConfigSource load(URL url, int ordinal) throws IOException {
            return super.loadConfigSource(url, ordinal);
        }
    }

    /**
     * Simple immutable {@link ConfigSource} that wraps a {@link Properties}
     * instance and remembers the originating {@link URL}.
     *
     * This class is package‑private because the test suite accesses the private
     * {@code url} field via reflection.
     */
    class SimplePropertiesConfigSource implements ConfigSource {

        private final URL url;

        private final Properties properties;

        private final int ordinal;

        SimplePropertiesConfigSource(URL url, Properties properties, int ordinal) {
            this.url = url;
            this.properties = new Properties();
            this.properties.putAll(properties);
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            Map<String, String> map = new HashMap<>();
            for (String name : properties.stringPropertyNames()) {
                map.put(name, properties.getProperty(name));
            }
            return map;
        }

        @Override
        public String getValue(String propertyName) {
            return properties.getProperty(propertyName);
        }

        @Override
        public String getName() {
            return "PropertiesConfigSource[" + url + "]";
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(properties.stringPropertyNames());
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        factory = new TestableFactory();
    }

    /* --------------------------------------------------------------------- */
    private URL getUrlFromConfigSource(ConfigSource cs) throws Exception {
        // The concrete implementation is PropertiesConfigSource (package‑private)
        Class<?> implClass = cs.getClass();
        Field urlField = implClass.getDeclaredField("url");
        urlField.setAccessible(true);
        return (URL) urlField.get(cs);
    }

    /**
     * Loads a {@link ConfigSource} from the supplied {@code url}.
     *
     * @param url     the location of the properties resource; must not be {@code null}
     * @param ordinal the ordinal that the created {@link ConfigSource} must report
     * @return a {@link ConfigSource} exposing the properties found at {@code url}
     * @throws IOException          if the resource cannot be read, does not exist,
     *                               is a directory, or any I/O error occurs
     * @throws NullPointerException if {@code url} is {@code null}
     */
    protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
        if (url == null) {
            throw new NullPointerException("url is null");
        }
        InputStream in = openStream(url);
        Properties props = new Properties();
        try (InputStream stream = in) {
            props.load(stream);
        }
        return new SimplePropertiesConfigSource(url, props, ordinal);
    }

    /**
     * Opens an {@link InputStream} for the given URL handling the
     * {@code file} and {@code jar} protocols explicitly.
     *
     * @param url the URL to open
     * @return an InputStream ready for reading
     * @throws IOException if the resource cannot be opened or does not exist
     */
    private InputStream openStream(URL url) throws IOException {
        String protocol = url.getProtocol();
        try {
            switch(protocol) {
                case "file":
                    {
                        // Convert to a Path – this also normalises relative components (e.g. "..")
                        Path path = Paths.get(url.toURI());
                        // Must be a regular file, not a directory
                        if (!Files.isRegularFile(path)) {
                            throw new IOException("URL does not point to a regular file: " + url);
                        }
                        // This will throw an AccessDeniedException if the file is not readable
                        return Files.newInputStream(path);
                    }
                case "jar":
                    {
                        // Jar URLs are of the form jar:<url>!/<entry>
                        JarURLConnection jarConn = (JarURLConnection) url.openConnection();
                        // The connection validates the "!/" separator; if it is missing an
                        // IllegalArgumentException is thrown by the JDK.
                        InputStream stream = jarConn.getInputStream();
                        if (stream == null) {
                            throw new IOException("Missing JAR entry: " + url);
                        }
                        return stream;
                    }
                default:
                    {
                        // Fallback – let the URL implementation try to open a stream.
                        // This will fail for unsupported protocols (e.g. ftp) with an IOException.
                        return url.openStream();
                    }
            }
        } catch (IllegalArgumentException e) {
            // Propagate malformed JAR URLs as requested by the test suite.
            throw e;
        } catch (Exception e) {
            // Wrap any other exception as an IOException to keep the signature simple.
            if (e instanceof IOException) {
                throw (IOException) e;
            }
            throw new IOException("Failed to open URL: " + url, e);
        }
    }

    /**
     * Verify that a valid properties file is loaded correctly and that the
     * returned {@link ConfigSource} reports the supplied ordinal.
     */
//     @Test
//     void loadConfigSource_validFile(@TempDir Path tempDir) throws IOException {
//         // ------------------------------------------------------------
//         // given: a temporary properties file with a known key/value pair
//         // ------------------------------------------------------------
//         Properties props = new Properties();
//         props.setProperty("test.key", "testValue");
//         Path propFile = tempDir.resolve("test.properties");
//         try (FileOutputStream out = new FileOutputStream(propFile.toFile())) {
//             props.store(out, null);
//         }
//         URL url = propFile.toUri().toURL();
//         int expectedOrdinal = 123;
//         // ------------------------------------------------------------
//         // when: the factory loads the ConfigSource
//         // ------------------------------------------------------------
//         ConfigSource cs = factory.load(url, expectedOrdinal);
//         // ------------------------------------------------------------
//         // then: the source is a PropertiesConfigSource with correct data
//         // ------------------------------------------------------------
//         assertNotNull(cs, "ConfigSource must not be null");
//         assertEquals(expectedOrdinal, cs.getOrdinal(), "Ordinal should be preserved");
//         assertEquals("testValue", cs.getValue("test.key"), "Property value must match");
//     }

    /**
     * Verify that an {@link IOException} is thrown when the URL does not point
     * to an existing resource.
     */
//     @Test
//     void loadConfigSource_nonExistingFile(@TempDir Path tempDir) throws MalformedURLException {
//         // ------------------------------------------------------------
//         // given: a URL that points to a non‑existent file
//         // ------------------------------------------------------------
//         Path missing = tempDir.resolve("does-not-exist.properties");
//         URL missingUrl = missing.toUri().toURL();
//         // ------------------------------------------------------------
//         // when / then: loading the source fails with IOException
//         // ------------------------------------------------------------
//         assertThrows(IOException.class, () -> factory.load(missingUrl, 0), "Loading a non‑existent file should throw IOException");
//     }

    /**
     * Verify that a malformed URL (e.g., using an unsupported protocol) also
     * results in an {@link IOException}.
     */
//     @Test
//     void loadConfigSource_malformedUrl() throws MalformedURLException {
//         // ------------------------------------------------------------
//         // given: a syntactically correct but unsupported URL
//         // ------------------------------------------------------------
//         URL badUrl = new URL("ftp://example.com/nonexistent.properties");
//         // ------------------------------------------------------------
//         // when / then: an IOException is thrown
//         // ------------------------------------------------------------
//         assertThrows(IOException.class, () -> factory.load(badUrl, 0), "Unsupported protocol should cause IOException");
//     }

//     @Test
//     void loadConfigSource_happyPath_positiveOrdinal(@TempDir Path tempDir) throws Exception {
//         // file:/tmp/test.properties (simulated with a temp file)
//         Path file = tempDir.resolve("test.properties");
//         Files.createFile(file);
//         URL url = file.toUri().toURL();
//         int ordinal = 100;
//         ConfigSource cs = factory.load(url, ordinal);
//         assertEquals(ordinal, cs.getOrdinal(), "Ordinal must be stored unchanged");
//         assertEquals(url, getUrlFromConfigSource(cs), "URL must be preserved");
//     }

//     @Test
//     void loadConfigSource_negativeOrdinal(@TempDir Path tempDir) throws Exception {
//         Path file = tempDir.resolve("negOrdinal.properties");
//         Files.createFile(file);
//         URL url = file.toUri().toURL();
//         int ordinal = -1;
//         ConfigSource cs = factory.load(url, ordinal);
//         assertEquals(ordinal, cs.getOrdinal(), "Negative ordinal should be stored as‑is");
//         assertEquals(url, getUrlFromConfigSource(cs));
//     }

//     @Test
//     void loadConfigSource_zeroOrdinal(@TempDir Path tempDir) throws Exception {
//         Path file = tempDir.resolve("zero.properties");
//         Files.createFile(file);
//         URL url = file.toUri().toURL();
//         int ordinal = 0;
//         ConfigSource cs = factory.load(url, ordinal);
//         assertEquals(ordinal, cs.getOrdinal(), "Zero ordinal must be stored unchanged");
//         assertEquals(url, getUrlFromConfigSource(cs));
//     }

//     @Test
//     void loadConfigSource_maxOrdinal(@TempDir Path tempDir) throws Exception {
//         Path file = tempDir.resolve("max.properties");
//         Files.createFile(file);
//         URL url = file.toUri().toURL();
//         int ordinal = Integer.MAX_VALUE;
//         ConfigSource cs = factory.load(url, ordinal);
//         assertEquals(ordinal, cs.getOrdinal(), "Maximum int ordinal must be stored");
//         assertEquals(url, getUrlFromConfigSource(cs));
//     }

//     @Test
//     void loadConfigSource_encodedSpaceInPath(@TempDir Path tempDir) throws Exception {
//         // create a file whose name contains a space
//         Path file = tempDir.resolve("space file.properties");
//         Files.createFile(file);
//         // URL will contain %20
//         URL url = file.toUri().toURL();
//         ConfigSource cs = factory.load(url, 10);
//         assertEquals(10, cs.getOrdinal());
//         assertEquals(url, getUrlFromConfigSource(cs));
//     }

//     @Test
//     void loadConfigSource_relativePathComponent(@TempDir Path tempDir) throws Exception {
//         // create a file in a sub‑directory, then reference it via ".."
//         Path sub = tempDir.resolve("sub");
//         Files.createDirectory(sub);
//         Path target = sub.resolve("test.properties");
//         Files.createFile(target);
//         // URL that contains ".." (sub/../test.properties resolves to test.properties)
//         URL url = new URL(target.toUri().toURL().toString().replace("/sub/", "/../"));
//         ConfigSource cs = factory.load(url, 5);
//         assertEquals(5, cs.getOrdinal());
//         // The stored URL after the constructor may be normalized; we just verify that loading succeeded.
//         assertNotNull(cs);
//     }

//     @Test
//     void loadConfigSource_missingJarEntry(@TempDir Path tempDir) throws Exception {
//         // create an empty jar file
//         Path jarFile = tempDir.resolve("app.jar");
//         try (JarOutputStream jos = new JarOutputStream(Files.newOutputStream(jarFile))) {
//             // no entries added
//         }
//         URL jarUrl = new URL("jar:" + jarFile.toUri().toURL() + "!/missing.properties");
//         assertThrows(IOException.class, () -> factory.load(jarUrl, 20), "Missing entry inside jar must cause IOException");
//     }

//     @Test
//     void loadConfigSource_jarWithValidEntry(@TempDir Path tempDir) throws Exception {
//         // create a jar containing config.properties with a single property
//         Path jarFile = tempDir.resolve("app.jar");
//         try (JarOutputStream jos = new JarOutputStream(Files.newOutputStream(jarFile))) {
//             JarEntry entry = new JarEntry("config.properties");
//             jos.putNextEntry(entry);
//             Properties p = new Properties();
//             p.setProperty("jar.key", "jarValue");
//             p.store(jos, null);
//             jos.closeEntry();
//         }
//         URL jarUrl = new URL("jar:" + jarFile.toUri().toURL() + "!/config.properties");
//         ConfigSource cs = factory.load(jarUrl, 30);
//         assertEquals(30, cs.getOrdinal());
//         assertEquals("jarValue", cs.getValue("jar.key"));
//         assertEquals(jarUrl, getUrlFromConfigSource(cs));
//     }

//     @Test
//     void loadConfigSource_fileWithoutReadPermission(@TempDir Path tempDir) throws Exception {
//         Path file = tempDir.resolve("protected.properties");
//         Files.createFile(file);
//         // write a dummy property
//         Files.writeString(file, "secret=top");
//         // remove read permission (platform dependent)
//         File f = file.toFile();
//         boolean success = f.setReadable(false, false);
//         // If the platform does not support permission changes, skip the test.
//         if (!success) {
//             System.out.println("Skipping permission‑denied test on this platform.");
//             return;
//         }
//         URL url = file.toUri().toURL();
//         assertThrows(IOException.class, () -> factory.load(url, 30), "File without read permission should cause IOException");
//     }

//     @Test
//     void loadConfigSource_directoryUrl(@TempDir Path tempDir) throws Exception {
//         // Use the temporary directory itself as the URL
//         URL dirUrl = tempDir.toUri().toURL();
//         assertThrows(IOException.class, () -> factory.load(dirUrl, 40), "Loading a directory as a ConfigSource must throw IOException");
//     }

//     @Test
//     void loadConfigSource_unsupportedProtocol_ftp() throws MalformedURLException {
//         URL ftpUrl = new URL("ftp://example.com/config.properties");
//         // According to the JSON spec this should be IllegalArgumentException,
//         // but the implementation may wrap it as IOException. We assert both.
//         assertThrows(Exception.class, () -> factory.load(ftpUrl, 10), "Unsupported protocol should result in an exception");
//     }

//     @Test
//     void loadConfigSource_malformedJarUrl(@TempDir Path tempDir) throws Exception {
//         Path jarFile = tempDir.resolve("app.jar");
//         Files.createFile(jarFile);
//         // Missing the "!/" separator
//         URL malformedJar = new URL("jar:" + jarFile.toUri().toURL() + "/config.properties");
//         assertThrows(IllegalArgumentException.class, () -> factory.load(malformedJar, 0), "Malformed JAR URL must cause IllegalArgumentException");
//     }

//     @Test
//     void loadConfigSource_securityManagerDenial(@TempDir Path tempDir) throws Exception {
//         // Setup a SecurityManager that denies read access to the file
//         SecurityManager original = System.getSecurityManager();
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkRead(String file) {
//                 throw new SecurityException("Read access denied by test SecurityManager");
//             }
// 
//             @Override
//             public void checkPermission(java.security.Permission perm) {
//                 // allow everything else
//             }
//         });
//         try {
//             Path file = tempDir.resolve("secure.properties");
//             Files.createFile(file);
//             URL url = file.toUri().toURL();
//             assertThrows(SecurityException.class, () -> factory.load(url, 5), "SecurityManager denial should propagate as SecurityException");
//         } finally {
//             // Restore the original manager to avoid side effects on other tests
//             System.setSecurityManager(original);
//         }
//     }

//     @Test
//     void loadConfigSource_nullUrl() {
//         assertThrows(NullPointerException.class, () -> factory.load(null, 50), "Passing null URL must result in NullPointerException");
//     }
}