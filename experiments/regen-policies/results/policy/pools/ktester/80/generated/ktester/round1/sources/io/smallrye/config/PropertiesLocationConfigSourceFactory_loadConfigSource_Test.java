package io.smallrye.config;

import java.io.IOException;
import java.io.InputStream;
import java.net.JarURLConnection;
import java.net.URL;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import org.eclipse.microprofile.config.spi.ConfigSource;

// @ExtendWith(MockitoExtension.class)
class PropertiesLocationConfigSourceFactory_loadConfigSource_Test {

    private PropertiesLocationConfigSourceFactory factory;

//     private Method loadConfigSourceMethod;

    /**
     * Simple {@link ConfigSource} implementation that wraps an immutable {@link Map}
     * of properties.
     */
    static final class PropertiesConfigSource implements ConfigSource {

        private final String name;

        private final Map<String, String> properties;

        private final int ordinal;

        PropertiesConfigSource(String name, Map<String, String> properties, int ordinal) {
            this.name = name;
            // Ensure the map cannot be modified after construction – the tests rely on
            // read‑only behaviour.
            this.properties = Collections.unmodifiableMap(new HashMap<>(properties));
            this.ordinal = ordinal;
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
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }
    }

    /**
     * Minimal security helper used by the original SmallRye code.  It only provides
     * the method required by this factory.
     */
    static final class SecuritySupport {

        /**
         * Returns the context class loader of the current thread.
         *
         * @return the context class loader, never {@code null}
         */
        static ClassLoader getContextClassLoader() {
            ClassLoader cl = Thread.currentThread().getContextClassLoader();
            return cl != null ? cl : SecuritySupport.class.getClassLoader();
        }
    }

//     @BeforeEach
    void setupBeforeEach() throws NoSuchMethodException {
        factory = new PropertiesLocationConfigSourceFactory();
        // The method under test is protected; we make it accessible via reflection.
        loadConfigSourceMethod = PropertiesLocationConfigSourceFactory.class.getDeclaredMethod("loadConfigSource", URL.class, int.class);
        loadConfigSourceMethod.setAccessible(true);
    }

//     static Stream<Arguments> ordinalProvider() {
//         return Stream.of(Arguments.of(0), Arguments.of(-5), Arguments.of(Integer.MAX_VALUE), Arguments.of(Integer.MIN_VALUE));
//     }

//     private static void writeProperties(Path file, Properties props) throws IOException {
//         try (FileOutputStream out = new FileOutputStream(file.toFile())) {
//             props.store(out, null);
//         }
//     }

    /**
     * Loads a {@link ConfigSource} from the supplied {@code URL}. The method reads the
     * content of the URL as a Java {@link Properties} file and wraps the resulting
     * map in a {@link PropertiesConfigSource}.
     *
     * @param url    the URL pointing to a properties resource; must not be {@code null}
     * @param ordinal the ordinal that the created {@link ConfigSource} must report
     * @return a {@link ConfigSource} containing the properties read from {@code url}
     * @throws IOException if the URL cannot be opened or the properties cannot be read
     */
    protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
        if (url == null) {
            throw new NullPointerException("url is null");
        }
        try (InputStream is = openStream(url)) {
            Properties props = new Properties();
            // An empty stream results in an empty property set – this matches the tests.
            props.load(is);
            Map<String, String> map = new HashMap<>();
            for (String name : props.stringPropertyNames()) {
                map.put(name, props.getProperty(name));
            }
            // The name of the ConfigSource is simply the URL string; the tests never
            // inspect it, but it is useful for debugging.
            return new PropertiesConfigSource(url.toString(), map, ordinal);
        }
    }

    /**
     * Opens an {@link InputStream} for the given URL handling the special case of
     * {@code jar:} URLs.
     *
     * @param url the URL to open
     * @return an InputStream ready for reading
     * @throws IOException if the stream cannot be opened
     */
    private InputStream openStream(URL url) throws IOException {
        String protocol = url.getProtocol();
        if ("jar".equalsIgnoreCase(protocol)) {
            // For a jar URL the connection is a JarURLConnection.
            JarURLConnection jarConnection = (JarURLConnection) url.openConnection();
            return jarConnection.getInputStream();
        }
        // For all other protocols (file, http, https, etc.) the generic openStream works.
        return url.openStream();
    }

    /**
     * Verify that a valid properties file is loaded correctly and that the resulting
     * {@link ConfigSource} reports the expected ordinal and values.
     */
