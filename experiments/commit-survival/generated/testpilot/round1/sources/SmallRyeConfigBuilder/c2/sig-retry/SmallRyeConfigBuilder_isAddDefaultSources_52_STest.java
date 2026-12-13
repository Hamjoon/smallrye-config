package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDefaultSources_52_STest {

    @Test
    public void testIsAddDefaultSources() {
        // By default the builder should add default sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be to add default sources", builder.isAddDefaultSources());

        // After disabling default sources the flag must be false
        builder.addDefaultSources(false);
        assertFalse("Flag must be false after addDefaultSources(false)", builder.isAddDefaultSources());

        // Re‑enabling default sources must set the flag back to true
        builder.addDefaultSources(true);
        assertTrue("Flag must be true after addDefaultSources(true)", builder.isAddDefaultSources());
    }
}
