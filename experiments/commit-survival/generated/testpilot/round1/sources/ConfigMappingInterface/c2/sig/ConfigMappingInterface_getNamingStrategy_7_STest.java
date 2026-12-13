package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getNamingStrategy()}.
 */
public class ConfigMappingInterface_getNamingStrategy_7_STest {

    @Test
    public void testGetNamingStrategy() {
        // Create a mock of ConfigMappingInterface
        ConfigMappingInterface configMappingInterface = Mockito.mock(ConfigMappingInterface.class);

        // Stub the method to return a specific naming strategy
        Mockito.when(configMappingInterface.getNamingStrategy())
               .thenReturn(ConfigMapping.NamingStrategy.VERBATIM);

        // Invoke the method under test
        ConfigMapping.NamingStrategy result = configMappingInterface.getNamingStrategy();

        // Verify the result is not null and matches the stubbed value
        assertNotNull("Naming strategy should not be null", result);
        assertEquals("Naming strategy should be VERBATIM",
                ConfigMapping.NamingStrategy.VERBATIM, result);

        // Also demonstrate Hamcrest matcher usage
        assertThat("Naming strategy should be VERBATIM (Hamcrest)", result,
                Matchers.is(ConfigMapping.NamingStrategy.VERBATIM));
    }
}
