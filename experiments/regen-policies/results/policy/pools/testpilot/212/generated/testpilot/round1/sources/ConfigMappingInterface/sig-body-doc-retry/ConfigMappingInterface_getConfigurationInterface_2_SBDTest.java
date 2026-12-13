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
        assertEquals("The prefix must be the one defined on the annotation", "my", first.getPrefix());

        // The method should cache the result – a second call must return the same instance
        ConfigMappingInterface second = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        assertSame("Subsequent calls must return the cached ConfigMappingInterface instance", first, second);

        // Negative case: a plain interface must still return a ConfigMappingInterface,
        // but its @ConfigMapping annotation (and therefore its prefix) must be null
        ConfigMappingInterface notConfig = ConfigMappingInterface.getConfigurationInterface(NotAConfig.class);
        assertNotNull("A ConfigMappingInterface is always created, even for non‑@ConfigMapping interfaces", notConfig);
        assertNull("Non‑@ConfigMapping interfaces must have a null prefix", notConfig.getPrefix());
        assertNull("Non‑@ConfigMapping interfaces must have a null ConfigMapping annotation",
                notConfig.getConfigMappingAnnotation());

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
