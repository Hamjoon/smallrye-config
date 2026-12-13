package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class EnvConfigSource_getValue_3_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // Prepare a fake environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("EXISTING_KEY", "expectedValue");

        // Create the EnvConfigSource instance (uses the default constructor)
        EnvConfigSource source = new EnvConfigSource();

        // -----------------------------------------------------------------
        // EnvConfigSource holds a *final* field `envVars` of type EnvVars.
        // The EnvVars class itself contains a mutable field (named `env`)
        // that stores the actual map of environment variables.
        // Instead of trying to replace the final `envVars` reference, we
        // replace the internal `env` map inside that object.
        // -----------------------------------------------------------------
        // 1. Obtain the `envVars` instance from the source.
        Field envVarsField = EnvConfigSource.class.getDeclaredField("envVars");
        envVarsField.setAccessible(true);
        Object envVarsInstance = envVarsField.get(source);

        // 2. Inside the EnvVars instance, replace the private `env` map.
        Field envField = envVarsInstance.getClass().getDeclaredField("env");
        envField.setAccessible(true);
        envField.set(envVarsInstance, fakeEnv);
        // -----------------------------------------------------------------

        // Verify that an existing key returns the correct value
        assertEquals("expectedValue", source.getValue("EXISTING_KEY"));

        // Verify that a missing key returns null
        assertNull(source.getValue("MISSING_KEY"));
    }
}
