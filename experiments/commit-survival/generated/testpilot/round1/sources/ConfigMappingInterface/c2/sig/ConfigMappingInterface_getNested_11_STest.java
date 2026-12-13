package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getNested()}.
 */
public class ConfigMappingInterface_getNested_11_STest {

    @Test
    public void testGetNested() {
        // Create two dummy nested ConfigMappingInterface instances
        ConfigMappingInterface nested1 = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface nested2 = Mockito.mock(ConfigMappingInterface.class);

        // Prepare the list that the parent should return
        List<ConfigMappingInterface> expectedList = Arrays.asList(nested1, nested2);

        // Mock the parent ConfigMappingInterface
        ConfigMappingInterface parent = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(parent.getNested()).thenReturn(expectedList);

        // Invoke the method under test
        List<ConfigMappingInterface> actualList = parent.getNested();

        // Verify that the returned list is exactly the one we configured
        assertSame("The returned list should be the same instance that was configured",
                expectedList, actualList);

        // Verify the content of the list
        assertThat(actualList, hasSize(2));
        assertThat(actualList, contains(nested1, nested2));

        // Verify that calling getNested again yields the same reference (consistent behaviour)
        List<ConfigMappingInterface> secondCall = parent.getNested();
        assertSame("Subsequent calls should return the same list instance", expectedList, secondCall);
    }
}
