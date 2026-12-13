package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDefaultSources_53_SBTest {

    @Test
    public void testIsAddDefaultSources() {
        // By default the builder should add default sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be to add default sources", builder.isAddDefaultSources());

        // Calling addDefaultSources() explicitly should keep the flag true
        SmallRyeConfigBuilder returned = builder.addDefaultSources();
        assertSame("addDefaultSources() should return the same builder instance", builder, returned);
        assertTrue("After calling addDefaultSources(), flag should still be true", builder.isAddDefaultSources());

        // The builder does not provide a method to disable default sources directly.
        // Verify that the flag remains true after a second call.
        builder.addDefaultSources();
        assertTrue("Flag should remain true after repeated calls", builder.isAddDefaultSources());
    }
}
