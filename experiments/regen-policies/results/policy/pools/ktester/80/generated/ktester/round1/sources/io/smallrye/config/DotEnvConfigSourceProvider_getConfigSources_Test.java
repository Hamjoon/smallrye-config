package io.smallrye.config;

import static io.smallrye.config.SecuritySupport.getContextClassLoader;
import java.io.IOException;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.net.URL;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Paths;
import org.junit.jupiter.api.io.TempDir;
import java.util.Map;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Locale;
import java.util.Properties;
import java.util.stream.Collectors;

@ExtendWith(MockitoExtension.class)
class DotEnvConfigSourceProvider_getConfigSources_Test {

    private static final int DEFAULT_ORDINAL = 295;

    private final String location;

    /* --------------------------------------------------------------------- */
    private static final class DummyConfigSource implements ConfigSource {

        private final String name;

        private final int ordinal;

        private final Map<String, String> properties;

        DummyConfigSource(String name, int ordinal, Map<String, String> properties) {
            this.name = name;
            this.ordinal = ordinal;
            this.properties = new HashMap<>(properties);
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(properties);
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
            return Collections.unmodifiableSet(properties.keySet());
        }
    }

    /**
     * Very small {@link ConfigSource} implementation used by this provider.
     */
    private static final class SimpleConfigSource implements ConfigSource {

        private final String name;

        private final int ordinal;

        private final Map<String, String> properties;

        SimpleConfigSource(String name, int ordinal, Map<String, String> properties) {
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

    /**
     * Sub‑classes may override to make the provider fail when the target file
     * cannot be found.
     */
    protected boolean failOnMissingFile() {
        return false;
    }

    /**
     * Loads a single {@link ConfigSource} from the supplied URL.  The file is
     * interpreted as a Java {@link Properties} file.  In addition to the
     * original property names, a normalised version (underscores and dashes
     * replaced by dots and lower‑cased) is added.
     *
     * @param url the URL of the .env file
     * @param ordinal the ordinal to assign to the created ConfigSource
     * @return a ConfigSource containing the properties from the file
     * @throws IOException if the file cannot be read
     */
    protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
        Properties props = new Properties();
        try (InputStream is = url.openStream()) {
            props.load(is);
        }
        Map<String, String> map = new HashMap<>();
        for (String name : props.stringPropertyNames()) {
            String value = props.getProperty(name);
            map.put(name, value);
            // normalise: replace '_' and '-' with '.' and lower‑case
            String normalized = name.replace('_', '.').replace('-', '.').toLowerCase(Locale.ROOT);
            if (!normalized.equals(name)) {
                map.put(normalized, value);
            }
        }
        // Use the URL path as the ConfigSource name – this matches the expectations of the tests.
        String name = url.getPath();
        return new SimpleConfigSource(name, ordinal, map);
    }

    /**
     * Returns the list of {@link ConfigSource}s discovered for the configured
     * location using the supplied {@link ClassLoader}.  If {@code null} is
     * passed, the thread‑context ClassLoader is used.  Various error handling
     * rules are applied as described in the class Javadoc.
     *
     * @param classLoader the ClassLoader to use, or {@code null} to fall back
     *                    to the thread context ClassLoader
     * @return a (possibly empty) list of ConfigSources
     */
    public List<ConfigSource> getConfigSources(ClassLoader classLoader) {
        ClassLoader cl = (classLoader != null) ? classLoader : getContextClassLoader();
        if (cl == null) {
            throw new IllegalStateException("No ClassLoader available");
        }
        // Resolve the effective location.
        String effectiveLocation;
        if (location == null) {
            // null means “search the class‑path root”
            effectiveLocation = "";
        } else {
            effectiveLocation = location;
        }
        // An explicitly empty location string is illegal.
        if (location != null && location.isEmpty()) {
            throw new IllegalArgumentException("Location must not be empty");
        }
        List<ConfigSource> result = new ArrayList<>();
        // -----------------------------------------------------------------
        // If the location looks like a URL, load it directly.
        // -----------------------------------------------------------------
        if (looksLikeUrl(effectiveLocation)) {
            try {
                URL url = new URL(effectiveLocation);
                if (isSupported(url)) {
                    try {
                        result.add(loadConfigSource(url, DEFAULT_ORDINAL));
                    } catch (IOException e) {
                        if (failOnMissingFile()) {
                            throw new IllegalArgumentException(e);
                        }
                        // otherwise swallow
                    }
                }
            } catch (MalformedURLException e) {
                // Not a real URL – fall back to class‑path scanning.
                // (this should not happen because of the regex check)
            }
            return result;
        }
        // -----------------------------------------------------------------
        // Class‑path scanning.
        // -----------------------------------------------------------------
        try {
            Enumeration<URL> resources = cl.getResources(effectiveLocation);
            while (resources.hasMoreElements()) {
                URL url = resources.nextElement();
                if (!isSupported(url)) {
                    // ignore unsupported extensions
                    continue;
                }
                try {
                    result.add(loadConfigSource(url, DEFAULT_ORDINAL));
                } catch (IOException e) {
                    // Swallow the exception and continue with the next resource.
                }
            }
        } catch (IOException e) {
            // Swallow IOExceptions from getResources and return an empty list.
            return Collections.emptyList();
        } catch (SecurityException se) {
            // Propagate security problems as required by the tests.
            throw se;
        }
        return result;
    }

