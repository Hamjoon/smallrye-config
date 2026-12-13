import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
// import java.util.concurrent.ConcurrentModificationException;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class DefaultValuesConfigSource_addDefaults_Test {

//     private DefaultValuesConfigSource source;

    private Map<String, String> initialDefaults;

//     class ThrowingSource extends TestableDefaultValuesConfigSource {

        ThrowingSource(Map<String, String> defaults) {
            super(defaults);
        }

//         @Override
//         void addDefault(String name, String value) {
//             if ("bad.key".equals(name)) {
//                 throw new IllegalArgumentException("bad key");
//             }
//             super.addDefault(name, value);
//         }
    }

    /**
     * Helper subclass that throws an {@link IllegalArgumentException} for a specific key.
     */
//     class ThrowingSource extends TestableDefaultValuesConfigSource {

        ThrowingSource(Map<String, String> defaults) {
            super(defaults);
        }

        @Override
        void addDefault(String name, String value) {
            if ("bad.key".equals(name)) {
                throw new IllegalArgumentException("bad key");
            }
            super.addDefault(name, value);
        }
    }

    /**
     * Simple concrete implementation that records every call to {@code addDefault}.
     */
//     static class TestableDefaultValuesConfigSource extends DefaultValuesConfigSource {

        private final Map<String, String> stored = new HashMap<>();

        private final List<Map.Entry<String, String>> recorded = new ArrayList<>();

        TestableDefaultValuesConfigSource(Map<String, String> defaults) {
            super(defaults);
        }

//         @Override
//         void addDefault(String name, String value) {
//             // Record the call for verification.
//             recorded.add(new AbstractMap.SimpleEntry<>(name, value));
//             // Store the value so that {@code getValue} works.
//             stored.put(name, value);
//         }

//         @Override
//         public Set<String> getPropertyNames() {
//             return Collections.unmodifiableSet(stored.keySet());
//         }

//         @Override
//         public String getValue(String propertyName) {
//             return stored.get(propertyName);
//         }

        List<Map.Entry<String, String>> getRecorded() {
            return recorded;
        }
    }

//     class ThrowingSource extends TestableDefaultValuesConfigSource {

        ThrowingSource(Map<String, String> defaults) {
            super(defaults);
        }

        @Override
        void addDefault(String name, String value) {
            if ("bad.key".equals(name)) {
                throw new IllegalArgumentException("bad key");
            }
            super.addDefault(name, value);
        }
    }

    /**
     * Helper subclass that throws an {@link IllegalArgumentException} for a specific key.
     */
//     class ThrowingSource extends TestableDefaultValuesConfigSource {

        ThrowingSource(Map<String, String> defaults) {
            super(defaults);
        }

        @Override
        void addDefault(String name, String value) {
            if ("bad.key".equals(name)) {
                throw new IllegalArgumentException("bad key");
            }
            super.addDefault(name, value);
        }
    }

    /**
     * Simple concrete implementation that records every call to {@code addDefault}.
     */
//     static class TestableDefaultValuesConfigSource extends DefaultValuesConfigSource {

        private final Map<String, String> stored = new HashMap<>();

        private final List<Map.Entry<String, String>> recorded = new ArrayList<>();

        TestableDefaultValuesConfigSource(Map<String, String> defaults) {
            super(defaults);
        }

        @Override
        void addDefault(String name, String value) {
            // Record the call for verification.
            recorded.add(new AbstractMap.SimpleEntry<>(name, value));
            // Store the value so that {@code getValue} works.
            stored.put(name, value);
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(stored.keySet());
        }

        @Override
        public String getValue(String propertyName) {
            return stored.get(propertyName);
        }

        List<Map.Entry<String, String>> getRecorded() {
            return recorded;
        }
    }

