package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDefaultSources_52_STest {

    @Test
    public void testIsAddDefaultSources() {
        // By default the builder should add the default sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be to add default sources", builder.isAddDefaultSources());

        // The no‑arg addDefaultSources() method only enables the flag (it is already true by default)
        builder.addDefaultSources();
        assertTrue("After calling addDefaultSources() the flag should still be true", builder.isAddDefaultSources());
    }
}
