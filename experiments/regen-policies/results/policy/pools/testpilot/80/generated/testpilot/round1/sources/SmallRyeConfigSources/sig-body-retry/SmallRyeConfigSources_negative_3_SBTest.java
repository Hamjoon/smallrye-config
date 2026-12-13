package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigSources;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfigSources#negative()}.
 */
public class SmallRyeConfigSources_negative_3_SBTest {

    @Test
    public void testNegative() {
        // Mock the SmallRyeConfig – it is not used by the negative() logic, so a simple mock is enough.
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);

        // ---- Scenario 1: underlying source has a negative ordinal -> negative() should be true ----
        SmallRyeConfig.ConfigSourceWithPriority negativeSource = new SmallRyeConfig.ConfigSourceWithPriority() {
            @Override
            public String getName() {
                return "negativeSource";
            }

            @Override
            public int getOrdinal() {
                return -10; // any negative value
            }

            @Override
            public String getValue(String key) {
                return null;
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }
        };

        List<SmallRyeConfig.ConfigSourceWithPriority> negativeList = Collections.singletonList(negativeSource);
        SmallRyeConfigSources negativeWrapper = new SmallRyeConfigSources(mockConfig, negativeList);
        assertTrue("negative() should return true when the wrapped source has a negative ordinal",
                negativeWrapper.negative());

        // ---- Scenario 2: underlying source has a non‑negative ordinal -> negative() should be false ----
        SmallRyeConfig.ConfigSourceWithPriority positiveSource = new SmallRyeConfig.ConfigSourceWithPriority() {
            @Override
            public String getName() {
                return "positiveSource";
            }

            @Override
            public int getOrdinal() {
                return 100; // any non‑negative value
            }

            @Override
            public String getValue(String key) {
                return null;
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }
        };

        List<SmallRyeConfig.ConfigSourceWithPriority> positiveList = Collections.singletonList(positiveSource);
        SmallRyeConfigSources positiveWrapper = new SmallRyeConfigSources(mockConfig, positiveList);
        assertFalse("negative() should return false when the wrapped source has a non‑negative ordinal",
                positiveWrapper.negative());
    }
}
