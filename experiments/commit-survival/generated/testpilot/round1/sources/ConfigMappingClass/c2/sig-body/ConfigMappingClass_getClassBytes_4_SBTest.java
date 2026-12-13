package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import io.smallrye.config.ConfigMappingGenerator;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.junit.Assert.assertArrayEquals;
import static org.mockito.ArgumentMatchers.eq;

public class ConfigMappingClass_getClassBytes_4_SBTest {

    @Test
    public void testGetClassBytes() {
        // Arrange: prepare dummy inputs and expected output
        Class<?> dummyClass = String.class;               // any class will do
        String dummyInterfaceName = "com.example.Dummy";
        byte[] expectedBytes = new byte[] { 0x01, 0x02, 0x03 };

        // Mock the static ConfigMappingGenerator.generate method
        try (MockedStatic<ConfigMappingGenerator> mockedGenerator = Mockito.mockStatic(ConfigMappingGenerator.class)) {
            mockedGenerator.when(() -> ConfigMappingGenerator.generate(eq(dummyClass), eq(dummyInterfaceName)))
                           .thenReturn(expectedBytes);

            // Act: create the ConfigMappingClass instance and invoke getClassBytes()
            ConfigMappingClass configMapping = new ConfigMappingClass(dummyClass, dummyInterfaceName);
            byte[] actualBytes = configMapping.getClassBytes();

            // Assert: the returned bytes are exactly the ones produced by the generator
            assertArrayEquals("The byte array returned by getClassBytes() should match the generator output",
                              expectedBytes, actualBytes);

            // Verify that the static method was called exactly once with the expected arguments
            mockedGenerator.verify(() -> ConfigMappingGenerator.generate(eq(dummyClass), eq(dummyInterfaceName)));
        }
    }
}
