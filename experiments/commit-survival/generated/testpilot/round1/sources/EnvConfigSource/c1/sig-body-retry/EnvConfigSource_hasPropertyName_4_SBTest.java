package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code EnvConfigSource#hasPropertyName(String)} method.
 */
public class EnvConfigSource_hasPropertyName_4_SBTest {

    @Test
    public void testHasPropertyName() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Create a map that mimics the underlying environment.
        Map<EnvConfigSource.EnvName, EnvConfigSource.EnvEntry> envMap = new HashMap<>();

        // The property we want to be present.
        EnvConfigSource.EnvName presentName = new EnvConfigSource.EnvName("my.test.property");

        // Create a (mocked) EnvEntry – the actual value is irrelevant for the
        // hasPropertyName() check, only the key matters.
        EnvConfigSource.EnvEntry entryMock = Mockito.mock(EnvConfigSource.EnvEntry.class);
        Mockito.when(entryMock.getValue()).thenReturn("someValue"); // defensive stub

        envMap.put(presentName, entryMock);

        // Mock the EnvVars inner class to return our custom map.
        EnvConfigSource.EnvVars envVarsMock = Mockito.mock(EnvConfigSource.EnvVars.class);
        Mockito.when(envVarsMock.getEnv()).thenReturn(envMap);

        // Use reflection to invoke the (package‑private) constructor that accepts an EnvVars instance.
        Constructor<EnvConfigSource> ctor = EnvConfigSource.class.getDeclaredConstructor(EnvConfigSource.EnvVars.class);
        ctor.setAccessible(true);
        EnvConfigSource source = ctor.newInstance(envVarsMock);

        // ----- act & assert ---------------------------------------------------
        // Property that exists – should return true.
        assertTrue("Existing property should be reported as present",
                source.hasPropertyName("my.test.property"));

        // Property that does NOT exist – should return false.
        assertFalse("Missing property should be reported as absent",
                source.hasPropertyName("non.existent"));
    }
}
