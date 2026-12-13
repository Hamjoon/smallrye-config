package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Field;

public class EnvConfigSource_getValue_3_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // Prepare a fake environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("EXISTING_KEY", "expectedValue");

        // Create the EnvConfigSource instance (uses the default constructor)
        EnvConfigSource source = new EnvConfigSource();

        // Inject the fake map into the private 'envVars' field
        Field envVarsField = EnvConfigSource.class.getDeclaredField("envVars");
        envVarsField.setAccessible(true);
        envVarsField.set(source, fakeEnv);

        // Verify that an existing key returns the correct value
        assertEquals("expectedValue", source.getValue("EXISTING_KEY"));

        // Verify that a missing key returns null
        assertNull(source.getValue("MISSING_KEY"));
    }
}