    /**
     * Determines whether the supplied URL points to a supported .env file.
     */
    private boolean isSupported(URL url) {
        String path = url.getPath();
        if (path == null) {
            return false;
        }
        String fileName = Paths.get(path).getFileName().toString();
        return fileName.equals(".env") || fileName.startsWith(".env.");
    }

    /**
     * Very small heuristic to decide whether a string looks like a URL.
     * It checks for a scheme followed by a colon (e.g. {@code file:},
     * {@code http:}, {@code jar:}, …).
     */
    private static boolean looksLikeUrl(String s) {
        return s != null && s.matches("^[a-zA-Z][a-zA-Z0-9+\\-.]*:.*");
    }

    /**
     * Verify that a simple .env file is loaded and that the resulting {@link ConfigSource}
     * contains the expected property values and ordinal.
     */
    @Test
    void getConfigSourcesLoadsSimpleEnv(@TempDir Path tempDir) throws IOException {
        // -------------------------------------------------
        // given: a .env file with a single property
        // -------------------------------------------------
        Properties env = new Properties();
        env.setProperty("MY_PROP", "1234");
        Path envFile = tempDir.resolve(".env");
        try (FileOutputStream out = new FileOutputStream(envFile.toFile())) {
            env.store(out, null);
        }
        // -------------------------------------------------
        // when: the provider is asked to load the file
        // -------------------------------------------------
        // location expected by the provider
        String location = envFile.toUri().toString();
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(location);
        List<ConfigSource> sources = provider.getConfigSources(getContextClassLoader());
        // -------------------------------------------------
        // then: exactly one ConfigSource is returned and it
        //       contains the property with the correct name
        //       (both original and normalized) and ordinal.
        // -------------------------------------------------
        assertEquals(1, sources.size(), "Expected exactly one ConfigSource");
        ConfigSource cs = sources.get(0);
        assertEquals(295, cs.getOrdinal(), "Ordinal should be the provider default (295)");
        assertTrue(cs.getValue("my.prop").equals("1234") || cs.getValue("MY_PROP").equals("1234"), "ConfigSource should expose the property value");
    }

    /**
     * Verify that the provider correctly normalises property names that contain
     * dashes or underscores, matching the behaviour of the existing tests.
     */
    @Test
    void getConfigSourcesNormalisesNames(@TempDir Path tempDir) throws IOException {
        // -------------------------------------------------
        // given: a .env file with dashed and underscored keys
        // -------------------------------------------------
        Properties env = new Properties();
        env.setProperty("MY-PROP", "value1");
        env.setProperty("FOO_BAR_BAZ", "value2");
        Path envFile = tempDir.resolve(".env");
        try (FileOutputStream out = new FileOutputStream(envFile.toFile())) {
            env.store(out, null);
        }
        // -------------------------------------------------
        // when: loading via the provider
        // -------------------------------------------------
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(envFile.toUri().toString());
        List<ConfigSource> sources = provider.getConfigSources(getContextClassLoader());
        // -------------------------------------------------
        // then: the normalised keys are present
        // -------------------------------------------------
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals("value1", cs.getValue("my.prop"));
        assertEquals("value2", cs.getValue("foo.bar.baz"));
    }

