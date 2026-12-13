package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddSystemSources_63_SBTest {

    @Test
    public void testSetAddSystemSources() {
        // -----------------------------------------------------------------
        // When system sources are disabled, a known system property must not be
        // resolvable from the built configuration.
        // -----------------------------------------------------------------
        SmallRyeConfigBuilder builderNoSys = new SmallRyeConfigBuilder();
        // verify fluent API returns the same builder instance
        assertSame(builderNoSys, builderNoSys.setAddSystemSources(false));

        SmallRyeConfig configNoSys = builderNoSys.build();
        // java.version is a standard system property; it should be absent
        assertFalse("System property should not be available when addSystemSources is false",
                configNoSys.getOptionalValue("java.version", String.class).isPresent());

        // -----------------------------------------------------------------
        // When system sources are enabled (the default behaviour), the same
        // property must be resolvable.
        // -----------------------------------------------------------------
        SmallRyeConfigBuilder builderWithSys = new SmallRyeConfigBuilder();
        assertSame(builderWithSys, builderWithSys.setAddSystemSources(true));

        SmallRyeConfig configWithSys = builderWithSys.build();
        assertTrue("System property should be available when addSystemSources is true",
                configWithSys.getOptionalValue("java.version", String.class).isPresent());
    }
}
