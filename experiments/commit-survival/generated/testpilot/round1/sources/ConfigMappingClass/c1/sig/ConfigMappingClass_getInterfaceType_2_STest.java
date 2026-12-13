package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;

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
        // ConfigMappingClass(Class<?> interfaceType, Class<?> implClass, List<?> methods)
        java.lang.reflect.Constructor<ConfigMappingClass> ctor =
                ConfigMappingClass.class.getDeclaredConstructor(Class.class, Class.class, List.class);
        ctor.setAccessible(true);

        // Create an instance with our test interface and a dummy implementation.
        ConfigMappingClass mapping = ctor.newInstance(TestConfig.class, TestConfigImpl.class, Collections.emptyList());

        // Verify that getInterfaceType returns the exact interface we supplied.
        assertSame("The interface type returned should be the one supplied to the constructor",
                TestConfig.class, mapping.getInterfaceType());
    }
}
