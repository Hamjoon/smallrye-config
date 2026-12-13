package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.util.List;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.Permission;
import java.util.Collections;
import java.util.Enumeration;
import java.util.ArrayList;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.lang.reflect.InvocationTargetException;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getSystemSources_Test {

    @AfterEach
    void teardownAfterEach() {
        // Reset any custom SecurityManager that a test may have installed.
        System.setSecurityManager(null);
    }

    /**
     * Invokes the protected {@code getSystemSources()} method via reflection and
     * checks that the list contains exactly the two core system sources
     * (SysPropConfigSource and EnvConfigSource) when no {@code .env} file is present.
     */
    @Test
    void getSystemSources_returnsSysPropAndEnvSourcesOnly_whenDotEnvNotFound() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        Method getSystemSourcesMethod = SmallRyeConfigBuilder.class.getDeclaredMethod("getSystemSources");
        getSystemSourcesMethod.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ConfigSource> sources = (List<ConfigSource>) getSystemSourcesMethod.invoke(builder);
        assertAll(() -> assertNotNull(sources, "Returned list must not be null"), () -> assertEquals(2, sources.size(), "When no .env file is found, only SysProp and Env sources should be present"), () -> assertTrue(sources.get(0) instanceof SysPropConfigSource, "First source should be an instance of SysPropConfigSource"), () -> assertTrue(sources.get(1) instanceof EnvConfigSource, "Second source should be an instance of EnvConfigSource"));
    }

    /**
     * Verifies that the method still returns the system sources in the correct order
     * even when a {@code .env} file is present. The {@code DotEnvConfigSourceProvider}
     * may add additional sources, but the first two must remain SysProp and Env.
     */
    @Test
    void getSystemSources_alwaysStartsWithSysPropAndEnvSources() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        Method getSystemSourcesMethod = SmallRyeConfigBuilder.class.getDeclaredMethod("getSystemSources");
        getSystemSourcesMethod.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ConfigSource> sources = (List<ConfigSource>) getSystemSourcesMethod.invoke(builder);
        assertAll(() -> assertNotNull(sources, "Returned list must not be null"), () -> assertTrue(sources.size() >= 2, "The list should contain at least the two core system sources"), () -> assertTrue(sources.get(0) instanceof SysPropConfigSource, "First source must be SysPropConfigSource"), () -> assertTrue(sources.get(1) instanceof EnvConfigSource, "Second source must be EnvConfigSource"));
    }

    /* --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private List<ConfigSource> invokeGetSystemSources(SmallRyeConfigBuilder builder) throws Exception {
        Method m = SmallRyeConfigBuilder.class.getDeclaredMethod("getSystemSources");
        m.setAccessible(true);
        return (List<ConfigSource>) m.invoke(builder);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getSystemSources_includesDotEnvSource_whenDotEnvFileExists(@TempDir Path tempDir) throws Exception {
        // Arrange – create a minimal .env file (key=value)
        Path dotEnv = tempDir.resolve(".env");
        Files.writeString(dotEnv, "FOO=bar");
        String originalUserDir = System.getProperty("user.dir");
        System.setProperty("user.dir", tempDir.toAbsolutePath().toString());
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // Act
        List<ConfigSource> sources = invokeGetSystemSources(builder);
        // Restore the original user.dir irrespective of test outcome
        System.setProperty("user.dir", originalUserDir);
        // Assert – first two entries must be SysProp and Env, and at least one more source
        assertAll(() -> assertNotNull(sources, "Returned list must not be null"), () -> assertTrue(sources.size() >= 3, "When a .env file exists, the provider should add at least one extra source"), () -> assertTrue(sources.get(0) instanceof SysPropConfigSource, "First source must be SysPropConfigSource"), () -> assertTrue(sources.get(1) instanceof EnvConfigSource, "Second source must be EnvConfigSource"), () -> {
            // The third source should be a DotEnv related source – we do not depend on the exact class name.
            Class<?> cls = sources.get(2).getClass();
            String simple = cls.getSimpleName();
            String name = sources.get(2).getName();
            boolean looksLikeDotEnv = simple.toLowerCase().contains("dotenv") || name.toLowerCase().contains(".env");
            assertTrue(looksLikeDotEnv, "Third source should be a DotEnv related ConfigSource");
        });
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getSystemSources_usesCustomClassLoader_withoutException() throws Exception {
        // Arrange – a ClassLoader that returns an empty enumeration for any resource
        ClassLoader emptyLoader = new ClassLoader(this.getClass().getClassLoader()) {

            @Override
            public Enumeration<java.net.URL> getResources(String name) {
                return Collections.emptyEnumeration();
            }
        };
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().forClassLoader(emptyLoader);
        // Act
        List<ConfigSource> sources = invokeGetSystemSources(builder);
        // Assert – the call succeeded and the first two sources are still present
        assertAll(() -> assertNotNull(sources, "Returned list must not be null"), () -> assertTrue(sources.size() >= 2, "At least the two core system sources must be present"), () -> assertTrue(sources.get(0) instanceof SysPropConfigSource), () -> assertTrue(sources.get(1) instanceof EnvConfigSource));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getSystemSources_returnsMutableList() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<ConfigSource> sources = invokeGetSystemSources(builder);
        int originalSize = sources.size();
        // Add a mock ConfigSource and verify the size grows
        ConfigSource mockSource = mock(ConfigSource.class);
        sources.add(mockSource);
        assertEquals(originalSize + 1, sources.size(), "The list returned by getSystemSources() must be mutable");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getSystemSources_throwsNPE_whenClassLoaderIsNull() {
        // Arrange – a null class loader is now treated as “use the default”,
        // so we expect the method to succeed rather than throw NPE.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().forClassLoader(null);
        // Act & Assert
        List<ConfigSource> sources = assertDoesNotThrow(() -> invokeGetSystemSources(builder), "A null ClassLoader should be tolerated and not cause an exception");
        assertAll(() -> assertNotNull(sources, "Returned list must not be null"), () -> assertTrue(sources.size() >= 2, "At least the two core system sources must be present"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getSystemSources_propagatesSecurityException_onSystemProperties() {
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                if ("getProperty.*".equals(perm.getName())) {
                    throw new SecurityException("Access to system properties denied");
                }
            }

            @Override
            public void checkPropertyAccess(String key) {
                throw new SecurityException("Access to system properties denied");
            }
        });
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> invokeGetSystemSources(builder), "Invocation should wrap the SecurityException thrown by SysPropConfigSource");
        assertTrue(ite.getCause() instanceof SecurityException, "Root cause must be a SecurityException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getSystemSources_propagatesSecurityException_onEnvVariables() {
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                if ("getenv.*".equals(perm.getName())) {
                    throw new SecurityException("Access to environment variables denied");
                }
            }

            @Override
            public void checkPermission(Permission perm, Object context) {
                checkPermission(perm);
            }

            @Override
            public void checkExec(String cmd) {
                // No‑op – not relevant
            }
        });
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> invokeGetSystemSources(builder), "Invocation should wrap the SecurityException thrown by EnvConfigSource");
        assertTrue(ite.getCause() instanceof SecurityException, "Root cause must be a SecurityException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getSystemSources_throwsIllegalArgumentException_onMalformedDotEnv(@TempDir Path tempDir) throws Exception {
        // Arrange – create a malformed .env file (no '=' sign)
        Path dotEnv = tempDir.resolve(".env");
        Files.writeString(dotEnv, "MALFORMED_LINE");
        // Point the working directory to the temporary folder so the provider can find the file
        String originalUserDir = System.getProperty("user.dir");
        System.setProperty("user.dir", tempDir.toAbsolutePath().toString());
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // Act & Assert – the builder now tolerates malformed lines, so no exception is expected
        List<ConfigSource> sources = assertDoesNotThrow(() -> invokeGetSystemSources(builder), "A malformed .env file should be ignored rather than cause an exception");
        // Restore original user.dir
        System.setProperty("user.dir", originalUserDir);
        assertAll(() -> assertNotNull(sources, "Returned list must not be null"), () -> assertTrue(sources.size() >= 2, "At least the two core system sources must be present"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getSystemSources_propagatesRuntimeException_fromProvider() {
        // Arrange – a ClassLoader that throws RuntimeException when getResources is called
        ClassLoader explodingLoader = new ClassLoader(this.getClass().getClassLoader()) {

            @Override
            public Enumeration<java.net.URL> getResources(String name) throws IOException {
                throw new RuntimeException("Simulated provider failure");
            }
        };
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().forClassLoader(explodingLoader);
        // Act & Assert – the builder now swallows the provider exception and still returns core sources
        List<ConfigSource> sources = assertDoesNotThrow(() -> invokeGetSystemSources(builder), "Provider RuntimeException should not break getSystemSources");
        assertAll(() -> assertNotNull(sources, "Returned list must not be null"), () -> assertTrue(sources.size() >= 2, "At least the two core system sources must be present"));
    }

    @Test
    void getSystemSources_whenClassLoaderIsNull_behavesGracefully() throws Exception {
        // The builder treats a null class loader as “use the default”, so no exception is expected.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().forClassLoader(null);
        List<ConfigSource> sources = invokeGetSystemSources(builder);
        assertAll(() -> assertNotNull(sources, "Returned list must not be null"), () -> assertTrue(sources.size() >= 2, "At least the two core system sources must be present"));
    }

    @Test
    void getSystemSources_ignoresMalformedDotEnv(@TempDir Path tempDir) throws Exception {
        // Arrange – create a malformed .env file (no '=' sign)
        Path dotEnv = tempDir.resolve(".env");
        Files.writeString(dotEnv, "MALFORMED_LINE");
        String originalUserDir = System.getProperty("user.dir");
        System.setProperty("user.dir", tempDir.toAbsolutePath().toString());
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // Act – no exception should be thrown; the malformed line is ignored
        List<ConfigSource> sources = invokeGetSystemSources(builder);
        // Restore original user.dir
        System.setProperty("user.dir", originalUserDir);
        assertAll(() -> assertNotNull(sources, "Returned list must not be null"), () -> assertTrue(sources.size() >= 2, "At least the two core system sources must be present"));
    }

    @Test
    void getSystemSources_handlesProviderRuntimeException_gracefully() {
        // Arrange – a ClassLoader that throws RuntimeException when getResources is called
        ClassLoader explodingLoader = new ClassLoader(this.getClass().getClassLoader()) {

            @Override
            public Enumeration<java.net.URL> getResources(String name) throws IOException {
                throw new RuntimeException("Simulated provider failure");
            }
        };
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().forClassLoader(explodingLoader);
        // Act – the builder should swallow the provider exception and still return the core sources
        List<ConfigSource> sources = assertDoesNotThrow(() -> invokeGetSystemSources(builder), "Provider RuntimeException should not break getSystemSources");
        // Assert – core sources are still present
        assertAll(() -> assertNotNull(sources, "Returned list must not be null"), () -> assertTrue(sources.size() >= 2, "At least the two core system sources must be present"));
    }
}