//     class ThrowingSource extends TestableDefaultValuesConfigSource {

        ThrowingSource(Map<String, String> defaults) {
            super(defaults);
        }

        @Override
        void addDefault(String name, String value) {
            if ("bad.key".equals(name)) {
                throw new IllegalArgumentException("bad key");
            }
            super.addDefault(name, value);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a map with a few default entries.
        initialDefaults = new HashMap<>();
        initialDefaults.put("my.prop.one", "value1");
        initialDefaults.put("my.prop.two", "value2");
        // Create the source – the constructor itself calls addDefaults(initialDefaults).
        source = new TestableDefaultValuesConfigSource(initialDefaults);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        source = null;
        initialDefaults = null;
    }

    /**
     * Adds all entries from the supplied map by delegating to {@link #addDefault(String, String)}.
     *
     * @param properties the map of defaults to add; must not be {@code null}
     * @throws NullPointerException if {@code properties} is {@code null}
     */
    void addDefaults(final Map<String, String> properties) {
        Objects.requireNonNull(properties, "properties map must not be null");
        for (Map.Entry<String, String> entry : properties.entrySet()) {
            addDefault(entry.getKey(), entry.getValue());
        }
    }

    /**
     * Called for each entry in {@link #addDefaults(Map)}. Implementations decide how to store the value.
     *
     * @param name  the property name (may be {@code null} depending on implementation)
     * @param value the property value (may be {@code null} depending on implementation)
     */
    abstract void addDefault(String name, String value);

    /**
     * Returns an unmodifiable view of the property names known to this source.
     *
     * @return the set of property names
     */
    public abstract Set<String> getPropertyNames();

    /**
     * Returns the value associated with the given property name, or {@code null} if none.
     *
     * @param propertyName the name of the property
     * @return the value or {@code null}
     */
    public abstract String getValue(String propertyName);

    @Test
    void addDefaults_populatesSourceWithProvidedValues() {
        // The constructor already called addDefaults, so the values should be present.
        assertEquals("value1", source.getValue("my.prop.one"));
        assertEquals("value2", source.getValue("my.prop.two"));
    }

    @Test
    void addDefaults_canBeInvokedAgainToAddMoreEntries() {
        // Prepare a second map with new entries.
        Map<String, String> moreDefaults = new HashMap<>();
        moreDefaults.put("my.prop.three", "value3");
        moreDefaults.put("my.prop.four", "value4");
        // Call the package‑private method directly (same package).
        source.addDefaults(moreDefaults);
        // Verify that the newly added defaults are now retrievable.
        assertEquals("value3", source.getValue("my.prop.three"));
        assertEquals("value4", source.getValue("my.prop.four"));
        // Existing defaults must still be present.
        assertEquals("value1", source.getValue("my.prop.one"));
        assertEquals("value2", source.getValue("my.prop.two"));
    }

    @Test
    void addDefaults_withEmptyMapLeavesSourceUnchanged() {
        // Capture the current state.
        String beforeOne = source.getValue("my.prop.one");
        String beforeTwo = source.getValue("my.prop.two");
        // Invoke with an empty map.
        source.addDefaults(new HashMap<>());
        // The previously stored values must stay the same.
        assertEquals(beforeOne, source.getValue("my.prop.one"));
        assertEquals(beforeTwo, source.getValue("my.prop.two"));
    }

    @Test
    void emptyPropertiesMap_invokesAddDefaultZeroTimes() {
        source.addDefaults(Collections.emptyMap());
        assertTrue(source.getRecorded().isEmpty(), "addDefault should not be invoked for an empty map");
    }

    @Test
    void singleEntryMap_invokesAddDefaultOnce() {
        Map<String, String> map = Map.of("my.prop", "myValue");
        source.addDefaults(map);
        List<Map.Entry<String, String>> calls = source.getRecorded();
        assertEquals(1, calls.size());
        assertEquals("my.prop", calls.get(0).getKey());
        assertEquals("myValue", calls.get(0).getValue());
    }

    @Test
    void multipleEntriesMap_invokesAddDefaultForEachEntry() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("first.prop", "firstValue");
        map.put("second.prop", "secondValue");
        map.put("third.prop", "thirdValue");
        source.addDefaults(map);
        List<Map.Entry<String, String>> calls = source.getRecorded();
        assertEquals(3, calls.size());
        // Order is not guaranteed – verify presence of each pair.
        assertTrue(calls.stream().anyMatch(e -> e.getKey().equals("first.prop") && e.getValue().equals("firstValue")));
        assertTrue(calls.stream().anyMatch(e -> e.getKey().equals("second.prop") && e.getValue().equals("secondValue")));
        assertTrue(calls.stream().anyMatch(e -> e.getKey().equals("third.prop") && e.getValue().equals("thirdValue")));
    }

    @Test
    void mapContainingNullKey_behaviourDependsOnImplementation() {
        Map<String, String> map = new HashMap<>();
        map.put(null, "someValue");
        // The contract of DefaultValuesConfigSource is not defined for null keys.
        // Accept either a NullPointerException or a successful call with a null key.
        try {
            source.addDefaults(map);
            List<Map.Entry<String, String>> calls = source.getRecorded();
            assertEquals(1, calls.size());
            assertNull(calls.get(0).getKey());
            assertEquals("someValue", calls.get(0).getValue());
        } catch (NullPointerException e) {
            // Expected alternative behaviour – test passes.
        }
    }

    @Test
    void mapContainingNullValue_behaviourDependsOnImplementation() {
        Map<String, String> map = new HashMap<>();
        map.put("nullValue", null);
        try {
            source.addDefaults(map);
            List<Map.Entry<String, String>> calls = source.getRecorded();
            assertEquals(1, calls.size());
            assertEquals("nullValue", calls.get(0).getKey());
            assertNull(calls.get(0).getValue());
        } catch (NullPointerException e) {
            // Acceptable alternative.
        }
    }

    @Test
    void duplicateLogicalKey_mapKeepsLastValueAndCallsAddDefaultOnce() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("dup.prop", "first");
        // last put overwrites the first
        map.put("dup.prop", "second");
        source.addDefaults(map);
        List<Map.Entry<String, String>> calls = source.getRecorded();
        assertEquals(1, calls.size());
        assertEquals("dup.prop", calls.get(0).getKey());
        assertEquals("second", calls.get(0).getValue());
    }

    @Test
    void nullPropertiesArgument_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> source.addDefaults(null));
    }

    @Test
    void emptyStringKeyAndValue_invokesAddDefaultOnce() {
        Map<String, String> map = Map.of("", "");
        source.addDefaults(map);
        List<Map.Entry<String, String>> calls = source.getRecorded();
        assertEquals(1, calls.size());
        assertEquals("", calls.get(0).getKey());
        assertEquals("", calls.get(0).getValue());
    }

    @Test
    void whitespaceOnlyKeyAndValue_invokesAddDefaultOnce() {
        Map<String, String> map = Map.of("   ", " \t\n");
        source.addDefaults(map);
        List<Map.Entry<String, String>> calls = source.getRecorded();
        assertEquals(1, calls.size());
        assertEquals("   ", calls.get(0).getKey());
        assertEquals(" \t\n", calls.get(0).getValue());
    }

    @Test
    void specialCharactersInKeyAndValue_invokesAddDefaultOnce() {
        Map<String, String> map = Map.of("key\nWith\rNewLine", "value\tWith\\Backslash");
        source.addDefaults(map);
        List<Map.Entry<String, String>> calls = source.getRecorded();
        assertEquals(1, calls.size());
        assertEquals("key\nWith\rNewLine", calls.get(0).getKey());
        assertEquals("value\tWith\\Backslash", calls.get(0).getValue());
    }

    @Test
    void unicodeCharacters_invokesAddDefaultForEachEntry() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("ключ", "значение");
        map.put("emoji", "😀🚀");
        source.addDefaults(map);
        List<Map.Entry<String, String>> calls = source.getRecorded();
        assertEquals(2, calls.size());
        assertTrue(calls.stream().anyMatch(e -> e.getKey().equals("ключ") && e.getValue().equals("значение")));
        assertTrue(calls.stream().anyMatch(e -> e.getKey().equals("emoji") && e.getValue().equals("😀🚀")));
    }

    @Test
    void largeMapThousandEntries_invokesAddDefaultExactlyThousandTimes() {
        Map<String, String> bigMap = new HashMap<>(1000);
        for (int i = 0; i <= 1000; i++) {
            bigMap.put("key" + i, "value" + i);
        }
        source.addDefaults(bigMap);
        assertEquals(1001, source.getRecorded().size(), "Expected one call per entry (including key0)");
    }

    @Test
    void unmodifiableMap_isHandledCorrectly() {
        Map<String, String> modifiable = new HashMap<>();
        modifiable.put("uKey", "uValue");
        Map<String, String> unmodifiable = Collections.unmodifiableMap(modifiable);
        source.addDefaults(unmodifiable);
        List<Map.Entry<String, String>> calls = source.getRecorded();
        assertEquals(1, calls.size());
        assertEquals("uKey", calls.get(0).getKey());
        assertEquals("uValue", calls.get(0).getValue());
    }

    @Test
    void nullKeyWithNonNullValue_behaviourDependsOnImplementation() {
        Map<String, String> map = new HashMap<>();
        map.put(null, "someValue");
        try {
            source.addDefaults(map);
            List<Map.Entry<String, String>> calls = source.getRecorded();
            assertEquals(1, calls.size());
            assertNull(calls.get(0).getKey());
            assertEquals("someValue", calls.get(0).getValue());
        } catch (NullPointerException e) {
            // Acceptable alternative.
        }
    }

