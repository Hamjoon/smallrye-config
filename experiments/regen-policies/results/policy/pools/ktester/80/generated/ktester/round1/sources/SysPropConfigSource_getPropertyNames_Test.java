package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.IntStream;

@ExtendWith(MockitoExtension.class)
class SysPropConfigSource_getPropertyNames_Test {

    private static final String PROP_KEY_1 = "test.prop.one";

    private static final String PROP_KEY_2 = "test.prop.two";

    private static final String PROP_VAL_1 = "value1";

    private static final String PROP_VAL_2 = "value2";

    /**
     * A {@link SysPropConfigSource} that can be backed by an arbitrary map
     *  or forced to throw a specific exception when {@code getProperties()}
     *  is called.
     */
    private static class TestableSysPropConfigSource extends SysPropConfigSource {

        private final Map<String, String> backingMap;

        private final RuntimeException toThrow;

        TestableSysPropConfigSource(Map<String, String> map) {
            this.backingMap = map;
            this.toThrow = null;
        }

        TestableSysPropConfigSource(RuntimeException toThrow) {
            this.backingMap = null;
            this.toThrow = toThrow;
        }

        @Override
        public Map<String, String> getProperties() {
            if (toThrow != null) {
                if (toThrow instanceof SecurityException) {
                    throw (SecurityException) toThrow;
                }
                if (toThrow instanceof IllegalStateException) {
                    throw (IllegalStateException) toThrow;
                }
                throw toThrow;
            }
            return backingMap;
        }

        @Override
        public String getValue(String s) {
            return backingMap != null ? backingMap.get(s) : null;
        }
    }

    /**
     * Map whose {@code keySet()} deliberately throws {@link UnsupportedOperationException}
     *  but otherwise behaves like a normal mutable map.
     */
    private static class BadKeySetMap extends AbstractMap<String, String> {

        private final Map<String, String> delegate = new HashMap<>();

        @Override
        public Set<Entry<String, String>> entrySet() {
            return delegate.entrySet();
        }

        @Override
        public Set<String> keySet() {
            throw new UnsupportedOperationException("keySet not supported");
        }

        @Override
        public String put(String key, String value) {
            return delegate.put(key, value);
        }
    }

    /**
     * Map whose {@code keySet()} throws a generic {@link RuntimeException}
     *  but otherwise behaves like a normal mutable map.
     */
    private static class RuntimeKeySetMap extends AbstractMap<String, String> {

        private final Map<String, String> delegate = new HashMap<>();

        @Override
        public Set<Entry<String, String>> entrySet() {
            return delegate.entrySet();
        }

        @Override
        public Set<String> keySet() {
            throw new RuntimeException("generic failure");
        }

        @Override
        public String put(String key, String value) {
            return delegate.put(key, value);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the ordinal is deterministic for the source (mirrors the existing test).
        System.setProperty("config_ordinal", "1000");
        // Set the properties that we want to verify are returned by getPropertyNames().
        System.setProperty(PROP_KEY_1, PROP_VAL_1);
        System.setProperty(PROP_KEY_2, PROP_VAL_2);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the properties we introduced.
        System.clearProperty("config_ordinal");
        System.clearProperty(PROP_KEY_1);
        System.clearProperty(PROP_KEY_2);
    }

