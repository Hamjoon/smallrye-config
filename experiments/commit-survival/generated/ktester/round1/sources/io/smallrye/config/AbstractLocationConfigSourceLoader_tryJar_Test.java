package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import io.smallrye.config._private.ConfigMessages;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.nio.file.NoSuchFileException;

@ExtendWith(MockitoExtension.class)
// allows non‑static @MethodSource
@TestInstance(Lifecycle.PER_CLASS)
class AbstractLocationConfigSourceLoader_tryJar_Test {

    private TestLoader loader;

    /**
     * Minimal concrete implementation exposing the protected {@code tryJar} method.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String[] getFileExtensions() {
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            throw new UnsupportedOperationException("Not used in this test");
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

    /**
     * Simple data holder for a single test case.
     */
    private static class TestCase {

        // may be {@code null}
        final String uri;

        final int ordinal;

        // {@code null} → success
        final Class<? extends Throwable> expectedException;

        final String description;

        TestCase(String uri, int ordinal, Class<? extends Throwable> expectedException, String description) {
            this.uri = uri;
            this.ordinal = ordinal;
            this.expectedException = expectedException;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        loader = new TestLoader();
    }

    /**
     * Supplies all test cases defined in the JSON matrix.
     */
    Stream<TestCase> provideTestCases() {
        return Stream.of(// ---- Successful loading -------------------------------------------------
        new TestCase("file:///tmp/test-config.jar", 100, null, "well‑formed file URI – should return a non‑null (empty) list"), new TestCase("jar:file:///tmp/test-config.jar!/META-INF/microprofile-config.properties", 200, null, "JAR‑URL pointing inside the JAR – normal success path"), // ---- Failure handling ---------------------------------------------------
        new TestCase("invalid://not-a-valid-uri", 300, RuntimeException.class, "invalid scheme – toURL throws MalformedURLException, wrapped"), new TestCase("file:///nonexistent/path/to/config.jar", 400, RuntimeException.class, "non‑existent file – consumeAsPath throws NoSuchFileException, wrapped"), // ---- Ordinal edge values ------------------------------------------------
        new TestCase("file:///tmp/edge-config.jar", 0, null, "ordinal 0 – should be forwarded unchanged"), new TestCase("file:///tmp/edge-config.jar", -1, null, "negative ordinal – should be forwarded unchanged"), new TestCase("file:///tmp/edge-config.jar", Integer.MAX_VALUE, null, "maximum int ordinal – should be forwarded unchanged"), // ---- Null URI -----------------------------------------------------------
        new TestCase(null, 100, RuntimeException.class, "null URI – toURL throws NullPointerException, wrapped"), // ---- Unsupported but convertible scheme ---------------------------------
        new TestCase("http://example.com/config.jar", 150, RuntimeException.class, "HTTP URI – consumeAsPath throws IllegalArgumentException, wrapped"), // ---- Regular (non‑JAR) file --------------------------------------------
        new TestCase("file:///tmp/plain-config.properties", 120, null, "regular file with non‑matching extension – should succeed (empty list)"), // ---- URI with query & fragment -----------------------------------------
        new TestCase("file:///tmp/test-config.jar?version=1#section", 130, null, "URI containing query & fragment – should be ignored and succeed"), // ---- Corrupted JAR (IO exception) --------------------------------------
        new TestCase("file:///tmp/corrupted-config.jar", 250, RuntimeException.class, "corrupted JAR – consumeAsPath throws IOException, wrapped"), // ---- SecurityException -------------------------------------------------
        new TestCase("file:///root/secret-config.jar", 260, RuntimeException.class, "restricted file – consumeAsPath throws SecurityException, wrapped"), // ---- IllegalArgumentException from malformed file URI -------------------
        new TestCase("file:///tmp/invalid|name.jar", 270, RuntimeException.class, "malformed file URI – toURL throws IllegalArgumentException, wrapped"), // ---- RuntimeException from consumer ------------------------------------
        new TestCase("file:///tmp/valid-config.jar", 280, RuntimeException.class, "consumer throws RuntimeException – should be wrapped"));
    }

//     @Test
//     void testTryJarSuccess_returnsEmptyListWhenConsumerAddsNothing() {
//         // GIVEN
//         URI jarUri = URI.create("jar:file:/some/fake.jar!/config.properties");
//         // Mock the static utility that actually walks the JAR.
//         try (MockedStatic<ClassPathUtils> classPathUtils = Mockito.mockStatic(ClassPathUtils.class)) {
//             // The consumer passed to consumeAsPath is a private inner class; we simply
//             // invoke the method without triggering any side‑effects.
//             classPathUtils.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenAnswer(invocation -> null);
//             // WHEN
//             List<ConfigSource> result = loader.tryJar(jarUri, 123);
//             // THEN
//             assertNotNull(result, "Result list must never be null");
//             assertTrue(result.isEmpty(), "Result list should be empty when consumer adds nothing");
//         }
//     }

//     @Test
//     void testTryJarFailure_wrapsExceptionWithConfigMessages() {
//         // GIVEN
//         URI jarUri = URI.create("jar:file:/nonexistent.jar!/config.properties");
//         IOException ioException = new IOException("simulated I/O failure");
//         // Mock ClassPathUtils.consumeAsPath to throw the exception.
//         try (MockedStatic<ClassPathUtils> classPathUtils = Mockito.mockStatic(ClassPathUtils.class);
//             MockedStatic<ConfigMessages> configMessages = Mockito.mockStatic(ConfigMessages.class)) {
//             classPathUtils.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenThrow(ioException);
//             // Mock ConfigMessages.msg field to return a mock that produces an IllegalArgumentException.
//             ConfigMessages mockMessages = mock(ConfigMessages.class);
//             IllegalArgumentException wrapped = new IllegalArgumentException("wrapped");
//             when(mockMessages.failedToLoadResource(any(Throwable.class), anyString())).thenReturn(wrapped);
//             configMessages.when(() -> ConfigMessages.msg).thenReturn(mockMessages);
//             // WHEN / THEN
//             IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> loader.tryJar(jarUri, 456), "Expected tryJar to re‑throw a RuntimeException");
//             assertSame(wrapped, thrown, "The thrown exception must be the one produced by ConfigMessages");
//         }
//     }