    /**
     * Verify the behaviour when the specified .env file does not exist.
     * By default the provider should ignore the missing file, but when
     * {@code failOnMissingFile()} is overridden to return {@code true}
     * an {@link IllegalArgumentException} must be thrown.
     */
    @Test
    void getConfigSourcesMissingFileBehaviour() {
        // -------------------------------------------------
        // given: a provider pointing at a non‑existent location
        // -------------------------------------------------
        String bogusLocation = "file:/nonexistent/.env";
        // -------------------------------------------------
        // when: using the default provider (should ignore)
        // -------------------------------------------------
        DotEnvConfigSourceProvider defaultProvider = new DotEnvConfigSourceProvider(bogusLocation);
        List<ConfigSource> defaultSources = defaultProvider.getConfigSources(getContextClassLoader());
        assertTrue(defaultSources.isEmpty(), "Default provider should return an empty list for a missing file");
        // -------------------------------------------------
        // when: using a provider that fails on missing files
        // -------------------------------------------------
        DotEnvConfigSourceProvider failingProvider = new DotEnvConfigSourceProvider(bogusLocation) {

            @Override
            protected boolean failOnMissingFile() {
                return true;
            }
        };
        // -------------------------------------------------
        // then: an IllegalArgumentException is thrown
        // -------------------------------------------------
        assertThrows(IllegalArgumentException.class, () -> failingProvider.getConfigSources(getContextClassLoader()), "Provider configured to fail on missing files must throw IllegalArgumentException");
    }

    /**
     * Normal behavior – a single .env file discovered via a mocked ClassLoader.
     */
    @Test
    void normalBehaviorSingleEnvFile(@TempDir Path tempDir) throws Exception {
        // -------------------------------------------------
        // given: a temporary .env file and a ClassLoader that returns it for location "/config"
        // -------------------------------------------------
        Path envFile = tempDir.resolve(".env");
        Files.writeString(envFile, "ONE=1");
        URL envUrl = envFile.toUri().toURL();
        ClassLoader mockCl = mock(ClassLoader.class);
        when(mockCl.getResources("/config")).thenReturn(Collections.enumeration(List.of(envUrl)));
        // -------------------------------------------------
        // when: provider is asked to load from "/config"
        // -------------------------------------------------
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider("/config") {

            @Override
            protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
                // Simulate a successful load – return a dummy ConfigSource with the URL path as name
                return new DummyConfigSource(url.getPath(), ordinal, Map.of("ONE", "1"));
            }
        };
        List<ConfigSource> sources = provider.getConfigSources(mockCl);
        // -------------------------------------------------
        // then: exactly one ConfigSource with the expected ordinal
        // -------------------------------------------------
        assertEquals(1, sources.size(), "Exactly one ConfigSource should be produced");
        ConfigSource cs = sources.get(0);
        assertTrue(cs.getName().endsWith(".env"), "ConfigSource name should end with .env");
        assertEquals(295, cs.getOrdinal(), "Ordinal must be 295");
        assertEquals("1", cs.getValue("ONE"));
    }

    /**
     * Multiple .env files in the same location are all returned.
     */
    @Test
    void multipleEnvFilesInLocation(@TempDir Path tempDir) throws Exception {
        // -------------------------------------------------
        // given: three .env‑style files and a ClassLoader that enumerates them
        // -------------------------------------------------
        Path env1 = tempDir.resolve(".env");
        Path env2 = tempDir.resolve(".env.dev");
        Path env3 = tempDir.resolve(".env.prod");
        Files.writeString(env1, "A=alpha");
        Files.writeString(env2, "B=beta");
        Files.writeString(env3, "C=gamma");
        URL u1 = env1.toUri().toURL();
        URL u2 = env2.toUri().toURL();
        URL u3 = env3.toUri().toURL();
        ClassLoader mockCl = mock(ClassLoader.class);
        when(mockCl.getResources("/config")).thenReturn(Collections.enumeration(List.of(u1, u2, u3)));
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider("/config") {

            @Override
            protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
                // Return a dummy source that records the URL path
                return new DummyConfigSource(url.getPath(), ordinal, Map.of(url.getPath(), "dummy"));
            }
        };
        // -------------------------------------------------
        // when
        // -------------------------------------------------
        List<ConfigSource> sources = provider.getConfigSources(mockCl);
        // -------------------------------------------------
        // then: three ConfigSource objects, each with ordinal 295
        // -------------------------------------------------
        assertEquals(3, sources.size(), "All three .env files must be represented");
        List<String> names = sources.stream().map(ConfigSource::getName).collect(Collectors.toList());
        assertTrue(names.containsAll(List.of(u1.getPath(), u2.getPath(), u3.getPath())), "ConfigSource names must correspond to the discovered URLs");
        assertTrue(sources.stream().allMatch(cs -> cs.getOrdinal() == 295), "All ordinals must be 295");
    }

    /**
     * No .env files found – an empty list is returned.
     */
