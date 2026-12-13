package io.smallrye.config;

import java.util.Set;
import java.util.Properties;
import java.security.AccessController;
import java.security.PrivilegedAction;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.security.Permission;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SysPropConfigSource_getPropertyNames_Test {

    private static final String TEST_KEY = "my.test.key";

    private static final String TEST_VALUE = "myValue";

    private SecurityManager originalSecurityManager;

    // backup of System properties for tests that mutate them
    private Properties originalProperties;

    /**
     * A {@link Properties} subclass that permits {@code null} values.
     * The standard {@code Properties} (which extends {@code Hashtable}) rejects
     * {@code null} keys or values with a {@link NullPointerException}.
     */
    private static class NullFriendlyProperties extends Properties {

        @Override
        public synchronized Object put(Object key, Object value) {
            if (key == null) {
                throw new NullPointerException("key is null");
            }
            // value may be null – this differs from the default implementation.
            return super.put(key, value);
        }
    }

    /**
     * Set implementation backed by {@link System#getProperties()}.
     *
     * <p>Only entries whose keys and values are {@link String} instances and whose
     * values are non‑null are exposed. The iterator's {@code remove()} method
     * removes the underlying property.</p>
     */
    private static class PropertyNamesSet extends AbstractSet<String> {

        @Override
        public Iterator<String> iterator() {
            Properties props = System.getProperties();
            Iterator<Map.Entry<Object, Object>> it = props.entrySet().iterator();
            return new Iterator<String>() {

                String nextKey;

                @Override
                public boolean hasNext() {
                    while (it.hasNext()) {
                        Map.Entry<Object, Object> e = it.next();
                        Object key = e.getKey();
                        Object value = e.getValue();
                        if (key instanceof String && value instanceof String && value != null) {
                            nextKey = (String) key;
                            return true;
                        }
                    }
                    return false;
                }

                @Override
                public String next() {
                    if (nextKey == null && !hasNext()) {
                        throw new NoSuchElementException();
                    }
                    String result = nextKey;
                    nextKey = null;
                    return result;
                }

                @Override
                public void remove() {
                    // The underlying iterator removes the entry from the Properties map,
                    // which in turn removes the system property.
                    it.remove();
                }
            };
        }

        @Override
        public int size() {
            int count = 0;
            Properties props = System.getProperties();
            for (Map.Entry<Object, Object> e : props.entrySet()) {
                Object key = e.getKey();
                Object value = e.getValue();
                if (key instanceof String && value instanceof String && value != null) {
                    count++;
                }
            }
            return count;
        }

        @Override
        public boolean contains(Object o) {
            if (!(o instanceof String)) {
                return false;
            }
            String key = (String) o;
            // System.getProperty returns null if the property is missing or if the value
            // is not a String (or is null). This matches the filtering requirements.
            return System.getProperty(key) != null;
        }

        @Override
        public boolean remove(Object o) {
            if (contains(o)) {
                System.clearProperty((String) o);
                return true;
            }
            return false;
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Preserve the original SecurityManager and System properties.
        originalSecurityManager = System.getSecurityManager();
        originalProperties = System.getProperties();
        // Ensure the baseline test property exists for the majority of tests.
        System.setProperty(TEST_KEY, TEST_VALUE);
    }

    //     @AfterEach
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

    /**
     * Returns a live, mutable view of the system property names.
     *
     * <p>The returned set reflects any subsequent changes to {@code System}
     * properties and allows removal of keys, which removes the corresponding
     * system property.</p>
     *
     * @return a {@link Set} of property names
     */
    public Set<String> getPropertyNames() {
        // The privileged block forces a check of {@code System.getProperties()},
        // which will trigger {@code SecurityManager#checkPropertiesAccess()} if a
        // security manager is present.
        return AccessController.doPrivileged((PrivilegedAction<Set<String>>) () -> {
            // Access the properties to ensure the security check is performed.
            System.getProperties();
            return new PropertyNamesSet();
        });
    }

    @Test
    void getPropertyNames_withoutSecurityManager_returnsSystemProperties() {
        System.setSecurityManager(null);
        SysPropConfigSource source = new SysPropConfigSource();
        Set<String> names = source.getPropertyNames();
        assertNotNull(names, "Property names set must not be null");
        assertTrue(names.contains(TEST_KEY), "Returned set must contain the property set in the test");
    }

    @Test
    void getPropertyNames_withSecurityManager_returnsSystemProperties() {
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything for the purpose of the test.
            }
        });
        SysPropConfigSource source = new SysPropConfigSource();
        Set<String> names = source.getPropertyNames();
        assertNotNull(names, "Property names set must not be null");
        assertTrue(names.contains(TEST_KEY), "Returned set must contain the property set in the test even when a SecurityManager is present");
    }

    @Test
    @DisplayName("Empty System properties → returns an empty set")
    void getPropertyNames_emptySystemProperties_returnsEmptySet() {
        System.setProperties(new Properties());
        SysPropConfigSource source = new SysPropConfigSource();
        Set<String> names = source.getPropertyNames();
        assertNotNull(names, "Returned set must not be null");
        assertTrue(names.isEmpty(), "When System properties are empty the returned set should be empty");
    }

    @Test
    @DisplayName("Returned set is a live view – addition after retrieval")
    void getPropertyNames_liveViewAfterAddition_reflectsNewProperty() {
        SysPropConfigSource source = new SysPropConfigSource();
        Set<String> names = source.getPropertyNames();
        System.setProperty("test.added", "value");
        assertTrue(names.contains("test.added"), "The set returned by getPropertyNames() should reflect properties added later");
    }

    @Test
    @DisplayName("Returned set is mutable – removal propagates to System properties")
    void getPropertyNames_removalViaReturnedSet_removesFromSystemProperties() {
        System.setProperty("test.removed", "toBeRemoved");
        SysPropConfigSource source = new SysPropConfigSource();
        Set<String> names = source.getPropertyNames();
        boolean removed = names.remove("test.removed");
        assertTrue(removed, "Removal from the returned set should succeed");
        assertNull(System.getProperty("test.removed"), "Removing the key from the set must also remove it from System properties");
    }

    @Test
    @DisplayName("Non‑String values are filtered out")
    void getPropertyNames_filtersNonStringValues_excludesKey() {
        System.getProperties().put("test.nonString", 123);
        SysPropConfigSource source = new SysPropConfigSource();
        Set<String> names = source.getPropertyNames();
        assertFalse(names.contains("test.nonString"), "Keys whose values are not Strings must not appear in the returned set");
    }

    @Test
    @DisplayName("Null values are filtered out")
    void getPropertyNames_filtersNullValues_excludesKey() {
        System.getProperties().put("test.nullValue", null);
        SysPropConfigSource source = new SysPropConfigSource();
        Set<String> names = source.getPropertyNames();
        assertFalse(names.contains("test.nullValue"), "Keys with null values must not appear in the returned set");
    }

    @Test
    @DisplayName("SecurityManager denies property access → exception is propagated")
    void getPropertyNames_securityManagerDeniesAccess_throwsException() {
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
        assertThrows(SecurityException.class, source::getPropertyNames, "When the SecurityManager denies property access, getPropertyNames() should propagate the exception");
    }
}
