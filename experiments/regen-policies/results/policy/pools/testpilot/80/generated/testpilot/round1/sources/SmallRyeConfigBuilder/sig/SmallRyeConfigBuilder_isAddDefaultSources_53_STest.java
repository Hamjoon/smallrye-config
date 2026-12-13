package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDefaultSources_53_STest {

    @Test
    public void testIsAddDefaultSources() {
        // By default the builder should add default sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be to add default sources", builder.isAddDefaultSources());

        // Disable default sources explicitly
        builder.addDefaultSources(false);
        assertFalse("After disabling, should not add default sources", builder.isAddDefaultSources());

        // Re‑enable default sources
        builder.addDefaultSources(true);
        assertTrue("After re‑enabling, should add default sources again", builder.isAddDefaultSources());

        // Calling the no‑arg method should also enable default sources
        builder.addDefaultSources();
        assertTrue("No‑arg addDefaultSources() must set flag to true", builder.isAddDefaultSources());
    }
}
