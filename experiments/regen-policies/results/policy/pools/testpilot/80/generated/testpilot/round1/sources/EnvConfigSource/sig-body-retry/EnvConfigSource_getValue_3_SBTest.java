package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class EnvConfigSource_getValue_3_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // -----------------------------------------------------------------
        // 1️⃣  Prepare a fake environment map
        // -----------------------------------------------------------------
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("EXISTING_KEY", "expectedValue");
        fakeEnv.put("ANOTHER_KEY", "anotherValue");

        // -----------------------------------------------------------------
        // 2️⃣  Create the EnvConfigSource instance (uses the default ctor)
        // -----------------------------------------------------------------
        EnvConfigSource source = new EnvConfigSource();

        // -----------------------------------------------------------------
        // 3️⃣  Replace the private final field `envVars` with a test‑ready one
        // -----------------------------------------------------------------
        // The field is declared as:
        //   private final EnvConfigSource.EnvVars envVars;
        // We cannot assign a plain Map to it, but we can create an instance of
        // the inner class `EnvVars` that wraps our fake map.
        Field envField = EnvConfigSource.class.getDeclaredField("envVars");
        envField.setAccessible(true);

        // Try to find a constructor that accepts a Map – this exists in the
        // current SmallRye Config implementation. If it does not exist we fall
        // back to the no‑arg constructor and then inject the map into its
        // internal field.
        Class<?> envVarsClass = envField.getType();
        Object envVarsInstance;

        try {
            // Preferred path: a constructor taking a Map<String,String>
            Constructor<?> ctor = envVarsClass.getDeclaredConstructor(Map.class);
            ctor.setAccessible(true);
            envVarsInstance = ctor.newInstance(fakeEnv);
        } catch (NoSuchMethodException e) {
            // Fallback: use the default ctor and set the internal map field
            Constructor<?> defaultCtor = envVarsClass.getDeclaredConstructor();
            defaultCtor.setAccessible(true);
            envVarsInstance = defaultCtor.newInstance();

            // Find the (most likely) field that holds the map – it is called
            // `env` in the current source, but we also try `map` just in case.
            Field mapField = null;
            for (String possibleName : new String[]{"env", "map", "variables"}) {
                try {
                    mapField = envVarsClass.getDeclaredField(possibleName);
                    break;
                } catch (NoSuchFieldException ignored) {
                }
            }
            if (mapField == null) {
                throw new IllegalStateException(
                        "Unable to locate the internal map field of EnvVars");
            }
            mapField.setAccessible(true);
            mapField.set(envVarsInstance, fakeEnv);
        }

        // Because the field is final we also need to clear the FINAL modifier
        // (required on some JVMs when the field type differs from the original).
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(envField, envField.getModifiers() & ~Modifier.FINAL);

        // Finally inject our prepared EnvVars instance.
        envField.set(source, envVarsInstance);

        // -----------------------------------------------------------------
        // 4️⃣  Verify the behaviour of getValue(...)
        // -----------------------------------------------------------------
        assertEquals("expectedValue", source.getValue("EXISTING_KEY"));
        assertEquals("anotherValue", source.getValue("ANOTHER_KEY"));
        assertNull(source.getValue("MISSING_KEY"));
    }
}
