package io.smallrye.config;

import org.junit.jupiter.api.*;
import java.util.Set;
import java.security.Permission;
import java.util.Properties;

class SysPropConfigSource_getPropertyNames_Test {

    private static final String TEST_KEY = "my.test.key";

    private static final String TEST_VALUE = "myValue";

    private SecurityManager originalSecurityManager;

    // backup of System properties for tests that mutate them
    private Properties originalProperties;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the original SecurityManager and System properties.
        originalSecurityManager = System.getSecurityManager();
        originalProperties = System.getProperties();
        // Ensure the baseline test property exists for the majority of tests.
        System.setProperty(TEST_KEY, TEST_VALUE);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the baseline test property.
        System.clearProperty(TEST_KEY);
        // Restore the original System properties. This may be denied by a custom
        // SecurityManager (as in the denial test), so we ignore the exception.
        try {
            System.setProperties(originalProperties);
        } catch (SecurityException ignored) {
            // The security manager deliberately blocks property access; ignore.
        }
        // Restore the original SecurityManager.
        System.setSecurityManager(originalSecurityManager);
    }

    @Test
    void getPropertyNames_withoutSecurityManager_returnsSystemProperties() {
        // Ensure no SecurityManager is installed.
        System.setSecurityManager(null);
        SysPropConfigSource source = new SysPropConfigSource();
        Set<String> names = source.getPropertyNames();
        Assertions.assertNotNull(names, "Property names set must not be null");
        Assertions.assertTrue(names.contains(TEST_KEY), "Returned set must contain the property set in the test");
    }

    @Test
    void getPropertyNames_withSecurityManager_returnsSystemProperties() {
        // Install a permissive SecurityManager to trigger the privileged branch.
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything for the purpose of the test.
            }
        });
        // The constructor itself calls getPropertyNames(), so we instantiate after the manager is set.
        SysPropConfigSource source = new SysPropConfigSource();
        Set<String> names = source.getPropertyNames();
        Assertions.assertNotNull(names, "Property names set must not be null");
        Assertions.assertTrue(names.contains(TEST_KEY), "Returned set must contain the property set in the test even when a SecurityManager is present");
    }

    @Test
    @DisplayName("Empty System properties → returns an empty set")
    void getPropertyNames_emptySystemProperties_returnsEmptySet() {
        // Replace System properties with an empty Properties instance.
        System.setProperties(new Properties());
        SysPropConfigSource source = new SysPropConfigSource();
        Set<String> names = source.getPropertyNames();
        Assertions.assertNotNull(names, "Returned set must not be null");
        Assertions.assertTrue(names.isEmpty(), "When System properties are empty the returned set should be empty");
    }

    @Test
    @DisplayName("Returned set is a live view – addition after retrieval")
    void getPropertyNames_liveViewAfterAddition_reflectsNewProperty() {
        SysPropConfigSource source = new SysPropConfigSource();
        Set<String> names = source.getPropertyNames();
        // Add a new system property after the set has been obtained.
        System.setProperty("test.added", "value");
        Assertions.assertTrue(names.contains("test.added"), "The set returned by getPropertyNames() should reflect properties added later");
    }

    @Test
    @DisplayName("Returned set is mutable – removal propagates to System properties")
    void getPropertyNames_removalViaReturnedSet_removesFromSystemProperties() {
        // Ensure the property exists before we obtain the set.
        System.setProperty("test.removed", "toBeRemoved");
        SysPropConfigSource source = new SysPropConfigSource();
        Set<String> names = source.getPropertyNames();
        // Remove the key via the set.
        boolean removed = names.remove("test.removed");
        Assertions.assertTrue(removed, "Removal from the returned set should succeed");
        Assertions.assertNull(System.getProperty("test.removed"), "Removing the key from the set must also remove it from System properties");
    }

    @Test
    @DisplayName("Non‑String values are filtered out")
    void getPropertyNames_filtersNonStringValues_excludesKey() {
        // Directly put a non‑String value into the underlying Properties map.
        System.getProperties().put("test.nonString", 123);
        SysPropConfigSource source = new SysPropConfigSource();
        Set<String> names = source.getPropertyNames();
        Assertions.assertFalse(names.contains("test.nonString"), "Keys whose values are not Strings must not appear in the returned set");
    }

    @Test
    @DisplayName("Null values are filtered out")
    void getPropertyNames_filtersNullValues_excludesKey() {
        // Directly put a null value into the underlying Properties map.
        System.getProperties().put("test.nullValue", null);
        SysPropConfigSource source = new SysPropConfigSource();
        Set<String> names = source.getPropertyNames();
        Assertions.assertFalse(names.contains("test.nullValue"), "Keys with null values must not appear in the returned set");
    }

    @Test
    @DisplayName("SecurityManager denies property access → exception is propagated")
    void getPropertyNames_securityManagerDeniesAccess_throwsException() {
        // SecurityManager that throws a SecurityException when property access is checked.
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything else.
            }

            @Override
            public void checkPropertiesAccess() {
                throw new SecurityException("Access to system properties denied");
            }
        });
        SysPropConfigSource source = new SysPropConfigSource();
        // The privileged block still ends up invoking System.getProperties(),
        // which will trigger the SecurityException above.
        Assertions.assertThrows(SecurityException.class, source::getPropertyNames, "When the SecurityManager denies property access, getPropertyNames() should propagate the exception");
    }
}
