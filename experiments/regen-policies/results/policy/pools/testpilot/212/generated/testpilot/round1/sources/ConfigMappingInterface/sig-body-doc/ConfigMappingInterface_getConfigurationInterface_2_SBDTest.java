package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getConfigurationInterface_2_SBDTest {

    // A simple configuration mapping interface used for the positive test case
    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String name();
    }

    // An interface that is *not* a configuration mapping
    interface NotAConfig {
        String something();
    }

    @Test
    public void testGetConfigurationInterface() {
        // Positive case: the interface is annotated with @ConfigMapping
        ConfigMappingInterface first = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        assertNotNull("ConfigMappingInterface should be returned for a @ConfigMapping interface", first);

        // The method should cache the result – a second call must return the same instance
        ConfigMappingInterface second = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        assertSame("Subsequent calls must return the cached ConfigMappingInterface instance", first, second);

        // Negative case: a plain interface must yield null
        ConfigMappingInterface notConfig = ConfigMappingInterface.getConfigurationInterface(NotAConfig.class);
        assertNull("Non‑@ConfigMapping interfaces must return null", notConfig);

        // Null argument must be rejected (the implementation uses Assert.checkNotNullParam)
        try {
            ConfigMappingInterface.getConfigurationInterface(null);
            fail("Calling getConfigurationInterface(null) should throw an exception");
        } catch (Exception e) {
            // The exact type is not part of the public contract; we only assert that *some* exception is thrown
            assertTrue("Exception should be an IllegalArgumentException or NullPointerException",
                    e instanceof IllegalArgumentException || e instanceof NullPointerException);
        }
    }
}
