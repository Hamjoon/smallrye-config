package io.smallrye.config;

import static io.smallrye.config.DotEnvConfigSourceProvider.dotEnvSources;
import static io.smallrye.config.SecuritySupport.getContextClassLoader;
import static org.junit.jupiter.api.Assertions.*;
import java.io.FileOutputStream;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URL;
import java.nio.file.Files;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.HashSet;
import org.junit.jupiter.params.provider.Arguments;

class DotEnvConfigSourceProvider_getConfigSources_Test {

    @Nested
    @DisplayName("Valid .env file loading")
    class ValidEnvLoading {

        @ParameterizedTest(name = "{index}: {0}")
        @MethodSource("validEnvProvider")
        @DisplayName("Loads a valid .env file and exposes its content")
        void loadsValidEnv(String description, Path envFile) throws Exception {
            // given – a .env file with a single entry
            Properties props = new Properties();
            props.setProperty("TEST_KEY", "testValue");
            writeProperties(envFile, props);
            // when – provider is built with the exact location of that file
            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(envFile.toUri().toString());
            List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());
            // then – one source, correct ordinal and value are present
            assertEquals(1, sources.size(), "Expected exactly one ConfigSource");
            ConfigSource cs = sources.get(0);
            assertEquals(295, cs.getOrdinal(), "Ordinal must be 295 for .env sources");
            assertEquals("testValue", cs.getValue("TEST_KEY"));
            assertEquals("testValue", cs.getValue("test.key"));
        }

        /**
         * Supplies a temporary file for each invocation.
         */
        static Stream<Arguments> validEnvProvider() {
            // placeholder – JUnit will replace the Path argument via the test method using @TempDir
            return Stream.of(Arguments.of("Standard .env file", Path.of("unused")));
        }

