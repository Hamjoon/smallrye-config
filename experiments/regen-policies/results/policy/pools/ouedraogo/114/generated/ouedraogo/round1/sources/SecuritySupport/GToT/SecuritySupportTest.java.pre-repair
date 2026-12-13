package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import io.smallrye.config._private.ConfigLogging;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.security.Permission;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SecuritySupport}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures extraction (documented in comments).</li>
 *   <li>Normal behaviour when no {@link SecurityManager} is installed.</li>
 *   <li>Behaviour under a permissive {@link SecurityManager} (privileged actions).</li>
 *   <li>Edge cases such as {@code null} arguments and missing constructors.</li>
 *   <li>Exception handling paths (e.g., {@link NoSuchMethodException}).</li>
 * </ul>
 *
 * A lightweight {@link ConfigLogging} implementation is installed to avoid
 * {@code NullPointerException}s when the production code attempts to log.
 */
public class SecuritySupportTest {

    /* --------------------------------------------------------------------- *
     *  Helper – dummy ConfigLogging implementation                           *
     * --------------------------------------------------------------------- */
    private static class DummyConfigLogging implements ConfigLogging {
        @Override public void failedToRetrieveClassloader(Throwable cause) {}
        @Override public void lookup(String name, String source, String value) {}
        @Override public void notFound(String name) {}
        @Override public void failedToRetrieveDeclaredConstructor(Throwable cause,
                                                                 String clazz,
                                                                 String paramTypes) {}
        @Override public void failedToSetAccessible(Throwable cause, String accessibleObject) {}
        @Override public void configLocationsNotFound(String name, String value) {}
        @Override public void loadedConfigSource(String name, int ordinal) {}
        // Methods required by BasicLogger (the super‑interface) – empty stubs
        @Override public void info(String s) {}
        @Override public void debug(String s) {}
        @Override public void error(String s) {}
        @Override public void warn(String s) {}
        @Override public boolean isDebugEnabled() { return false; }
        @Override public boolean isInfoEnabled() { return false; }
        @Override public boolean isWarnEnabled() { return false; }
        @Override public boolean isErrorEnabled() { return false; }
        @Override public void trace(String s) {}
        @Override public boolean isTraceEnabled() { return false; }
    }

    private SecurityManager originalSecurityManager;

    @Before
    public void setUp() {
        // Install dummy logger to avoid NPEs inside SecuritySupport
        ConfigLogging.log = new DummyConfigLogging();

        // Preserve any existing SecurityManager and start each test with none
        originalSecurityManager = System.getSecurityManager();
        System.setSecurityManager(null);
    }

    @After
    public void tearDown() {
        // Restore original SecurityManager (if any)
        System.setSecurityManager(originalSecurityManager);
    }

    /* --------------------------------------------------------------------- *
     *  Public methods of SecuritySupport (extracted for reference)          *
     * --------------------------------------------------------------------- *
     *
     * static ClassLoader getContextClassLoader()
     *
     * static void setAccessible(AccessibleObject object, boolean flag)
     *
     * static <T> Constructor<? extends T> getDeclaredConstructor(Class<T> clazz,
     *                                                            Class<?>... paramTypes)
     *          throws NoSuchMethodException
     *
     */

