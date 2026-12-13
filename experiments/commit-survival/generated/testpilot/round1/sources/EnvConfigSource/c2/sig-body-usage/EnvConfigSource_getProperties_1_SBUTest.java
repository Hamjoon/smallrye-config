package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class EnvConfigSource_getProperties_1_SBUTest {

    @Test
    public void testGetProperties() throws Exception {
        // ----- prepare mock EnvEntry objects -----
        // entry that provides a map of properties
        EnvConfigSource.EnvEntry entryWithMap = Mockito.mock(EnvConfigSource.EnvEntry.class);
        Map<String, String> innerMap = new HashMap<>();
        innerMap.put("key1", "value1");
        innerMap.put("key2", "value2");
        Mockito.when(entryWithMap.getEntries()).thenReturn(innerMap);

        // entry that provides a single name/value pair
        EnvConfigSource.EnvEntry entrySingle = Mockito.mock(EnvConfigSource.EnvEntry.class);
        Mockito.when(entrySingle.getEntries()).thenReturn(null);
        Mockito.when(entrySingle.getName()).thenReturn("singleKey");
        Mockito.when(entrySingle.getValue()).thenReturn("singleValue");

        // ----- prepare the map returned by EnvVars#getEnv() -----
        // the key type is EnvName – we can use any object as a placeholder
        Object envName1 = new Object();
        Object envName2 = new Object();
        @SuppressWarnings("unchecked")
        Map<Object, EnvConfigSource.EnvEntry> envMap = new HashMap<>();
        envMap.put(envName1, entryWithMap);
        envMap.put(envName2, entrySingle);

        // ----- mock the EnvVars dependency -----
        // The concrete type of the field is EnvConfigSource.EnvVars (an inner class).
        // We create a mock of that exact type via reflection.
        Class<?> envVarsClass = null;
        for (Class<?> inner : EnvConfigSource.class.getDeclaredClasses()) {
            if ("EnvVars".equals(inner.getSimpleName())) {
                envVarsClass = inner;
                break;
            }
        }
        assertNotNull("Unable to locate EnvConfigSource.EnvVars inner class", envVarsClass);
        Object mockEnvVars = Mockito.mock(envVarsClass);
        // stub getEnv()
        envVarsClass.getMethod("getEnv").invoke(Mockito.when(mockEnvVars).thenReturn(null), (Object) null); // dummy to avoid unchecked warnings
        Mockito.when(((EnvConfigSource.EnvVars) mockEnvVars).getEnv()).thenReturn(envMap);

        // ----- instantiate EnvConfigSource -----
        EnvConfigSource configSource = null;
        // try a constructor that accepts EnvVars
        for (Constructor<?> ctor : EnvConfigSource.class.getDeclaredConstructors()) {
            if (ctor.getParameterCount() == 1 && ctor.getParameterTypes()[0].equals(envVarsClass)) {
                ctor.setAccessible(true);
                configSource = (EnvConfigSource) ctor.newInstance(mockEnvVars);
                break;
            }
        }
        // fallback: use default constructor and inject the mock via reflection
        if (configSource == null) {
            Constructor<EnvConfigSource> defaultCtor = EnvConfigSource.class.getDeclaredConstructor();
            defaultCtor.setAccessible(true);
            configSource = defaultCtor.newInstance();

            Field envVarsField = EnvConfigSource.class.getDeclaredField("envVars");
            envVarsField.setAccessible(true);
            envVarsField.set(configSource, mockEnvVars);
        }

        // ----- invoke the method under test -----
        Map<String, String> result = configSource.getProperties();

        // ----- verify the result -----
        assertEquals("Result map should contain three entries", 3, result.size());
        assertEquals("value1", result.get("key1"));
        assertEquals("value2", result.get("key2"));
        assertEquals("singleValue", result.get("singleKey"));
    }
}
