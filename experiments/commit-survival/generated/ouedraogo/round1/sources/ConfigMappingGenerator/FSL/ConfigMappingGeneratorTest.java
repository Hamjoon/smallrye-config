package io.smallrye.config;

import io.smallrye.config.ConfigMappingGenerator;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingGeneratorTest {

    /**
     * Utility to invoke the private static {@code getSignature(Field)} method via reflection.
     */
    private static String invokeGetSignature(Field field) throws Exception {
        Method m = ConfigMappingGenerator.class.getDeclaredMethod("getSignature", Field.class);
        m.setAccessible(true);
        return (String) m.invoke(null, field);
    }

    /**
     * Utility to invoke the private static {@code hasDefaultValue(Class, Object)} method via reflection.
     */
    private static boolean invokeHasDefaultValue(Class<?> klass, Object value) throws Exception {
        Method m = ConfigMappingGenerator.class.getDeclaredMethod("hasDefaultValue", Class.class, Object.class);
        m.setAccessible(true);
        return (boolean) m.invoke(null, klass, value);
    }

    // ----------------------------------------------------------------------
    // Tests for getSignature()
    // ----------------------------------------------------------------------
    @Test
    public void testGetSignature_simpleField() throws Exception {
        class Simple {
            public String name;
        }
        Field f = Simple.class.getDeclaredField("name");
        String sig = invokeGetSignature(f);
        assertNull("Signature for non‑generic field should be null", sig);
    }

    @Test
    public void testGetSignature_genericField() throws Exception {
        class Generic {
            public List<String> list;
        }
        Field f = Generic.class.getDeclaredField("list");
        String sig = invokeGetSignature(f);
        // Expected format: ()Ljava/util/List<Ljava/lang/String;>;
        assertNotNull("Signature should not be null for generic field", sig);
        assertTrue("Signature should start with ()L", sig.startsWith("()L"));
        assertTrue("Signature should contain List with generic argument", sig.contains("java/util/List<Ljava/lang/String;>;"));
    }

    @Test
    public void testGetSignature_genericArrayField() throws Exception {
        class GenericArray {
            public List<String>[] array;
        }
        Field f = GenericArray.class.getDeclaredField("array");
        String sig = invokeGetSignature(f);
        assertNotNull("Signature should not be null for generic array field", sig);
        // The array part should be transformed by ARRAY_FORMAT_REGEX.
        // Expected something like: ()Ljava/util/List<[Ljava/lang/String;>;
        assertTrue("Signature should contain array marker", sig.contains("["));
        assertTrue("Signature should contain List with generic argument", sig.contains("java/util/List<Ljava/lang/String;>;"));
    }

    // ----------------------------------------------------------------------
    // Tests for hasDefaultValue()
    // ----------------------------------------------------------------------
    @Test
    public void testHasDefaultValue_nullValue() throws Exception {
        assertFalse("null value should not be considered as having a default", invokeHasDefaultValue(String.class, null));
    }

    @Test
    public void testHasDefaultValue_primitiveZeroInt() throws Exception {
        assertFalse("Zero int should not be considered as having a default", invokeHasDefaultValue(int.class, 0));
    }

    @Test
    public void testHasDefaultValue_primitiveNonZeroInt() throws Exception {
        assertTrue("Non‑zero int should be considered as having a default", invokeHasDefaultValue(int.class, 42));
    }

    @Test
    public void testHasDefaultValue_primitiveFalseBoolean() throws Exception {
        assertFalse("Boolean FALSE should not be considered as having a default", invokeHasDefaultValue(boolean.class, Boolean.FALSE));
    }

    @Test
    public void testHasDefaultValue_primitiveTrueBoolean() throws Exception {
        assertTrue("Boolean TRUE should be considered as having a default", invokeHasDefaultValue(boolean.class, Boolean.TRUE));
    }

    @Test
    public void testHasDefaultValue_primitiveZeroChar() throws Exception {
        // char primitive represented as Character with value '\0'
        assertFalse("Char zero should not be considered as having a default", invokeHasDefaultValue(char.class, (int) '\0'));
    }

    @Test
    public void testHasDefaultValue_primitiveNonZeroChar() throws Exception {
        assertTrue("Non‑zero char should be considered as having a default", invokeHasDefaultValue(char.class, (int) 'A'));
    }

    @Test
    public void testHasDefaultValue_ObjectNonNull() throws Exception {
        assertTrue("Non‑null object should be considered as having a default", invokeHasDefaultValue(String.class, "value"));
    }

    @Test
    public void testHasDefaultValue_ObjectEmptyString() throws Exception {
        assertTrue("Empty string is a non‑null object and should be considered as having a default", invokeHasDefaultValue(String.class, ""));
    }

    // ----------------------------------------------------------------------
    // Defensive test: ensure that invoking private methods with illegal arguments throws expected exceptions
    // ----------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testGetSignature_withNullFieldShouldThrow() throws Exception {
        invokeGetSignature(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testHasDefaultValue_withNullClassShouldThrow() throws Exception {
        invokeHasDefaultValue(null, "anything");
    }
}
