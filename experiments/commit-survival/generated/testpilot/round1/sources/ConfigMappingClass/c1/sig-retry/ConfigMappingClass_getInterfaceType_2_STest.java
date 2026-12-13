package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link ConfigMappingClass#getInterfaceType()}.
 */
public class ConfigMappingClass_getInterfaceType_2_STest {

    // a simple config‑mapping interface used only for the test
    public interface TestConfig {
        // no methods required
    }

    // a dummy implementation class – the real implementation is irrelevant for this test
    public static class TestConfigImpl implements TestConfig {
        // empty
    }

    @Test
    public void testGetInterfaceType() throws Exception {
        // Obtain the (non‑public) constructor of ConfigMappingClass:
        // ConfigMappingClass(Class<?> interfaceType, Class<?> implClass,
        //                    List<Method> methods, List<ConfigMappingClass> superClasses)
        Constructor<ConfigMappingClass> ctor =
                ConfigMappingClass.class.getDeclaredConstructor(Class.class, Class.class, List.class, List.class);
        ctor.setAccessible(true);

        // Create an instance with our test interface and a dummy implementation.
        ConfigMappingClass mapping = ctor.newInstance(
                TestConfig.class,
                TestConfigImpl.class,
                Collections.emptyList(),   // methods
                Collections.emptyList()    // super‑classes
        );

        // Verify that getInterfaceType returns the exact interface we supplied.
        assertSame(
                "The interface type returned should be the one supplied to the constructor",
                TestConfig.class,
                mapping.getInterfaceType()
        );
    }
}
