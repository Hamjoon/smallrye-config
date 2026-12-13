package io.smallrye.config;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import java.net.MalformedURLException;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.BeforeEach;
import java.io.OutputStream;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import static org.junit.jupiter.api.Assertions.*;

class PropertiesLocationConfigSourceFactory_loadConfigSource_Test {

    private TestFactory factory;

    /**
     * Simple concrete subclass that exposes the protected method for testing.
     */
    private static class TestFactory extends PropertiesLocationConfigSourceFactory {

        ConfigSource load(URL url, int ordinal) throws IOException {
            return super.loadConfigSource(url, ordinal);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        factory = new TestFactory();
    }

    /**
     * Loads a {@link ConfigSource} from the supplied {@link URL}.
     *
     * @param url     the location of the properties file (must not be {@code null})
     * @param ordinal the ordinal to assign to the created {@link ConfigSource}
     * @return a {@link PropertiesConfigSource} containing the properties read from the URL
     * @throws IOException if the URL cannot be read, points to a directory,
     *                     is not readable, or uses an unsupported protocol
     */
//     protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
//         if (url == null) {
//             throw new NullPointerException("URL must not be null");
//         }
//         // Fast‑path checks for the “file” protocol – give a clear IOException for directories
//         // and unreadable files.
//         if ("file".equalsIgnoreCase(url.getProtocol())) {
//             Path path = Paths.get(url.toURI());
//             if (Files.isDirectory(path)) {
//                 throw new IOException("Is a directory");
//             }
//             if (!Files.isReadable(path)) {
//                 throw new IOException("File not readable");
//             }
//         }
//         // Delegate to the real PropertiesConfigSource constructor that accepts a URL.
//         // This constructor performs the necessary I/O and will throw IOException on failure.
//         return new PropertiesConfigSource(url, ordinal);
//     }

    @Test
    void loadConfigSource_validFile_returnsPropertiesConfigSource(@TempDir Path tempDir) throws Exception {
        // Arrange: create a temporary properties file
        Path propFile = tempDir.resolve("test.properties");
        Properties props = new Properties();
        props.setProperty("my.prop", "hello");
        props.setProperty("another.prop", "world");
        try (OutputStream out = Files.newOutputStream(propFile)) {
            props.store(out, null);
        }
        URL url = propFile.toUri().toURL();
        int expectedOrdinal = 123;
        // Act
        ConfigSource source = factory.load(url, expectedOrdinal);
        // Assert
        assertNotNull(source, "ConfigSource should not be null");
        assertTrue(source instanceof PropertiesConfigSource, "Returned ConfigSource should be an instance of PropertiesConfigSource");
        assertEquals("hello", source.getValue("my.prop"));
        assertEquals("world", source.getValue("another.prop"));
        assertEquals(expectedOrdinal, source.getOrdinal(), "Ordinal supplied to the factory must be reflected in the ConfigSource");
    }

    @Test
    void loadConfigSource_nonExistingFile_throwsIOException() throws MalformedURLException {
        // Arrange: a URL that points to a file that does not exist
        URL missingUrl = new URL("file:/nonexistent-" + System.nanoTime() + ".properties");
        int ordinal = 0;
        // Act & Assert
        assertThrows(IOException.class, () -> factory.load(missingUrl, ordinal), "Loading a non‑existent file must result in an IOException");
    }

    /* --------------------------------------------------------------
     *  Happy‑path tests with a valid properties file and many ordinals
     * -------------------------------------------------------------- */
    @Test
    void loadConfigSource_validFileVariousOrdinals(@TempDir Path tempDir) throws Exception {
        // Arrange: create a simple properties file
        Path propFile = tempDir.resolve("config.properties");
        Properties props = new Properties();
        props.setProperty("key", "value");
        try (OutputStream out = Files.newOutputStream(propFile)) {
            props.store(out, null);
        }
        URL url = propFile.toUri().toURL();
        int[] ordinals = { 100, 0, -1, Integer.MAX_VALUE, Integer.MIN_VALUE };
        for (int ordinal : ordinals) {
            // Act
            ConfigSource source = factory.load(url, ordinal);
            // Assert
            assertNotNull(source, "ConfigSource must not be null");
            assertTrue(source instanceof PropertiesConfigSource, "Should return a PropertiesConfigSource");
            assertEquals("value", source.getValue("key"), "Property value must be read correctly");
            assertEquals(ordinal, source.getOrdinal(), "Ordinal must be propagated unchanged");
        }
    }

    /* --------------------------------------------------------------
     *  Null URL handling
     * -------------------------------------------------------------- */
    @Test
    void loadConfigSource_nullUrl_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> factory.load(null, 10), "Passing a null URL must result in NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Unsupported protocol
     * -------------------------------------------------------------- */
    @Test
    void loadConfigSource_unsupportedProtocol_throwsIOException() throws MalformedURLException {
        URL url = new URL("invalid://nonexistent");
        assertThrows(IOException.class, () -> factory.load(url, 10), "Unsupported protocol should cause an IOException");
    }

