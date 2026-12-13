package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingClass_getClassBytes_4_STest {

    /**
     * A minimal dummy class used only to satisfy the {@code ConfigMappingClass}
     * constructor that expects a {@code Class<?>} argument.
     */
    public static class DummyConfig {
        // No members required – the class is only a placeholder.
    }

    @Test
    public void testGetClassBytes() throws Exception {
        // ConfigMappingClass does not have a public no‑arg constructor.
        // It requires the target class for which the mapping class should be generated.
        ConfigMappingClass mappingClass = new ConfigMappingClass(DummyConfig.class);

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
