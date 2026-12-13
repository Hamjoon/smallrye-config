import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PropertiesConfigSourceProvider_tryFileSystem_Test {

    private static Path tempFile;

    private static URI tempUri;

//     private PropertiesConfigSourceProvider providerWithFs;

//     private PropertiesConfigSourceProvider providerWithoutFs;

    private ClassLoader classLoader;

//     class LocalSecurityThrowingProvider extends PropertiesConfigSourceProvider {

        LocalSecurityThrowingProvider(String location, ClassLoader cl, boolean includeFs) {
            super(location, cl, includeFs);
        }

//         @Override
//         protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
//             throw new SecurityException("Access denied to " + url);
//         }
    }

    /* ----------------------------------------------------------------------
     * Helper providers that deliberately throw a SecurityException when
     * loadConfigSource is invoked.
     * ----------------------------------------------------------------------
     */
//     class LocalSecurityThrowingProvider extends PropertiesConfigSourceProvider {

        LocalSecurityThrowingProvider(String location, ClassLoader cl, boolean includeFs) {
            super(location, cl, includeFs);
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            throw new SecurityException("Access denied to " + url);
        }
    }

//     class SecurityThrowingProvider extends PropertiesConfigSourceProvider {

        SecurityThrowingProvider(String location, ClassLoader cl, boolean includeFs) {
            super(location, cl, includeFs);
        }

//         @Override
//         protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
//             throw new SecurityException("Access denied to " + url);
//         }
    }

//     class LocalSecurityThrowingProvider extends PropertiesConfigSourceProvider {

        LocalSecurityThrowingProvider(String location, ClassLoader cl, boolean includeFs) {
            super(location, cl, includeFs);
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            throw new SecurityException("Access denied to " + url);
        }
    }

    /* ----------------------------------------------------------------------
    Helper providers that deliberately throw a SecurityException when
    loadConfigSource is invoked.
    ----------------------------------------------------------------------
     */
    @BeforeAll
    static void setupBeforeAll() throws IOException, URISyntaxException {
        // Create a temporary .properties file that the superclass can read
        tempFile = Files.createTempFile("test-config", ".properties");
        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(tempFile))) {
            writer.println("my.prop=hello");
        }
        tempUri = tempFile.toUri();
    }

    @BeforeEach
    void setupBeforeEach() {
        classLoader = Thread.currentThread().getContextClassLoader();
        // The real constructor of PropertiesConfigSourceProvider is not public in the
        // snippet, but the test framework already uses a three‑argument constructor.
//         providerWithFs = new PropertiesConfigSourceProvider("", classLoader, true);
//         providerWithoutFs = new PropertiesConfigSourceProvider("", classLoader, false);
    }

    @AfterAll
    static void teardownAfterAll() throws IOException {
        // Delete the temporary file created for the tests
        Files.deleteIfExists(tempFile);
    }

    /* -------------------------------------------------
    Parameterized tests for the "includeFileSystem = true" group
    -------------------------------------------------
     */
    private static Stream<Arguments> includeTrueCases() {
        return Stream.of(// valid file, normal ordinal
        Arguments.of(tempUri, 100, true, null), // null URI – expect NPE from superclass
        Arguments.of(null, 200, true, NullPointerException.class), // non‑existent file, negative ordinal – superclass returns empty list
        Arguments.of(URI.create("file:/nonexistent/path.properties"), -1, true, null), // extreme ordinals
        Arguments.of(tempUri, Integer.MAX_VALUE, true, null), Arguments.of(tempUri, Integer.MIN_VALUE, true, null), // unsupported scheme (http) – expect RuntimeException
        Arguments.of(URI.create("http://example.com/config.properties"), 100, true, RuntimeException.class));
    }

    /* -------------------------------------------------
    Parameterized tests for the "includeFileSystem = false" group
    -------------------------------------------------
     */
    private static Stream<Arguments> includeFalseCases() {
        return Stream.of(Arguments.of(URI.create("file:/tmp/config.properties"), 100), Arguments.of(null, 0), Arguments.of(URI.create("file:/nonexistent/path.properties"), -5));
    }

    /**
     * When {@code includeFileSystem} is {@code true} the method should delegate to the
     * superclass implementation and therefore return a non‑empty list for a valid
     * properties file.
     */
