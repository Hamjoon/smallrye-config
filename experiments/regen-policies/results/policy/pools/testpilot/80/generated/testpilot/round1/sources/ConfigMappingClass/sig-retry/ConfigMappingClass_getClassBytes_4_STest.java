package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Tests for {@link ConfigMappingClass#getClassBytes()}.
 *
 * The original test failed because {@link ConfigMappingClass} does not expose a public
 * no‑argument constructor.  This version discovers a suitable constructor via reflection,
 * supplies dummy arguments (including the expected byte array when a {@code byte[]} parameter
 * is present) and creates an instance that can be used to verify {@code getClassBytes()}.
 */
public class ConfigMappingClass_getClassBytes_4_STest {

    @Test
    public void testGetClassBytes() throws Exception {
        // The byte array we expect {@code getClassBytes()} to return.
        byte[] expectedBytes = new byte[]{
                0x01, 0x23, 0x45, 0x67,
                (byte) 0x89, (byte) 0xAB, (byte) 0xCD, (byte) 0xEF
        };

        // --------------------------------------------------------------------
        // 1. Create an instance of ConfigMappingClass via reflection.
        // --------------------------------------------------------------------
        Constructor<?>[] constructors = ConfigMappingClass.class.getDeclaredConstructors();
        Constructor<?> ctor = null;

        // Prefer a constructor that directly accepts a byte[] (so we can inject the
        // expected value without needing to touch private fields later).
        for (Constructor<?> c : constructors) {
            for (Class<?> p : c.getParameterTypes()) {
                if (p == byte[].class) {
                    ctor = c;
                    break;
                }
            }
            if (ctor != null) {
                break;
            }
        }

        // If no such constructor exists, fall back to the first available one.
        if (ctor == null) {
            ctor = constructors[0];
        }

        ctor.setAccessible(true);

        // Build the argument list for the chosen constructor.
        Object[] args = new Object[ctor.getParameterCount()];
        for (int i = 0; i < args.length; i++) {
            Class<?> param = ctor.getParameterTypes()[i];
            if (param == byte[].class) {
                args[i] = expectedBytes;                     // inject the expected bytes
            } else if (param.isPrimitive()) {
                // Supply a sensible default for primitive types.
                if (param == boolean.class) {
                    args[i] = false;
                } else if (param == byte.class) {
                    args[i] = (byte) 0;
                } else if (param == short.class) {
                    args[i] = (short) 0;
                } else if (param == int.class) {
                    args[i] = 0;
                } else if (param == long.class) {
                    args[i] = 0L;
                } else if (param == float.class) {
                    args[i] = 0f;
                } else if (param == double.class) {
                    args[i] = 0d;
                } else if (param == char.class) {
                    args[i] = '\0';
                }
            } else {
                // For reference types we can safely pass null.
                args[i] = null;
            }
        }

        ConfigMappingClass mappingClass = (ConfigMappingClass) ctor.newInstance(args);

        // --------------------------------------------------------------------
        // 2. If the constructor we used did NOT set the private field, set it now.
        // --------------------------------------------------------------------
        // (This is a safety‑net; most constructors that accept a byte[] will already
        // have stored it, but the reflective fallback may not.)
        Field classBytesField = ConfigMappingClass.class.getDeclaredField("classBytes");
        classBytesField.setAccessible(true);
        classBytesField.set(mappingClass, expectedBytes);

        // --------------------------------------------------------------------
        // 3. Invoke the method under test.
        // --------------------------------------------------------------------
        byte[] actualBytes = mappingClass.getClassBytes();

        // --------------------------------------------------------------------
        // 4. Verify the result.
        // --------------------------------------------------------------------
        assertNotNull("getClassBytes() should not return null", actualBytes);
        assertArrayEquals(
                "The byte array returned by getClassBytes() should match the injected value",
                expectedBytes,
                actualBytes
        );
    }
}
