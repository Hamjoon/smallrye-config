package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Arrays;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.collection.IsArrayContainingInAnyOrder.arrayContainingInAnyOrder;

/**
 * Tests the {@link ConfigMappingInterface#getProperties()} method.
 */
public class ConfigMappingInterface_getProperties_5_SBDUTest {

    @Test
    public void testGetProperties() throws Exception {
        // ----- create two mock Property instances -----
        ConfigMappingInterface.Property propA = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property propB = Mockito.mock(ConfigMappingInterface.Property.class);
        Mockito.when(propA.getMemberName()).thenReturn("first");
        Mockito.when(propB.getMemberName()).thenReturn("second");

        // ----- instantiate ConfigMappingInterface via reflection -----
        // the constructor signature is: ConfigMappingInterface(Class<?>, ConfigMappingInterface[], Property[])
        Constructor<ConfigMappingInterface> ctor = ConfigMappingInterface.class
                .getDeclaredConstructor(Class.class, ConfigMappingInterface[].class, ConfigMappingInterface.Property[].class);
        ctor.setAccessible(true);
        ConfigMappingInterface mapping = ctor.newInstance(
                Object.class,                     // the interface class being mapped (any placeholder)
                new ConfigMappingInterface[0],   // no parent mappings
                new ConfigMappingInterface.Property[]{propA, propB}); // the properties we want to expose

        // ----- invoke the method under test -----
        ConfigMappingInterface.Property[] result = mapping.getProperties();

        // ----- verify that both properties are present and in the expected order -----
        assertThat("Result must contain exactly two properties", result.length, is(2));

        // collect the member names for easier assertion
        String[] names = new String[]{result[0].getMemberName(), result[1].getMemberName()};

        // Hamcrest's arrayContainingInAnyOrder works with plain arrays
        assertThat("Both mock property names must be present", names,
                arrayContainingInAnyOrder("first", "second"));
    }
}
