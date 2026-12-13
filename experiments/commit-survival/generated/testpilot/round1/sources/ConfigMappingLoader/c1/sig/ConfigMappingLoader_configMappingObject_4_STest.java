package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingLoader#configMappingObject(Class, ConfigMappingContext)}.
 */
public class ConfigMappingLoader_configMappingObject_4_STest {

    // A minimal config‑mapping interface used for the non‑null context test.
    @ConfigMapping(prefix = "dummy")
    public interface DummyConfig {
        String value();
    }

    @Test
    public void testConfigMappingObject() {
        // --------------------------------------------------------------------
        // 1. Null interface type should result in a NullPointerException.
        // --------------------------------------------------------------------
        try {
            ConfigMappingLoader.configMappingObject(null, Mockito.mock(ConfigMappingContext.class));
            fail("Expected NullPointerException when interface type is null");
        } catch (NullPointerException expected) {
            // expected – nothing to do
        }

        // --------------------------------------------------------------------
        // 2. Null ConfigMappingContext should also result in a NullPointerException.
        // --------------------------------------------------------------------
        try {
            ConfigMappingLoader.configMappingObject(DummyConfig.class, null);
            fail("Expected NullPointerException when ConfigMappingContext is null");
        } catch (NullPointerException expected) {
            // expected – nothing to do
        }
    }
}
