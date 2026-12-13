package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;

import static org.junit.Assert.assertSame;

/**
 * Test that {@link ConfigMappingClass#getInterfaceType()} returns the exact interface that was
 * supplied to the {@link ConfigMappingClass} constructor.
 *
 * The {@code DummyConfig} interface must be a valid SmallRye Config mapping, i.e. it has to be
 * annotated with {@link ConfigMapping}. Without this annotation the {@link ConfigMappingClass}
 * constructor throws an {@link IllegalArgumentException} (see the original failure).
 */
public class ConfigMappingClass_getInterfaceType_2_STest {

    // A simple dummy configuration interface for testing purposes.
    // It is annotated with @ConfigMapping so that ConfigMappingClass can be instantiated.
    @ConfigMapping(prefix = "dummy")
    interface DummyConfig {
        String value();
    }

    @Test
    public void testGetInterfaceType() {
        // Create a ConfigMappingClass instance for the dummy interface
        ConfigMappingClass mappingClass = new ConfigMappingClass(DummyConfig.class);

        // Retrieve the interface type via the method under test
        Class<?> interfaceType = mappingClass.getInterfaceType();

        // Verify that the returned type matches the one we supplied
        assertSame(
                "The interface type returned should be the same as the one supplied to the constructor",
                DummyConfig.class,
                interfaceType);
    }
}
