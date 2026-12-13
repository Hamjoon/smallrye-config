package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link ConfigMappingInterface#getNested()}.
 */
public class ConfigMappingInterface_getNested_13_STest {

    @Test
    public void testGetNested() {
        // Create a mock ConfigMappingInterface that will be used as a nested element.
        ConfigMappingInterface nested = Mockito.mock(ConfigMappingInterface.class);

        // Prepare the list that the implementation will return.
        List<ConfigMappingInterface> expectedNested = new ArrayList<>();
        expectedNested.add(nested);

        // Minimal concrete implementation of ConfigMappingInterface that returns the prepared list.
        ConfigMappingInterface underTest = new ConfigMappingInterface() {
            @Override
            public List<ConfigMappingInterface> getNested() {
                return expectedNested;
            }

            // The remaining methods are not relevant for this test; they can throw
            // UnsupportedOperationException to keep the implementation minimal.
            @Override
            public ConfigMapping getConfigMapping() {
                throw new UnsupportedOperationException();
            }

            @Override
            public String getName() {
                throw new UnsupportedOperationException();
            }

            @Override
            public String getPrefix() {
                throw new UnsupportedOperationException();
            }

            @Override
            public ConfigMapping.NamingStrategy getNamingStrategy() {
                throw new UnsupportedOperationException();
            }
        };

        // Invoke the method under test.
        List<ConfigMappingInterface> actualNested = underTest.getNested();

        // Verify the contract.
        assertNotNull("The returned list must not be null", actualNested);
        assertThat("The list should contain exactly one element", actualNested, Matchers.hasSize(1));
        assertSame("The element in the list must be the mock we supplied", nested, actualNested.get(0));
    }
}
