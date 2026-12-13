package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SysPropConfigSource#getValue(String)}.
 */
public class SysPropConfigSource_getValue_3_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // Create a real instance (using reflection in case the constructor is not public)
        SysPropConfigSource real = SysPropConfigSource.class
                .getDeclaredConstructor()
                .newInstance();

        // Spy the instance so we can stub the protected getSystemProperty method
        SysPropConfigSource source = Mockito.spy(real);

        // Stub getSystemProperty to return a known value for a specific key
        Mockito.doReturn("myValue").when(source).getSystemProperty("my.prop");

        // --------------------------------------------------------------------
        // 1. When the property name starts with '%' and hasProfiledName is false,
        //    getValue must return null without delegating to getSystemProperty.
        // --------------------------------------------------------------------
        Field profiledField = SysPropConfigSource.class.getDeclaredField("hasProfiledName");
        profiledField.setAccessible(true);
        profiledField.set(source, false); // ensure the flag is false

        assertNull("Property name starting with '%' should return null when hasProfiledName is false",
                source.getValue("%my.prop"));

        // Verify that getSystemProperty was NOT called for the profiled name
        Mockito.verify(source, Mockito.never()).getSystemProperty("%my.prop");

        // --------------------------------------------------------------------
        // 2. For a normal property name (or when hasProfiledName is true) the
        //    method must delegate to getSystemProperty and return its result.
        // --------------------------------------------------------------------
        // Reset the flag to true to avoid the early‑return path
        profiledField.set(source, true);

        String result = source.getValue("my.prop");
        assertEquals("myValue", result);

        // Verify delegation
        Mockito.verify(source, Mockito.times(1)).getSystemProperty("my.prop");
    }
}
