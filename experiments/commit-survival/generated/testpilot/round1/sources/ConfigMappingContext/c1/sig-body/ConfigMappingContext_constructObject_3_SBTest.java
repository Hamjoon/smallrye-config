package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigMappingContext#constructObject(String)}.
 */
public class ConfigMappingContext_constructObject_3_SBTest {

    @Test
    public void testConstructObject() throws Exception {
        // -----------------------------------------------------------------
        // Obtain a ConfigMappingContext instance (the class does not expose a
        // public constructor, so we use reflection to create one).
        // -----------------------------------------------------------------
        Constructor<ConfigMappingContext> ctor = ConfigMappingContext.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ConfigMappingContext context = ctor.newInstance();

        // -----------------------------------------------------------------
        // Invoke the method under test.
        // -----------------------------------------------------------------
        ConfigMappingContext.ObjectCreator<?> creator = context.constructObject("my.test.path");

        // -----------------------------------------------------------------
        // Basic sanity checks.
        // -----------------------------------------------------------------
        assertNotNull("ObjectCreator must not be null", creator);
        assertEquals("Returned type must be the inner ObjectCreator class",
                ConfigMappingContext.ObjectCreator.class, creator.getClass());

        // -----------------------------------------------------------------
        // Verify that the path supplied to constructObject is stored inside
        // the ObjectCreator. The field is private, so we access it via reflection.
        // -----------------------------------------------------------------
        Field pathField = creator.getClass().getDeclaredField("path");
        pathField.setAccessible(true);
        String storedPath = (String) pathField.get(creator);
        assertEquals("The stored path must match the argument passed to constructObject",
                "my.test.path", storedPath);

        // -----------------------------------------------------------------
        // Additional check: constructing with an empty string should store an
        // empty path without throwing.
        // -----------------------------------------------------------------
        ConfigMappingContext.ObjectCreator<?> emptyCreator = context.constructObject("");
        assertNotNull("ObjectCreator for empty path must not be null", emptyCreator);
        Field emptyPathField = emptyCreator.getClass().getDeclaredField("path");
        emptyPathField.setAccessible(true);
        String emptyPath = (String) emptyPathField.get(emptyCreator);
        assertEquals("Empty path must be stored as an empty string", "", emptyPath);
    }
}