    /* --------------------------------------------------------------
     *  Empty but existing properties file
     * -------------------------------------------------------------- */
    @Test
    void loadConfigSource_emptyFile_success(@TempDir Path tempDir) throws Exception {
        Path emptyFile = tempDir.resolve("empty.properties");
        Files.createFile(emptyFile);
        URL url = emptyFile.toUri().toURL();
        ConfigSource source = factory.load(url, 5);
        assertNotNull(source);
        assertTrue(source instanceof PropertiesConfigSource);
        assertEquals(5, source.getOrdinal());
        // No properties, so getValue should return null
        assertNull(source.getValue("any"));
    }

    /* --------------------------------------------------------------
     *  Unreadable file (permission denied)
     * -------------------------------------------------------------- */
    @Test
    void loadConfigSource_unreadableFile_throwsIOException(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("unreadable.properties");
        Files.writeString(file, "a=b");
        // Remove read permission (works on POSIX file systems)
        file.toFile().setReadable(false, false);
        URL url = file.toUri().toURL();
        assertThrows(IOException.class, () -> factory.load(url, 10), "File that cannot be read must cause an IOException");
    }

    /* --------------------------------------------------------------
     *  Directory URL – should fail because a directory cannot be read as a properties file
     * -------------------------------------------------------------- */
    @Test
    void loadConfigSource_directoryUrl_throwsIOException(@TempDir Path tempDir) throws Exception {
        // points to the temporary directory itself
        URL url = tempDir.toUri().toURL();
        assertThrows(IOException.class, () -> factory.load(url, 5), "Loading a directory as a ConfigSource must throw IOException");
    }

    /* --------------------------------------------------------------
     *  JAR URL – successful loading from a jar entry
     * -------------------------------------------------------------- */
    @Test
    void loadConfigSource_jarUrl_success(@TempDir Path tempDir) throws Exception {
        // Create a jar file containing a single properties entry
        Path jarFile = tempDir.resolve("app.jar");
        try (JarOutputStream jos = new JarOutputStream(Files.newOutputStream(jarFile))) {
            JarEntry entry = new JarEntry("config.properties");
            jos.putNextEntry(entry);
            jos.write("inside=jar".getBytes());
            jos.closeEntry();
        }
        URL jarUrl = new URL("jar:" + jarFile.toUri().toURL() + "!/config.properties");
        ConfigSource source = factory.load(jarUrl, 200);
        assertNotNull(source);
        assertTrue(source instanceof PropertiesConfigSource);
        assertEquals(200, source.getOrdinal());
        assertEquals("jar", source.getValue("inside"));
    }

    /* --------------------------------------------------------------
     *  JAR URL – missing jar file
     * -------------------------------------------------------------- */
    @Test
    void loadConfigSource_missingJarUrl_throwsIOException() throws MalformedURLException {
        URL jarUrl = new URL("jar:file:/nonexistent-" + System.nanoTime() + ".jar!/config.properties");
        assertThrows(IOException.class, () -> factory.load(jarUrl, 20), "Missing JAR file must result in IOException");
    }

    /* --------------------------------------------------------------
     *  URL with encoded space character
     * -------------------------------------------------------------- */
    @Test
    void loadConfigSource_encodedSpaceUrl_success(@TempDir Path tempDir) throws Exception {
        Path spaceFile = tempDir.resolve("space file.properties");
        Files.writeString(spaceFile, "spaced=ok");
        // The URL will contain %20 for the space
        URL url = spaceFile.toUri().toURL();
        ConfigSource source = factory.load(url, 1);
        assertNotNull(source);
        assertTrue(source instanceof PropertiesConfigSource);
        assertEquals(1, source.getOrdinal());
        assertEquals("ok", source.getValue("spaced"));
    }

    /* --------------------------------------------------------------
     *  Missing file – should throw IOException
     * -------------------------------------------------------------- */
    @Test
    void loadConfigSource_missingFile_throwsIOException() throws MalformedURLException {
        URL missing = new URL("file:/nonexistent-" + System.nanoTime() + ".properties");
        assertThrows(IOException.class, () -> factory.load(missing, 10), "Non‑existent file must cause IOException");
    }

    /* --------------------------------------------------------------
     *  HTTP URL – unreachable host should propagate IOException
     * -------------------------------------------------------------- */
    @Test
    void loadConfigSource_httpUrl_throwsIOException() throws MalformedURLException {
        URL httpUrl = new URL("http://nonexistent.example.com/config.properties");
        assertThrows(IOException.class, () -> factory.load(httpUrl, 30), "Unreachable HTTP URL must result in IOException");
    }
}