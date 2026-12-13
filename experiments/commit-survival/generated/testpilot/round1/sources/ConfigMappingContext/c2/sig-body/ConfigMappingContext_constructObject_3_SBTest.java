package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConfigMappingContext_constructObject_3_SBTest {

    @Test
    public void testConstructObject() {
        // Create a real‑method mock of ConfigMappingContext – the method under test does not depend on any internal state.
        ConfigMappingContext context = Mockito.mock(ConfigMappingContext.class, Mockito.CALLS_REAL_METHODS);

        // -----------------------------------------------------------------
        // 1. Normal usage – a non‑null path should produce a non‑null ObjectCreator
        //    whose internal path field matches the supplied argument.
        // -----------------------------------------------------------------
        Object creator = context.constructObject("my.path");
        assertNotNull("ObjectCreator must not be null", creator);

        try {
            Field pathField = creator.getClass().getDeclaredField("path");
            pathField.setAccessible(true);
            String actualPath = (String) pathField.get(creator);
            assertEquals("The stored path should match the argument", "my.path", actualPath);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to inspect ObjectCreator.path via reflection: " + e);
        }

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
}
