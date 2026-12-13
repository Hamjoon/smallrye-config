package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingLoader_getImplementationClass_7_STest {

    @Test
    public void testGetImplementationClass() {
        // The loader should locate the generated implementation class for a mapping interface.
        Class<? extends ConfigMappingObject> implClass = ConfigMappingLoader.getImplementationClass(MyConfig.class);

        // Verify that the class was found and matches the expected implementation.
        assertNotNull("Implementation class should not be null", implClass);
        assertEquals("Implementation class should be MyConfigImpl", MyConfigImpl.class, implClass);

        // Additionally, ensure the returned class indeed implements ConfigMappingObject.
        assertTrue("Returned class must implement ConfigMappingObject",
                ConfigMappingObject.class.isAssignableFrom(implClass));
    }
}

/**
 * A simple config‑mapping interface used for the test.
 * In real usage this would be annotated with @ConfigMapping, but the loader only
 * relies on the naming convention for locating the implementation class.
 */
interface MyConfig extends ConfigMappingObject {
    // No methods needed for this test.
}

/**
 * The expected implementation class for {@link MyConfig}.
 * The naming convention used by {@link ConfigMappingLoader#getImplementationClass(Class)}
 * is to append "Impl" to the interface's fully qualified name.
 */
class MyConfigImpl implements ConfigMappingObject {
    // Empty implementation – the test only cares about the class existence.
}
