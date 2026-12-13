package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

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

        // ----- wrap the ConfigSources in ConfigSourceWithPriority objects -----
        ConfigSourceWithPriority negativeWrapper = Mockito.mock(ConfigSourceWithPriority.class);
        Mockito.when(negativeWrapper.getConfigSource()).thenReturn(negativeSource);

        ConfigSourceWithPriority positiveWrapper = Mockito.mock(ConfigSourceWithPriority.class);
        Mockito.when(positiveWrapper.getConfigSource()).thenReturn(positiveSource);

        // ----- config that contains both a positive and a negative source -----
        List<ConfigSourceWithPriority> listWithNegative = Arrays.asList(positiveWrapper, negativeWrapper);
        SmallRyeConfigSources sourcesWithNegative = new SmallRyeConfigSources(listWithNegative, false);
        assertTrue("negative() should return true when any ConfigSource has a negative ordinal",
                sourcesWithNegative.negative());

        // ----- config that contains only non‑negative sources -----
        List<ConfigSourceWithPriority> listAllPositive = Collections.singletonList(positiveWrapper);
        SmallRyeConfigSources sourcesAllPositive = new SmallRyeConfigSources(listAllPositive, false);
        assertFalse("negative() should return false when no ConfigSource has a negative ordinal",
                sourcesAllPositive.negative());
    }
}
