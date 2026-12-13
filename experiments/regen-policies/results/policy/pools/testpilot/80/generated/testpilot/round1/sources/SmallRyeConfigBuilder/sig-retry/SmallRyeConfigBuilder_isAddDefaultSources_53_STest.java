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

        // Calling the no‑arg method should also enable default sources (idempotent)
        builder.addDefaultSources();
        assertTrue("No‑arg addDefaultSources() must keep flag true", builder.isAddDefaultSources());
    }
}
