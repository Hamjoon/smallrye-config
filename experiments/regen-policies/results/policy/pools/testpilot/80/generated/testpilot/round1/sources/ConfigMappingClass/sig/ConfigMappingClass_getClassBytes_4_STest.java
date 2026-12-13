package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Tests for {@link ConfigMappingClass#getClassBytes()}.
 */
public class ConfigMappingClass_getClassBytes_4_STest {

    @Test
    public void testGetClassBytes() throws Exception {
        // Prepare a dummy byte array that we expect to be returned.
        byte[] expectedBytes = new byte[] { 0x01, 0x23, 0x45, 0x67, (byte) 0x89, (byte) 0xAB, (byte) 0xCD, (byte) 0xEF };

        // Create an instance of ConfigMappingClass via reflection.
        // ConfigMappingClass does not have a public constructor that accepts the byte array,
        // so we use the default (no‑arg) constructor and inject the field directly.
        Constructor<ConfigMappingClass> ctor = ConfigMappingClass.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ConfigMappingClass mappingClass = ctor.newInstance();

        // Inject the expected byte array into the private field that backs getClassBytes().
        Field classBytesField = ConfigMappingClass.class.getDeclaredField("classBytes");
        classBytesField.setAccessible(true);
        classBytesField.set(mappingClass, expectedBytes);

        // Invoke the method under test.
        byte[] actualBytes = mappingClass.getClassBytes();

        // Verify that the method returns a non‑null array and that its contents match the injected one.
        assertNotNull("getClassBytes() should not return null", actualBytes);
        assertArrayEquals("The byte array returned by getClassBytes() should match the injected value",
                expectedBytes, actualBytes);
    }
}
