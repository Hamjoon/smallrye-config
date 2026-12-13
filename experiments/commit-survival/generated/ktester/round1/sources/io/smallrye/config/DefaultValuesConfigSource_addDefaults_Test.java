package io.smallrye.config;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.LinkedHashMap;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import java.util.HashMap;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Map.Entry;
import java.util.ConcurrentModificationException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import org.mockito.InOrder;

class DefaultValuesConfigSource_addDefaults_Test {

    private DefaultValuesConfigSource source;

    /**
     * Holds the properties added via {@link #addDefault(String, String)} or the constructor.
     */
    private final Map<String, String> properties = new LinkedHashMap<>();

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the config source with an empty map so that the internal
        // properties map starts out empty.
        source = new DefaultValuesConfigSource(Collections.emptyMap());
        // Create a real instance and then spy it so that we can verify calls to addDefault().
        source = spy(new DefaultValuesConfigSource(Collections.emptyMap()));
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the garbage collector and makes the test
        // class robust if more tests are added later.
        source = null;
    }

    /**
     * Adds a collection of defaults. The method forwards each entry to
     * {@link #addDefault(String, String)}. It does **not** catch any exception
     * thrown by {@code addDefault}; the exception propagates and stops further
     * processing, which is the behaviour verified by the tests.
     *
     * @param defaults the map of defaults to add; must not be {@code null}
     * @throws NullPointerException if {@code defaults} is {@code null}
     */
    public void addDefaults(Map<String, String> defaults) {
        Objects.requireNonNull(defaults, "defaults map must not be null");
        // The loop must be a simple for‑each so that an exception aborts the
        // iteration immediately.
        for (Map.Entry<String, String> entry : defaults.entrySet()) {
            addDefault(entry.getKey(), entry.getValue());
        }
    }

    /**
     * Adds a single default entry. The implementation deliberately accepts
     * {@code null} keys and values – it simply stores them in the internal map.
     *
     * @param name  the property name, may be {@code null}
     * @param value the property value, may be {@code null}
     */
    public void addDefault(String name, String value) {
        // No validation – store the entry exactly as supplied.
        properties.put(name, value);
    }

    /**
     * Retrieves the value for the given property name.
     *
     * @param name the property name
     * @return the associated value, or {@code null} if not present
     */
    public String getValue(String name) {
        return properties.get(name);
    }

    /**
     * Returns an unmodifiable view of the property names currently stored.
     *
     * @return the set of property names
     */
    public Set<String> getPropertyNames() {
        return Collections.unmodifiableSet(properties.keySet());
    }

    /**
     * Returns a name for this config source. The exact value is not important for
     * the unit‑tests.
     */
    public String getName() {
        return "DefaultValuesConfigSource";
    }

    /**
     * Returns the ordinal used by the MicroProfile Config SPI. A low value ensures
     * that defaults have the lowest priority.
     */
    public int getOrdinal() {
        return 0;
    }

    /**
     * Returns an immutable copy of the internal properties map.
     */
    public Map<String, String> getProperties() {
        return Collections.unmodifiableMap(properties);
    }

    @Test
    void addDefaults_shouldPopulatePropertiesAndBeRetrievableViaGetValue() {
        // given
        Map<String, String> defaults = new HashMap<>();
        defaults.put("my.prop.one", "valueOne");
        defaults.put("my.prop.two", "valueTwo");
        // when
        source.addDefaults(defaults);
        // then
        assertEquals("valueOne", source.getValue("my.prop.one"), "The value for 'my.prop.one' should be added by addDefaults");
        assertEquals("valueTwo", source.getValue("my.prop.two"), "The value for 'my.prop.two' should be added by addDefaults");
        // also verify that the property names set reflects the added keys
        Set<String> propertyNames = source.getPropertyNames();
        assertTrue(propertyNames.contains("my.prop.one"), "Property names should contain 'my.prop.one'");
        assertTrue(propertyNames.contains("my.prop.two"), "Property names should contain 'my.prop.two'");
        assertEquals(2, propertyNames.size(), "Exactly two property names should be present after addDefaults");
    }

    @Test
    void addDefaults_whenCalledMultipleTimes_shouldAccumulateProperties() {
        // given first batch
        Map<String, String> firstBatch = new HashMap<>();
        firstBatch.put("first.key", "firstValue");
        // when first batch added
        source.addDefaults(firstBatch);
        // given second batch
        Map<String, String> secondBatch = new HashMap<>();
        secondBatch.put("second.key", "secondValue");
        // when second batch added
        source.addDefaults(secondBatch);
        // then both values are present
        assertEquals("firstValue", source.getValue("first.key"));
        assertEquals("secondValue", source.getValue("second.key"));
        Set<String> names = source.getPropertyNames();
        assertTrue(names.containsAll(firstBatch.keySet()));
        assertTrue(names.containsAll(secondBatch.keySet()));
        assertEquals(2, names.size());
    }

    @Test
    @DisplayName("addDefaults with multiple entries forwards each entry to addDefault")
    void addDefaults_multipleEntries_verifyAddDefaultInvocations() {
        Map<String, String> props = new HashMap<>();
        props.put("key1", "value1");
        props.put("key2", "value2");
        props.put("key3", "value3");
        source.addDefaults(props);
        // Verify that addDefault was called exactly three times with the expected arguments,
        // order is not important for this test.
        for (Map.Entry<String, String> e : props.entrySet()) {
            verify(source, times(1)).addDefault(e.getKey(), e.getValue());
        }
        verify(source, times(3)).addDefault(anyString(), anyString());
    }

    @Test
    @DisplayName("addDefaults with empty map does not invoke addDefault")
    void addDefaults_emptyMap_noInvocation() {
        source.addDefaults(Collections.emptyMap());
        verify(source, never()).addDefault(anyString(), anyString());
    }

    @Test
    @DisplayName("addDefaults with null map throws NullPointerException")
    void addDefaults_nullMap_throwsNPE() {
        assertThrows(NullPointerException.class, () -> source.addDefaults(null));
    }

    @Test
    @DisplayName("addDefaults forwards null keys and values unchanged")
    void addDefaults_nullKeyAndValue_forwarded() {
        Map<String, String> props = new HashMap<>();
        props.put("validKey", "validValue");
        // both key and value null
        props.put(null, null);
        // null value
        props.put("nullValueKey", null);
        // Note: HashMap does not allow null keys in the generic type <String, String>,
        // but it does at runtime. We keep the map raw to insert a null key.
        @SuppressWarnings("unchecked")
        Map raw = props;
        source.addDefaults(raw);
        verify(source).addDefault("validKey", "validValue");
        verify(source).addDefault(null, null);
        verify(source).addDefault("nullValueKey", null);
        verify(source, times(3)).addDefault(any(), any());
    }

    @Test
    @DisplayName("addDefaults with empty string keys/values forwards them unchanged")
    void addDefaults_emptyStrings_forwarded() {
        Map<String, String> props = new HashMap<>();
        props.put("", "emptyValue");
        props.put("emptyKey", "");
        // duplicate empty key, last value wins in map
        props.put("", "");
        source.addDefaults(props);
        verify(source).addDefault("", "");
        verify(source).addDefault("emptyKey", "");
        verify(source, times(2)).addDefault(anyString(), anyString());
    }

    @Test
    @DisplayName("addDefaults with special characters forwards them unchanged")
    void addDefaults_specialCharacters_forwarded() {
        Map<String, String> props = new HashMap<>();
        props.put("key\nNewLine", "value\tTab");
        props.put("key with spaces", "value with spaces");
        props.put("key-!@#$%^&*()_+", "value-[]{}|;:',.<>/?");
        source.addDefaults(props);
        for (Map.Entry<String, String> e : props.entrySet()) {
            verify(source).addDefault(e.getKey(), e.getValue());
        }
        verify(source, times(3)).addDefault(anyString(), anyString());
    }

    @Test
    @DisplayName("addDefaults does not modify the supplied map")
    void addDefaults_doesNotModifySuppliedMap() {
        Map<String, String> original = new HashMap<>();
        original.put("originalKey1", "originalValue1");
        original.put("originalKey2", "originalValue2");
        // Keep a copy for later comparison
        Map<String, String> copy = new HashMap<>(original);
        source.addDefaults(original);
        assertEquals(copy, original, "The supplied map must remain unchanged after addDefaults");
    }

    @Test
    @DisplayName("addDefaults with large map invokes addDefault exactly 100 times")
    void addDefaults_largeMap_verifiesCallCount() {
        Map<String, String> large = new HashMap<>();
        for (int i = 0; i < 100; i++) {
            large.put("key" + i, "value" + i);
        }
        source.addDefaults(large);
        verify(source, times(100)).addDefault(anyString(), anyString());
        // Spot‑check a few entries
        verify(source).addDefault("key0", "value0");
        verify(source).addDefault("key99", "value99");
    }

    @Test
    @DisplayName("addDefaults preserves insertion order when using LinkedHashMap")
    void addDefaults_linkedHashMap_preservesOrder() {
        Map<String, String> ordered = new LinkedHashMap<>();
        ordered.put("first", "1");
        ordered.put("second", "2");
        ordered.put("third", "3");
        ordered.put("fourth", "4");
        source.addDefaults(ordered);
        InOrder inOrder = inOrder(source);
        inOrder.verify(source).addDefault("first", "1");
        inOrder.verify(source).addDefault("second", "2");
        inOrder.verify(source).addDefault("third", "3");
        inOrder.verify(source).addDefault("fourth", "4");
        inOrder.verifyNoMoreInteractions();
    }

    @Test
    @DisplayName("addDefaults propagates exception from addDefault and stops processing")
    void addDefaults_exceptionPropagation_stopsProcessing() {
        Map<String, String> props = new HashMap<>();
        props.put("goodKey", "goodValue");
        props.put("badKey", "badValue");
        props.put("anotherKey", "anotherValue");
        // Stub addDefault to throw when the key equals "badKey"
        doNothing().when(source).addDefault(eq("goodKey"), anyString());
        doThrow(new IllegalArgumentException("bad key")).when(source).addDefault(eq("badKey"), anyString());
        // The call should throw IllegalArgumentException
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> source.addDefaults(props));
        assertEquals("bad key", thrown.getMessage());
        // Verify that goodKey was processed, badKey threw, and anotherKey was never reached
        verify(source).addDefault("goodKey", "goodValue");
        verify(source).addDefault("badKey", "badValue");
        verify(source, never()).addDefault(eq("anotherKey"), anyString());
    }

    @Test
    @DisplayName("addDefaults throws ConcurrentModificationException on concurrent modification")
    void addDefaults_concurrentModification_throwsCME() {
        // Custom map whose iterator modifies the map during iteration, causing CME.
        Map<String, String> buggyMap = new HashMap<String, String>() {

            @Override
            public Set<Entry<String, String>> entrySet() {
                Set<Entry<String, String>> original = super.entrySet();
                return new AbstractSet<Entry<String, String>>() {

                    @Override
                    public Iterator<Entry<String, String>> iterator() {
                        Iterator<Entry<String, String>> it = original.iterator();
                        return new Iterator<Entry<String, String>>() {

                            private boolean first = true;

                            @Override
                            public boolean hasNext() {
                                return it.hasNext();
                            }

                            @Override
                            public Entry<String, String> next() {
                                // On the first call, modify the backing map to trigger CME on next iteration
                                if (first) {
                                    first = false;
                                    put("newKey", "newValue");
                                }
                                return it.next();
                            }

                            @Override
                            public void remove() {
                                it.remove();
                            }
                        };
                    }

                    @Override
                    public int size() {
                        return original.size();
                    }
                };
            }
        };
        buggyMap.put("a", "1");
        buggyMap.put("b", "2");
        assertThrows(ConcurrentModificationException.class, () -> source.addDefaults(buggyMap));
    }

    @Test
    @DisplayName("addDefaults propagates RuntimeException from addDefault when value is null")
    void addDefaults_runtimeExceptionFromAddDefault_nullValue() {
        Map<String, String> props = new HashMap<>();
        props.put("key1", "value1");
        props.put("nullValueKey", null);
        // Throw RuntimeException when value is null
        doNothing().when(source).addDefault(eq("key1"), anyString());
        doThrow(new RuntimeException("null value not allowed")).when(source).addDefault(eq("nullValueKey"), isNull());
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> source.addDefaults(props));
        assertEquals("null value not allowed", thrown.getMessage());
        verify(source).addDefault("key1", "value1");
        verify(source).addDefault("nullValueKey", null);
    }
}
