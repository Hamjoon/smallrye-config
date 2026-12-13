package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URI;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.NoSuchFileException;
import java.util.*;
import java.util.stream.Stream;
import io.smallrye.common.classloader.ClassPathUtils;
// import org.eclipse.microprofile.config.ConfigException;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_tryJar_Test {

    /**
     * The loader under test – a minimal concrete implementation.
     */
    private TestLoader loader;

    /**
     * Mock for the static {@code ClassPathUtils.consumeAsPath} method.
     */
    private MockedStatic<ClassPathUtils> classPathUtilsMock;

    /* --------------------------------------------------------------
     *  Helper concrete loader
     * -------------------------------------------------------------- */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String[] getFileExtensions() {
            // For the purpose of the tests the actual extensions are irrelevant.
            return new String[] { ".properties", ".yaml" };
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // Simple stub that records the ordinal.
            return new ConfigSource() {

                @Override
                public String getName() {
                    return "test-source";
                }

                @Override
                public Map<String, String> getProperties() {
                    return Collections.emptyMap();
                }

                @Override
                public int getOrdinal() {
                    return ordinal;
                }

                @Override
                public String getValue(String propertyName) {
                    // Not needed for the current tests; return null.
                    return null;
                }

                @Override
                public Set<String> getPropertyNames() {
                    // No properties in this stub.
                    return Collections.emptySet();
                }
            };
        }

        @Override
        protected boolean failOnMissingFile() {
            return false;
        }

        @Override
        protected List<ConfigSource> fallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader classLoader) {
            return Collections.emptyList();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        loader = new TestLoader();
        // Mock the static method that the implementation relies on.
        classPathUtilsMock = mockStatic(ClassPathUtils.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid interference with other tests.
        classPathUtilsMock.close();
    }

    private static Stream<Arguments> ordinalProvider() {
        return Stream.of(Arguments.of(-5), Arguments.of(Integer.MAX_VALUE));
    }

    /**
     * Verifies that {@code tryJar} delegates to the {@code ConfigSourcePathConsumer}
     * which in turn calls {@code loadConfigSource}. The mocked {@code consumeAsPath}
     * supplies a dummy {@link Path} that triggers the overridden {@code loadConfigSource}
     * implementation, resulting in a single {@link ConfigSource} in the returned list.
     */
    @Test
    void testTryJarLoadsConfigSource() throws Exception {
        // GIVEN – a dummy URI that would normally point to a JAR entry.
        URI jarUri = new URI("jar:file:/some/fake.jar!/config.properties");
        int ordinal = 100;
        // Mock the static utility to invoke the consumer with a dummy Path.
        classPathUtilsMock.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenAnswer(invocation -> {
            // The second argument is the Consumer<Path> created inside tryJar.
            @SuppressWarnings("unchecked")
            java.util.function.Consumer<Path> consumer = (java.util.function.Consumer<Path>) invocation.getArgument(1);
            // Supply a fake Path; the actual value is irrelevant for the test.
            consumer.accept(Paths.get("dummy"));
            return null;
        });
        // WHEN – the method under test is invoked.
        List<ConfigSource> result = loader.tryJar(jarUri, ordinal);
        // THEN – a single ConfigSource produced by the overridden loadConfigSource is returned.
        assertNotNull(result, "Result list must not be null");
        assertEquals(1, result.size(), "Exactly one ConfigSource should be produced");
        ConfigSource cs = result.get(0);
        assertEquals("test-source", cs.getName(), "ConfigSource name must match the stub implementation");
        assertEquals(ordinal, cs.getOrdinal(), "ConfigSource ordinal must be the one supplied to tryJar");
    }

    @Test
    void testTryJarLoadsSingleConfigSource() throws Exception {
        URI jarUri = new URI("jar:file:/some/fake.jar!/config.properties");
        int ordinal = 100;
        // Mock the static method to invoke the consumer with a single dummy Path.
        classPathUtilsMock.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenAnswer(invocation -> {
            @SuppressWarnings("unchecked")
            java.util.function.Consumer<Path> consumer = (java.util.function.Consumer<Path>) invocation.getArgument(1);
            consumer.accept(Paths.get("dummy"));
            return null;
        });
        List<ConfigSource> result = loader.tryJar(jarUri, ordinal);
        assertNotNull(result);
        assertEquals(1, result.size());
        ConfigSource cs = result.get(0);
        assertEquals("test-source", cs.getName());
        assertEquals(ordinal, cs.getOrdinal());
    }

    @Test
    void testTryJarEmptyResultWhenNoMatchingEntries() throws Exception {
        URI jarUri = new URI("jar:file:/some/empty.jar!/");
        int ordinal = 200;
        // consumeAsPath does nothing – the consumer is never called.
        classPathUtilsMock.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenAnswer(invocation -> null);
        List<ConfigSource> result = loader.tryJar(jarUri, ordinal);
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Result list should be empty when no entries are supplied");
    }

    @Test
    void testTryJarMultipleMatchingEntries() throws Exception {
        URI jarUri = new URI("file:/tmp/multi-extension.jar");
        int ordinal = 50;
        // Simulate two entries being accepted by the consumer.
        classPathUtilsMock.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenAnswer(invocation -> {
            @SuppressWarnings("unchecked")
            java.util.function.Consumer<Path> consumer = (java.util.function.Consumer<Path>) invocation.getArgument(1);
            consumer.accept(Paths.get("config.properties"));
            consumer.accept(Paths.get("config.yaml"));
            return null;
        });
        List<ConfigSource> result = loader.tryJar(jarUri, ordinal);
        assertEquals(2, result.size(), "Two ConfigSources should be produced for two matching entries");
        for (ConfigSource cs : result) {
            assertEquals(ordinal, cs.getOrdinal());
            assertEquals("test-source", cs.getName());
        }
    }

    @ParameterizedTest(name = "[{index}] ordinal={0}")
    @MethodSource("ordinalProvider")
    void testTryJarOrdinalPropagation(int ordinal) throws Exception {
        URI jarUri = new URI("file:/tmp/multi-config.jar");
        classPathUtilsMock.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenAnswer(invocation -> {
            @SuppressWarnings("unchecked")
            java.util.function.Consumer<Path> consumer = (java.util.function.Consumer<Path>) invocation.getArgument(1);
            consumer.accept(Paths.get("any"));
            return null;
        });
        List<ConfigSource> result = loader.tryJar(jarUri, ordinal);
        assertEquals(1, result.size());
        assertEquals(ordinal, result.get(0).getOrdinal(), "Ordinal supplied to tryJar must be propagated unchanged");
    }

    @Test
    void testTryJarMalformedUriThrowsConfigException() throws Exception {
        // malformed scheme / characters
        URI badUri = new URI("ht!tp://bad%uri");
        ConfigException ex = assertThrows(ConfigException.class, () -> loader.tryJar(badUri, 50));
        assertTrue(ex.getMessage().contains(badUri.toString()));
        assertNotNull(ex.getCause(), "Cause should be the original exception");
    }

    @Test
    void testTryJarConsumeAsPathThrowsNoSuchFileException() throws Exception {
        URI uri = new URI("file:/nonexistent/path/to.jar");
        classPathUtilsMock.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenThrow(new NoSuchFileException("/nonexistent/path/to.jar"));
        ConfigException ex = assertThrows(ConfigException.class, () -> loader.tryJar(uri, 75));
        assertTrue(ex.getCause() instanceof NoSuchFileException);
    }

    @Test
    void testTryJarConsumeAsPathThrowsIOException() throws Exception {
        URI uri = new URI("jar:file:/tmp/corrupt.jar!/");
        classPathUtilsMock.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenThrow(new IOException("corrupt zip"));
        ConfigException ex = assertThrows(ConfigException.class, () -> loader.tryJar(uri, 30));
        assertTrue(ex.getCause() instanceof IOException);
        assertEquals("corrupt zip", ex.getCause().getMessage());
    }

    @Test
    void testTryJarNullUriThrowsConfigException() {
        ConfigException ex = assertThrows(ConfigException.class, () -> loader.tryJar(null, 10));
        assertTrue(ex.getCause() instanceof NullPointerException);
    }

    @Test
    void testTryJarUnsupportedSchemeThrowsConfigException() throws Exception {
        URI uri = new URI("ftp://example.com/config.jar");
        classPathUtilsMock.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenThrow(new IllegalArgumentException("Unsupported scheme"));
        ConfigException ex = assertThrows(ConfigException.class, () -> loader.tryJar(uri, 20));
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
    }

    @Test
    void testTryJarSecurityExceptionWrapped() throws Exception {
        URI uri = new URI("file:/tmp/secure-config.jar");
        classPathUtilsMock.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenThrow(new SecurityException("access denied"));
        ConfigException ex = assertThrows(ConfigException.class, () -> loader.tryJar(uri, 100));
        assertTrue(ex.getCause() instanceof SecurityException);
    }

    @Test
    void testTryJarAccessDeniedExceptionWrapped() throws Exception {
        URI uri = new URI("file:/tmp/no-read-permission.jar");
        classPathUtilsMock.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenThrow(new AccessDeniedException("/tmp/no-read-permission.jar"));
        ConfigException ex = assertThrows(ConfigException.class, () -> loader.tryJar(uri, 200));
        assertTrue(ex.getCause() instanceof AccessDeniedException);
    }

    @Test
    void testTryJarRelativeUriThrowsConfigException() {
        // Relative URI – no scheme
        // will have a scheme "file"
        URI relative = Paths.get("relative/path/to.jar").toUri();
        // To truly simulate missing scheme we construct manually:
        URI uri = URI.create("relative/path/to.jar");
        ConfigException ex = assertThrows(ConfigException.class, () -> loader.tryJar(uri, 300));
        assertNotNull(ex.getCause());
    }

    @Test
    void testTryJarCustomProtocolThrowsConfigException() throws Exception {
        URI uri = new URI("s3://my-bucket/config.jar");
        classPathUtilsMock.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenThrow(new UnsupportedOperationException("protocol not supported"));
        ConfigException ex = assertThrows(ConfigException.class, () -> loader.tryJar(uri, 400));
        assertTrue(ex.getCause() instanceof UnsupportedOperationException);
    }
}