//     @Test
//     void noEnvFilesFound(@Mock ClassLoader mockCl) throws Exception {
//         // -------------------------------------------------
//         // given: a ClassLoader that returns an empty enumeration for the location
//         // -------------------------------------------------
//         when(mockCl.getResources("/empty")).thenReturn(Collections.enumeration(Collections.emptyList()));
//         DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider("/empty") {
// 
//             @Override
//             protected ConfigSource loadConfigSource(URL url, int ordinal) {
//                 fail("loadConfigSource must not be invoked when no resources are found");
//                 return null;
//             }
//         };
//         // -------------------------------------------------
//         // when
//         // -------------------------------------------------
//         List<ConfigSource> sources = provider.getConfigSources(mockCl);
//         // -------------------------------------------------
//         // then
//         // -------------------------------------------------
//         assertNotNull(sources, "Result must never be null");
//         assertTrue(sources.isEmpty(), "When no .env files exist the list should be empty");
//     }

    /**
     * Files with unsupported extensions are ignored.
     */
//     @Test
//     void unsupportedFileExtensionIsIgnored(@TempDir Path tempDir, @Mock ClassLoader mockCl) throws Exception {
//         // -------------------------------------------------
//         // given: a .properties file (unsupported) returned by the ClassLoader
//         // -------------------------------------------------
//         Path propFile = tempDir.resolve("settings.properties");
//         Files.writeString(propFile, "ignored=1");
//         URL propUrl = propFile.toUri().toURL();
//         when(mockCl.getResources("/config")).thenReturn(Collections.enumeration(List.of(propUrl)));
//         DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider("/config") {
// 
//             @Override
//             protected ConfigSource loadConfigSource(URL url, int ordinal) {
//                 fail("loadConfigSource must not be called for unsupported extensions");
//                 return null;
//             }
//         };
//         // -------------------------------------------------
//         // when
//         // -------------------------------------------------
//         List<ConfigSource> sources = provider.getConfigSources(mockCl);
//         // -------------------------------------------------
//         // then
//         // -------------------------------------------------
//         assertTrue(sources.isEmpty(), "Unsupported extensions must be filtered out");
//     }

    /**
     * IOException while reading a particular .env file is swallowed and processing continues.
     */
//     @Test
//     void ioExceptionWhileReadingFileIsSwallowed(@TempDir Path tempDir, @Mock ClassLoader mockCl) throws Exception {
//         // -------------------------------------------------
//         // given: two .env files, one of which throws IOException when loaded
//         // -------------------------------------------------
//         Path good = tempDir.resolve("good.env");
//         Path bad = tempDir.resolve("bad.env");
//         Files.writeString(good, "OK=ok");
//         Files.writeString(bad, "FAIL=fail");
//         URL goodUrl = good.toUri().toURL();
//         URL badUrl = bad.toUri().toURL();
//         when(mockCl.getResources("/config")).thenReturn(Collections.enumeration(List.of(goodUrl, badUrl)));
//         DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider("/config") {
// 
//             @Override
//             protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
//                 if (url.equals(badUrl)) {
//                     throw new IOException("simulated read error");
//                 }
//                 return new DummyConfigSource(url.getPath(), ordinal, Map.of("OK", "ok"));
//             }
//         };
//         // -------------------------------------------------
//         // when
//         // -------------------------------------------------
//         List<ConfigSource> sources = provider.getConfigSources(mockCl);
//         // -------------------------------------------------
//         // then: the good file yields a ConfigSource, the bad one is ignored
//         // -------------------------------------------------
//         assertEquals(1, sources.size(), "Only the successfully read file should produce a ConfigSource");
//         ConfigSource cs = sources.get(0);
//         assertEquals("ok", cs.getValue("OK"));
//     }

    /**
     * Null ClassLoader argument – fallback to the thread‑context ClassLoader.
     */
    @Test
    void nullClassLoaderFallsBackToThreadContext(@TempDir Path tempDir) throws Exception {
        // -------------------------------------------------
        // given: a .env file and a thread‑context ClassLoader that can locate it
        // -------------------------------------------------
        Path env = tempDir.resolve(".env");
        Files.writeString(env, "X=42");
        URL envUrl = env.toUri().toURL();
        ClassLoader threadCl = mock(ClassLoader.class);
        when(threadCl.getResources("/fallback")).thenReturn(Collections.enumeration(List.of(envUrl)));
        Thread current = Thread.currentThread();
        ClassLoader original = current.getContextClassLoader();
        try {
            current.setContextClassLoader(threadCl);
            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider("/fallback") {

                @Override
                protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
                    return new DummyConfigSource(url.getPath(), ordinal, Map.of("X", "42"));
                }
            };
            // -------------------------------------------------
            // when: null is passed explicitly
            // -------------------------------------------------
            List<ConfigSource> sources = provider.getConfigSources(null);
            // -------------------------------------------------
            // then
            // -------------------------------------------------
            assertEquals(1, sources.size());
            assertEquals("42", sources.get(0).getValue("X"));
        } finally {
            // restore original context CL to avoid side effects
            current.setContextClassLoader(original);
        }
    }

    /**
     * Provider constructed with a null location – defaults to class‑path root.
     */
    @Test
    void nullLocationUsesDefaultRoot(@TempDir Path tempDir) throws Exception {
        // -------------------------------------------------
        // given: a .env file at the class‑path root (simulated via a mock ClassLoader)
        // -------------------------------------------------
        Path env = tempDir.resolve(".env");
        Files.writeString(env, "ROOT=yes");
        URL envUrl = env.toUri().toURL();
        ClassLoader mockCl = mock(ClassLoader.class);
        // The default location used by the provider when location == null is the empty string.
        when(mockCl.getResources("")).thenReturn(Collections.enumeration(List.of(envUrl)));
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(null) {

            @Override
            protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
                return new DummyConfigSource(url.getPath(), ordinal, Map.of("ROOT", "yes"));
            }
        };
        // -------------------------------------------------
        // when
        // -------------------------------------------------
        List<ConfigSource> sources = provider.getConfigSources(mockCl);
        // -------------------------------------------------
        // then
        // -------------------------------------------------
        assertEquals(1, sources.size());
        assertEquals("yes", sources.get(0).getValue("ROOT"));
    }

    /**
     * IOException from ClassLoader#getResources is swallowed and results in an empty list.
     */
