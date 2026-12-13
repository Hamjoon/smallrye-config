package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigMappings_registerConfigMappings_1_SBTest {

    @Test
    public void testRegisterConfigMappings() throws Exception {
        // ----- Scenario 1: empty config class set -----
        SmallRyeConfig mockConfigEmpty = mock(SmallRyeConfig.class);
        Set<ConfigClassWithPrefix> emptySet = Collections.emptySet();

        // Should not touch the config at all because the set is empty
        ConfigMappings.registerConfigMappings(mockConfigEmpty, emptySet);
        verifyNoInteractions(mockConfigEmpty);

        // ----- Scenario 2: non‑empty config class set -----
        SmallRyeConfig mockConfig = mock(SmallRyeConfig.class);
        // Simulate the property being present and set to false
        when(mockConfig.getOptionalValue(ConfigMappings.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN,
                Boolean.class)).thenReturn(Optional.of(Boolean.FALSE));

        // Create a dummy ConfigClassWithPrefix (the actual content is irrelevant for this test)
        ConfigClassWithPrefix dummy = mock(ConfigClassWithPrefix.class);
        Set<ConfigClassWithPrefix> nonEmptySet = new HashSet<>();
        nonEmptySet.add(dummy);

        // Invoke the method under test
        ConfigMappings.registerConfigMappings(mockConfig, nonEmptySet);

        // Verify that the config was queried for the validation flag exactly once
        verify(mockConfig, times(1)).getOptionalValue(
                ConfigMappings.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN, Boolean.class);

        // No further interactions are required for this unit test; the internal
        // mapping logic is exercised indirectly, and the absence of exceptions
        // indicates successful handling of the supplied flag.
    }
}
