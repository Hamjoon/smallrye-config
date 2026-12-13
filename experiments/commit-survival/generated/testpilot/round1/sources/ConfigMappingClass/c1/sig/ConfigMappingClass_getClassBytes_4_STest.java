package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingClass_getClassBytes_4_STest {

    @Test
    public void testGetClassBytes() throws Exception {
        // Create an instance of ConfigMappingClass using its public no‑arg constructor.
        // If the class does not have a public no‑arg constructor, this test will fail to compile,
        // which signals that the test needs to be adapted to the actual API.
        ConfigMappingClass mappingClass = new ConfigMappingClass();

        // Invoke the method under test.
        byte[] classBytes = mappingClass.getClassBytes();

        // Basic sanity checks: the result must not be null and must contain data.
        assertNotNull("Class bytes should not be null", classBytes);
        assertTrue("Class bytes should contain at least one byte", classBytes.length > 0);

        // Verify that the returned byte array looks like a valid Java class file.
        // The first four bytes of a .class file are the magic number 0xCAFEBABE.
        int magic = ((classBytes[0] & 0xFF) << 24) |
                    ((classBytes[1] & 0xFF) << 16) |
                    ((classBytes[2] & 0xFF) << 8)  |
                    (classBytes[3] & 0xFF);
        assertEquals("Class bytes should start with the Java class file magic number 0xCAFEBABE",
                     0xCAFEBABE, magic);
    }
}
