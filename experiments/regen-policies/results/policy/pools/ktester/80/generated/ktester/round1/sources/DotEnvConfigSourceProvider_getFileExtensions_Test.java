package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.util.Arrays;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DotEnvConfigSourceProvider_getFileExtensions_Test {

    private TestableDotEnvConfigSourceProvider provider;

    /**
     * Simple subclass that makes the protected method public for testing purposes.
     */
    static class TestableDotEnvConfigSourceProvider extends DotEnvConfigSourceProvider {

        @Override
        public String[] getFileExtensions() {
            return super.getFileExtensions();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        provider = new TestableDotEnvConfigSourceProvider();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        provider = null;
    }

    @Test
    void getFileExtensions_returnsSingleEmptyString() {
        // Act
        String[] extensions = provider.getFileExtensions();
        // Assert
        assertNotNull(extensions, "The returned array must not be null");
        assertEquals(1, extensions.length, "Exactly one element should be returned");
        assertEquals("", extensions[0], "The sole element must be the empty string");
    }

    @Test
    void getFileExtensions_isConsistentAcrossCalls() {
        // Act
        String[] firstCall = provider.getFileExtensions();
        String[] secondCall = provider.getFileExtensions();
        // Assert – the method should return a new array each time (no shared mutable state)
        assertNotSame(firstCall, secondCall, "Each call should return a distinct array instance");
        assertArrayEquals(firstCall, secondCall, "Both arrays should contain the same content");
    }

    @Test
    void getFileExtensions_reflectionAccess_behaviourIsSame() throws Exception {
        // Demonstrate that using reflection yields the same result as the public wrapper.
        Method method = DotEnvConfigSourceProvider.class.getDeclaredMethod("getFileExtensions");
        method.setAccessible(true);
        String[] viaReflection = (String[]) method.invoke(provider);
        // Assert
        assertArrayEquals(provider.getFileExtensions(), viaReflection, "Reflection and public wrapper should produce identical results");
    }

    /**
     * Confirm that the returned array has a size of one, ensuring no extra extensions
     * are inadvertently added.
     */
    @Test
    void getFileExtensions_arrayLengthIsOne() {
        String[] extensions = provider.getFileExtensions();
        assertEquals(1, extensions.length, "Array length must be exactly one");
    }

    /**
     * Check that the sole element of the array is the empty string, matching the contract
     * of the provider.
     */
    @Test
    void getFileExtensions_elementIsEmptyString() {
        String[] extensions = provider.getFileExtensions();
        assertEquals("", extensions[0], "The only element must be the empty string");
    }

    /**
     * Because the method creates a new array on each invocation, the returned objects
     * must be distinct; this test guards against accidental caching of the same array.
     */
    @Test
    void getFileExtensions_isConsistentAcrossCalls_butDistinctInstances() {
        // Act
        String[] firstCall = provider.getFileExtensions();
        String[] secondCall = provider.getFileExtensions();
        // Assert – the method should return a new array each time (no shared mutable state)
        assertNotSame(firstCall, secondCall, "Each call should return a distinct array instance");
        assertArrayEquals(firstCall, secondCall, "Both arrays should contain the same content");
    }

    /**
     * Ensure that callers cannot corrupt future results by mutating the returned array –
     * each call should provide a fresh copy.
     */
    @Test
    void getFileExtensions_modifyingReturnedArrayDoesNotAffectLaterCalls() {
        // First call and mutate its content
        String[] first = provider.getFileExtensions();
        first[0] = "tampered";
        // Second call should be unaffected
        String[] second = provider.getFileExtensions();
        assertEquals("", second[0], "A later call must return the original empty string, unaffected by previous mutation");
    }
}
