package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.Test;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@code SecuritySupport}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Normal behaviour of each public static method</li>
 *   <li>Typical edge‑cases (null arguments, empty var‑args, private members)</li>
 *   <li>Exception handling (NoSuchMethodException, NullPointerException)</li>
 * </ul>
 *
 * <p>No external mocking frameworks are used – the tests create real objects
 * (including inner classes used as test fixtures) and rely only on the public
 * API of {@code SecuritySupport} and the JDK.</p>
 */
public class SecuritySupportTest {

    /* ---------------------------------------------------------------------- */
    /*  getContextClassLoader()                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getContextClassLoader_ShouldReturnCurrentThreadClassLoader() {
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();

        assertNotNull("Returned ClassLoader must not be null", actual);
        assertSame("Returned ClassLoader must be the thread's context ClassLoader", expected, actual);
    }

    /* ---------------------------------------------------------------------- */
    /*  setAccessible(AccessibleObject, boolean)                              */
    /* ---------------------------------------------------------------------- */

    /**
     * Helper class with a private field used to verify that {@code setAccessible}
     * really changes the accessibility flag.
     */
    private static class PrivateFieldHolder {
        private String secret = "hidden";
    }

    @Test
    public void setAccessible_ShouldMakePrivateFieldAccessible() throws Exception {
        Field field = PrivateFieldHolder.class.getDeclaredField("secret");

        // By default a reflective Field is not accessible
        assertFalse("Field should initially be inaccessible", field.isAccessible());

        // Invoke the method under test
        SecuritySupport.setAccessible(field, true);

        assertTrue("Field should be accessible after calling setAccessible(true)", field.isAccessible());
    }

    @Test(expected = NullPointerException.class)
    public void setAccessible_NullAccessibleObject_ShouldThrowNPE() {
        // The method does not guard against a null argument; a NPE is expected.
        SecuritySupport.setAccessible(null, true);
    }

    /* ---------------------------------------------------------------------- */
    /*  getDeclaredConstructor(Class<T>, Class<?>...)                         */
    /* ---------------------------------------------------------------------- */

    /**
     * Simple class with a public constructor (String, int) used for the
     * happy‑path test.
     */
    public static class SampleWithConstructor {
        public SampleWithConstructor(String s, int i) {
        }
    }

    /**
     * Class with a **private** no‑arg constructor – the method should still be
     * able to retrieve it because it uses {@code getDeclaredConstructor}.
     */
    private static class ClassWithPrivateNoArgCtor {
        private ClassWithPrivateNoArgCtor() {
        }
    }

    @Test
    public void getDeclaredConstructor_PublicConstructor_ShouldReturnConstructor()
            throws Exception {
        Constructor<? extends SampleWithConstructor> ctor =
                SecuritySupport.getDeclaredConstructor(SampleWithConstructor.class,
                        String.class, int.class);

        assertNotNull("Constructor must be returned", ctor);
        assertEquals("Returned constructor should belong to the requested class",
                SampleWithConstructor.class, ctor.getDeclaringClass());

        // Verify that we can actually instantiate the class via the returned constructor
        SampleWithConstructor instance = ctor.newInstance("test", 42);
        assertNotNull("Instance created via the constructor must not be null", instance);
    }

    @Test
    public void getDeclaredConstructor_PrivateNoArgConstructor_ShouldReturnConstructor()
            throws Exception {
        Constructor<?> ctor = SecuritySupport.getDeclaredConstructor(ClassWithPrivateNoArgCtor.class);
        assertNotNull("Constructor must be returned even if it is private", ctor);
        assertTrue("Constructor should be private", java.lang.reflect.Modifier.isPrivate(ctor.getModifiers()));

        // The constructor is private; we must make it accessible before invoking.
        SecuritySupport.setAccessible(ctor, true);
        Object instance = ctor.newInstance();
        assertNotNull("Instance created via private constructor must not be null", instance);
    }

    @Test(expected = NoSuchMethodException.class)
    public void getDeclaredConstructor_NonExistingConstructor_ShouldThrowNoSuchMethodException()
            throws Exception {
        // SampleWithConstructor does NOT have a constructor (double, double)
        SecuritySupport.getDeclaredConstructor(SampleWithConstructor.class, double.class, double.class);
    }

    @Test(expected = NullPointerException.class)
    public void getDeclaredConstructor_NullClassArgument_ShouldThrowNPE() throws Exception {
        SecuritySupport.getDeclaredConstructor(null, String.class);
    }

    @Test(expected = NullPointerException.class)
    public void getDeclaredConstructor_NullParamTypesArray_ShouldThrowNPE() throws Exception {
        // Passing a null var‑args array leads to a NPE inside the reflection API
        SecuritySupport.getDeclaredConstructor(SampleWithConstructor.class, (Class<?>[]) null);
    }

    @Test
    public void getDeclaredConstructor_EmptyParamTypes_ShouldReturnDefaultConstructor()
            throws Exception {
        // Class with an implicit public no‑arg constructor
        class SimpleClass {
        }

        Constructor<?> ctor = SecuritySupport.getDeclaredConstructor(SimpleClass.class);
        assertNotNull("Constructor for default (no‑arg) constructor must be returned", ctor);
        assertEquals("Constructor should have no parameters", 0, ctor.getParameterCount());
    }
}
