package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Tests the default {@code getNested()} implementation of {@link ConfigMappingInterface}.
 */
public class ConfigMappingInterface_getNested_13_SBTest {

    @Test
    public void testGetNested() {
        // a mock representing a nested ConfigMappingInterface that should be returned
        ConfigMappingInterface nestedMock = Mockito.mock(ConfigMappingInterface.class);

        // a spy that calls the real default methods of ConfigMappingInterface
        ConfigMappingInterface main = Mockito.mock(ConfigMappingInterface.class, Mockito.CALLS_REAL_METHODS);

        // stub the abstract getProperties() method – the default getNested() uses it
        // getProperties() returns an array of Property, so we return an empty array
        Mockito.when(main.getProperties())
               .thenReturn(new ConfigMappingInterface.Property[0]);

        // stub the abstract getNested(Property[], Set) method so that it adds the nestedMock to the set
        Mockito.doAnswer(invocation -> {
            // arguments: Property[] properties, Set<ConfigMappingInterface> nested
            @SuppressWarnings("unchecked")
            Set<ConfigMappingInterface> nestedSet = (Set<ConfigMappingInterface>) invocation.getArgument(1);
            nestedSet.add(nestedMock);
            return null; // void method
        }).when(main).getNested(Mockito.<ConfigMappingInterface.Property[]>any(), Mockito.anySet());

        // invoke the method under test
        List<ConfigMappingInterface> result = main.getNested();

        // verify the result
        assertNotNull("Result list must not be null", result);
        assertEquals("Result list must contain exactly one element", 1, result.size());
        assertSame("The element must be the nested mock we added", nestedMock, result.get(0));

        // also verify ordering (LinkedHashSet preserves insertion order)
        assertThat("Result list must contain the nested mock in order", result, Matchers.contains(nestedMock));
    }
}
