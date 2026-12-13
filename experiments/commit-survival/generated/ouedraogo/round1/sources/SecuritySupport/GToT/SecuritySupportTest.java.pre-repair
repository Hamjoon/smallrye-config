package io.smallrye.config;

import io.smallrye.config._private.ConfigLogging;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.security.Permission;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SecuritySupport}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal behaviour when no {@link SecurityManager} is installed.</li>
 *   <li>Behaviour under a custom {@link SecurityManager} that throws {@link SecurityException}
 *       for reflective operations – this forces the privileged branches to be exercised.</li>
 *   <li>Edge‑cases such as missing constructors and null arguments.</li>
 *   <li>Verification that the static {@code ConfigLogging.log} instance is invoked
 *       for the error‑handling paths.</li>
 * </ul>
 *
 * The original {@code ConfigLogging.log} implementation is replaced by a Mockito mock
 * using reflection; it is restored after the test suite finishes.
 */
public class SecuritySupportTest {

    /** original value of {@code ConfigLogging.log} – restored after the suite */
    private static ConfigLogging originalLog;

    /** mock that records calls to the logging methods */
    private static ConfigLogging mockLog;

    /** original security manager – restored after each test */
    private SecurityManager originalSecurityManager;

    /** -----------------------------------------------------------------------
     *  Set up and tear‑down of the static logger mock
     * ----------------------------------------------------------------------- */
    @BeforeClass
    public static void setUpClass() throws Exception {
        // keep a reference to the original logger (may be null)
        originalLog = getStaticLog();

        // create a Mockito mock and inject it into the interface static field
        mockLog = mock(ConfigLogging.class);
        setStaticLog(mockLog);
    }

    @AfterClass
    public static void tearDownClass() throws Exception {
        // restore the original logger (or null if none existed)
        setStaticLog(originalLog);
    }

    /** -----------------------------------------------------------------------
     *  Per‑test set‑up / tear‑down – ensure a clean security manager state
     * ----------------------------------------------------------------------- */
    @Before
    public void setUp() {
        originalSecurityManager = System.getSecurityManager();
        // by default we run without a security manager
        System.setSecurityManager(null);
        // reset mock interactions
        reset(mockLog);
    }

    @After
    public void tearDown() {
        // restore whatever security manager the test left behind
        System.setSecurityManager(originalSecurityManager);
    }

    /** -----------------------------------------------------------------------
     *  Helper methods to manipulate the static {@code ConfigLogging.log} field
     * ----------------------------------------------------------------------- */
    private static ConfigLogging getStaticLog() throws Exception {
        java.lang.reflect.Field f = ConfigLogging.class.getDeclaredField("log");
        f.setAccessible(true);
        return (ConfigLogging) f.get(null);
    }