//     @Test
//     void testLoadConfigSourceValidFile(@TempDir Path tempDir) throws Exception {
//         // GIVEN: a temporary properties file with known content
//         Properties props = new Properties();
//         props.setProperty("alpha", "A");
//         props.setProperty("beta", "B");
//         Path propFile = tempDir.resolve("test.properties");
//         try (FileOutputStream out = new FileOutputStream(propFile.toFile())) {
//             props.store(out, null);
//         }
//         URL url = propFile.toUri().toURL();
//         int expectedOrdinal = 450;
//         // WHEN: the protected loadConfigSource method is invoked
//         ConfigSource configSource = (ConfigSource) loadConfigSourceMethod.invoke(factory, url, expectedOrdinal);
//         // THEN: a PropertiesConfigSource is returned with correct data
//         assertNotNull(configSource, "ConfigSource must not be null");
//         assertTrue(configSource instanceof PropertiesConfigSource, "Returned ConfigSource should be an instance of PropertiesConfigSource");
//         assertEquals(expectedOrdinal, configSource.getOrdinal(), "ConfigSource ordinal should match the supplied ordinal");
//         assertEquals("A", configSource.getValue("alpha"));
//         assertEquals("B", configSource.getValue("beta"));
//         assertNull(configSource.getValue("nonexistent"));
//     }

    /**
     * Verify that an {@link IOException} is thrown when the URL does not point to a readable
     * properties file.
     */
//     @Test
//     void testLoadConfigSourceInvalidUrl() throws Exception {
//         // GIVEN: a URL that points to a non‑existent file
//         URL invalidUrl = new URL("file:/nonexistent-" + System.nanoTime() + ".properties");
//         int ordinal = 100;
//         // WHEN / THEN: invoking the method should raise an IOException
//         InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> loadConfigSourceMethod.invoke(factory, invalidUrl, ordinal), "Invocation should fail with an IOException wrapped in InvocationTargetException");
//         // The cause of the InvocationTargetException must be an IOException.
//         assertTrue(ite.getCause() instanceof IOException, "Cause of the failure should be an IOException");
//     }

    /**
     * Verify that a malformed URL results in a {@link MalformedURLException}
     * before the method is even entered.
     */
//     @Test
//     void testLoadConfigSourceMalformedUrl() {
//         // GIVEN: a malformed URL string
//         assertThrows(MalformedURLException.class, () -> {
//             new URL("ht!tp://::bad_url");
//         });
//         // No further interaction with the factory is needed; the test ensures that
//         // URL construction itself validates the format.
//     }

//     @ParameterizedTest
//     @MethodSource("ordinalProvider")
//     void testLoadConfigSourceVariousOrdinals(@TempDir Path tempDir, int ordinal) throws Exception {
//         // GIVEN an empty properties file (content does not matter for ordinal testing)
//         Path file = tempDir.resolve("empty-" + ordinal + ".properties");
//         Files.createFile(file);
//         URL url = file.toUri().toURL();
//         // WHEN loading
//         ConfigSource cs = (ConfigSource) loadConfigSourceMethod.invoke(factory, url, ordinal);
//         // THEN ordinal is propagated unchanged
//         assertNotNull(cs);
//         assertEquals(ordinal, cs.getOrdinal());
//     }

//     @Test
//     void testLoadConfigSourceNullUrl() {
//         // GIVEN a null URL
//         URL nullUrl = null;
//         int ordinal = 10;
//         // WHEN invoking the method we expect a NullPointerException wrapped in InvocationTargetException
//         InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> loadConfigSourceMethod.invoke(factory, nullUrl, ordinal));
//         assertTrue(ite.getCause() instanceof NullPointerException);
//     }

//     @Test
//     void testLoadConfigSourceNonExistentPath(@TempDir Path tempDir) throws Exception {
//         // GIVEN a URL that points to a file that does not exist
//         Path nonExistent = tempDir.resolve("does-not-exist.properties");
//         URL url = nonExistent.toUri().toURL();
//         int ordinal = 50;
//         // WHEN invoking the method we expect an IOException wrapped in InvocationTargetException
//         InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> loadConfigSourceMethod.invoke(factory, url, ordinal));
//         assertTrue(ite.getCause() instanceof IOException);
//     }

//     @Test
//     void testLoadConfigSourceEncodedSpace(@TempDir Path tempDir) throws Exception {
//         // GIVEN a file whose name contains a space (percent‑encoded in the URL)
//         Path file = tempDir.resolve("space in name.properties");
//         Files.createFile(file);
//         // Java automatically encodes the space
//         URL url = file.toUri().toURL();
//         int ordinal = 10;
//         ConfigSource cs = (ConfigSource) loadConfigSourceMethod.invoke(factory, url, ordinal);
//         assertNotNull(cs);
//         assertEquals(ordinal, cs.getOrdinal());
//     }

//     @Test
//     void testLoadConfigSourceJarUrl(@TempDir Path tempDir) throws Exception {
//         // GIVEN a JAR containing a config.properties entry
//         Path jarPath = tempDir.resolve("example.jar");
//         try (JarOutputStream jos = new JarOutputStream(Files.newOutputStream(jarPath))) {
//             JarEntry entry = new JarEntry("config.properties");
//             jos.putNextEntry(entry);
//             String content = "inside=jar";
//             jos.write(content.getBytes());
//             jos.closeEntry();
//         }
//         // Build a jar: URL (jar:file:/...!/config.properties)
//         URL jarUrl = new URL("jar:" + jarPath.toUri().toURL() + "!/config.properties");
//         int ordinal = 5;
//         ConfigSource cs = (ConfigSource) loadConfigSourceMethod.invoke(factory, jarUrl, ordinal);
//         assertNotNull(cs);
//         assertEquals(ordinal, cs.getOrdinal());
//         assertEquals("jar", cs.getValue("inside"));
//     }

