package io.smallrye.config;

import org.junit.jupiter.api.*;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DotEnvConfigSourceProvider_getFileExtensions_Test {

    /**
     * The {@code getFileExtensions()} method is {@code protected} and returns a
     * single‑element array containing an empty string. This test verifies the
     * contract without accessing any private members of the class hierarchy.
     */
    @Test
    void getFileExtensions_returnsSingleEmptyString() throws Exception {
        // Arrange – create an instance using the public constructor
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        // Act – invoke the protected method via reflection
        Method method = DotEnvConfigSourceProvider.class.getDeclaredMethod("getFileExtensions");
        method.setAccessible(true);
        String[] extensions = (String[]) method.invoke(provider);
        // Assert – the array must contain exactly one element and that element must be the empty string
        assertNotNull(extensions, "Returned array must not be null");
        assertEquals(1, extensions.length, "Array length should be 1");
        assertEquals("", extensions[0], "The sole element must be an empty string");
        // Additional sanity check: a second invocation returns an equal array (no state is kept)
        String[] secondCall = (String[]) method.invoke(provider);
        assertArrayEquals(extensions, secondCall, "Subsequent calls should return an equal array");
    }

    /**
     * Ensure that each invocation of {@code getFileExtensions()} returns a
     * *new* array instance (i.e., successive calls are not the same object).
     */
    @Test
    void getFileExtensions_returnsDifferentArrayInstancesOnSuccessiveCalls() throws Exception {
        // Arrange
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        Method method = DotEnvConfigSourceProvider.class.getDeclaredMethod("getFileExtensions");
        method.setAccessible(true);
        // Act – invoke twice
        String[] firstCall = (String[]) method.invoke(provider);
        String[] secondCall = (String[]) method.invoke(provider);
        // Assert – arrays are equal in content but not the same reference
        assertArrayEquals(firstCall, secondCall, "Both calls should return arrays with identical content");
        assertNotSame(firstCall, secondCall, "Each call must allocate a new array instance");
    }
}
