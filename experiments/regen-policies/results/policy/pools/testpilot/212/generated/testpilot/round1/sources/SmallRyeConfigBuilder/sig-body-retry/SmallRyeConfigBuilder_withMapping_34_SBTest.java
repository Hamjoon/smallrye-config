package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_34_SBTest {

    @ConfigMapping(prefix = "test")
    public interface TestMapping {
        // The property is optional, so the mapping can be created even when the
        // corresponding config key is missing.
        Optional<String> dummy();
    }

    @Test
    public void testWithMapping() {
        // Create a builder and register the mapping class.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withMapping(TestMapping.class);

        // Build the configuration.
        SmallRyeConfig config = builder.build();

        // Retrieve the mapping from the built config. It should be non‑null because
        // the mapping class was registered via withMapping(Class<?>).
        TestMapping mapping = config.getConfigMapping(TestMapping.class);
        assertNotNull("The mapping should be registered and returned by getConfigMapping()", mapping);
    }
}
