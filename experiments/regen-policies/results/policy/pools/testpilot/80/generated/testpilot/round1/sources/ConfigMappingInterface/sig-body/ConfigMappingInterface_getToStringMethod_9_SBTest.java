package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;

/**
 * Tests the {@link ConfigMappingInterface#getToStringMethod()} method.
 */
public class ConfigMappingInterface_getToStringMethod_9_SBTest {

    @Test
    public void testGetToStringMethod() throws Exception {
        // Choose an arbitrary enum constant of ToStringMethod (the first one is sufficient for the test)
        ConfigMappingInterface.ToStringMethod expected = ConfigMappingInterface.ToStringMethod.values()[0];

        // Find a constructor of ConfigMappingInterface (any will do – we will fill missing arguments with nulls)
        Constructor<?>[] constructors = ConfigMappingInterface.class.getDeclaredConstructors();
        assertTrue("ConfigMappingInterface should have at least one constructor", constructors.length > 0);
        Constructor<?> ctor = constructors[0];
        ctor.setAccessible(true);

        // Prepare arguments for the selected constructor.
        // We set the ToStringMethod argument to the expected value and all other arguments to null.
        Class<?>[] paramTypes = ctor.getParameterTypes();
        Object[] args = new Object[paramTypes.length];
        for (int i = 0; i < paramTypes.length; i++) {
            if (paramTypes[i].isEnum()
                    && paramTypes[i].getName().equals(ConfigMappingInterface.ToStringMethod.class.getName())) {
                args[i] = expected;
            } else {
                args[i] = null; // other parameters are not relevant for this test
            }
        }

        // Instantiate the ConfigMappingInterface implementation
        ConfigMappingInterface instance = (ConfigMappingInterface) ctor.newInstance(args);

        // Verify that getToStringMethod returns the value we supplied via the constructor
        ConfigMappingInterface.ToStringMethod actual = instance.getToStringMethod();
        assertSame("The returned ToStringMethod should be the one supplied to the constructor", expected, actual);
    }
}
