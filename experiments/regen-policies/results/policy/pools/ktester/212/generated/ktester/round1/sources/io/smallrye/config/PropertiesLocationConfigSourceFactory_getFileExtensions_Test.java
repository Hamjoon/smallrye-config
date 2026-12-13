package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PropertiesLocationConfigSourceFactory_getFileExtensions_Test {

    private PropertiesLocationConfigSourceFactory factory;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        factory = new PropertiesLocationConfigSourceFactory();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        factory = null;
    }

    @Test
    void getFileExtensions_returnsPropertiesExtension() {
        String[] extensions = factory.getFileExtensions();
        assertNotNull(extensions, "The returned array must not be null");
        assertEquals(1, extensions.length, "Exactly one extension should be returned");
        assertEquals("properties", extensions[0], "The extension should be \"properties\" (lower‑case, case‑sensitive)");
    }

    /**
     * Ensure that successive calls produce distinct array instances.
     * This guards against accidental caching of a mutable array.
     */
    @Test
    void getFileExtensions_returnsNewArrayOnEachCall() {
        String[] firstCall = factory.getFileExtensions();
        String[] secondCall = factory.getFileExtensions();
        assertNotSame(firstCall, secondCall, "Each call should return a new array instance, not a shared one");
        // Also double‑check that the contents are still correct
        assertArrayEquals(new String[] { "properties" }, firstCall, "First call should contain the expected element");
        assertArrayEquals(new String[] { "properties" }, secondCall, "Second call should contain the expected element");
    }

    /**
     * Confirm that the returned element matches the expected literal
     * with exact case – it must not be, for example, {@code "Properties"}.
     */
    @Test
    void getFileExtensions_elementIsCaseSensitive() {
        String[] extensions = factory.getFileExtensions();
        assertEquals("properties", extensions[0], "The element must be exactly \"properties\" (lower‑case)");
        // A negative check to make the case‑sensitivity explicit
        assertNotEquals("Properties", extensions[0], "The element must not be case‑insensitive");
    }

    /**
     * Defensive test: the method should never throw a {@link NullPointerException}
     * even under unusual circumstances (e.g., when the factory instance is
     * somehow manipulated via reflection). Here we simply call the method
     * and assert no exception is thrown.
     */
    @Test
    void getFileExtensions_doesNotThrowException() {
        assertDoesNotThrow(() -> {
            String[] extensions = factory.getFileExtensions();
            // Access the array to ensure the call really happened
            assertNotNull(extensions);
        }, "Calling getFileExtensions should not throw any exception");
    }
}