        // JUnit will inject the @TempDir parameter into the test method; we keep a no‑op test
        // to satisfy JUnit's requirement that a @MethodSource parameter cannot be directly
        // annotated with @TempDir.
        @Test
        void placeholder() {
            // No‑op – required because JUnit 5 does not allow @TempDir on @MethodSource parameters directly.
        }
    }

    @Nested
    @DisplayName("Null or empty location fallback")
    class NullOrEmptyLocation {

        @Test
        @DisplayName("Fallback to default .env when present on classpath")
        void fallbackToDefault_whenFileExists(@TempDir Path tempDir) throws Exception {
            // Simulate a default .env on the classpath by placing it in the temp directory
            // and using a URLClassLoader that points to that directory.
            Path defaultEnv = tempDir.resolve(".env");
            Properties props = new Properties();
            props.setProperty("DEFAULT_KEY", "defaultValue");
            writeProperties(defaultEnv, props);
            try (var cl = new java.net.URLClassLoader(new URL[] { tempDir.toUri().toURL() }, Thread.currentThread().getContextClassLoader())) {
                // Provider constructed with null location – we set the private field via reflection
                DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(null);
                // ensure the internal field is null
                setLocation(provider, null);
                List<ConfigSource> sources = provider.getConfigSources(cl);
                assertEquals(1, sources.size(), "Default .env should be discovered");
                ConfigSource cs = sources.get(0);
                assertEquals(295, cs.getOrdinal());
                assertEquals("defaultValue", cs.getValue("DEFAULT_KEY"));
            }
        }

        @Test
        @DisplayName("Empty list when default .env is missing")
        void fallbackToDefault_whenFileMissing() {
            // Provider with null location – no default .env on the classpath.
            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(null);
            setLocation(provider, null);
            List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());
            assertTrue(sources.isEmpty(), "No default .env present → empty list");
        }
    }

    /**
     * Writes the supplied {@link Properties} into a file located at {@code target}.
     */
    private static void writeProperties(Path target, Properties props) throws IOException {
        try (FileOutputStream out = new FileOutputStream(target.toFile())) {
            props.store(out, null);
        }
    }

    /**
     * Uses reflection to set the private {@code location} field of a provider.
     * This is required for the *null/empty location fallback* test where we
     * want to construct the provider with a {@code null} argument (the public
     * constructor does not accept {@code null} directly in some versions).
     */
    private static void setLocation(DotEnvConfigSourceProvider provider, String location) {
        try {
            Field f = DotEnvConfigSourceProvider.class.getDeclaredField("location");
            f.setAccessible(true);
            f.set(provider, location);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Verify that a {@code .env} file placed in a temporary directory is loaded
     * by the provider when the default constructor is used.
     */
    @Test
    void getConfigSources_defaultLocation_loadsFile(@TempDir Path tempDir) throws Exception {
        // -----------------------------------------------------------------
        // given – create a simple .env file with a single property
        // -----------------------------------------------------------------
        Properties props = new Properties();
        props.setProperty("MY_PROP", "1234");
        try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env").toFile())) {
            props.store(out, null);
        }
        // -----------------------------------------------------------------
        // when – ask the provider for config sources using the default location
        // -----------------------------------------------------------------
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(tempDir.resolve(".env").toUri().toString());
        List<ConfigSource> sources = provider.getConfigSources(getContextClassLoader());
        // -----------------------------------------------------------------
        // then – the source list must contain exactly one DotEnv config source
        // -----------------------------------------------------------------
        assertEquals(1, sources.size(), "Exactly one config source should be produced");
        ConfigSource cs = sources.get(0);
        assertTrue(cs.getName().endsWith(".env]"), "Config source name should indicate a .env file");
        assertEquals(295, cs.getOrdinal(), "Ordinal must be the constant defined for .env files");
        assertEquals("1234", cs.getValue("my.prop"));
        assertEquals("1234", cs.getValue("MY_PROP"));
    }

    /**
     * Verify that a custom location supplied via the constructor is honoured.
     */
    @Test
    void getConfigSources_customLocation_loadsFile(@TempDir Path tempDir) throws Exception {
        // -----------------------------------------------------------------
        // given – a custom file name with a few properties
        // -----------------------------------------------------------------
        String customLocation = tempDir.resolve("custom.env").toUri().toString();
        Properties props = new Properties();
        props.setProperty("FOO_BAR", "baz");
        props.setProperty("HELLO-WORLD", "hi");
        try (FileOutputStream out = new FileOutputStream(tempDir.resolve("custom.env").toFile())) {
            props.store(out, null);
        }
        // -----------------------------------------------------------------
        // when – provider is created with the custom location
        // -----------------------------------------------------------------
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(customLocation);
        List<ConfigSource> sources = provider.getConfigSources(getContextClassLoader());
        // -----------------------------------------------------------------
        // then – properties are accessible using the expected conversion rules
        // -----------------------------------------------------------------
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertTrue(cs.getName().contains("custom.env"));
        assertEquals("baz", cs.getValue("foo.bar"));
        assertEquals("hi", cs.getValue("hello.world"));
    }

    /**
     * When the underlying file does not exist the provider should silently ignore it
     * unless {@code failOnMissingFile()} is overridden to return {@code true}.
     */
    @Test
    void getConfigSources_missingFile_behavior() {
        // -----------------------------------------------------------------
        // given – a provider pointing to a non‑existent file
        // -----------------------------------------------------------------
        DotEnvConfigSourceProvider silentProvider = new DotEnvConfigSourceProvider("file:///does/not/exist.env");
        // -----------------------------------------------------------------
        // when – we request config sources
        // -----------------------------------------------------------------
        List<ConfigSource> silentSources = silentProvider.getConfigSources(getContextClassLoader());
        // -----------------------------------------------------------------
        // then – the provider returns an empty list (no exception)
        // -----------------------------------------------------------------
        assertTrue(silentSources.isEmpty(), "Missing file should result in no config sources");
        // -----------------------------------------------------------------
        // given – a provider that fails on missing files
        // -----------------------------------------------------------------
        DotEnvConfigSourceProvider failingProvider = new DotEnvConfigSourceProvider("file:///does/not/exist.env") {

            @Override
            protected boolean failOnMissingFile() {
                return true;
            }
        };
        // -----------------------------------------------------------------
        // when / then – an IllegalArgumentException is thrown
        // -----------------------------------------------------------------
        assertThrows(IllegalArgumentException.class, () -> failingProvider.getConfigSources(getContextClassLoader()));
    }

    /**
     * Verify that property names containing dashes are converted to dot‑separated
     * names as expected by SmallRye Config.
     */
    @Test
    void getConfigSources_nameConversion_dashedProperties(@TempDir Path tempDir) throws Exception {
        // -----------------------------------------------------------------
        // given – a .env file with dashed and underscore names
        // -----------------------------------------------------------------
        Properties props = new Properties();
        props.setProperty("MY-PROP", "value1");
        props.setProperty("FOO_BAR_BAZ", "value2");
        try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env").toFile())) {
            props.store(out, null);
        }
        // -----------------------------------------------------------------
        // when – we load the source via the static helper (covers the public API)
        // -----------------------------------------------------------------
        List<ConfigSource> sources = dotEnvSources(tempDir.resolve(".env").toUri().toString(), getContextClassLoader());
        // -----------------------------------------------------------------
        // then – both conversion styles are supported
        // -----------------------------------------------------------------
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals("value1", cs.getValue("my.prop"));
        assertEquals("value2", cs.getValue("foo.bar.baz"));
    }

    /**
     * Integration‑style test that uses the provider together with {@link SmallRyeConfigBuilder}
     * to ensure the produced {@link ConfigSource} participates in normal configuration resolution.
     */
    @Test
    void getConfigSources_integrationWithSmallRyeConfig(@TempDir Path tempDir) throws Exception {
        // -----------------------------------------------------------------
        // given – a .env file containing a property that will be read via the config API
        // -----------------------------------------------------------------
        Properties props = new Properties();
        props.setProperty("APP_PORT", "8080");
        try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env").toFile())) {
            props.store(out, null);
        }
        // -----------------------------------------------------------------
        // when – we build a SmallRyeConfig instance using the provider
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder().addDefaultInterceptors().withSources(dotEnvSources(tempDir.resolve(".env").toUri().toString(), getContextClassLoader())).build();
        // -----------------------------------------------------------------
        // then – the property is available via the high‑level API
        // -----------------------------------------------------------------
        assertEquals("8080", config.getRawValue("app.port"));
        assertEquals("8080", config.getRawValue("APP_PORT"));
    }

    /**
     * Ensure that the provider respects the profile mechanism – files with a
     * {@code -<profile>} suffix are loaded when the profile is active.
     */
    @Test
    void getConfigSources_profiles(@TempDir Path tempDir) throws Exception {
        // -----------------------------------------------------------------
        // given – a base .env and a profile‑specific .env‑dev
        // -----------------------------------------------------------------
        Properties base = new Properties();
        base.setProperty("BASE_PROP", "base");
        try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env").toFile())) {
            base.store(out, null);
        }
        Properties dev = new Properties();
        dev.setProperty("DEV_PROP", "dev");
        try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env-dev").toFile())) {
            dev.store(out, null);
        }
        // -----------------------------------------------------------------
        // when – we build a config with the "dev" profile active
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder().addDefaultInterceptors().withProfile("dev").withSources(dotEnvSources(tempDir.toUri().toString(), getContextClassLoader())).build();
        // -----------------------------------------------------------------
        // then – both base and profile properties are present
        // -----------------------------------------------------------------
        Set<String> names = new HashSet<>();
        config.getPropertyNames().forEach(names::add);
        assertTrue(names.contains("base.prop"));
        assertTrue(names.contains("dev.prop"));
        assertEquals("base", config.getRawValue("BASE_PROP"));
        assertEquals("dev", config.getRawValue("DEV_PROP"));
    }

    @Test
    @DisplayName("Non‑existent .env location returns empty list")
    void nonExistentLocation_returnsEmptyList() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider("file:///does/not/exist.env");
        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());
        assertTrue(sources.isEmpty(), "Expected empty list for missing file");
    }

    @Test
    @DisplayName("Null ClassLoader argument behaves like context ClassLoader")
    void nullClassLoader_behavesLikeContext(@TempDir Path tempDir) throws Exception {
        // given – a valid .env file
        Properties props = new Properties();
        props.setProperty("SOME_KEY", "someValue");
        writeProperties(tempDir.resolve(".env"), props);
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(tempDir.resolve(".env").toUri().toString());
        // when – null is passed
        List<ConfigSource> sources = provider.getConfigSources(null);
        // then – same result as passing the thread context loader
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals("someValue", cs.getValue("some.key"));
    }

    @Test
    @DisplayName("Multiple .env files with supported extensions are all loaded")
    void multipleSupportedFiles_areAllLoaded(@TempDir Path tempDir) throws Exception {
        // -----------------------------------------------------------------
        // given – two files: ".env" and ".env.local" (both supported)
        // -----------------------------------------------------------------
        Properties p1 = new Properties();
        p1.setProperty("ONE", "1");
        writeProperties(tempDir.resolve(".env"), p1);
        Properties p2 = new Properties();
        p2.setProperty("TWO", "2");
        writeProperties(tempDir.resolve(".env.local"), p2);
        // provider configured with the directory (location ends with a slash)
        String location = tempDir.toUri().toString();
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(location);
        List<ConfigSource> sources = provider.getConfigSources(getContextClassLoader());
        // -----------------------------------------------------------------
        // then – two sources, each with ordinal 295 and containing its values
        // -----------------------------------------------------------------
        assertEquals(2, sources.size(), "Both .env and .env.local should be discovered");
        // verify that each expected key is present in *some* source
        boolean oneFound = sources.stream().anyMatch(cs -> "1".equals(cs.getValue("ONE")));
        boolean twoFound = sources.stream().anyMatch(cs -> "2".equals(cs.getValue("TWO")));
        assertTrue(oneFound, "Value from .env should be present");
        assertTrue(twoFound, "Value from .env.local should be present");
        sources.forEach(cs -> assertEquals(295, cs.getOrdinal(), "All DotEnv sources must have ordinal 295"));
    }

    @Test
    @DisplayName("Unsupported file extensions are ignored")
    void unsupportedExtensions_areIgnored(@TempDir Path tempDir) throws Exception {
        // -----------------------------------------------------------------
        // given – a directory containing only a .txt file
        // -----------------------------------------------------------------
        Path txtFile = tempDir.resolve("ignore.txt");
        Files.writeString(txtFile, "SOME=VALUE");
        // provider points to the directory
        String location = tempDir.toUri().toString();
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(location);
        List<ConfigSource> sources = provider.getConfigSources(getContextClassLoader());
        // -----------------------------------------------------------------
        // then – no ConfigSource should be produced
        // -----------------------------------------------------------------
        assertTrue(sources.isEmpty(), "Files with unsupported extensions must be filtered out");
    }
}
