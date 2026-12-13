package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Arrays;
import java.util.Collections;

/**
 * Tests for {@link SmallRyeConfigSources#negative()}.
 */
public class SmallRyeConfigSources_negative_3_STest {

    @Test
    public void testNegative() {
        // ----- set‑up a ConfigSource with a negative ordinal -----
        ConfigSource negativeSource = Mockito.mock(ConfigSource.class);
        Mockito.when(negativeSource.getOrdinal()).thenReturn(-10);

        // ----- set‑up a ConfigSource with a normal (non‑negative) ordinal -----
        ConfigSource positiveSource = Mockito.mock(ConfigSource.class);
        Mockito.when(positiveSource.getOrdinal()).thenReturn(300);

        // ----- config that contains both a positive and a negative source -----
        SmallRyeConfig configWithNegative = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(configWithNegative.getConfigSources())
               .thenReturn(Arrays.asList(positiveSource, negativeSource));

        SmallRyeConfigSources sourcesWithNegative = new SmallRyeConfigSources(configWithNegative);
        assertTrue("negative() should return true when any ConfigSource has a negative ordinal",
                sourcesWithNegative.negative());

        // ----- config that contains only non‑negative sources -----
        SmallRyeConfig configAllPositive = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(configAllPositive.getConfigSources())
               .thenReturn(Collections.singletonList(positiveSource));

        SmallRyeConfigSources sourcesAllPositive = new SmallRyeConfigSources(configAllPositive);
        assertFalse("negative() should return false when no ConfigSource has a negative ordinal",
                sourcesAllPositive.negative());
    }
}
