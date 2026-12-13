package io.smallrye.config;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

class SysPropConfigSource_getProperties_Test {

    private static final String TEST_KEY = "sysprop.test.key";

    private static final String TEST_VALUE = "sysprop-test-value";

    // Backup of the original system properties and security manager so we can restore them after each test.
    private Properties originalProperties;

    private SecurityManager originalSecurityManager;

//     @BeforeEach
    void setupBeforeEach() {
        // Preserve the original state.
        originalProperties = (Properties) System.getProperties().clone();
        originalSecurityManager = System.getSecurityManager();
        // Ensure the generic test property is present for the baseline tests.
        System.setProperty(TEST_KEY, TEST_VALUE);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Restore original system properties and security manager.
        System.setProperties(originalProperties);
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Returns an immutable snapshot of the current system properties.
     *
     * @return an unmodifiable {@link Map} containing only {@code String‑String} system properties
     * @throws SecurityException if a {@link SecurityManager} prevents access to the properties
     */
    public Map<String, String> getProperties() {
        // May throw SecurityException if a SecurityManager blocks the call
        Properties sysProps = System.getProperties();
        // Build a mutable map first; we only keep entries where both key and value are Strings.
        Map<String, String> result = new HashMap<>();
        // stringPropertyNames() returns only those keys that are Strings.
        for (String key : sysProps.stringPropertyNames()) {
            // getProperty returns null if the value is not a String (or the key is missing).
            // It also triggers the SecurityManager's checkPropertyAccess for the given key.
            String value = sysProps.getProperty(key);
            if (value != null) {
                result.put(key, value);
            }
        }
        // Return an unmodifiable view – each call creates a fresh map instance.
        return Collections.unmodifiableMap(result);
    }

//     @Test
//     void getPropertiesShouldExposeSystemProperties() {
//         // given
//         SysPropConfigSource source = new SysPropConfigSource();
//         // when
//         Map<String, String> props = source.getProperties();
//         // then
//         assertNotNull(props, "The properties map must not be null");
//         assertTrue(props.containsKey(TEST_KEY), "The map must contain the test key");
//         assertEquals(TEST_VALUE, props.get(TEST_KEY), "The value associated with the test key must match the system property");
//     }

//     @Test
//     void getPropertiesMapShouldBeUnmodifiable() {
//         // given
//         SysPropConfigSource source = new SysPropConfigSource();
//         Map<String, String> props = source.getProperties();
//         // when / then
//         assertThrows(UnsupportedOperationException.class, () -> props.put("new.key", "new.value"), "The returned map must be unmodifiable");
//     }

//     @Test
//     void emptySystemPropertiesShouldReturnEmptyUnmodifiableMap() {
//         // given: replace the whole system properties with an empty instance
//         System.setProperties(new Properties());
//         SysPropConfigSource source = new SysPropConfigSource();
//         // when
//         Map<String, String> props = source.getProperties();
//         // then
//         assertNotNull(props, "Map must not be null");
//         assertTrue(props.isEmpty(), "Map should be empty when no system properties are set");
//         assertThrows(UnsupportedOperationException.class, () -> props.put("any", "value"), "Returned map must be immutable");
//     }

//     @Test
//     void singleSystemPropertyShouldBeReturnedAndImmutable() {
//         // given
//         System.clearProperty(TEST_KEY);
//         System.setProperty("my.key", "myValue");
//         SysPropConfigSource source = new SysPropConfigSource();
//         // when
//         Map<String, String> props = source.getProperties();
//         // then
//         assertEquals(1, props.size(), "Map should contain exactly one entry");
//         assertEquals("myValue", props.get("my.key"));
//         assertThrows(UnsupportedOperationException.class, () -> props.put("new.key", "new.value"));
//     }

//     @Test
//     void multiplePropertiesWithSpecialCharactersShouldBeReturnedAndImmutable() {
//         // given
//         System.setProperty("key1", "value1");
//         System.setProperty("key.with.dots", "dot.value");
//         System.setProperty("key-with-dash", "dash-value");
//         System.setProperty("key space", "space value");
//         SysPropConfigSource source = new SysPropConfigSource();
//         // when
//         Map<String, String> props = source.getProperties();
//         // then
//         assertAll(() -> assertEquals("value1", props.get("key1")), () -> assertEquals("dot.value", props.get("key.with.dots")), () -> assertEquals("dash-value", props.get("key-with-dash")), () -> assertEquals("space value", props.get("key space")));
//         assertThrows(UnsupportedOperationException.class, () -> props.remove("key1"));
//     }

//     @Test
//     void immutabilityPutShouldThrowException() {
//         SysPropConfigSource source = new SysPropConfigSource();
//         Map<String, String> props = source.getProperties();
//         assertThrows(UnsupportedOperationException.class, () -> props.put("newKey", "newValue"));
//     }

//     @Test
//     void immutabilityRemoveShouldThrowException() {
//         SysPropConfigSource source = new SysPropConfigSource();
//         Map<String, String> props = source.getProperties();
//         assertThrows(UnsupportedOperationException.class, () -> props.remove(TEST_KEY));
//     }

//     @Test
//     void snapshotBehaviorShouldNotReflectSubsequentChanges() {
//         // given
//         SysPropConfigSource source = new SysPropConfigSource();
//         Map<String, String> snapshot = source.getProperties();
//         // when: modify system properties after snapshot was taken
//         System.setProperty("dynamic.key", "newValue");
//         // then: snapshot must stay unchanged
//         assertFalse(snapshot.containsKey("dynamic.key"), "Snapshot must not contain properties added after getProperties() call");
//     }

//     @Test
//     void nonStringPropertyValuesShouldBeFilteredOut() {
//         // given: inject a non‑String entry via the underlying Properties object
//         Properties sysProps = System.getProperties();
//         // Integer value
//         sysProps.put("nonStringKey", 12345);
//         // Integer key
//         sysProps.put(67890, "nonStringKey");
//         SysPropConfigSource source = new SysPropConfigSource();
//         // when
//         Map<String, String> props = source.getProperties();
//         // then: only String‑String entries are present
//         assertFalse(props.containsKey("nonStringKey"), "Map must not contain entry with non‑String value");
//         assertFalse(props.containsKey("67890"), "Map must not contain entry with non‑String key");
//     }

//     @Test
//     void unicodeCharactersInKeysAndValuesShouldBeHandled() {
//         // given
//         // Cyrillic
//         System.setProperty("ключ", "значение");
//         // Emoji
//         System.setProperty("emoji", "😀");
//         SysPropConfigSource source = new SysPropConfigSource();
//         // when
//         Map<String, String> props = source.getProperties();
//         // then
//         assertEquals("значение", props.get("ключ"));
//         assertEquals("😀", props.get("emoji"));
//     }

//     @Test
//     void emptyKeyAndEmptyValueShouldBePreserved() {
//         // given
//         // empty key
//         System.setProperty("", "emptyKey");
//         // empty value
//         System.setProperty("emptyValue", "");
//         SysPropConfigSource source = new SysPropConfigSource();
//         // when
//         Map<String, String> props = source.getProperties();
//         // then
//         assertEquals("emptyKey", props.get(""));
//         assertEquals("", props.get("emptyValue"));
//     }

//     @Test
//     void distinctMapInstancesPerInvocation() {
//         // given
//         SysPropConfigSource source = new SysPropConfigSource();
//         // when
//         Map<String, String> first = source.getProperties();
//         Map<String, String> second = source.getProperties();
//         // then
//         assertNotSame(first, second, "Each call should return a fresh map instance");
//         assertEquals(first, second, "Both maps should contain identical content at the time of each call");
//     }

//     @Test
//     void subsequentCallReflectsUpdatedSystemProperties() {
//         // given
//         SysPropConfigSource source = new SysPropConfigSource();
//         Map<String, String> first = source.getProperties();
//         assertFalse(first.containsKey("dynamic.key"));
//         // when: update system property
//         System.setProperty("dynamic.key", "newValue");
//         Map<String, String> second = source.getProperties();
//         // then
//         assertTrue(second.containsKey("dynamic.key"));
//         assertEquals("newValue", second.get("dynamic.key"));
//     }

//     @Test
    void largeNumberOfPropertiesStressTest() {
        // given: populate 1000 properties
        for (int i = 0; i < 1000; i++) {
            System.setProperty("key" + i, "value" + i);
        }
        SysPropConfigSource source = new SysPropConfigSource();
        // when
        Map<String, String> props = source.getProperties();
        // then
        // +1 for the generic TEST_KEY set in @BeforeEach
        assertEquals(1000 + 1, props.size(), "Map size should match the number of properties set");
        assertEquals("value500", props.get("key500"));
        assertThrows(UnsupportedOperationException.class, () -> props.put("extra", "value"));
    }

//     @Test
//     void securityManagerDeniesAccessShouldPropagateSecurityException() {
//         // given: install a SecurityManager that denies property access
//         SecurityManager denyingManager = new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // Allow everything except reading system properties
//                 if ("getProperty".equals(perm.getName())) {
//                     throw new SecurityException("Access to system properties denied");
//                 }
//             }
// 
//             @Override
//             public void checkPropertyAccess(String key) {
//                 throw new SecurityException("Access to system properties denied");
//             }
//         };
//         System.setSecurityManager(denyingManager);
//         SysPropConfigSource source = new SysPropConfigSource();
//         // when / then
//         assertThrows(SecurityException.class, source::getProperties, "Calling getProperties() when a SecurityManager blocks property access must propagate SecurityException");
//     }
}