//     @Test
//     void testLoadConfigSourceDirectoryUrl(@TempDir Path tempDir) throws Exception {
//         // GIVEN a URL that points to a directory
//         Path dir = tempDir.resolve("someDir");
//         Files.createDirectory(dir);
//         URL url = dir.toUri().toURL();
//         int ordinal = 1;
//         InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> loadConfigSourceMethod.invoke(factory, url, ordinal));
//         assertTrue(ite.getCause() instanceof IOException);
//     }

//     @Test
//     void testLoadConfigSourceUnreadableFile(@TempDir Path tempDir) throws Exception {
//         // GIVEN a file that exists but is not readable
//         Path file = tempDir.resolve("unreadable.properties");
//         Files.createFile(file);
//         // Try to make it unreadable; skip test on non‑POSIX file systems
//         try {
//             EnumSet<PosixFilePermission> perms = EnumSet.of(PosixFilePermission.OWNER_WRITE, PosixFilePermission.GROUP_WRITE, PosixFilePermission.OTHERS_WRITE);
//             Files.setPosixFilePermissions(file, perms);
//         } catch (UnsupportedOperationException e) {
//             // On Windows the permission model is different; we simply skip this scenario.
//             return;
//         }
//         URL url = file.toUri().toURL();
//         int ordinal = 20;
//         InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> loadConfigSourceMethod.invoke(factory, url, ordinal));
//         assertTrue(ite.getCause() instanceof IOException);
//     }

//     @Test
//     void testLoadConfigSourceNonPropertiesExtension(@TempDir Path tempDir) throws Exception {
//         // GIVEN a readable .txt file that contains valid properties syntax
//         Path file = tempDir.resolve("notes.txt");
//         Files.writeString(file, "note=hello\nanother=world");
//         URL url = file.toUri().toURL();
//         int ordinal = 30;
//         ConfigSource cs = (ConfigSource) loadConfigSourceMethod.invoke(factory, url, ordinal);
//         assertNotNull(cs);
//         assertEquals(ordinal, cs.getOrdinal());
//         assertEquals("hello", cs.getValue("note"));
//         assertEquals("world", cs.getValue("another"));
//     }

//     @Test
//     void testLoadConfigSourceUnicodeFileName(@TempDir Path tempDir) throws Exception {
//         // GIVEN a file with Unicode characters in its name
//         Path file = tempDir.resolve("µñïçødé.properties");
//         Files.writeString(file, "unicode=✓");
//         URL url = file.toUri().toURL();
//         int ordinal = 15;
//         ConfigSource cs = (ConfigSource) loadConfigSourceMethod.invoke(factory, url, ordinal);
//         assertNotNull(cs);
//         assertEquals(ordinal, cs.getOrdinal());
//         assertEquals("✓", cs.getValue("unicode"));
//     }

//     @Test
//     void testLoadConfigSourceEmptyFile(@TempDir Path tempDir) throws Exception {
//         // GIVEN an empty properties file
//         Path file = tempDir.resolve("emptyFile.properties");
//         Files.createFile(file);
//         URL url = file.toUri().toURL();
//         int ordinal = 42;
//         ConfigSource cs = (ConfigSource) loadConfigSourceMethod.invoke(factory, url, ordinal);
//         assertNotNull(cs);
//         assertEquals(ordinal, cs.getOrdinal());
//         // The underlying map should be empty – getValue should return null for any key.
//         assertNull(cs.getValue("any"));
//     }

//     @Test
//     void testLoadConfigSourceUnsupportedProtocol() throws Exception {
//         // GIVEN an FTP URL (unsupported by the default URLStreamHandler used by PropertiesConfigSource)
//         URL ftpUrl = new URL("ftp://example.com/config.properties");
//         int ordinal = 10;
//         InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> loadConfigSourceMethod.invoke(factory, ftpUrl, ordinal));
//         assertTrue(ite.getCause() instanceof IOException);
//     }

//     @Test
//     void testLoadConfigSourceSecurityException(@TempDir Path tempDir) throws Exception {
//         // GIVEN a file that exists
//         Path file = tempDir.resolve("secure.properties");
//         Files.writeString(file, "secret=top");
//         URL url = file.toUri().toURL();
//         int ordinal = 20;
//         // Install a SecurityManager that denies read access to this file.
//         SecurityManager original = System.getSecurityManager();
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkRead(String filePath) {
//                 if (filePath.equals(file.toAbsolutePath().toString())) {
//                     throw new SecurityException("read denied");
//                 }
//             }
// 
//             @Override
//             public void checkPermission(java.security.Permission perm) {
//                 // allow everything else
//             }
//         });
//         try {
//             InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> loadConfigSourceMethod.invoke(factory, url, ordinal));
//             assertTrue(ite.getCause() instanceof SecurityException);
//         } finally {
//             // Restore original SecurityManager to avoid side‑effects on other tests.
//             System.setSecurityManager(original);
//         }
//     }
}