    /* --------------------------------------------------------------------- *
     *  Test getContextClassLoader() – normal path (no SecurityManager)     *
     * --------------------------------------------------------------------- */
    @Test
    public void testGetContextClassLoader_NoSecurityManager() {
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        // use a distinct class loader to be sure the method returns the exact instance
        ClassLoader custom = new ClassLoader(original) {};
        Thread.currentThread().setContextClassLoader(custom);

        try {
            ClassLoader result = SecuritySupport.getContextClassLoader();
            assertSame("Should return the thread's context class loader", custom, result);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Test getContextClassLoader() – privileged path (SecurityManager)    *
     * --------------------------------------------------------------------- */
    @Test
    public void testGetContextClassLoader_WithSecurityManager() {
        // Install a permissive SecurityManager that does not block anything
        System.setSecurityManager(new SecurityManager() {
            @Override public void checkPermission(Permission perm) {
                // allow all
            }
        });

        ClassLoader original = Thread.currentThread().getContextClassLoader();
        ClassLoader custom = new ClassLoader(original) {};
        Thread.currentThread().setContextClassLoader(custom);

        try {
            ClassLoader result = SecuritySupport.getContextClassLoader();
            assertSame("Privileged call must still return the thread's class loader",
                    custom, result);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Test setAccessible() – normal path (no SecurityManager)             *
     * --------------------------------------------------------------------- */
    @Test
    public void testSetAccessible_NoSecurityManager() throws Exception {
        class Dummy {
            private String hidden = "secret";
        }

        Field field = Dummy.class.getDeclaredField("hidden");
        assertFalse("Initially not accessible", field.isAccessible());

        SecuritySupport.setAccessible(field, true);
        assertTrue("Field should be made accessible", field.isAccessible());

        // reset for cleanliness
        field.setAccessible(false);
    }

    /* --------------------------------------------------------------------- *
     *  Test setAccessible() – privileged path (SecurityManager)            *
     * --------------------------------------------------------------------- */
    @Test
    public void testSetAccessible_WithSecurityManager() throws Exception {
        System.setSecurityManager(new SecurityManager() {
            @Override public void checkPermission(Permission perm) {
                // allow everything
            }
        });

        class Dummy {
            private int value = 42;
        }

        Field field = Dummy.class.getDeclaredField("value");
        assertFalse(field.isAccessible());

        SecuritySupport.setAccessible(field, true);
        assertTrue(field.isAccessible());

        // clean up
        field.setAccessible(false);
    }

    /* --------------------------------------------------------------------- *
     *  Edge case – setAccessible(null, …) should throw NPE                  *
     * --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testSetAccessible_NullObject() {
        SecuritySupport.setAccessible(null, true);
    }

    /* --------------------------------------------------------------------- *
     *  Test getDeclaredConstructor() – success without SecurityManager     *
     * --------------------------------------------------------------------- */
    @Test
    public void testGetDeclaredConstructor_Success_NoSecurityManager()
            throws Exception {

        class Sample {
            private Sample(String s, int i) {}
        }

        Constructor<? extends Sample> ctor =
                SecuritySupport.getDeclaredConstructor(Sample.class, String.class, int.class);

        assertNotNull("Constructor should be found", ctor);
        assertEquals("Parameter count must match", 2, ctor.getParameterCount());
        assertArrayEquals(new Class<?>[]{String.class, int.class}, ctor.getParameterTypes());
    }

    /* --------------------------------------------------------------------- *
     *  Test getDeclaredConstructor() – success with SecurityManager        *
     * --------------------------------------------------------------------- */
    @Test
    public void testGetDeclaredConstructor_Success_WithSecurityManager()
            throws Exception {

        System.setSecurityManager(new SecurityManager() {
            @Override public void checkPermission(Permission perm) {
                // allow all reflective operations
            }
        });

        class Sample {
            private Sample() {}
        }

        Constructor<? extends Sample> ctor =
                SecuritySupport.getDeclaredConstructor(Sample.class);

        assertNotNull("Constructor should be retrieved via privileged action", ctor);
        assertEquals(0, ctor.getParameterCount());
    }

    /* --------------------------------------------------------------------- *
     *  Test getDeclaredConstructor() – NoSuchMethodException               *
     * --------------------------------------------------------------------- */
    @Test(expected = NoSuchMethodException.class)
    public void testGetDeclaredConstructor_NoSuchMethod() throws Exception {
        class Sample { /* no constructor with String argument */ }

        // This must raise NoSuchMethodException
        SecuritySupport.getDeclaredConstructor(Sample.class, String.class);
    }

    /* --------------------------------------------------------------------- *
     *  Edge case – class with inaccessible constructor under a          *
     *  restrictive SecurityManager (simulated by throwing SecurityException) *
     * --------------------------------------------------------------------- */
    @Test
    public void testGetDeclaredConstructor_SecurityExceptionHandled() throws Exception {
        // Custom SecurityManager that denies reflective access to a specific class
        class DenyAccessSecurityManager extends SecurityManager {
            @Override public void checkPermission(Permission perm) {
                // allow everything else
            }

            @Override public void checkMemberAccess(Class<?> clazz, int which) {
                if (clazz == PrivateCtor.class) {
                    throw new SecurityException("access denied");
                }
            }
        }

        System.setSecurityManager(new DenyAccessSecurityManager());

        class PrivateCtor {
            private PrivateCtor() {}
        }

        // The method catches the SecurityException, logs it and returns null.
        Constructor<? extends PrivateCtor> ctor =
                SecuritySupport.getDeclaredConstructor(PrivateCtor.class);

        assertNull("When access is denied, the method should return null",
                ctor);
    }

    /* --------------------------------------------------------------------- *
     *  Helper to reset SecurityManager after each privileged test          *
     * --------------------------------------------------------------------- */
    @After
    public void resetSecurityManager() {
        System.setSecurityManager(null);
    }
}