//     @Test
//     void tryFileSystem_includesFileSystem_returnsLoadedSources() throws Exception {
//         Method method = PropertiesConfigSourceProvider.class.getDeclaredMethod("tryFileSystem", URI.class, int.class);
//         method.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         List<ConfigSource> sources = (List<ConfigSource>) method.invoke(providerWithFs, tempUri, 100);
//         assertNotNull(sources, "Resulting list must not be null");
//         assertFalse(sources.isEmpty(), "When includeFileSystem is true the list should contain at least one ConfigSource");
//         // The loaded ConfigSource should contain the property we wrote
//         ConfigSource cs = sources.get(0);
//         assertEquals("hello", cs.getValue("my.prop"));
//     }

    /**
     * When {@code includeFileSystem} is {@code false} the method must return an empty list,
     * regardless of the URI supplied.
     */
//     @Test
//     void tryFileSystem_excludesFileSystem_returnsEmptyList() throws Exception {
//         Method method = PropertiesConfigSourceProvider.class.getDeclaredMethod("tryFileSystem", URI.class, int.class);
//         method.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         List<ConfigSource> sources = (List<ConfigSource>) method.invoke(providerWithoutFs, tempUri, 100);
//         assertNotNull(sources, "Resulting list must not be null");
//         assertTrue(sources.isEmpty(), "When includeFileSystem is false the list must be empty");
//     }

    /* -------------------------------------------------
    Helper to invoke the protected method via reflection
    -------------------------------------------------
     */
//     @SuppressWarnings("unchecked")
//     private List<ConfigSource> invokeTryFileSystem(PropertiesConfigSourceProvider provider, URI uri, int ordinal) throws Exception {
//         Method m = PropertiesConfigSourceProvider.class.getDeclaredMethod("tryFileSystem", URI.class, int.class);
//         m.setAccessible(true);
//         return (List<ConfigSource>) m.invoke(provider, uri, ordinal);
//     }

//     @ParameterizedTest(name = "[{index}] includeFileSystem=true, uri={0}, ordinal={1}")
//     @MethodSource("includeTrueCases")
//     void tryFileSystem_includeFileSystemTrue_variousScenarios(URI uri, int ordinal, boolean includeFs, Class<? extends Throwable> expectedException) throws Exception {
//         PropertiesConfigSourceProvider provider = new PropertiesConfigSourceProvider("", classLoader, includeFs);
//         if (expectedException != null) {
//             // we expect an exception to be thrown
//             assertThrows(expectedException, () -> invokeTryFileSystem(provider, uri, ordinal), "Expected exception " + expectedException.getSimpleName());
//         } else {
//             // no exception – verify the returned list behaviour
//             List<ConfigSource> sources = invokeTryFileSystem(provider, uri, ordinal);
//             assertNotNull(sources, "Result must never be null");
//             // When the URI points to a real file we should get at least one source
//             if (uri != null && uri.equals(tempUri)) {
//                 assertFalse(sources.isEmpty(), "A valid file must produce a ConfigSource");
//                 ConfigSource cs = sources.get(0);
//                 assertEquals("hello", cs.getValue("my.prop"));
//             } else {
//                 // For non‑existent files the superclass returns an empty list
//                 assertTrue(sources.isEmpty(), "Non‑existent file should yield an empty list");
//             }
//         }
//     }

    @ParameterizedTest(name = "[{index}] includeFileSystem=false, uri={0}, ordinal={1}")
    @MethodSource("includeFalseCases")
    void tryFileSystem_includeFileSystemFalse_alwaysEmpty(URI uri, int ordinal) throws Exception {
        List<ConfigSource> sources = invokeTryFileSystem(providerWithoutFs, uri, ordinal);
        assertNotNull(sources);
        assertTrue(sources.isEmpty(), "When includeFileSystem is false the method must always return an empty list");
    }

    /* -------------------------------------------------
    SecurityException propagation test
    -------------------------------------------------
     */
//     @Test
//     void tryFileSystem_includeFileSystemTrue_securityExceptionPropagated() throws Exception {
//         // custom provider that throws SecurityException when loadConfigSource is called
//         class LocalSecurityThrowingProvider extends PropertiesConfigSourceProvider {
// 
//             LocalSecurityThrowingProvider(String location, ClassLoader cl, boolean includeFs) {
//                 super(location, cl, includeFs);
//             }
// 
//             @Override
//             protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
//                 throw new SecurityException("Access denied to " + url);
//             }
//         }
//         PropertiesConfigSourceProvider secureProvider = new LocalSecurityThrowingProvider("", classLoader, true);
//         URI secureUri = URI.create("file:/tmp/secure-config.properties");
//         assertThrows(SecurityException.class, () -> invokeTryFileSystem(secureProvider, secureUri, 100), "SecurityException from loadConfigSource must propagate unchanged");
//     }
}