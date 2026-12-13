package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConfigMappingContext_constructObject_3_SBTest {

    @Test
    public void testConstructObject() throws Exception {
        // Obtain a (non‑public) constructor of ConfigMappingContext and instantiate it with nulls.
        Constructor<?>[] constructors = ConfigMappingContext.class.getDeclaredConstructors();
        assertTrue("ConfigMappingContext should have at least one constructor", constructors.length > 0);
        Constructor<?> ctor = constructors[0];
        ctor.setAccessible(true);
        Object[] args = new Object[ctor.getParameterCount()]; // all null
        ConfigMappingContext context = (ConfigMappingContext) ctor.newInstance(args);

        // Invoke the method under test.
        Object creator = context.constructObject("my.path");
        assertNotNull("ObjectCreator should not be null", creator);

        // Verify that the internal path stored in the ObjectCreator matches the argument.
        Field pathField = creator.getClass().getDeclaredField("path");
        pathField.setAccessible(true);
        String actualPath = (String) pathField.get(creator);
        assertEquals("my.path", actualPath);
    }
}
