package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConfigMappingContext_constructObject_3_SBTest {

    @Test
    public void testConstructObject() throws Exception {
        // -----------------------------------------------------------------
        // Create an instance of ConfigMappingContext without invoking any
        // constructor.  The real constructors of ConfigMappingContext expect
        // non‑null arguments and therefore throw an exception when we pass
        // only nulls.  Using Unsafe.allocateInstance bypasses the constructor
        // entirely, giving us a usable (though uninitialised) object for the
        // purpose of this unit test.
        // -----------------------------------------------------------------
        // Obtain the Unsafe instance (theUnsafe is a private static field).
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field theUnsafeField = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafeField.setAccessible(true);
        Object unsafe = theUnsafeField.get(null);
        // invoke allocateInstance(Class<?>) -> Object
        java.lang.reflect.Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
        ConfigMappingContext context = (ConfigMappingContext) allocateInstance.invoke(unsafe, ConfigMappingContext.class);

        // -----------------------------------------------------------------
        // Invoke the method under test.
        // -----------------------------------------------------------------
        Object creator = context.constructObject("my.path");
        assertNotNull("ObjectCreator should not be null", creator);

        // -----------------------------------------------------------------
        // Verify that the internal path stored in the ObjectCreator matches
        // the argument we supplied.
        // -----------------------------------------------------------------
        Field pathField = creator.getClass().getDeclaredField("path");
        pathField.setAccessible(true);
        String actualPath = (String) pathField.get(creator);
        assertEquals("my.path", actualPath);
    }
}
