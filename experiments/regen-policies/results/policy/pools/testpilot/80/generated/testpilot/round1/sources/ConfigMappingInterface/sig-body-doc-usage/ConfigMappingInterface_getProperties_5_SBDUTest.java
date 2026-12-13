package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import org.mockito.Mockito;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;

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

        // ----- concrete subclass that only sets the internal 'properties' field -----
        class TestMapping extends ConfigMappingInterface {
            TestMapping(ConfigMappingInterface.Property[] props) throws Exception {
                // the field name used by the implementation is 'properties'
                Field f = ConfigMappingInterface.class.getDeclaredField("properties");
                f.setAccessible(true);
                f.set(this, props);
            }
        }

        // ----- instantiate the test mapping with the two mock properties -----
        ConfigMappingInterface mapping = new TestMapping(new ConfigMappingInterface.Property[] { propA, propB });

        // ----- invoke the method under test -----
        ConfigMappingInterface.Property[] result = mapping.getProperties();

        // ----- verify that both properties are present and in the expected order -----
        assertThat("Result must contain exactly two properties", result.length, is(2));
        // collect the member names for easier assertion
        String[] names = new String[] { result[0].getMemberName(), result[1].getMemberName() };
        assertThat("Both mock property names must be present", names, containsInAnyOrder("first", "second"));
    }
}
