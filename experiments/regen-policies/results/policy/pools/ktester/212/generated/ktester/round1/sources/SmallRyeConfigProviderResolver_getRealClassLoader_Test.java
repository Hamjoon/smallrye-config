package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.net.URLClassLoader;
import org.mockito.MockedStatic;
// <-- added import for Unsafe
import sun.misc.Unsafe;

class SmallRyeConfigProviderResolver_getRealClassLoader_Test {

    /**
     * Holds the original thread context class loader so we can restore it after each test.
     */
    private ClassLoader originalContextClassLoader;

    /**
     * Simple {@link ClassLoader} subclass used to verify that the method does not
     * alter subclass instances.
     */
    private static class MyClassLoader extends ClassLoader {

        MyClassLoader(ClassLoader parent) {
            super(parent);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the original context class loader before each test.
        originalContextClassLoader = Thread.currentThread().getContextClassLoader();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original context class loader to avoid side‑effects on other tests.
        Thread.currentThread().setContextClassLoader(originalContextClassLoader);
    }

    /**
     * Retrieves the current value of {@code SmallRyeConfigProviderResolver.SYSTEM_CL}
     * via reflection.
     */
    private static ClassLoader getSystemCl() {
        try {
            Field f = SmallRyeConfigProviderResolver.class.getDeclaredField("SYSTEM_CL");
            f.setAccessible(true);
            return (ClassLoader) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException("Unable to read SYSTEM_CL", e);
        }
    }

    /**
     * Replaces the value of {@code SmallRyeConfigProviderResolver.SYSTEM_CL}
     * using reflection. The field is {@code final}, therefore the {@code modifiers}
     * flag is cleared before the new value is set.
     */
    private static void setSystemCl(ClassLoader newCl) {
        try {
            Field f = SmallRyeConfigProviderResolver.class.getDeclaredField("SYSTEM_CL");
            f.setAccessible(true);
            // Try to clear the final modifier the old‑style way (works on JDK < 12)
            try {
                Field modifiers = Field.class.getDeclaredField("modifiers");
                modifiers.setAccessible(true);
                modifiers.setInt(f, f.getModifiers() & ~Modifier.FINAL);
                f.set(null, newCl);
                return;
            } catch (NoSuchFieldException ignored) {
                // JDK 12+ removed the "modifiers" field – we will use Unsafe instead.
            }
            // Use Unsafe to modify a static final field on modern JDKs
            Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
            unsafeField.setAccessible(true);
            Unsafe unsafe = (Unsafe) unsafeField.get(null);
            Object staticBase = unsafe.staticFieldBase(f);
            long staticOffset = unsafe.staticFieldOffset(f);
            unsafe.putObject(staticBase, staticOffset, newCl);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set SYSTEM_CL", e);
        }
    }

    /**
     * When a non‑null {@code ClassLoader} is supplied the method should return it unchanged.
     */
    @Test
    void shouldReturnSuppliedClassLoaderWhenNotNull() {
        ClassLoader supplied = new ClassLoader() {
        };
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(supplied);
        assertSame(supplied, result, "The method must return the supplied ClassLoader when it is not null");
    }

    /**
     * When {@code null} is supplied and the thread context class loader is set,
     * the method should fall back to the thread context class loader.
     */
    @Test
    void shouldFallBackToThreadContextClassLoaderWhenArgumentIsNull() {
        ClassLoader contextLoader = new ClassLoader() {
        };
        Thread.currentThread().setContextClassLoader(contextLoader);
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
        assertSame(contextLoader, result, "The method must return the thread context ClassLoader when the argument is null");
    }

    /**
     * When {@code null} is supplied and the thread context class loader is also {@code null},
     * the method should fall back to {@code SmallRyeConfigProviderResolver.SYSTEM_CL}.
     */
    @Test
    void shouldFallBackToSystemClassLoaderWhenBothAreNull() {
        // Ensure the thread context class loader is null
        Thread.currentThread().setContextClassLoader(null);
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
        assertSame(SmallRyeConfigProviderResolver.SYSTEM_CL, result, "The method must return SYSTEM_CL when both the argument and the thread context ClassLoader are null");
    }