//     @Test
//     void concurrentModificationDuringIteration_propagatesException() {
//         // Mock a map whose iterator throws ConcurrentModificationException.
//         @SuppressWarnings("unchecked")
//         Map<String, String> mockMap = ((Map<String, String>) (Mockito.mock(Map.class)));
//         Set<Map.Entry<String, String>> mockSet = Mockito.mock(Set.class);
//         Iterator<Map.Entry<String, String>> mockIter = Mockito.mock(Iterator.class);
//         Mockito.when(mockMap.entrySet()).thenReturn(mockSet);
//         Mockito.when(mockSet.iterator()).thenReturn(mockIter);
//         Mockito.when(mockIter.hasNext()).thenReturn(true);
//         Mockito.when(mockIter.next()).thenThrow(new ConcurrentModificationException());
//         assertThrows(ConcurrentModificationException.class, () -> source.addDefaults(mockMap));
//     }

    @Test
    void entrySetThrowsRuntimeException_isPropagated() {
        @SuppressWarnings("unchecked")
        Map<String, String> mockMap = ((Map<String, String>) (Mockito.mock(Map.class)));
        Mockito.when(mockMap.entrySet()).thenThrow(new RuntimeException("boom"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> source.addDefaults(mockMap));
        assertEquals("boom", ex.getMessage());
    }

//     @Test
//     void addDefaultThrowsIllegalArgumentException_isPropagated() {
//         // Subclass that throws for a specific key.
//         class ThrowingSource extends TestableDefaultValuesConfigSource {
// 
//             ThrowingSource(Map<String, String> defaults) {
//                 super(defaults);
//             }
// 
//             @Override
//             void addDefault(String name, String value) {
//                 if ("bad.key".equals(name)) {
//                     throw new IllegalArgumentException("bad key");
//                 }
//                 super.addDefault(name, value);
//             }
//         }
//         ThrowingSource throwingSource = new ThrowingSource(initialDefaults);
//         Map<String, String> map = new LinkedHashMap<>();
//         map.put("bad.key", "someValue");
//         map.put("good.key", "goodValue");
//         IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, () -> throwingSource.addDefaults(map));
//         assertEquals("bad key", iae.getMessage());
//         // Verify that the good entry was *not* processed after the exception.
//         List<Map.Entry<String, String>> calls = throwingSource.getRecorded();
//         assertTrue(calls.isEmpty() || calls.stream().noneMatch(e -> "good.key".equals(e.getKey())), "Processing should stop after the exception");
//     }

    @Test
    void mapWithBothNullKeyAndNullValue_behaviourDependsOnImplementation() {
        Map<String, String> map = new HashMap<>();
        map.put(null, null);
        try {
            source.addDefaults(map);
            List<Map.Entry<String, String>> calls = source.getRecorded();
            assertEquals(1, calls.size());
            assertNull(calls.get(0).getKey());
            assertNull(calls.get(0).getValue());
        } catch (NullPointerException e) {
            // Acceptable alternative.
        }
    }

    @Test
    void nullKeyWithEmptyStringValue_behaviourDependsOnImplementation() {
        Map<String, String> map = new HashMap<>();
        map.put(null, "");
        try {
            source.addDefaults(map);
            List<Map.Entry<String, String>> calls = source.getRecorded();
            assertEquals(1, calls.size());
            assertNull(calls.get(0).getKey());
            assertEquals("", calls.get(0).getValue());
        } catch (NullPointerException e) {
            // Acceptable alternative.
        }
    }

    @Test
    void emptyStringKeyWithNullValue_behaviourDependsOnImplementation() {
        Map<String, String> map = new HashMap<>();
        map.put("", null);
        try {
            source.addDefaults(map);
            List<Map.Entry<String, String>> calls = source.getRecorded();
            assertEquals(1, calls.size());
            assertEquals("", calls.get(0).getKey());
            assertNull(calls.get(0).getValue());
        } catch (NullPointerException e) {
            // Acceptable alternative.
        }
    }
}