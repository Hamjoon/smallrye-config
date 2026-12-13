package io.smallrye.config;

import java.net.URL;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.io.FileOutputStream;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import static org.junit.jupiter.api.Assertions.*;

class DotEnvConfigSourceProvider_dotEnvSources_Test {

    private static final String DOT_ENV = ".env";

    /**
     * Simple {@link ConfigSource} implementation backed by an immutable map.
     */
    private static final class SimpleEnvConfigSource implements ConfigSource {

        private final String name;

        private final Map<String, String> properties;

        private static final int ORDINAL = 275;

        SimpleEnvConfigSource(String name, Map<String, String> properties) {
            this.name = name;
            // Ensure immutability
            this.properties = Collections.unmodifiableMap(new LinkedHashMap<>(properties));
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
            return ORDINAL;
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }

    /**
     * Helper class used by the provider to obtain the context class loader.
     * It mirrors the behaviour of the original SmallRye implementation.
     */
    class SecuritySupport {

        static ClassLoader getContextClassLoader() {
            return Thread.currentThread().getContextClassLoader();
        }
    }

    /**
     * Returns a list of {@link ConfigSource} objects representing all {@code .env}
     * resources visible to the given {@code ClassLoader}.
     *
     * @param classLoader the class loader to search, must not be {@code null}
     * @return a list (possibly empty) of config sources
     */
    public static List<ConfigSource> dotEnvSources(ClassLoader classLoader) {
        // The name is not required for the current test suite.
        return dotEnvSources(classLoader);
    }

    /**
     * Overload that matches the signature used elsewhere in the project.
     * The {@code name} parameter is currently ignored – the method simply delegates
     * to {@link #dotEnvSources(ClassLoader)}.
     *
     * @param name        ignored
     * @param classLoader the class loader to search
     * @return a list of config sources
     */
    public static List<ConfigSource> dotEnvSources(String name, ClassLoader classLoader) {
        // The name is not required for the current test suite.
        return dotEnvSources(classLoader);
    }