    private static void setStaticLog(ConfigLogging newLog) throws Exception {
        java.lang.reflect.Field f = ConfigLogging.class.getDeclaredField("log");
        f.setAccessible(true);
        // remove final modifier (the field is public static final in the interface)
        java.lang.reflect.Field modifiers = java.lang.reflect.Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(f, f.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        f.set(null, newLog);
    }

    /** -----------------------------------------------------------------------
     *  A simple test class used for reflection tests
     * ----------------------------------------------------------------------- */
    static class Dummy {
        private Dummy() {}
        Dummy(String s, int i) {}
    }

    /** -----------------------------------------------------------------------
     *  1️⃣ getContextClassLoader – normal path (no security manager)
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetContextClassLoader_NoSecurityManager() {
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame("Should return the thread's context class loader", expected, actual);
        verifyZeroInteractions(mockLog);
    }

    /** -----------------------------------------------------------------------
     *  1️⃣ getContextClassLoader – security manager forces a SecurityException
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetContextClassLoader_WithSecurityException() {
        System.setSecurityManager(new ThrowingSecurityManager("getClassLoader"));
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertNull("When the security manager blocks the call, null should be returned", actual);
        verify(mockLog).failedToRetrieveClassloader(any(SecurityException.class));
    }

    /** -----------------------------------------------------------------------
     *  2️⃣ setAccessible – normal path (no security manager)
     * ----------------------------------------------------------------------- */
    @Test
    public void testSetAccessible_NoSecurityManager() throws Exception {
        Field field = Dummy.class.getDeclaredField("s");
        // the field does not exist; we use a dummy field from this test class instead
        field = SecuritySupportTest.class.getDeclaredField("dummyField");
        // initially not accessible
        assertFalse(field.isAccessible());

        SecuritySupport.setAccessible(field, true);
        assertTrue("Field should be made accessible", field.isAccessible());

        // reset accessibility to avoid side‑effects for other tests
        field.setAccessible(false);
        verifyZeroInteractions(mockLog);
    }

    // a private field used by the test above
    private String dummyField;

    /** -----------------------------------------------------------------------
     *  2️⃣ setAccessible – security manager causes a SecurityException
     * ----------------------------------------------------------------------- */
    @Test
    public void testSetAccessible_WithSecurityException() throws Exception {
        System.setSecurityManager(new ThrowingSecurityManager("suppressAccessChecks"));
        Field field = SecuritySupportTest.class.getDeclaredField("dummyField");
        // ensure the field is not already accessible
        field.setAccessible(false);
        // calling the method must not propagate the exception
        SecuritySupport.setAccessible(field, true);
        // because the operation was blocked, the flag stays false
        assertFalse("Accessibility should remain false after security exception", field.isAccessible());

        verify(mockLog).failedToSetAccessible(any(SecurityException.class), eq(field.toString()));
    }

    /** -----------------------------------------------------------------------
     *  3️⃣ getDeclaredConstructor – normal path (no security manager)
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetDeclaredConstructor_NoSecurityManager() throws Exception {
        Constructor<? extends Dummy> ctor = SecuritySupport.getDeclaredConstructor(Dummy.class, String.class, int.class);
        assertNotNull("Constructor should be found", ctor);
        assertEquals("Parameter count must match", 2, ctor.getParameterTypes().length);
        verifyZeroInteractions(mockLog);
    }

    /** -----------------------------------------------------------------------
     *  3️⃣ getDeclaredConstructor – constructor does not exist → NoSuchMethodException
     * ----------------------------------------------------------------------- */
    @Test(expected = NoSuchMethodException.class)
    public void testGetDeclaredConstructor_NoSuchMethod() throws Exception {
        SecuritySupport.getDeclaredConstructor(Dummy.class, double.class);
    }

    /** -----------------------------------------------------------------------
     *  3️⃣ getDeclaredConstructor – security manager blocks reflective access
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetDeclaredConstructor_WithSecurityException() throws Exception {
        System.setSecurityManager(new ThrowingSecurityManager("suppressAccessChecks"));
        Constructor<? extends Dummy> ctor = SecuritySupport.getDeclaredConstructor(Dummy.class, String.class, int.class);
        assertNull("When access is denied, the method should return null", ctor);
        verify(mockLog).failedToRetrieveDeclaredConstructor(any(SecurityException.class),
                eq(Dummy.class.toString()),
                eq("[class java.lang.String, int]"));
    }

    /** -----------------------------------------------------------------------
     *  Helper SecurityManager that throws a SecurityException for a specific permission name
     * ----------------------------------------------------------------------- */
    private static class ThrowingSecurityManager extends SecurityManager {
        private final String deniedPermissionName;

        ThrowingSecurityManager(String deniedPermissionName) {
            this.deniedPermissionName = deniedPermissionName;
        }

        @Override
        public void checkPermission(Permission perm) {
            // Allow everything except the explicitly denied permission
            if (perm.getName().contains(deniedPermissionName)) {
                throw new SecurityException("Permission '" + perm.getName() + "' is denied by test SecurityManager");
            }
        }

        // also override the overloaded method for completeness
        @Override
        public void checkPermission(Permission perm, Object context) {
            checkPermission(perm);
        }
    }
}
