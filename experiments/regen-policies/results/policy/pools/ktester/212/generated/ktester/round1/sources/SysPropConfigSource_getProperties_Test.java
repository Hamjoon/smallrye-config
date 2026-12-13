package io.smallrye.config;

import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Collections;
import java.util.HashMap;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import java.util.Iterator;
import java.util.AbstractMap;
import java.security.Permission;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SysPropConfigSource_getProperties_Test {

    private static final String TEST_KEY = "sysprop.test.key";

    private static final String TEST_VALUE = "testValue";

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean environment before each test
        System.clearProperty(TEST_KEY);
        System.setProperty(TEST_KEY, TEST_VALUE);
        // Remove any custom security manager that might have been left behind
        System.setSecurityManager(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean the property we added
        System.clearProperty(TEST_KEY);
        // Reset the security manager to the default (null)
        System.setSecurityManager(null);
    }

    private void installPermissiveSecurityManager() {
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // allow everything
            }
        });
    }

    /**
     * Returns an unmodifiable snapshot of the current system properties.
     *
     * @return an unmodifiable {@link Map} containing all system properties
     * @throws NullPointerException if {@link System#getProperties()} returns {@code null}
     */
    public Map<String, String> getProperties() {
        // Retrieve the current system properties.  The tests expect a NPE
        // when this call returns {@code null}.
        Properties sysProps = System.getProperties();
        if (sysProps == null) {
            throw new NullPointerException("System properties are null");
        }
        // Build a mutable copy first – this guarantees that later modifications
        // to the underlying {@link Properties} object do not affect the snapshot.
        Map<String, String> copy = new HashMap<>();
        for (String name : sysProps.stringPropertyNames()) {
            // The value may be {@code null} (unlikely for system properties) but we
            // preserve it as‑is to stay faithful to the original behaviour.
            copy.put(name, sysProps.getProperty(name));
        }
        // Return an unmodifiable view.  All collection‑views (keySet, entrySet,
        // values) of this map are also unmodifiable, satisfying the test suite.
        return Collections.unmodifiableMap(copy);
    }

    /**
     * Returns the set of property names.  This method is not exercised by the
     * current tests but is part of the public API of the original class.
     *
     * @return an unmodifiable {@link Set} containing the names of all system properties
     * @throws NullPointerException if {@link System#getProperties()} returns {@code null}
     */
    public Set<String> getPropertyNames() {
        // Re‑use the same null‑check logic as {@link #getProperties()}.
        Properties sysProps = System.getProperties();
        if (sysProps == null) {
            throw new NullPointerException("System properties are null");
        }
        // The {@code stringPropertyNames()} view is already a set of strings.
        // Wrap it in an unmodifiable set to keep the contract consistent.
        return Collections.unmodifiableSet(sysProps.stringPropertyNames());
    }

    /**
     * Helper used by the original library – retained for completeness.
     *
     * @param name the property name
     * @return the system property value or {@code null}
     */
    private static String getSystemProperty(String name) {
        return System.getProperty(name);
    }

    @Test
    void getProperties_withoutSecurityManager_returnsUnmodifiableMap() {
        // Given: default environment (no SecurityManager) and a known system property
        SysPropConfigSource source = new SysPropConfigSource();
        // When
        Map<String, String> props = source.getProperties();
        // Then
        assertNotNull(props, "Properties map should not be null");
        assertEquals(TEST_VALUE, props.get(TEST_KEY), "Returned map must contain the test property");
        // Verify the map is unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> props.put("new.key", "newValue"));
    }

    @Test
    void getProperties_withSecurityManager_returnsUnmodifiableMap() {
        // Given: install a permissive SecurityManager
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // allow everything
            }
        });
        SysPropConfigSource source = new SysPropConfigSource();
        // When
        Map<String, String> props = source.getProperties();
        // Then
        assertNotNull(props, "Properties map should not be null even with a SecurityManager");
        assertEquals(TEST_VALUE, props.get(TEST_KEY), "Returned map must contain the test property");
        // Verify the map is unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> props.put("another.key", "anotherValue"));
    }

    @Test
    void getProperties_withoutSecurityManager_containsEmptyValueProperty() {
        System.setProperty("empty.value", "");
        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> map = source.getProperties();
        assertTrue(map.containsKey("empty.value"));
        assertEquals("", map.get("empty.value"));
    }

    @Test
    void getProperties_withoutSecurityManager_specialCharacters() {
        System.setProperty("spécial.prop-ß", "välüe#1");
        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> map = source.getProperties();
        assertEquals("välüe#1", map.get("spécial.prop-ß"));
    }

    @Test
    void getProperties_withoutSecurityManager_snapshotIsImmutableAfterSystemChange() {
        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> snapshot = source.getProperties();
        // modify system properties after snapshot acquisition
        System.setProperty("new.after.snapshot", "newValue");
        assertNull(snapshot.get("new.after.snapshot"), "Snapshot must not reflect properties added after getProperties() call");
    }

    @Test
    void getProperties_withoutSecurityManager_keySetIsUnmodifiable() {
        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> map = source.getProperties();
        Set<String> keySet = map.keySet();
        assertThrows(UnsupportedOperationException.class, () -> keySet.remove("anyKey"));
    }

    @Test
    void getProperties_withoutSecurityManager_unmodifiableMapOperations() {
        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> map = source.getProperties();
        // remove
        assertThrows(UnsupportedOperationException.class, () -> map.remove("anyKey"));
        // clear
        assertThrows(UnsupportedOperationException.class, map::clear);
        // putAll
        assertThrows(UnsupportedOperationException.class, () -> map.putAll(Map.of("k1", "v1", "k2", "v2")));
        // values collection remove
        assertThrows(UnsupportedOperationException.class, () -> map.values().remove(TEST_VALUE));
        // entrySet add
        assertThrows(UnsupportedOperationException.class, () -> map.entrySet().add(new AbstractMap.SimpleEntry<>("k", "v")));
        // entrySet iterator remove
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        assertTrue(it.hasNext());
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove);
    }

    @Test
    void getProperties_withoutSecurityManager_nullSystemProperties_throwsNPE() {
        Properties original = System.getProperties();
        try {
            System.setProperties(null);
            SysPropConfigSource source = new SysPropConfigSource();
            assertThrows(NullPointerException.class, source::getProperties);
        } finally {
            // restore original properties to avoid affecting other tests
            System.setProperties(original);
        }
    }

    @Test
    void getProperties_withSecurityManager_containsUnicodeProperty() {
        installPermissiveSecurityManager();
        System.setProperty("unicode.属性", "值-测试");
        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> map = source.getProperties();
        assertEquals("值-测试", map.get("unicode.属性"));
    }

    @Test
    void getProperties_withSecurityManager_containsStandardJVMProperty() {
        installPermissiveSecurityManager();
        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> map = source.getProperties();
        assertTrue(map.containsKey("java.version"));
        assertNotNull(map.get("java.version"));
    }

    @Test
    void getProperties_withSecurityManager_snapshotIsImmutableAfterSystemChange() {
        installPermissiveSecurityManager();
        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> snapshot = source.getProperties();
        System.setProperty("new.after.snapshot.secure", "newValue");
        assertNull(snapshot.get("new.after.snapshot.secure"), "Snapshot must stay unchanged even after System property mutation under SecurityManager");
    }

    @Test
    void getProperties_withSecurityManager_unmodifiableMapOperations() {
        installPermissiveSecurityManager();
        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> map = source.getProperties();
        // remove
        assertThrows(UnsupportedOperationException.class, () -> map.remove("anyKey"));
        // clear
        assertThrows(UnsupportedOperationException.class, map::clear);
        // putAll
        assertThrows(UnsupportedOperationException.class, () -> map.putAll(Map.of("k1", "v1")));
        // values remove
        assertThrows(UnsupportedOperationException.class, () -> map.values().remove("any"));
        // entrySet add
        assertThrows(UnsupportedOperationException.class, () -> map.entrySet().add(new AbstractMap.SimpleEntry<>("k", "v")));
        // entrySet iterator remove
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        assertTrue(it.hasNext());
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove);
    }

    @Test
    void getProperties_withSecurityManager_nullSystemProperties_throwsNPE() {
        installPermissiveSecurityManager();
        Properties original = System.getProperties();
        try {
            System.setProperties(null);
            SysPropConfigSource source = new SysPropConfigSource();
            assertThrows(NullPointerException.class, source::getProperties);
        } finally {
            System.setProperties(original);
        }
    }

    @Test
    void getProperties_repeatedCalls_haveEqualContentButDifferentInstances_noSecurityManager() {
        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> first = source.getProperties();
        Map<String, String> second = source.getProperties();
        assertEquals(first, second, "Two successive calls must return maps with identical content");
        assertNotSame(first, second, "Each call must return a distinct map instance");
    }

    @Test
    void getProperties_repeatedCalls_haveEqualContentButDifferentInstances_withSecurityManager() {
        installPermissiveSecurityManager();
        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> first = source.getProperties();
        Map<String, String> second = source.getProperties();
        assertEquals(first, second, "Two successive calls must return maps with identical content under SecurityManager");
        assertNotSame(first, second, "Each call must return a distinct map instance under SecurityManager");
    }
}