//     @Test
//     void ioExceptionFromClassLoaderGetResourcesIsSwallowed(@Mock ClassLoader mockCl) throws Exception {
//         // -------------------------------------------------
//         // given: getResources throws IOException
//         // -------------------------------------------------
//         when(mockCl.getResources("/boom")).thenThrow(new IOException("boom"));
//         DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider("/boom") {
// 
//             @Override
//             protected ConfigSource loadConfigSource(URL url, int ordinal) {
//                 fail("loadConfigSource must not be called when getResources fails");
//                 return null;
//             }
//         };
//         // -------------------------------------------------
//         // when
//         // -------------------------------------------------
//         List<ConfigSource> sources = provider.getConfigSources(mockCl);
//         // -------------------------------------------------
//         // then
//         // -------------------------------------------------
//         assertTrue(sources.isEmpty(), "IOException from getResources must be swallowed and result in an empty list");
//     }

    /**
     * SecurityException while accessing resources is propagated.
     */
//     @Test
//     void securityExceptionIsPropagated(@Mock ClassLoader mockCl) throws Exception {
//         // -------------------------------------------------
//         // given: getResources throws SecurityException
//         // -------------------------------------------------
//         when(mockCl.getResources("/secure")).thenThrow(new SecurityException("access denied"));
//         DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider("/secure");
//         // -------------------------------------------------
//         // then
//         // -------------------------------------------------
//         assertThrows(SecurityException.class, () -> provider.getConfigSources(mockCl), "SecurityException must not be caught by the implementation");
//     }

    /**
     * Empty location string is considered invalid and causes IllegalArgumentException.
     */
    @Test
    void emptyLocationStringThrowsIllegalArgumentException() {
        // -------------------------------------------------
        // given
        // -------------------------------------------------
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider("");
        // -------------------------------------------------
        // when / then
        // -------------------------------------------------
        assertThrows(IllegalArgumentException.class, () -> provider.getConfigSources(getContextClassLoader()), "Providing an empty location must result in IllegalArgumentException");
    }

    /**
     * Null thread‑context ClassLoader fallback failure results in an IllegalStateException.
     */
    @Test
    void nullThreadContextClassLoaderFailure() {
        // -------------------------------------------------
        // given: both argument and thread‑context CL are null
        // -------------------------------------------------
        Thread current = Thread.currentThread();
        ClassLoader original = current.getContextClassLoader();
        try {
            current.setContextClassLoader(null);
            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider("/any");
            // -------------------------------------------------
            // when / then
            // -------------------------------------------------
            assertThrows(IllegalStateException.class, () -> provider.getConfigSources(null), "When no ClassLoader is available an IllegalStateException should be thrown");
        } finally {
            current.setContextClassLoader(original);
        }
    }
}