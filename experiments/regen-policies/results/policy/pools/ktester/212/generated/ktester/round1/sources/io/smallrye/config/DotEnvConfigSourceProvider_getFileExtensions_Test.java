package io.smallrye.config;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DotEnvConfigSourceProvider_getFileExtensions_Test {

    private TestableDotEnvConfigSourceProvider provider;

    /**
     * Simple subclass that makes the protected method accessible for testing.
     */
    static class TestableDotEnvConfigSourceProvider extends DotEnvConfigSourceProvider {

        /**
         * Delegates to the protected {@code getFileExtensions()} implementation.
         */
        public String[] exposeGetFileExtensions() {
            return super.getFileExtensions();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        provider = new TestableDotEnvConfigSourceProvider();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – not strictly necessary but keeps the pattern clear.
        provider = null;
    }

    @Test
    void shouldReturnSingleEmptyStringExtension() {
        // When
        String[] extensions = provider.exposeGetFileExtensions();
        // Then
        assertNotNull(extensions, "The returned array must not be null");
        assertEquals(1, extensions.length, "The array should contain exactly one element");
        assertEquals("", extensions[0], "The sole element should be the empty string");
    }

    @Test
    void shouldReturnNewArrayEachInvocation() {
        // When
        String[] firstCall = provider.exposeGetFileExtensions();
        String[] secondCall = provider.exposeGetFileExtensions();
        // Then
        assertNotSame(firstCall, secondCall, "Each call should return a new array instance to prevent accidental mutation");
        // Verify content is still correct
        assertArrayEquals(new String[] { "" }, firstCall);
        assertArrayEquals(new String[] { "" }, secondCall);
    }

    @Test
    void mutationOfReturnedArrayMustNotAffectSubsequentCalls() {
        // Obtain the first array and mutate it
        String[] first = provider.exposeGetFileExtensions();
        first[0] = "changed";
        // Obtain a new array
        String[] second = provider.exposeGetFileExtensions();
        // The second call must still contain the original empty string
        assertEquals("", second[0], "A later call must not be impacted by modifications to a previously returned array");
    }

    @Test
    void shouldThrowIndexOutOfBoundsWhenAccessingBeyondLength() {
        String[] array = provider.exposeGetFileExtensions();
        // The array length is 1, so index 1 is out of bounds.
        assertThrows(IndexOutOfBoundsException.class, () -> {
            @SuppressWarnings("unused")
            String ignored = array[1];
        }, "Accessing index 1 should throw IndexOutOfBoundsException because the array size is 1");
    }

    @Test
    void returnedObjectShouldBeStringArray() {
        Object result = provider.exposeGetFileExtensions();
        assertTrue(result instanceof String[], "The returned object must be an instance of String[]");
    }

    @Test
    void elementShouldBeInternedEmptyStringAndNeverNull() {
        String[] array = provider.exposeGetFileExtensions();
        assertNotNull(array[0], "Array element must never be null");
        assertSame("", array[0], "The element should be the same interned empty string literal (\"\"), not a distinct object");
    }
}
