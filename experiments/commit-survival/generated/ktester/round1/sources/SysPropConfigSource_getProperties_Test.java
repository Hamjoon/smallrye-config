package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.security.AccessControlException;
import java.security.Permission;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

class SysPropConfigSource_getProperties_Test {

    private static final String TEST_KEY = "sysprop.test.key";

    private static final String TEST_VALUE = "testValue";

    /**
     * Keep track of any extra keys we add so they can be removed after each test.
     */
    private final List<String> extraKeys = new ArrayList<>();

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the test property is present before each test
        System.setProperty(TEST_KEY, TEST_VALUE);
        extraKeys.clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the test property after each test to avoid side‑effects
        System.clearProperty(TEST_KEY);
        // Remove any additional properties we introduced during a test
        extraKeys.forEach(System::clearProperty);
    }

    @Test
    void getPropertiesShouldContainSystemProperties() {
        // given
        SysPropConfigSource source = new SysPropConfigSource();
        // when
        Map<String, String> props = source.getProperties();
        // then
        assertNotNull(props, "The returned properties map must not be null");
        assertTrue(props.containsKey(TEST_KEY), "The map should contain the test system property");
        assertEquals(TEST_VALUE, props.get(TEST_KEY), "The value of the test system property must match");
    }

    @Test
    void getPropertiesMapShouldBeUnmodifiable() {
        // given
        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> props = source.getProperties();
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> props.put("new.key", "newValue"), "The properties map returned by getProperties() must be unmodifiable");
    }

    /* --------------------------------------------------------------
     *  1. Normal behaviour – populated system properties
     * -------------------------------------------------------------- */
    @Test
    void getPropertiesMirrorsCurrentSystemProperties() {
        // arrange a few known properties
        System.setProperty("app.name", "TestApp");
        System.setProperty("app.version", "1.0.0");
        System.setProperty("user.timezone", "UTC");
        extraKeys.addAll(List.of("app.name", "app.version", "user.timezone"));
        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> map = source.getProperties();
        Map<String, String> expected = Map.of("app.name", "TestApp", "app.version", "1.0.0", "user.timezone", "UTC");
        assertEquals(expected, map, "Returned map must exactly match the current System properties");
    }

    /* --------------------------------------------------------------
     *  2. Normal behaviour – empty system properties
     * -------------------------------------------------------------- */
    @Test
    void getPropertiesReturnsEmptyMapWhenSystemPropertiesCleared() {
        // clear everything except the mandatory test key
        Properties sysProps = System.getProperties();
        Set<Object> keys = new HashSet<>(sysProps.keySet());
        for (Object key : keys) {
            if (!TEST_KEY.equals(key)) {
                System.clearProperty(key.toString());
            }
        }
        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> map = source.getProperties();
        // only the test key should remain
        assertEquals(1, map.size());
        assertEquals(TEST_VALUE, map.get(TEST_KEY));
    }

    /* --------------------------------------------------------------
     *  3. Immutability of returned map (already covered) and its views
     * -------------------------------------------------------------- */
    @Test
    void entrySetIteratorRemoveThrowsUnsupportedOperationException() {
        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> map = source.getProperties();
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        assertTrue(it.hasNext());
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() must throw UnsupportedOperationException");
    }

    @Test
    void keySetClearThrowsUnsupportedOperationException() {
        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> map = source.getProperties();
        assertThrows(UnsupportedOperationException.class, () -> map.keySet().clear(), "keySet().clear() must throw UnsupportedOperationException");
    }

    @Test
    void valuesAddThrowsUnsupportedOperationException() {
        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> map = source.getProperties();
        assertThrows(UnsupportedOperationException.class, () -> map.values().add("dummy"), "values().add() must throw UnsupportedOperationException");
    }

    /* --------------------------------------------------------------
     *  4. Snapshot consistency – original map unchanged after mutation
     * -------------------------------------------------------------- */
    @Test
    void snapshotIsImmutableAfterSystemPropertyChange() {
        final String snapKey = "snapshot.key";
        System.setProperty(snapKey, "initial");
        extraKeys.add(snapKey);
        SysPropConfigSource source = new SysPropConfigSource();
        // first snapshot
        Map<String, String> first = source.getProperties();
        assertEquals("initial", first.get(snapKey));
        // mutate system property
        System.setProperty(snapKey, "modified");
        // first snapshot must stay unchanged
        assertEquals("initial", first.get(snapKey));
        // second snapshot must reflect the change
        Map<String, String> second = source.getProperties();
        assertEquals("modified", second.get(snapKey));
    }

    /* --------------------------------------------------------------
     *  5. Multiple invocations produce independent snapshots
     * -------------------------------------------------------------- */
    @Test
    void successiveCallsReturnDistinctMapInstances() {
        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> first = source.getProperties();
        Map<String, String> second = source.getProperties();
        assertNotSame(first, second, "Two successive calls must return distinct Map instances");
    }

    @Test
    void callsSeparatedByMutationReturnDistinctMaps() {
        final String mutableKey = "mutable.key";
        System.setProperty(mutableKey, "v1");
        extraKeys.add(mutableKey);
        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> first = source.getProperties();
        assertEquals("v1", first.get(mutableKey));
        // mutate
        System.setProperty(mutableKey, "v2");
        Map<String, String> second = source.getProperties();
        assertEquals("v2", second.get(mutableKey));
        assertNotSame(first, second, "Maps returned before and after mutation must be different objects");
    }

    /* --------------------------------------------------------------
     *  6. Large property set handling
     * -------------------------------------------------------------- */
    @Test
    void handlesLargeNumberOfSystemProperties() {
        // add 1,000 properties
        for (int i = 0; i < 1000; i++) {
            String key = "bulk.key." + i;
            String value = "value" + i;
            System.setProperty(key, value);
            extraKeys.add(key);
        }
        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> map = source.getProperties();
        assertEquals(1000 + 1, map.size(), "Map size must be 1,001 (1,000 bulk + the test key)");
        assertEquals("value0", map.get("bulk.key.0"));
        assertEquals("value999", map.get("bulk.key.999"));
    }

    /* --------------------------------------------------------------
     *  7. Empty string property value handling
     * -------------------------------------------------------------- */
    @Test
    void emptyStringValueIsPreserved() {
        final String emptyKey = "empty.value.key";
        System.setProperty(emptyKey, "");
        extraKeys.add(emptyKey);
        SysPropConfigSource source = new SysPropConfigSource();
        Map<String, String> map = source.getProperties();
        assertTrue(map.containsKey(emptyKey), "Map must contain the key with empty value");
        assertEquals("", map.get(emptyKey), "Value must be the empty string");
    }

    /* --------------------------------------------------------------
     *  8. Non‑String key handling – expect ClassCastException
     * -------------------------------------------------------------- */
    @Test
    void nonStringKeyCausesClassCastException() throws Exception {
        // Insert a non‑String key via reflection
        Properties props = System.getProperties();
        // Integer key
        props.put(12345, "numericKey");
        // No need to add to extraKeys because clearProperty only works with String keys
        SysPropConfigSource source = new SysPropConfigSource();
        assertThrows(ClassCastException.class, source::getProperties, "A non‑String key should cause ClassCastException");
    }

    /* --------------------------------------------------------------
     *  9. Non‑String value handling – expect ClassCastException
     * -------------------------------------------------------------- */
    @Test
    void nonStringValueCausesClassCastException() throws Exception {
        // Insert a non‑String value via reflection
        Properties props = System.getProperties();
        // Object value
        props.put("non.string.value.key", new Object());
        SysPropConfigSource source = new SysPropConfigSource();
        assertThrows(ClassCastException.class, source::getProperties, "A non‑String value should cause ClassCastException");
    }

    /* --------------------------------------------------------------
     * 10. Null key handling – expect NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void nullKeyCausesNullPointerException() throws Exception {
        // Insert a null key via reflection (Properties permits it internally)
        Properties props = System.getProperties();
        props.put(null, "someValue");
        SysPropConfigSource source = new SysPropConfigSource();
        assertThrows(NullPointerException.class, source::getProperties, "A null key should cause NullPointerException");
    }

    /* --------------------------------------------------------------
     * 11. Security manager restriction – propagation of SecurityException
     * -------------------------------------------------------------- */
    @Test
    void securityManagerDeniesAccessAndExceptionPropagates() {
        // Install a restrictive SecurityManager that denies all property access
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {

                @Override
                public void checkPermission(Permission perm) {
                    // Allow everything except property access
                    if (perm instanceof java.util.PropertyPermission) {
                        throw new SecurityException("Access denied by test SecurityManager");
                    }
                }
            });
            SysPropConfigSource source = new SysPropConfigSource();
            assertThrows(SecurityException.class, source::getProperties, "When a SecurityManager denies property access, getProperties() must propagate the exception");
        } finally {
            System.setSecurityManager(original);
        }
    }

    /* --------------------------------------------------------------
     * 12. Privileged action fallback – successful privileged access
     * -------------------------------------------------------------- */
    @Test
    void privilegedAccessSucceedsWhenSecurityManagerPresent() {
        // Install a SecurityManager that only allows privileged blocks to read properties
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {

                @Override
                public void checkPermission(Permission perm) {
                    // Disallow direct property reads
                    if (perm instanceof java.util.PropertyPermission && !isInPrivilegedBlock()) {
                        throw new AccessControlException("Denied outside privileged block");
                    }
                }

                // Simple heuristic: if the call stack contains doPrivileged, we treat it as privileged
                private boolean isInPrivilegedBlock() {
                    for (StackTraceElement e : Thread.currentThread().getStackTrace()) {
                        if ("doPrivileged".equals(e.getMethodName())) {
                            return true;
                        }
                    }
                    return false;
                }
            });
            // The method under test should internally use AccessController.doPrivileged,
            // therefore it must succeed and return at least the java.version property.
            SysPropConfigSource source = new SysPropConfigSource();
            Map<String, String> map = source.getProperties();
            assertNotNull(map.get("java.version"), "When privileged access is permitted, java.version should be present in the result");
        } finally {
            System.setSecurityManager(original);
        }
    }
}
