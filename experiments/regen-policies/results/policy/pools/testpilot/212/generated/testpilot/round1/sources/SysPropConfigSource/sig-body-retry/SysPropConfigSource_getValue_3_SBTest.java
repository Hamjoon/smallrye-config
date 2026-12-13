package io.smallrye.config;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link SysPropConfigSource#getValue(String)}.
 *
 * The original test tried to stub the private {@code getSystemProperty} method,
 * which is not possible with plain Mockito.  Instead we set a real system
 * property and verify the behaviour of {@code getValue}.  The verification of
 * the private method call is removed because it cannot be observed directly.
 */
public class SysPropConfigSource_getValue_3_SBTest {

    private static final String PROP_NAME = "my.prop";
    private static final String PROP_VALUE = "myValue";

    private SysPropConfigSource source;

    @Before
    public void setUp() throws Exception {
        // Create a real instance (using reflection in case the constructor is not public)
        source = SysPropConfigSource.class
                .getDeclaredConstructor()
                .newInstance();

        // Ensure the system property is present for the positive test case
        System.setProperty(PROP_NAME, PROP_VALUE);
    }

    @After
    public void tearDown() throws Exception {
        // Clean up the system property to avoid side‑effects on other tests
        System.clearProperty(PROP_NAME);
    }

    @Test
    public void testGetValue() throws Exception {
        // --------------------------------------------------------------------
        // 1. When the property name starts with '%' and hasProfiledName is false,
        //    getValue must return null without trying to read the system property.
        // --------------------------------------------------------------------
        Field profiledField = SysPropConfigSource.class.getDeclaredField("hasProfiledName");
        profiledField.setAccessible(true);
        profiledField.set(source, false); // ensure the flag is false

        assertNull("Property name starting with '%' should return null when hasProfiledName is false",
                source.getValue("%" + PROP_NAME));

        // --------------------------------------------------------------------
        // 2. For a normal property name (or when hasProfiledName is true) the
        //    method must delegate to the system property and return its value.
        // --------------------------------------------------------------------
        // Reset the flag to true to avoid the early‑return path
        profiledField.set(source, true);

        String result = source.getValue(PROP_NAME);
        assertEquals("The value should be read from the system properties", PROP_VALUE, result);
    }
}
