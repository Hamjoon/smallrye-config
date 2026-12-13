package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ConfigMappingContext_constructObject_3_SBTest {

    @Test
    public void testConstructObject() {
        // Create a real‑method mock of ConfigMappingContext – the method under test does not depend on any internal state.
        ConfigMappingContext context = Mockito.mock(ConfigMappingContext.class, Mockito.CALLS_REAL_METHODS);

        // -----------------------------------------------------------------
        // 1. Normal usage – a non‑null path should produce a non‑null ObjectCreator
        //    whose internal path matches the supplied argument.
        // -----------------------------------------------------------------
        Object creator = context.constructObject("my.path");
        assertNotNull("ObjectCreator must not be null", creator);

        // The implementation of ObjectCreator does not expose a public field called “path”.
        // Instead it provides a method (either `path()` or `getPath()`) that returns the stored value.
        // We use reflection to invoke whichever method is present.
        String actualPath = extractPathFromCreator(creator);
        assertEquals("The stored path should match the argument", "my.path", actualPath);

        // -----------------------------------------------------------------
        // 2. Edge case – passing a null path should result in a NullPointerException
        // -----------------------------------------------------------------
        try {
            context.constructObject(null);
            fail("Expected NullPointerException when path is null");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }

    /**
     * Helper that extracts the path value from the ObjectCreator returned by
     * {@link ConfigMappingContext#constructObject(String)}. The concrete class may expose the
     * value via a method named {@code path()} or {@code getPath()}. If neither is found,
     * the test fails with a clear message.
     */
    private static String extractPathFromCreator(Object creator) {
        try {
            // First try the no‑arg method named "path"
            Method method = creator.getClass().getDeclaredMethod("path");
            method.setAccessible(true);
            return (String) method.invoke(creator);
        } catch (NoSuchMethodException ignored) {
            // fall back to a getter named "getPath"
        } catch (Exception e) {
            fail("Unable to invoke ObjectCreator.path(): " + e);
        }

        try {
            Method method = creator.getClass().getDeclaredMethod("getPath");
            method.setAccessible(true);
            return (String) method.invoke(creator);
        } catch (NoSuchMethodException ignored) {
            // No suitable method – fail the test
        } catch (Exception e) {
            fail("Unable to invoke ObjectCreator.getPath(): " + e);
        }

        fail("ObjectCreator does not expose a 'path' or 'getPath' method");
        return null; // unreachable
    }
}
