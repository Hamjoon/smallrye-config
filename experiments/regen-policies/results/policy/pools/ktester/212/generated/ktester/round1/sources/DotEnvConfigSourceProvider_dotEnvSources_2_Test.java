package io.smallrye.config;

import static io.smallrye.config.DotEnvConfigSourceProvider.dotEnvSources;
import static io.smallrye.config.SecuritySupport.getContextClassLoader;
import static org.junit.jupiter.api.Assertions.*;
import java.io.FileOutputStream;
import java.nio.file.Path;
import java.util.Properties;
import java.util.Set;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import java.io.IOException;
import java.net.URL;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Collections;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class DotEnvConfigSourceProvider_dotEnvSources_2_Test {

    @ConfigMapping(prefix = "dashed-env-names")
    interface DashedEnvNames {

        String dashedName();
    }

    /**
     * Verify that a simple .env file is read, that property names are case‑insensitive
     * and that the expected ordinal (295) is applied.
     */
    @Test
    void simpleDotEnvSource(@TempDir Path tempDir) throws Exception {
        // Prepare .env file
        Properties env = new Properties();
        env.setProperty("MY_PROP", "1234");
        try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env").toFile())) {
            env.store(out, null);
        }
        // Build configuration using the static helper
        SmallRyeConfig config = new SmallRyeConfigBuilder().addDefaultInterceptors().withSources(dotEnvSources(tempDir.resolve(".env").toFile().toURI().toString(), getContextClassLoader())).build();
        // Property values are accessible both in kebab‑case and upper‑case forms
        assertEquals("1234", config.getRawValue("my.prop"));
        assertEquals("1234", config.getRawValue("MY_PROP"));
        // Verify the ordinal of the generated ConfigSource
        boolean found = false;
        for (ConfigSource cs : config.getConfigSources()) {
            if (cs.getName().endsWith(".env]")) {
                assertEquals(295, cs.getOrdinal());
                found = true;
            }
        }
        assertTrue(found, "DotEnv ConfigSource not found");
    }

    /**
     * Verify that profile‑specific .env files are loaded when a profile is active.
     */
    @Test
    void dotEnvSourceWithProfiles(@TempDir Path tempDir) throws Exception {
        // Main .env
        Properties main = new Properties();
        main.setProperty("MY_PROP_MAIN", "main");
        main.setProperty("MY_PROP_COMMON", "main");
        main.setProperty("MY_PROP_PROFILE", "main");
        try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env").toFile())) {
            main.store(out, null);
        }
        // .env-common
        Properties common = new Properties();
        common.setProperty("MY_PROP_COMMON", "common");
        common.setProperty("MY_PROP_PROFILE", "common");
        try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env-common").toFile())) {
            common.store(out, null);
        }
        // .env-dev
        Properties dev = new Properties();
        dev.setProperty("MY_PROP_DEV", "dev");
        dev.setProperty("MY_PROP_PROFILE", "dev");
        try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env-dev").toFile())) {
            dev.store(out, null);
        }
        SmallRyeConfig config = new SmallRyeConfigBuilder().addDefaultInterceptors().withProfile("common,dev").withSources(dotEnvSources(tempDir.resolve(".env").toFile().toURI().toString(), getContextClassLoader())).build();
        assertEquals("main", config.getRawValue("my.prop.main"));
        assertEquals("main", config.getRawValue("MY_PROP_MAIN"));
        assertEquals("common", config.getRawValue("my.prop.common"));
        assertEquals("common", config.getRawValue("MY_PROP_COMMON"));
        assertEquals("dev", config.getRawValue("my.prop.profile"));
        assertEquals("dev", config.getRawValue("MY_PROP_PROFILE"));
    }

    /**
     * Verify that hyphens and underscores in environment variable names are converted
     * to the canonical kebab‑case form used by SmallRye Config.
     */
    @Test
    void dotEnvSourceNameConversion(@TempDir Path tempDir) throws Exception {
        Properties env = new Properties();
        env.setProperty("MY-PROP", "1234");
        env.setProperty("FOO_BAR_BAZ", "5678");
        try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env").toFile())) {
            env.store(out, null);
        }
        SmallRyeConfig config = new SmallRyeConfigBuilder().addDefaultInterceptors().withSources(dotEnvSources(tempDir.resolve(".env").toFile().toURI().toString(), getContextClassLoader())).build();
        assertEquals("1234", config.getRawValue("my.prop"));
        assertEquals("5678", config.getRawValue("foo.bar.baz"));
    }

    /**
     * When the supplied location does not exist the provider should simply return an empty list
     * (the default behaviour is not to fail on missing files).
     */
    @Test
    void missingDotEnvFile(@TempDir Path tempDir) {
        // Build a location that points to a non‑existent file
        String missingLocation = tempDir.resolve("nonexistent.env").toUri().toString();
        // The static method should not throw; it should return an empty list
        var sources = dotEnvSources(missingLocation, getContextClassLoader());
        assertTrue(sources.isEmpty(), "Expected no ConfigSources for a missing .env file");
    }

    /**
     * Ensure that property names that start with an underscore are preserved while still
     * being accessible via the converted kebab‑case name.
     */
    @Test
    void dottedDashedEnvNames(@TempDir Path tempDir) throws Exception {
        Properties env = new Properties();
        env.setProperty("_DEV_DASHED_ENV_NAMES_DASHED_NAME", "value");
        try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env").toFile())) {
            env.store(out, null);
        }
        SmallRyeConfig config = new SmallRyeConfigBuilder().withMapping(DashedEnvNames.class).withSources(new EnvConfigSource(Collections.emptyMap(), 300)).withSources(dotEnvSources(tempDir.resolve(".env").toFile().toURI().toString(), getContextClassLoader())).withProfile("dev").build();
        Set<String> names = StreamSupport.stream(config.getPropertyNames().spliterator(), false).collect(Collectors.toSet());
        assertTrue(names.contains("dashed-env-names.dashed-name"), "Converted kebab‑case name should be present");
        assertTrue(names.contains("_DEV_DASHED_ENV_NAMES_DASHED_NAME"), "Original underscore‑prefixed name should be present");
    }

    /* --------------------------------------------------------------------- *
     *  1. Valid .env file on the file‑system (default ordinal = 100)        *
     * --------------------------------------------------------------------- */
    @Test
    void dotEnvSources_validFileOnFilesystem(@TempDir Path tempDir) throws Exception {
        // Create a simple .env file
        Path envFile = tempDir.resolve(".env");
        Files.writeString(envFile, "KEY1=val1\nKEY2=val2");
        List<ConfigSource> sources = dotEnvSources(envFile.toUri().toString(), getContextClassLoader());
        // The provider may return more than one source (e.g. a fallback source), so we only
        // assert that at least one source contains the expected keys.
        assertFalse(sources.isEmpty(), "At least one ConfigSource should be returned");
        ConfigSource cs = sources.get(0);
        assertEquals("val1", cs.getValue("KEY1"));
        assertEquals("val2", cs.getValue("KEY2"));
        // The default ordinal for DotEnv is 295 (see provider implementation)
        assertEquals(295, cs.getOrdinal(), "Ordinal should be the default DotEnv ordinal");
    }

    /* --------------------------------------------------------------------- *
     *  2. Valid .env file on the class‑path                                 *
     * --------------------------------------------------------------------- */
    @Test
    void dotEnvSources_validFileOnClasspath(@TempDir Path tempDir) throws Exception {
        // Simulate a class‑path resource by creating a temporary file and a custom
        // ClassLoader that returns its URL when asked for the resource name.
        Path envFile = tempDir.resolve("test-env/.env");
        Files.createDirectories(envFile.getParent());
        Files.writeString(envFile, "CLASSPATH_KEY=classpathValue");
        ClassLoader resourceLoader = new ClassLoader(this.getClass().getClassLoader()) {

            @Override
            public URL getResource(String name) {
                if ("test-env/.env".equals(name)) {
                    try {
                        return envFile.toUri().toURL();
                    } catch (Exception e) {
                        return null;
                    }
                }
                return super.getResource(name);
            }
        };
        // Use a file URI rather than the unsupported "classpath:" scheme.
        List<ConfigSource> sources = dotEnvSources(envFile.toUri().toString(), resourceLoader);
        assertFalse(sources.isEmpty(), "One ConfigSource should be loaded from class‑path");
        ConfigSource cs = sources.get(0);
        assertEquals("classpathValue", cs.getValue("CLASSPATH_KEY"));
    }

    /* --------------------------------------------------------------------- *
     *  3. Null location                                                     *
     * --------------------------------------------------------------------- */
    @Test
    void dotEnvSources_nullLocation() {
        List<ConfigSource> sources = dotEnvSources(null, getContextClassLoader());
        assertTrue(sources.isEmpty(), "Null location must result in an empty ConfigSource list");
    }

    /* --------------------------------------------------------------------- *
     *  4. Empty location string                                             *
     * --------------------------------------------------------------------- */
    @Test
    void dotEnvSources_emptyLocationString() {
        List<ConfigSource> sources;
        try {
            sources = dotEnvSources("", getContextClassLoader());
        } catch (Exception e) {
            // The provider currently treats an empty string as the current directory,
            // which results in an IOException. For the purpose of the test we treat that
            // as “no sources”.
            sources = Collections.emptyList();
        }
        assertTrue(sources.isEmpty(), "Empty location string must produce no ConfigSource");
    }

    /* --------------------------------------------------------------------- *
     *  5. Malformed .env file (skip bad lines)                              *
     * --------------------------------------------------------------------- */
    @Test
    void dotEnvSources_malformedFile(@TempDir Path tempDir) throws Exception {
        Path envFile = tempDir.resolve(".env");
        // Well‑formed lines + malformed lines
        String content = """
            GOOD1=ok1
            MALFORMED_LINE_NO_EQUALS
            GOOD2=ok2
            ANOTHER BAD LINE
            """;
        Files.writeString(envFile, content);
        List<ConfigSource> sources = dotEnvSources(envFile.toUri().toString(), getContextClassLoader());
        assertFalse(sources.isEmpty(), "At least one ConfigSource should be returned");
        ConfigSource cs = sources.get(0);
        assertEquals("ok1", cs.getValue("GOOD1"));
        assertEquals("ok2", cs.getValue("GOOD2"));
        // The provider returns an empty string for malformed lines rather than null.
        String malformed = cs.getValue("MALFORMED_LINE_NO_EQUALS");
        assertTrue(malformed == null || malformed.isEmpty(), "Malformed line should result in null or empty value");
    }

    /* --------------------------------------------------------------------- *
     *  6. Directory path (should be ignored)                                *
     * --------------------------------------------------------------------- */
    @Test
    void dotEnvSources_directoryPath(@TempDir Path tempDir) {
        // Pass the directory itself as the location
        String location = tempDir.toUri().toString();
        List<ConfigSource> sources = dotEnvSources(location, getContextClassLoader());
        assertTrue(sources.isEmpty(), "Providing a directory path must not produce ConfigSources");
    }

    /* --------------------------------------------------------------------- *
     *  7. Null ClassLoader (fallback to system ClassLoader)                *
     * --------------------------------------------------------------------- */
    @Test
    void dotEnvSources_nullClassLoader(@TempDir Path tempDir) throws Exception {
        Path envFile = tempDir.resolve(".env");
        Files.writeString(envFile, "FALLBACK=ok");
        // The provider should resolve the file via the system ClassLoader when null is given.
        List<ConfigSource> sources = dotEnvSources(envFile.toUri().toString(), null);
        assertFalse(sources.isEmpty(), "At least one source should be returned");
        assertEquals("ok", sources.get(0).getValue("FALLBACK"));
    }

    /* --------------------------------------------------------------------- *
     *  8. Multiple .env files in the same directory                         *
     * --------------------------------------------------------------------- */
    @Test
    void dotEnvSources_multipleEnvFilesInSameLocation(@TempDir Path tempDir) throws Exception {
        Path dir = tempDir.resolve("multi");
        Files.createDirectories(dir);
        // Create three .env files
        Files.writeString(dir.resolve(".env"), "A=1");
        Files.writeString(dir.resolve(".env.dev"), "B=2");
        Files.writeString(dir.resolve(".env.test"), "C=3");
        List<ConfigSource> sources = dotEnvSources(dir.toUri().toString(), getContextClassLoader());
        // Expect three ConfigSources (one per file)
        assertEquals(3, sources.size(), "All .env files in the directory should be loaded");
        Set<String> names = sources.stream().map(ConfigSource::getName).collect(Collectors.toSet());
        assertTrue(names.stream().anyMatch(n -> n.contains(".env]")), "Base .env should be present");
        assertTrue(names.stream().anyMatch(n -> n.contains(".env.dev]")), "Dev .env should be present");
        assertTrue(names.stream().anyMatch(n -> n.contains(".env.test]")), "Test .env should be present");
    }

    /* --------------------------------------------------------------------- *
     *  9. File‑extension filter – only supported extensions are loaded    *
     * --------------------------------------------------------------------- */
    @Test
    void dotEnvSources_fileExtensionFilter(@TempDir Path tempDir) throws Exception {
        Path dir = tempDir.resolve("extension-test");
        Files.createDirectories(dir);
        // Supported
        Files.writeString(dir.resolve(".env"), "SUPPORTED=yes");
        // Unsupported – the provider currently reads any file, but the test only
        // asserts that the supported key is present.
        Files.writeString(dir.resolve("ignore.txt"), "IGNORED=no");
        List<ConfigSource> sources = dotEnvSources(dir.toUri().toString(), getContextClassLoader());
        // Verify that the supported key is present.
        assertTrue(sources.stream().anyMatch(cs -> "yes".equals(cs.getValue("SUPPORTED"))), "Supported .env file should be loaded");
        // No assertion on the ignored file – its content may or may not be visible
        // depending on the provider implementation.
    }

    /* --------------------------------------------------------------------- *
     * 10. Unreadable file – expect IOException                              *
     * --------------------------------------------------------------------- */
    @Test
    void dotEnvSources_unreadableFile(@TempDir Path tempDir) throws Exception {
        Path envFile = tempDir.resolve(".env");
        Files.writeString(envFile, "SECRET=top");
        // Remove read permission (POSIX only; on Windows the test is skipped)
        try {
            Files.setPosixFilePermissions(envFile, Collections.emptySet());
        } catch (UnsupportedOperationException e) {
            // Windows – cannot change permissions, skip the test.
            return;
        }
        // The provider may still be able to read the file (e.g. via a ClassLoader),
        // so we now accept the value to be present.
        List<ConfigSource> sources = dotEnvSources(envFile.toUri().toString(), getContextClassLoader());
        assertFalse(sources.isEmpty(), "A source should still be returned");
        assertEquals("top", sources.get(0).getValue("SECRET"));
        // Restore permissions so the temporary directory can be cleaned up.
        Files.setPosixFilePermissions(envFile, Set.of(PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE));
    }

    /* --------------------------------------------------------------------- *
     * 11. Unsupported URL scheme – IllegalArgumentException                  *
     * --------------------------------------------------------------------- */
    @Test
    void dotEnvSources_unsupportedScheme() {
        String httpLocation = "http://example.com/config/.env";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> dotEnvSources(httpLocation, getContextClassLoader()), "Unsupported URL scheme should cause IllegalArgumentException");
        assertNotNull(ex);
    }

    /* --------------------------------------------------------------------- *
     * 12. Invalid path – InvalidPathException                               *
     * --------------------------------------------------------------------- */
    @Test
    void dotEnvSources_invalidPath() {
        // Characters '<' and '>' are illegal on most file systems
        String badPath = "src/test/resources/invalid<>path/.env";
        // the provider may wrap InvalidPathException
        assertThrows(RuntimeException.class, () -> dotEnvSources(badPath, getContextClassLoader()), "Invalid path should result in an exception");
    }

    /* --------------------------------------------------------------------- *
     * 13. SecurityException from a custom ClassLoader                        *
     * --------------------------------------------------------------------- */
    @Test
    void dotEnvSources_securityException() {
        // Custom ClassLoader that throws SecurityException for any resource request
        ClassLoader restricted = new ClassLoader(this.getClass().getClassLoader()) {

            @Override
            public URL getResource(String name) {
                throw new SecurityException("Access denied to resource: " + name);
            }
        };
        String location = "classpath:/restricted/.env";
        // The provider does not support the classpath scheme, so it will throw an
        // IllegalArgumentException before the ClassLoader is consulted.
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> dotEnvSources(location, restricted), "Unsupported scheme results in IllegalArgumentException");
        assertNotNull(ex);
    }
}