    /**
     * Verifies that a supplied non‑null {@link ClassLoader} is returned unchanged
     * and that {@link SecuritySupport#getContextClassLoader()} is **not**
     * invoked.
     */
    @Test
    void shouldReturnSuppliedClassLoaderWithoutCallingSecuritySupport() {
        ClassLoader supplied = new URLClassLoader(new URL[0]);
        try (MockedStatic<SecuritySupport> mocked = mockStatic(SecuritySupport.class)) {
            ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(supplied);
            assertSame(supplied, result, "Returned ClassLoader must be the supplied instance");
            mocked.verifyNoInteractions();
        }
    }

    /**
     * When the argument is {@code null} and {@link SecuritySupport#getContextClassLoader()}
     * returns a non‑null loader, that loader should be returned.
     */
    @Test
    void shouldUseSecuritySupportWhenArgumentIsNullAndContextIsNonNull() {
        ClassLoader mockedContext = new URLClassLoader(new URL[0]);
        ClassLoader systemCl = new URLClassLoader(new URL[0]);
        // Preserve original SYSTEM_CL and restore it after the test
        ClassLoader originalSystemCl = getSystemCl();
        setSystemCl(systemCl);
        try (MockedStatic<SecuritySupport> mocked = mockStatic(SecuritySupport.class)) {
            mocked.when(SecuritySupport::getContextClassLoader).thenReturn(mockedContext);
            ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
            assertSame(mockedContext, result, "The method must return the ClassLoader supplied by SecuritySupport");
        } finally {
            setSystemCl(originalSystemCl);
        }
    }

    /**
     * When both the argument and {@link SecuritySupport#getContextClassLoader()}
     * are {@code null}, the method must fall back to {@code SYSTEM_CL}.
     */
    @Test
    void shouldFallBackToSystemClWhenBothArgumentAndSecuritySupportReturnNull() {
        ClassLoader systemCl = new URLClassLoader(new URL[0]);
        ClassLoader originalSystemCl = getSystemCl();
        setSystemCl(systemCl);
        try (MockedStatic<SecuritySupport> mocked = mockStatic(SecuritySupport.class)) {
            mocked.when(SecuritySupport::getContextClassLoader).thenReturn(null);
            ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
            assertSame(systemCl, result, "The method must return SYSTEM_CL when both sources are null");
        } finally {
            setSystemCl(originalSystemCl);
        }
    }

    /**
     * If {@link SecuritySupport#getContextClassLoader()} throws a {@link SecurityException},
     * the exception must propagate unchanged.
     */
    @Test
    void shouldPropagateSecurityExceptionFromSecuritySupport() {
        try (MockedStatic<SecuritySupport> mocked = mockStatic(SecuritySupport.class)) {
            mocked.when(SecuritySupport::getContextClassLoader).thenThrow(new SecurityException("access denied"));
            assertThrows(SecurityException.class, () -> SmallRyeConfigProviderResolver.getRealClassLoader(null), "SecurityException should be propagated");
        }
    }

    /**
     * If {@link SecuritySupport#getContextClassLoader()} throws an unexpected
     * {@link IllegalStateException}, the exception must also propagate.
     */
    @Test
    void shouldPropagateUnexpectedRuntimeExceptionFromSecuritySupport() {
        try (MockedStatic<SecuritySupport> mocked = mockStatic(SecuritySupport.class)) {
            mocked.when(SecuritySupport::getContextClassLoader).thenThrow(new IllegalStateException("unexpected"));
            assertThrows(IllegalStateException.class, () -> SmallRyeConfigProviderResolver.getRealClassLoader(null), "IllegalStateException should be propagated");
        }
    }

    /**
     * When a custom subclass of {@link ClassLoader} is supplied, the exact same instance
     * must be returned, demonstrating that the method does not perform any type‑specific handling.
     */
    @Test
    void shouldReturnExactSubclassInstanceWhenSupplied() {
        ClassLoader parent = getClass().getClassLoader();
        ClassLoader myLoader = new MyClassLoader(parent);
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(myLoader);
        assertSame(myLoader, result, "The method must return the exact subclass instance that was supplied");
    }
}