    /**
     * Parameterised test that drives all scenarios.  For success cases we verify that a
     * non‑null list is returned; for failure cases we verify that the exception produced
     * by {@code ConfigMessages.msg().failedToLoadResource(...)} is re‑thrown.
     */
//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("provideTestCases")
//     void tryJar_behaviour(TestCase tc) {
//         // --------------------------------------------------------------------- setup
//         URI uri = tc.uri == null ? null : URI.create(tc.uri);
//         // Mock the two static collaborators used inside {@code tryJar}
//         try (MockedStatic<ClassPathUtils> classPathUtils = Mockito.mockStatic(ClassPathUtils.class);
//             MockedStatic<ConfigMessages> configMessages = Mockito.mockStatic(ConfigMessages.class)) {
//             // ----------------------------------------------------------------- ConfigMessages
//             ConfigMessages mockMessages = mock(ConfigMessages.class);
//             IllegalArgumentException wrapped = new IllegalArgumentException("wrapped for: " + tc.description);
//             when(mockMessages.failedToLoadResource(any(Throwable.class), anyString())).thenReturn(wrapped);
//             configMessages.when(() -> ConfigMessages.msg).thenReturn(mockMessages);
//             // --------------------------------------------------------------- failure path
//             if (tc.expectedException != null) {
//                 // Decide which exception the static method should throw.
//                 Exception toThrow;
//                 if (tc.expectedException == NullPointerException.class) {
//                     toThrow = new NullPointerException("null");
//                 } else if (tc.expectedException == IllegalArgumentException.class) {
//                     toThrow = new IllegalArgumentException("illegal");
//                 } else if (tc.expectedException == IOException.class) {
//                     toThrow = new IOException("io");
//                 } else if (tc.expectedException == NoSuchFileException.class) {
//                     toThrow = new NoSuchFileException("nosuch");
//                 } else if (tc.expectedException == SecurityException.class) {
//                     toThrow = new SecurityException("sec");
//                 } else {
//                     // default to a generic runtime exception
//                     toThrow = new RuntimeException("generic");
//                 }
//                 // For the special case where the URI is null we never reach consumeAsPath,
//                 // but the mock does not hurt.
//                 classPathUtils.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenThrow(toThrow);
//                 // ----------------------------------------------------------- invoke & assert
//                 IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> loader.tryJar(uri, tc.ordinal), tc.description);
//                 assertSame(wrapped, thrown, "The exception must be the one produced by ConfigMessages.msg.failedToLoadResource");
//             } else {
//                 // --------------------------------------------------------------- success path
//                 // The consumer is a private inner class; we simply let the static method
//                 // return without side‑effects.
//                 classPathUtils.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenAnswer(invocation -> null);
//                 List<ConfigSource> result = assertDoesNotThrow(() -> loader.tryJar(uri, tc.ordinal), tc.description);
//                 assertNotNull(result, "Result list must never be null");
//                 // The list may be empty – we only assert non‑nullity here.
//             }
//         }
//     }
}