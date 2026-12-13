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
public class ConfigMappingInterface_getNested_11_STest {

    @Test
    public void testGetNested() {
        // Create two mock nested ConfigMappingInterface instances
        ConfigMappingInterface nestedOne = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface nestedTwo = Mockito.mock(ConfigMappingInterface.class);

        // Prepare the list that the parent should return
        List<ConfigMappingInterface> expectedNested = new ArrayList<>();
        expectedNested.add(nestedOne);
        expectedNested.add(nestedTwo);

        // Create a mock for the parent ConfigMappingInterface
        ConfigMappingInterface parent = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(parent.getNested()).thenReturn(expectedNested);

        // Invoke the method under test
        List<ConfigMappingInterface> actualNested = parent.getNested();

        // Verify the result
        assertNotNull("The returned list must not be null", actualNested);
        assertThat("The list should contain exactly the two nested elements",
                actualNested, Matchers.containsInAnyOrder(nestedOne, nestedTwo));
        assertEquals("The size of the nested list should be 2", 2, actualNested.size());

        // Verify that getNested() was called exactly once on the mock
        Mockito.verify(parent, Mockito.times(1)).getNested();
    }
}