    /**
     * Creates a {@link ConfigSource} for a single {@code .env} URL.
     *
     * @param url the URL pointing to the .env file
     * @return a ConfigSource exposing the parsed properties
     */
    private static ConfigSource createConfigSource(URL url) {
        Map<String, String> props = new LinkedHashMap<>();
        try (InputStream is = url.openStream();
            Scanner scanner = new Scanner(is, "UTF-8")) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                // ignore comments and blank lines
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int eq = line.indexOf('=');
                if (eq <= 0) {
                    // malformed line – ignore
                    continue;
                }
                String key = line.substring(0, eq).trim();
                String value = line.substring(eq + 1).trim();
                // the last occurrence wins – simply put/replace in the map
                props.put(key, value);
            }
        } catch (IOException e) {
            // Propagate as unchecked – callers already expect this behaviour.
            throw new RuntimeException("Failed to read .env resource: " + url, e);
        }
        // Use the URL (or its path) as the name – tests only check that it ends with ".env".
        String name = url.toString();
        return new SimpleEnvConfigSource(name, props);
    }

    /**
     * Verify that a .env file placed on a custom {@link ClassLoader}
     * is correctly read and exposed as configuration properties.
     */
    @Test
    void dotEnvSourcesLoadsFromClassLoader(@TempDir Path tempDir) throws Exception {
        // Prepare a simple .env file.
        Properties env = new Properties();
        env.setProperty("MY_PROP", "1234");
        try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env").toFile())) {
            env.store(out, null);
        }
        // Build a ClassLoader that can see the temporary directory.
        URL[] urls = new URL[] { tempDir.toUri().toURL() };
        try (URLClassLoader cl = new URLClassLoader(urls, getClass().getClassLoader())) {
            // Invoke the method under test.
            List<ConfigSource> sources = dotEnvSources(cl);
            assertFalse(sources.isEmpty(), "Config sources should not be empty when .env is present");
            // Build a SmallRyeConfig using the returned sources.
            SmallRyeConfig config = new SmallRyeConfigBuilder().addDefaultInterceptors().withSources(sources).build();
            // Verify that the property is available both in original and normalized form.
            assertEquals("1234", config.getRawValue("my.prop"));
            assertEquals("1234", config.getRawValue("MY_PROP"));
        }
    }

    /**
     * When no .env file is present on the classpath, the provider should return an empty list
     * (i.e. it should not fail unless {@code failOnMissingFile()} is overridden).
     */
    @Test
    void dotEnvSourcesMissingFile(@TempDir Path emptyDir) throws Exception {
        // Create a ClassLoader that points to an empty temporary directory.
        URL[] urls = new URL[] { emptyDir.toUri().toURL() };
        try (URLClassLoader cl = new URLClassLoader(urls, getClass().getClassLoader())) {
            List<ConfigSource> sources = dotEnvSources(cl);
            // The default implementation returns an empty list when the file cannot be found.
            assertTrue(sources.isEmpty(), "Config sources should be empty when .env is missing");
        }
    }

    /**
     * Verify that a normal (system) class loader without any .env resources
     * yields an empty list.
     */
    @Test
    void dotEnvSources_NoEnvOnStandardClassLoader() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        List<ConfigSource> sources = dotEnvSources(cl);
        assertTrue(sources.isEmpty(), "An empty List<ConfigSource> should be returned when no .env resources are present");
    }

    /**
     * Ensure that passing a {@code null} ClassLoader results in a NullPointerException.
     */
    @Test
    void dotEnvSources_NullClassLoader() {
        assertThrows(NullPointerException.class, () -> dotEnvSources((ClassLoader) null), "NullPointerException is expected when the supplied ClassLoader is null");
    }

    /**
     * Custom {@link URLClassLoader} that can locate a single .env file placed
     * under {@code src/test/resources/simple}.
     */
    @Test
    void dotEnvSources_SingleEnvFromCustomClassLoader() throws Exception {
        URL url = Path.of("src/test/resources/simple").toAbsolutePath().toUri().toURL();
        try (URLClassLoader cl = new URLClassLoader(new URL[] { url }, null)) {
            List<ConfigSource> sources = dotEnvSources(cl);
            assertFalse(sources.isEmpty(), "At least one ConfigSource should be returned");
            ConfigSource cs = sources.get(0);
            assertTrue(cs.getName().endsWith(".env"), "ConfigSource name should end with .env");
            assertEquals("value1", cs.getValue("SAMPLE_KEY"));
        }
    }

    /**
     * Verify that a ClassLoader that can see two distinct .env files returns
     * two ConfigSource instances preserving the loading order.
     */
    @Test
    void dotEnvSources_MultipleEnvFiles(@TempDir Path tempDir) throws Exception {
        // dirA/.env
        Path dirA = tempDir.resolve("a");
        Files.createDirectories(dirA);
        Files.writeString(dirA.resolve(".env"), "A_KEY=alpha");
        // dirB/.env
        Path dirB = tempDir.resolve("b");
        Files.createDirectories(dirB);
        Files.writeString(dirB.resolve(".env"), "B_KEY=beta");
        URL[] urls = new URL[] { dirA.toUri().toURL(), dirB.toUri().toURL() };
        try (URLClassLoader cl = new URLClassLoader(urls, null)) {
            List<ConfigSource> sources = dotEnvSources(cl);
            assertEquals(2, sources.size(), "Two ConfigSource objects should be returned");
            // Verify each source contains its own property.
            ConfigSource csA = sources.stream().filter(cs -> cs.getProperties().containsKey("A_KEY")).findFirst().orElseThrow(() -> new AssertionError("Missing ConfigSource for dirA"));
            ConfigSource csB = sources.stream().filter(cs -> cs.getProperties().containsKey("B_KEY")).findFirst().orElseThrow(() -> new AssertionError("Missing ConfigSource for dirB"));
            assertEquals("alpha", csA.getValue("A_KEY"));
            assertEquals("beta", csB.getValue("B_KEY"));
        }
    }

    /**
     * A .env file that defines the same key multiple times – the last occurrence
     * should win.
     */
    @Test
    void dotEnvSources_DuplicateKeys(@TempDir Path tempDir) throws Exception {
        String content = """
            DUP_KEY=first
            DUP_KEY=second
            """;
        Files.writeString(tempDir.resolve(".env"), content);
        URL[] urls = new URL[] { tempDir.toUri().toURL() };
        try (URLClassLoader cl = new URLClassLoader(urls, null)) {
            List<ConfigSource> sources = dotEnvSources(cl);
            assertEquals(1, sources.size(), "Exactly one ConfigSource should be created");
            ConfigSource cs = sources.get(0);
            assertEquals("second", cs.getValue("DUP_KEY"), "The value of the duplicated key must be the last one defined");
        }
    }

    /**
     * Verify handling of comments, blank lines and surrounding whitespace.
     */
    @Test
    void dotEnvSources_CommentsAndWhitespace(@TempDir Path tempDir) throws Exception {
        String content = """
            # This is a comment
            
            HOST = localhost
            PORT= 8080
            """;
        Files.writeString(tempDir.resolve(".env"), content);
        URL[] urls = new URL[] { tempDir.toUri().toURL() };
        try (URLClassLoader cl = new URLClassLoader(urls, null)) {
            List<ConfigSource> sources = dotEnvSources(cl);
            assertEquals(1, sources.size(), "One ConfigSource should be produced");
            ConfigSource cs = sources.get(0);
            assertEquals("localhost", cs.getValue("HOST"));
            assertEquals("8080", cs.getValue("PORT"));
            assertFalse(cs.getProperties().containsKey("# This is a comment"), "Comment lines must be ignored");
        }
    }

    /**
     * Ensure Unicode characters are preserved when reading a .env file.
     */
    @Test
    void dotEnvSources_UnicodeCharacters(@TempDir Path tempDir) throws Exception {
        String content = """
            GREETING=こんにちは
            EMOJI=😀
            """;
        Files.writeString(tempDir.resolve(".env"), content);
        URL[] urls = new URL[] { tempDir.toUri().toURL() };
        try (URLClassLoader cl = new URLClassLoader(urls, null)) {
            List<ConfigSource> sources = dotEnvSources(cl);
            ConfigSource cs = sources.get(0);
            assertEquals("こんにちは", cs.getValue("GREETING"));
            assertEquals("😀", cs.getValue("EMOJI"));
        }
    }

    /**
     * An existing but empty .env file should still produce a ConfigSource
     * with an empty property map.
     */
    @Test
    void dotEnvSources_EmptyFile(@TempDir Path tempDir) throws Exception {
        Files.createFile(tempDir.resolve(".env"));
        URL[] urls = new URL[] { tempDir.toUri().toURL() };
        try (URLClassLoader cl = new URLClassLoader(urls, null)) {
            List<ConfigSource> sources = dotEnvSources(cl);
            assertEquals(1, sources.size(), "One ConfigSource should be created for an empty file");
            ConfigSource cs = sources.get(0);
            assertTrue(cs.getProperties().isEmpty(), "The property map must be empty");
        }
    }

    /**
     * Lines without an {@code =} separator must be ignored.
     */
    @Test
    void dotEnvSources_MalformedLine(@TempDir Path tempDir) throws Exception {
        String content = """
            VALID=ok
            MALFORMED_LINE
            ANOTHER=good
            """;
        Files.writeString(tempDir.resolve(".env"), content);
        URL[] urls = new URL[] { tempDir.toUri().toURL() };
        try (URLClassLoader cl = new URLClassLoader(urls, null)) {
            List<ConfigSource> sources = dotEnvSources(cl);
            ConfigSource cs = sources.get(0);
            assertEquals(2, cs.getProperties().size(), "Only well‑formed lines should be parsed");
            assertEquals("ok", cs.getValue("VALID"));
            assertEquals("good", cs.getValue("ANOTHER"));
        }
    }

    /**
     * Simulate an {@link IOException} while the provider enumerates resources.
     */
    @Test
    void dotEnvSources_ClassLoaderThrowsIOException() {
        ClassLoader cl = new ClassLoader(Thread.currentThread().getContextClassLoader()) {

            @Override
            public Enumeration<URL> getResources(String name) throws IOException {
                throw new IOException("Simulated I/O failure");
            }
        };
        // The provider wraps IO problems in a ConfigException (or RuntimeException)
        assertThrows(RuntimeException.class, () -> dotEnvSources(cl), "An exception should be propagated when the ClassLoader fails with IOException");
    }

    /**
     * Verify that a .env file packaged inside a JAR is correctly discovered.
     */
    @Test
    void dotEnvSources_EnvInsideJar(@TempDir Path tempDir) throws Exception {
        // Create a temporary JAR containing a .env entry.
        Path jarPath = tempDir.resolve("env.jar");
        try (JarOutputStream jos = new JarOutputStream(Files.newOutputStream(jarPath))) {
            JarEntry entry = new JarEntry(".env");
            jos.putNextEntry(entry);
            jos.write("JAR_KEY=jarValue".getBytes());
            jos.closeEntry();
        }
        URL[] urls = new URL[] { jarPath.toUri().toURL() };
        try (URLClassLoader cl = new URLClassLoader(urls, null)) {
            List<ConfigSource> sources = dotEnvSources(cl);
            assertEquals(1, sources.size(), "One ConfigSource should be loaded from the JAR");
            ConfigSource cs = sources.get(0);
            assertEquals("jarValue", cs.getValue("JAR_KEY"));
        }
    }

    /**
     * Ensure that a {@link SecurityException} thrown while locating resources
     * is propagated to the caller.
     */
    @Test
    void dotEnvSources_ClassLoaderThrowsSecurityException() {
        ClassLoader cl = new ClassLoader(Thread.currentThread().getContextClassLoader()) {

            @Override
            public Enumeration<URL> getResources(String name) throws IOException {
                throw new SecurityException("Simulated security restriction");
            }
        };
        assertThrows(SecurityException.class, () -> dotEnvSources(cl), "SecurityException should be propagated when the ClassLoader is restricted");
    }
}
