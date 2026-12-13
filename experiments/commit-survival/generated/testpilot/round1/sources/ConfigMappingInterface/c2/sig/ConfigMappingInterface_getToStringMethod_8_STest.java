package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getToStringMethod()}.
 */
public class ConfigMappingInterface_getToStringMethod_8_STest {

    @Test
    public void testGetToStringMethod() {
        // -----------------------------------------------------------------
        // Create a minimal configuration interface annotated with @ConfigMapping.
        // The interface does not declare any custom @ToString behaviour, so
        // the implementation should fall back to the default strategy.
        // -----------------------------------------------------------------
        @ConfigMapping(prefix = "dummy")
        interface DummyConfig {
            // no methods – the content is irrelevant for this test
        }

        // Mock the collaborators required by the ConfigMappingInterface ctor.
        ConfigMapping configMapping = Mockito.mock(ConfigMapping.class);
        ConfigMessages messages = Mockito.mock(ConfigMessages.class);

        // -----------------------------------------------------------------
        // Build the ConfigMappingInterface instance for the dummy interface.
        // The constructor used here matches the one present in SmallRye Config:
        //   ConfigMappingInterface(Class<?> configClass,
        //                          ConfigMapping configMapping,
        //                          ConfigMessages messages)
        // -----------------------------------------------------------------
        ConfigMappingInterface cmi = new ConfigMappingInterface(DummyConfig.class,
                                                                configMapping,
                                                                messages);

        // -----------------------------------------------------------------
        // Invoke the method under test.
        // -----------------------------------------------------------------
        ConfigMappingInterface.ToStringMethod toStringMethod = cmi.getToStringMethod();

        // -----------------------------------------------------------------
        // Verify that a non‑null value is returned and that it corresponds to
        // the default strategy (the expected behaviour when no explicit
        // @ToString annotation is present on the configuration interface).
        // -----------------------------------------------------------------
        assertNotNull("The ToStringMethod should never be null", toStringMethod);
        assertEquals("When no custom @ToString is defined, the default method must be used",
                     ConfigMappingInterface.ToStringMethod.DEFAULT,
                     toStringMethod);
    }
}
