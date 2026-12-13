package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.anyString;

/**
 * Tests {@link ConfigMappings#registerConfigMappings(SmallRyeConfig, Set)}.
 */
public class ConfigMappings_registerConfigMappings_1_SBTest {

    // The configuration property used by {@link ConfigMappings} to control validation of unknown mappings.
    // This constant is not public in the library, so we use the literal value directly.
    private static final String VALIDATE_UNKNOWN_PROPERTY = "smallrye.config.mapping.validate-unknown";

    @Test
    public void testRegisterConfigMappings() {
        /* -------------------------------------------------
         *  1. Empty set – the method must return without
         *     touching the configuration.
         * ------------------------------------------------- */
        SmallRyeConfig emptyConfig = Mockito.mock(SmallRyeConfig.class);
        Set<ConfigMappings.ConfigClassWithPrefix> emptySet = Collections.emptySet();

        ConfigMappings.registerConfigMappings(emptyConfig, emptySet);

        // No call to getOptionalValue should have been made.
        Mockito.verify(emptyConfig, Mockito.never())
               .getOptionalValue(anyString(), eq(Boolean.class));

        /* -------------------------------------------------
         *  2. Non‑empty set – the method must read the
         *     validation flag and forward the mapping class
         *     to the internal processing logic (which we do not
         *     mock here – we only verify the interaction with
         *     the config object).
         * ------------------------------------------------- */
        SmallRyeConfig nonEmptyConfig = Mockito.mock(SmallRyeConfig.class);
        // Simulate the presence of the validation flag (default is true).
        Mockito.when(nonEmptyConfig.getOptionalValue(
                VALIDATE_UNKNOWN_PROPERTY,
                Boolean.class))
               .thenReturn(Optional.of(Boolean.TRUE));

        Set<ConfigMappings.ConfigClassWithPrefix> nonEmptySet = new HashSet<>();
        nonEmptySet.add(new ConfigMappings.ConfigClassWithPrefix(DummyMapping.class, "dummy"));

        ConfigMappings.registerConfigMappings(nonEmptyConfig, nonEmptySet);

        // Verify that the flag was queried exactly once.
        Mockito.verify(nonEmptyConfig, Mockito.times(1))
               .getOptionalValue(VALIDATE_UNKNOWN_PROPERTY,
                                 Boolean.class);
    }

    // Minimal config‑mapping interface required by the registration logic.
    @ConfigMapping(prefix = "dummy")
    interface DummyMapping {
        // No properties – the mere presence of the annotation is enough.
    }
}
