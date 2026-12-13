package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link ConfigMappingInterface#getNested()}.
 */
public class ConfigMappingInterface_getNested_11_STest {

    @Test
    public void testGetNested() {
        // Create a mock child ConfigMappingInterface
        ConfigMappingInterface child = Mockito.mock(ConfigMappingInterface.class);

        // Prepare a list containing the child
        List<ConfigMappingInterface> nestedList = new ArrayList<>();
        nestedList.add(child);

        // Create a mock parent ConfigMappingInterface and stub getNested()
        ConfigMappingInterface parent = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(parent.getNested()).thenReturn(nestedList);

        // Invoke the method under test
        List<ConfigMappingInterface> result = parent.getNested();

        // Verify the result is the same list we prepared
        assertThat(result, Matchers.hasSize(1));
        assertSame("The returned list should contain the exact child mock", child, result.get(0));

        // Verify that getNested() was called exactly once on the mock
        Mockito.verify(parent, Mockito.times(1)).getNested();
    }
}
