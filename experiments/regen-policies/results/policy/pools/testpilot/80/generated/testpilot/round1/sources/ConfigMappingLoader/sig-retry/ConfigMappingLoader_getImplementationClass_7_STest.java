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

        // Verify that the class was found.
        assertNotNull("Implementation class should not be null", implClass);

        // The naming convention used by ConfigMappingLoader appends a hash (or other
        // unique suffix) before the "Impl" suffix, e.g. MyConfig-1418613301Impl.
        // Therefore we only assert that the simple name follows the expected pattern.
        String simpleName = implClass.getSimpleName();
        assertTrue(
                "Implementation class name should start with 'MyConfig' and end with 'Impl'",
                simpleName.matches("^MyConfig(-\\d+)?Impl$")
        );

        // Additionally, ensure the returned class indeed implements ConfigMappingObject.
        assertTrue(
                "Returned class must implement ConfigMappingObject",
                ConfigMappingObject.class.isAssignableFrom(implClass)
        );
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
 * is to append "Impl" to the interface's fully qualified name, possibly with a
 * hash suffix (e.g. MyConfig-1418613301Impl). This class is kept only to make the
 * test compile; the loader will actually return the generated implementation.
 */
class MyConfigImpl implements ConfigMappingObject {
    // Empty implementation – the test only cares about the class existence.
}
