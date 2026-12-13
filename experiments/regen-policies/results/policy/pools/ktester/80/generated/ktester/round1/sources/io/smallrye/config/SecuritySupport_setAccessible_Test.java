import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import java.lang.reflect.ReflectPermission;
import java.security.Permission;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SecuritySupport_setAccessible_Test {

    /**
     * Keep the original SecurityManager so we can restore it after the tests.
     */
    private static SecurityManager originalSecurityManager;

    class Dummy {

        private String secret;
    }

//     class Dummy {

        private String secret;
    }

//     class Dummy {

        private String secret;
    }

    /**
     * Minimal concrete {@link AccessibleObject} that can be configured to:
     * <ul>
     *   <li>record the flag passed to {@code setAccessible}</li>
     *   <li>throw a supplied {@link RuntimeException} (or {@link Error}) when
     *       {@code setAccessible} is invoked</li>
     * </ul>
     */
    private static final class TestAccessibleObject extends AccessibleObject {

        private boolean accessibleFlag;

        // may be null
        private final RuntimeException toThrow;

        // may be null
        private final Error toThrowError;

        TestAccessibleObject(RuntimeException toThrow, Error toThrowError) {
            this.toThrow = toThrow;
            this.toThrowError = toThrowError;
        }

        @Override
        public void setAccessible(boolean flag) {
            if (toThrow != null) {
                throw toThrow;
            }
            if (toThrowError != null) {
                throw toThrowError;
            }
            this.accessibleFlag = flag;
        }

        @Override
        public boolean isAccessible() {
            return accessibleFlag;
        }

        @Override
        public String toString() {
            return "TestAccessibleObject";
        }
    }

//     class Dummy {

        private String secret;
    }

//     class Dummy {

        private String secret;
    }

//     class Dummy {

        private String secret;
    }

    @BeforeAll
    static void setupBeforeAll() {
        originalSecurityManager = System.getSecurityManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the SecurityManager is cleared after each test that installs a custom one.
        System.setSecurityManager(null);
    }

    @AfterAll
    static void teardownAfterAll() {
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Installs a Mockito mock into the static {@code ConfigLogging.log} field.
     *
     * @return a {@link MockedStatic} that will restore the original field when closed
     */
//     private static MockedStatic<ConfigLogging> mockConfigLogging() throws Exception {
//         MockedStatic<io.smallrye.config._private.ConfigLogging> mockedStatic = mockStatic(io.smallrye.config._private.ConfigLogging.class);
//         // Create a mock instance that will be stored in the static field
//         io.smallrye.config._private.ConfigLogging mockInstance = mock(io.smallrye.config._private.ConfigLogging.class);
//         // Use reflection to replace the private static field
//         var field = io.smallrye.config._private.ConfigLogging.class.getDeclaredField("log");
//         field.setAccessible(true);
//         field.set(null, mockInstance);
//         // When the static field is accessed, the mock instance will be returned
//         mockedStatic.when(() -> io.smallrye.config._private.ConfigLogging.log).thenReturn(mockInstance);
//         return mockedStatic;
//     }

    /**
     * When no {@link SecurityManager} is installed the method should simply delegate to
     * {@link AccessibleObject#setAccessible(boolean)}.
     */
//     @Test
//     void setAccessible_withoutSecurityManager_setsFlag() throws Exception {
//         // make sure no security manager is present
//         System.setSecurityManager(null);
//         class Dummy {
// 
//             private String secret;
//         }
//         Field field = Dummy.class.getDeclaredField("secret");
//         assertFalse(field.isAccessible(), "field should start as not accessible");
//         // invoke the method under test
//         SecuritySupport.setAccessible(field, true);
//         assertTrue(field.isAccessible(), "field should be made accessible");
//     }

    /**
     * When a {@link SecurityManager} is present the call is wrapped in a privileged action.
     * If the underlying {@code setAccessible} throws a {@link SecurityException},
     * the exception is caught and logged – the method must **not** propagate the exception.
     */
//     @Test
//     void setAccessible_withSecurityManager_handlesSecurityException() throws Exception {
//         // Install a SecurityManager that denies the ReflectPermission required for
//         // suppressing Java language access checks.
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // Deny only the permission that allows setAccessible to succeed.
//                 if (perm instanceof ReflectPermission) {
//                     throw new SecurityException("ReflectPermission denied");
//                 }
//                 // otherwise allow
//             }
//         });
//         class Dummy {
// 
//             private String secret;
//         }
//         Field field = Dummy.class.getDeclaredField("secret");
//         assertFalse(field.isAccessible(), "field should start as not accessible");
//         // knowledge of its internal structure, which is not part of the public API.
//         // Therefore we simply assert that the call does not throw and the accessible flag
//         // remains unchanged.
//         assertDoesNotThrow(() -> SecuritySupport.setAccessible(field, true), "setAccessible must not propagate SecurityException when a SecurityManager is present");
//         // Because the security manager denied the operation, the flag must still be false.
//         assertFalse(field.isAccessible(), "field must remain not accessible when setAccessible is blocked by a SecurityManager");
//     }

    /**
     * When a {@link SecurityManager} is present but does **not** prevent the operation,
     * the method should still make the object accessible.
     */
//     @Test
//     void setAccessible_withSecurityManager_allowsWhenPermissionGranted() throws Exception {
//         // SecurityManager that allows everything (including ReflectPermission)
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // Allow all permissions
//             }
//         });
//         class Dummy {
// 
//             private String secret;
//         }
//         Field field = Dummy.class.getDeclaredField("secret");
//         assertFalse(field.isAccessible(), "field should start as not accessible");
//         // Should succeed even though a SecurityManager is present
//         SecuritySupport.setAccessible(field, true);
//         assertTrue(field.isAccessible(), "field should be made accessible");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void setAccessible_withoutSecurityManager_callsDirectly_trueFlag() throws Exception {
//         System.setSecurityManager(null);
//         TestAccessibleObject obj = new TestAccessibleObject(null, null);
//         assertFalse(obj.isAccessible(), "pre‑condition: not accessible");
//         SecuritySupport.setAccessible(obj, true);
//         assertTrue(obj.isAccessible(), "object should be made accessible");
//     }

//     @Test
//     void setAccessible_withoutSecurityManager_callsDirectly_falseFlag() throws Exception {
//         System.setSecurityManager(null);
//         TestAccessibleObject obj = new TestAccessibleObject(null, null);
//         assertFalse(obj.isAccessible(), "pre‑condition: not accessible");
//         SecuritySupport.setAccessible(obj, false);
//         assertFalse(obj.isAccessible(), "object should remain not accessible");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void setAccessible_withoutSecurityManager_propagatesSecurityException() {
//         System.setSecurityManager(null);
//         TestAccessibleObject obj = new TestAccessibleObject(new SecurityException("forced"), null);
//         SecurityException thrown = assertThrows(SecurityException.class, () -> SecuritySupport.setAccessible(obj, true), "SecurityException must propagate when no SecurityManager is present");
//         assertEquals("forced", thrown.getMessage());
//     }

    // -----------------------------------------------------------------
//     @Test
//     void setAccessible_nullObject_throwsNullPointerException() {
//         System.setSecurityManager(null);
//         assertThrows(NullPointerException.class, () -> SecuritySupport.setAccessible(null, true));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void setAccessible_withSecurityManager_successfulPrivilegedCall() throws Exception {
//         // Allow everything – the ReflectPermission check will succeed
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // allow all
//             }
//         });
//         TestAccessibleObject obj = new TestAccessibleObject(null, null);
//         assertFalse(obj.isAccessible(), "pre‑condition: not accessible");
//         SecuritySupport.setAccessible(obj, true);
//         assertTrue(obj.isAccessible(), "object should be made accessible inside privileged action");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void setAccessible_withSecurityManager_securityExceptionIsLogged() throws Exception {
//         // SecurityManager that allows the reflective operation (otherwise the
//         // call would be blocked before reaching our catch block)
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // allow all
//             }
//         });
//         // Mock the ConfigLogging static field
//         try (MockedStatic<io.smallrye.config._private.ConfigLogging> mocked = mockConfigLogging()) {
//             // the mock instance we injected
//             io.smallrye.config._private.ConfigLogging mockLog = io.smallrye.config._private.ConfigLogging.log;
//             TestAccessibleObject obj = new TestAccessibleObject(new SecurityException("blocked"), null);
//             // The method must swallow the exception and *not* re‑throw it
//             assertDoesNotThrow(() -> SecuritySupport.setAccessible(obj, true), "SecurityException must be swallowed when a SecurityManager is present");
//             // Verify that the logging method was invoked with the correct arguments
//             verify(mockLog, times(1)).failedToSetAccessible(any(SecurityException.class), eq(obj.toString()));
//         }
//     }

    // -----------------------------------------------------------------
//     @Test
//     void setAccessible_withSecurityManager_illegalArgumentExceptionPropagates() {
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // allow all
//             }
//         });
//         TestAccessibleObject obj = new TestAccessibleObject(new IllegalArgumentException("bad arg"), null);
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> SecuritySupport.setAccessible(obj, true), "Non‑SecurityException must propagate");
//         assertEquals("bad arg", thrown.getMessage());
//     }

