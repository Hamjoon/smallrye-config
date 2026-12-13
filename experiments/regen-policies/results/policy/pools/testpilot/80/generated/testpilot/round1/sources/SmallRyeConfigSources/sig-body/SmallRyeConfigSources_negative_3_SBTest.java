package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigSources;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigSources#negative()}.
 */
public class SmallRyeConfigSources_negative_3_SBTest {

    @Test
    public void testNegative() {
        // Mock the SmallRyeConfig – it is not used by the negative() logic, so a simple mock is enough.
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);

        // ---- Scenario 1: underlying source has a negative ordinal -> negative() should be true ----
        SmallRyeConfig.ConfigSourceWithPriority negativeSource = Mockito.mock(SmallRyeConfig.ConfigSourceWithPriority.class);
        Mockito.when(negativeSource.getOrdinal()).thenReturn(-10); // any negative value

        SmallRyeConfigSources negativeWrapper = new SmallRyeConfigSources(mockConfig, negativeSource);
        assertTrue("negative() should return true when the wrapped source has a negative ordinal", negativeWrapper.negative());

        // ---- Scenario 2: underlying source has a non‑negative ordinal -> negative() should be false ----
        SmallRyeConfig.ConfigSourceWithPriority positiveSource = Mockito.mock(SmallRyeConfig.ConfigSourceWithPriority.class);
        Mockito.when(positiveSource.getOrdinal()).thenReturn(100); // any non‑negative value

        SmallRyeConfigSources positiveWrapper = new SmallRyeConfigSources(mockConfig, positiveSource);
        assertFalse("negative() should return false when the wrapped source has a non‑negative ordinal", positiveWrapper.negative());
    }
}
