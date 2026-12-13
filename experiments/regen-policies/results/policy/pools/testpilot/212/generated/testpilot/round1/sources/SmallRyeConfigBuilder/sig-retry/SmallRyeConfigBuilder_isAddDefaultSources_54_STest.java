package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDefaultSources_54_STest {

    @Test
    public void testIsAddDefaultSources() {
        // The builder does NOT add default sources unless explicitly enabled
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertFalse("By default the builder should NOT add default sources", builder.isAddDefaultSources());

        // Enable adding default sources and verify the flag changes
        builder.setAddDefaultSources(true);
        assertTrue("After enabling, the builder should add default sources", builder.isAddDefaultSources());

        // Disable again and verify the flag changes back
        builder.setAddDefaultSources(false);
        assertFalse("After disabling again, the builder should NOT add default sources", builder.isAddDefaultSources());
    }
}
