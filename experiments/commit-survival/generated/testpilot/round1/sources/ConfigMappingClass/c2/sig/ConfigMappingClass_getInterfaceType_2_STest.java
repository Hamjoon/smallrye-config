package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;

/**
 * Tests for {@link ConfigMappingClass#getInterfaceType()}.
 */
public class ConfigMappingClass_getInterfaceType_2_STest {

    // A simple config‑mapping interface used for the test
    public interface MyConfigMapping {
        // no methods needed
    }

    @Test
    public void testGetInterfaceType() throws Exception {
        // Mock the ConfigMappingContext – the real implementation is not needed for this test
        ConfigMappingContext mockContext = Mockito.mock(ConfigMappingContext.class);

        ConfigMappingClass mappingClass;

        // Try the constructor that takes (Class<?>, ConfigMappingContext) first,
        // fall back to a constructor that only takes (Class<?>) if the former does not exist.
        try {
            Constructor<ConfigMappingClass> ctor = ConfigMappingClass.class
                    .getDeclaredConstructor(Class.class, ConfigMappingContext.class);
            ctor.setAccessible(true);
            mappingClass = ctor.newInstance(MyConfigMapping.class, mockContext);
        } catch (NoSuchMethodException e) {
            Constructor<ConfigMappingClass> ctor = ConfigMappingClass.class
                    .getDeclaredConstructor(Class.class);
            ctor.setAccessible(true);
            mappingClass = ctor.newInstance(MyConfigMapping.class);
        }

        // Verify that getInterfaceType returns the exact interface class we supplied
        Class<?> result = mappingClass.getInterfaceType();
        assertSame("The interface type returned by getInterfaceType() should be MyConfigMapping.class",
                MyConfigMapping.class, result);
    }
}
