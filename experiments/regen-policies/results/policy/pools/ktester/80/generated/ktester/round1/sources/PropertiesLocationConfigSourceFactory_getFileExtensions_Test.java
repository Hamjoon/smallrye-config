package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PropertiesLocationConfigSourceFactory_getFileExtensions_Test {

    /**
     * Instance of the class under test.
     */
    private static PropertiesLocationConfigSourceFactory factory;

    @BeforeAll
    static void setupBeforeAll() {
        // The factory has a no‑arg constructor (inherited from AbstractLocationConfigSourceFactory)
        factory = new PropertiesLocationConfigSourceFactory();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the pattern tidy.
        factory = null;
    }

    /**
     * Verify that the method returns exactly one extension: {@code "properties"}
     */
    @Test
    void shouldReturnSinglePropertiesExtension() {
        String[] extensions = factory.getFileExtensions();
        assertNotNull(extensions, "Returned array must not be null");
        assertEquals(1, extensions.length, "Exactly one extension should be reported");
        assertEquals("properties", extensions[0], "The reported extension must be \"properties\"");
    }

    /**
     * Ensure a new array instance is returned on each call (defensive copy).
     */
    @Test
    void shouldReturnNewArrayOnEachInvocation() {
        String[] firstCall = factory.getFileExtensions();
        String[] secondCall = factory.getFileExtensions();
        // The two arrays must be different objects.
        assertNotSame(firstCall, secondCall, "Each call should return a new array instance");
        // Mutating one must not affect the other.
        firstCall[0] = "tampered";
        assertArrayEquals(new String[] { "properties" }, secondCall, "Modifying the first array must not change the second array");
    }

    /**
     * The returned array should be immutable from the caller's perspective.
     */
    @Test
    void shouldNotAllowCallerToChangeFactoryState() {
        String[] extensions = factory.getFileExtensions();
        // Change the content of the returned array.
        extensions[0] = "changed";
        // Subsequent call must still return the original value.
        String[] fresh = factory.getFileExtensions();
        assertEquals("properties", fresh[0], "Factory must always return the original extension value regardless of external modifications");
    }

    /**
     * Defensive test that the method never returns null or an empty array.
     */
    @Test
    void shouldNeverReturnNullOrEmptyArray() {
        for (int i = 0; i < 5; i++) {
            String[] ext = factory.getFileExtensions();
            assertNotNull(ext, "Extension array must never be null");
            assertTrue(ext.length > 0, "Extension array must contain at least one element");
            assertTrue(Arrays.stream(ext).allMatch(e -> e != null && !e.isBlank()), "All extensions must be non‑null and non‑blank");
        }
    }
}
