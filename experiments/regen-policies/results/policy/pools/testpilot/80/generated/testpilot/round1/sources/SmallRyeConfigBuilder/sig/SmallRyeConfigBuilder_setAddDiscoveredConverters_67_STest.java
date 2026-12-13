package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.Converters;
import java.time.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDiscoveredConverters_67_STest {

    @Test
    public void testSetAddDiscoveredConverters() {
        // 1. Builder with discovered converters disabled
        SmallRyeConfigBuilder builderNoConverters = new SmallRyeConfigBuilder()
                .setAddDiscoveredConverters(false);
        SmallRyeConfig configNoConverters = builderNoConverters.build();

        // The Duration converter is normally discovered via ServiceLoader.
        // With discovery disabled it must be absent.
        assertNull("Converter for Duration should be null when discovery is disabled",
                Converters.getConverter(Duration.class, configNoConverters));

        // 2. Builder with discovered converters enabled (default behaviour)
        SmallRyeConfigBuilder builderWithConverters = new SmallRyeConfigBuilder()
                .setAddDiscoveredConverters(true);
        SmallRyeConfig configWithConverters = builderWithConverters.build();

        // The same converter should now be present.
        assertNotNull("Converter for Duration should be present when discovery is enabled",
                Converters.getConverter(Duration.class, configWithConverters));
    }
}
