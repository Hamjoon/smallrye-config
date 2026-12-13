package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import io.smallrye.config.ConfigMappingGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

public class ConfigMappingClass_getClassBytes_4_SBTest {

    // a simple dummy interface used as the class type for the ConfigMappingClass instance
    private static interface DummyConfig {}

    @Test
    public void testGetClassBytes() {
        // expected byte array that the static generator should return
        final byte[] expectedBytes = new byte[] { 10, 20, 30 };

        // mock the static method ConfigMappingGenerator.generate(...)
        try (MockedStatic<ConfigMappingGenerator> mockedGenerator = Mockito.mockStatic(ConfigMappingGenerator.class)) {
            // configure the mock to return the expected bytes for the given arguments
            mockedGenerator.when(() -> ConfigMappingGenerator
                    .generate(DummyConfig.class, DummyConfig.class.getName()))
                    .thenReturn(expectedBytes);

            // create the ConfigMappingClass instance under test
            ConfigMappingClass configMapping = new ConfigMappingClass(DummyConfig.class, DummyConfig.class.getName());

            // invoke the method under test
            byte[] actualBytes = configMapping.getClassBytes();

            // verify that the returned bytes are exactly the ones supplied by the mock
            assertSame("The byte array returned by getClassBytes() should be the one produced by ConfigMappingGenerator",
                    expectedBytes, actualBytes);

            // ensure the static method was called with the correct parameters
            mockedGenerator.verify(() -> ConfigMappingGenerator
                    .generate(DummyConfig.class, DummyConfig.class.getName()));
        }
    }
}