//     @Test
//     void setAccessible_withSecurityManager_errorPropagates() {
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // allow all
//             }
//         });
//         TestAccessibleObject obj = new TestAccessibleObject(null, new AssertionError("assertion failure"));
//         AssertionError thrown = assertThrows(AssertionError.class, () -> SecuritySupport.setAccessible(obj, false), "Error must propagate unchanged");
//         assertEquals("assertion failure", thrown.getMessage());
//     }

    // -----------------------------------------------------------------
//     @Test
//     void setAccessible_withSecurityManager_permissionDenied_securityExceptionSwallowed() throws Exception {
//         // SecurityManager that denies ReflectPermission – this will cause
//         // setAccessible to throw a SecurityException inside the privileged action.
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 if (perm instanceof ReflectPermission) {
//                     throw new SecurityException("ReflectPermission denied");
//                 }
//             }
//         });
//         // Mock logging to verify that the exception is logged
//         try (MockedStatic<io.smallrye.config._private.ConfigLogging> mocked = mockConfigLogging()) {
//             io.smallrye.config._private.ConfigLogging mockLog = io.smallrye.config._private.ConfigLogging.log;
//             TestAccessibleObject obj = new TestAccessibleObject(null, null);
//             assertFalse(obj.isAccessible(), "pre‑condition: not accessible");
//             // The call must not throw, but the flag stays unchanged because the
//             // underlying operation was blocked.
//             assertDoesNotThrow(() -> SecuritySupport.setAccessible(obj, true));
//             assertFalse(obj.isAccessible(), "accessible flag must remain false when permission is denied");
//             // Verify logging of the SecurityException produced by the permission check
//             verify(mockLog, times(1)).failedToSetAccessible(any(SecurityException.class), eq(obj.toString()));
//         }
//     }
}