    @Test
    void getPropertyNames_shouldReturnAllSystemPropertyKeys() {
        SysPropConfigSource source = new SysPropConfigSource();
        Set<String> propertyNames = source.getPropertyNames();
        assertNotNull(propertyNames, "Property names set should not be null");
        assertTrue(propertyNames.contains(PROP_KEY_1), "Property names should contain the key '" + PROP_KEY_1 + "'");
        assertTrue(propertyNames.contains(PROP_KEY_2), "Property names should contain the key '" + PROP_KEY_2 + "'");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getPropertyNames_emptyProperties_returnsEmptySet() {
        TestableSysPropConfigSource source = new TestableSysPropConfigSource(Collections.emptyMap());
        Set<String> names = source.getPropertyNames();
        assertNotNull(names, "Resulting set must not be null");
        assertTrue(names.isEmpty(), "Set should be empty when backing map is empty");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getPropertyNames_multipleProperties_returnsExactKeys() {
        Map<String, String> map = new HashMap<>();
        map.put("app.name", "MyApp");
        map.put("app.version", "1.0");
        map.put("debug", "true");
        TestableSysPropConfigSource source = new TestableSysPropConfigSource(map);
        Set<String> names = source.getPropertyNames();
        assertEquals(3, names.size(), "Set size must match number of entries");
        assertTrue(names.containsAll(Arrays.asList("app.name", "app.version", "debug")), "Set must contain exactly the keys provided");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getPropertyNames_nullProperties_throwsNullPointerException() {
        TestableSysPropConfigSource source = new TestableSysPropConfigSource((Map<String, String>) null);
        assertThrows(NullPointerException.class, source::getPropertyNames, "Calling getPropertyNames() on a null backing map should throw NPE");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getPropertyNames_liveView_removalIsReflected() {
        Map<String, String> mutable = new HashMap<>();
        mutable.put("initial.key", "v");
        mutable.put("another.key", "v2");
        TestableSysPropConfigSource source = new TestableSysPropConfigSource(mutable);
        Set<String> view = source.getPropertyNames();
        mutable.remove("initial.key");
        assertFalse(view.contains("initial.key"), "The view should reflect removal of the underlying entry");
        assertTrue(view.contains("another.key"), "Other entries must still be present");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getPropertyNames_unmodifiableMap_setIsUnmodifiable_removeThrows() {
        Map<String, String> modifiable = new HashMap<>();
        modifiable.put("key1", "v1");
        Map<String, String> unmodifiable = Collections.unmodifiableMap(modifiable);
        TestableSysPropConfigSource source = new TestableSysPropConfigSource(unmodifiable);
        Set<String> view = source.getPropertyNames();
        assertThrows(UnsupportedOperationException.class, () -> view.remove("key1"), "Removing from the set of an unmodifiable map must throw UOE");
    }

    @Test
    void getPropertyNames_unmodifiableMap_setIsUnmodifiable_addThrows() {
        Map<String, String> modifiable = new HashMap<>();
        modifiable.put("key1", "v1");
        Map<String, String> unmodifiable = Collections.unmodifiableMap(modifiable);
        TestableSysPropConfigSource source = new TestableSysPropConfigSource(unmodifiable);
        Set<String> view = source.getPropertyNames();
        assertThrows(UnsupportedOperationException.class, () -> view.add("new.key"), "Adding to the set of an unmodifiable map must throw UOE");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getPropertyNames_liveView_additionIsReflected() {
        Map<String, String> mutable = new HashMap<>();
        mutable.put("existing.key", "v");
        TestableSysPropConfigSource source = new TestableSysPropConfigSource(mutable);
        Set<String> view = source.getPropertyNames();
        mutable.put("new.key", "newVal");
        assertTrue(view.containsAll(Arrays.asList("existing.key", "new.key")), "Set must reflect newly added key");
    }

    @Test
    void getPropertyNames_liveView_clearingAndAddingReflectsCorrectly() {
        Map<String, String> mutable = new HashMap<>();
        mutable.put("old.key", "v");
        TestableSysPropConfigSource source = new TestableSysPropConfigSource(mutable);
        Set<String> view = source.getPropertyNames();
        mutable.clear();
        mutable.put("new.key", "v2");
        assertEquals(1, view.size(), "After clearing and adding, set size should be 1");
        assertTrue(view.contains("new.key"), "Set should contain only the newly added key");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getPropertyNames_concurrentModification_addDuringIteration_noCME() throws Exception {
        ConcurrentMap<String, String> concurrentMap = new ConcurrentHashMap<>();
        concurrentMap.put("a", "1");
        concurrentMap.put("b", "2");
        concurrentMap.put("c", "3");
        TestableSysPropConfigSource source = new TestableSysPropConfigSource(concurrentMap);
        Set<String> view = source.getPropertyNames();
        ExecutorService exec = Executors.newSingleThreadExecutor();
        Future<?> future = exec.submit(() -> {
            try {
                Thread.sleep(10);
                concurrentMap.put("d", "4");
            } catch (InterruptedException ignored) {
            }
        });
        assertDoesNotThrow(() -> {
            for (String key : view) {
                Thread.sleep(5);
            }
        }, "Iteration should not throw ConcurrentModificationException");
        future.get();
        exec.shutdownNow();
    }

    @Test
    void getPropertyNames_concurrentModification_removeDuringIteration_noCME() throws Exception {
        ConcurrentMap<String, String> concurrentMap = new ConcurrentHashMap<>();
        concurrentMap.put("x", "1");
        concurrentMap.put("y", "2");
        concurrentMap.put("z", "3");
        TestableSysPropConfigSource source = new TestableSysPropConfigSource(concurrentMap);
        Set<String> view = source.getPropertyNames();
        ExecutorService exec = Executors.newSingleThreadExecutor();
        Future<?> future = exec.submit(() -> {
            try {
                Thread.sleep(10);
                concurrentMap.remove("y");
            } catch (InterruptedException ignored) {
            }
        });
        assertDoesNotThrow(() -> {
            for (String key : view) {
                Thread.sleep(5);
            }
        }, "Iteration should not throw ConcurrentModificationException when entries are removed concurrently");
        future.get();
        exec.shutdownNow();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getPropertyNames_largeNumberOfProperties_correctSizeAndContainment() {
        Map<String, String> largeMap = new HashMap<>(10_000);
        IntStream.range(0, 10_000).forEach(i -> largeMap.put("key" + i, "value" + i));
        TestableSysPropConfigSource source = new TestableSysPropConfigSource(largeMap);
        Set<String> names = source.getPropertyNames();
        assertEquals(10_000, names.size(), "Set size must match the number of entries");
        assertTrue(names.contains("key0"));
        assertTrue(names.contains("key1234"));
        assertTrue(names.contains("key9999"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getPropertyNames_getPropertiesThrowsSecurityException_propagates() {
        TestableSysPropConfigSource source = new TestableSysPropConfigSource(new SecurityException("denied"));
        assertThrows(SecurityException.class, source::getPropertyNames, "SecurityException must propagate unchanged");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getPropertyNames_getPropertiesThrowsIllegalStateException_propagates() {
        TestableSysPropConfigSource source = new TestableSysPropConfigSource(new IllegalStateException("bad state"));
        assertThrows(IllegalStateException.class, source::getPropertyNames, "IllegalStateException must propagate unchanged");
    }

    @Test
    void getPropertyNames_keySetThrowsUnsupportedOperationException_propagates() {
        BadKeySetMap badMap = new BadKeySetMap();
        badMap.put("a", "1");
        TestableSysPropConfigSource source = new TestableSysPropConfigSource(badMap);
        assertThrows(UnsupportedOperationException.class, source::getPropertyNames, "Exception from keySet() must propagate");
    }

    @Test
    void getPropertyNames_keySetThrowsRuntimeException_propagates() {
        RuntimeKeySetMap badMap = new RuntimeKeySetMap();
        badMap.put("x", "1");
        TestableSysPropConfigSource source = new TestableSysPropConfigSource(badMap);
        assertThrows(RuntimeException.class, source::getPropertyNames, "RuntimeException from keySet() must propagate");
    }

    @Test
    void getPropertyNames_keySetThrowsUnsupportedOperationException_propagate() {
        BadKeySetMap badMap = new BadKeySetMap();
        badMap.put("a", "1");
        TestableSysPropConfigSource source = new TestableSysPropConfigSource(badMap);
        assertThrows(UnsupportedOperationException.class, source::getPropertyNames, "Exception from keySet() must propagate");
    }

    @Test
    void getPropertyNames_keySetThrowsRuntimeException_propagate() {
        RuntimeKeySetMap badMap = new RuntimeKeySetMap();
        badMap.put("x", "1");
        TestableSysPropConfigSource source = new TestableSysPropConfigSource(badMap);
        assertThrows(RuntimeException.class, source::getPropertyNames, "RuntimeException from keySet() must propagate");
    }
}
