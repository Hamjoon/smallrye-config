package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_34_SBTest {

    @ConfigMapping(prefix = "test")
    public interface TestMapping {
        // No properties are required for this test; the presence of the interface is enough.
        String dummy();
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
