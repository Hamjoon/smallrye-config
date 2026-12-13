package io.smallrye.config;

import org.junit.jupiter.api.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

class DefaultValuesConfigSource_addDefault_Test {

    /**
     * Helper to create a source with an empty initial map.
     */
    private DefaultValuesConfigSource createEmptySource() {
        return new DefaultValuesConfigSource(Collections.emptyMap());
    }

    /**
     * Helper to create a source pre‑populated with the given properties.
     */
    private DefaultValuesConfigSource createSourceWith(Map<String, String> initial) {
        return new DefaultValuesConfigSource(initial);
    }

    @Test
    void addDefault_nonWildcard_putsValueWhenAbsent() {
        // Arrange
        DefaultValuesConfigSource source = createEmptySource();
        // Act
        source.addDefault("my.simple.key", "simpleValue");
        // Assert
        assertEquals("simpleValue", source.getValue("my.simple.key"), "The value added for a non‑wildcard key should be retrievable via getValue()");
    }

    @Test
    void addDefault_nonWildcard_doesNotOverwriteExisting() {
        // Arrange: source already contains a value for the key
        Map<String, String> initial = new HashMap<>();
        initial.put("my.existing.key", "original");
        DefaultValuesConfigSource source = createSourceWith(initial);
        // Act: attempt to add the same key with a different value
        source.addDefault("my.existing.key", "newValue");
        // Assert: original value must stay unchanged
        assertEquals("original", source.getValue("my.existing.key"), "addDefault must not replace an existing non‑wildcard entry");
    }

    @Test
    void addDefault_wildcard_putsValueWhenAbsent() {
        // Arrange
        DefaultValuesConfigSource source = createEmptySource();
        // Act: add a wildcard default
        source.addDefault("my.*.path", "wildcardValue");
        // Assert: a concrete property matching the pattern should resolve to the wildcard value
        assertEquals("wildcardValue", source.getValue("my.test.path"), "A property matching a wildcard pattern should return the wildcard default value");
    }

    @Test
    void addDefault_wildcard_doesNotOverwriteExisting() {
        // Arrange: source already contains a wildcard entry
        DefaultValuesConfigSource source = createEmptySource();
        source.addDefault("my.*.path", "firstValue");
        // Act: attempt to add the same wildcard pattern with a different value
        source.addDefault("my.*.path", "secondValue");
        // Assert: the first value must remain
        assertEquals("firstValue", source.getValue("my.anything.path"), "addDefault must not replace an existing wildcard entry");
    }

    /**
     * Returns the private {@code properties} map via reflection.
     */
    @SuppressWarnings("unchecked")
    private Map<String, String> getPropertiesMap(DefaultValuesConfigSource source) throws Exception {
        Field f = DefaultValuesConfigSource.class.getDeclaredField("properties");
        f.setAccessible(true);
        return (Map<String, String>) f.get(source);
    }

    /**
     * Returns the private {@code wildcards} map via reflection.
     */
    @SuppressWarnings("unchecked")
    private Map<PropertyName, String> getWildcardsMap(DefaultValuesConfigSource source) throws Exception {
        Field f = DefaultValuesConfigSource.class.getDeclaredField("wildcards");
        f.setAccessible(true);
        return (Map<PropertyName, String>) f.get(source);
    }

    @Test
    void addDefault_withoutWildcard_storesInProperties() throws Exception {
        // Arrange
        DefaultValuesConfigSource source = createEmptySource();
        // Act
        source.addDefault("app.timeout", "30");
        // Assert
        Map<String, String> props = getPropertiesMap(source);
        Map<PropertyName, String> wcards = getWildcardsMap(source);
        assertTrue(props.containsKey("app.timeout"));
        assertEquals("30", props.get("app.timeout"));
        assertTrue(wcards.isEmpty(), "Wildcards map should remain unchanged");
    }

    @Test
    void addDefault_withWildcard_storesInWildcards() throws Exception {
        // Arrange
        DefaultValuesConfigSource source = createEmptySource();
        // Act
        source.addDefault("db.*.url", "jdbc:h2:mem");
        // Assert
        Map<String, String> props = getPropertiesMap(source);
        Map<PropertyName, String> wcards = getWildcardsMap(source);
        assertTrue(wcards.containsKey(new PropertyName("db.*.url")));
        assertEquals("jdbc:h2:mem", wcards.get(new PropertyName("db.*.url")));
        assertTrue(props.isEmpty(), "Properties map should remain unchanged");
    }

    @Test
    void addDefault_doesNotOverwriteExistingProperty() throws Exception {
        // Arrange: pre‑populate the properties map
        Map<String, String> initial = new HashMap<>();
        initial.put("service.port", "9090");
        DefaultValuesConfigSource source = createSourceWith(initial);
        // Act
        source.addDefault("service.port", "8080");
        // Assert
        Map<String, String> props = getPropertiesMap(source);
        assertEquals("9090", props.get("service.port"), "Original value must stay unchanged when putIfAbsent is used");
    }

    @Test
    void addDefault_doesNotOverwriteExistingWildcard() throws Exception {
        // Arrange
        DefaultValuesConfigSource source = createEmptySource();
        source.addDefault("cache.*.size", "512");
        // Act
        source.addDefault("cache.*.size", "1024");
        // Assert
        Map<PropertyName, String> wcards = getWildcardsMap(source);
        assertEquals("512", wcards.get(new PropertyName("cache.*.size")), "Existing wildcard value must not be replaced");
    }

    @Test
    void addDefault_emptyNameTreatedAsProperty() throws Exception {
        // Arrange
        DefaultValuesConfigSource source = createEmptySource();
        // Act
        source.addDefault("", "emptyKey");
        // Assert
        Map<String, String> props = getPropertiesMap(source);
        assertTrue(props.containsKey(""));
        assertEquals("emptyKey", props.get(""));
        assertTrue(getWildcardsMap(source).isEmpty());
    }

    @Test
    void addDefault_nullValueAllowed() throws Exception {
        // Arrange
        DefaultValuesConfigSource source = createEmptySource();
        // Act
        source.addDefault("null.value", null);
        // Assert
        Map<String, String> props = getPropertiesMap(source);
        assertTrue(props.containsKey("null.value"));
        assertNull(props.get("null.value"));
        assertTrue(getWildcardsMap(source).isEmpty());
    }

    @Test
    void addDefault_nullNameThrowsNullPointerException() {
        // Arrange
        DefaultValuesConfigSource source = createEmptySource();
        // Act & Assert
        assertThrows(NullPointerException.class, () -> source.addDefault(null, "someValue"), "Calling addDefault with a null name should throw NPE because indexOf is invoked");
    }

    @Test
    void addDefault_multipleWildcardsStoredInWildcards() throws Exception {
        // Arrange
        DefaultValuesConfigSource source = createEmptySource();
        // Act
        source.addDefault("service.*.db.*.url", "jdbc:mysql://localhost");
        // Assert
        Map<PropertyName, String> wcards = getWildcardsMap(source);
        assertTrue(wcards.containsKey(new PropertyName("service.*.db.*.url")));
        assertEquals("jdbc:mysql://localhost", wcards.get(new PropertyName("service.*.db.*.url")));
        assertTrue(getPropertiesMap(source).isEmpty());
    }

    @Test
    void addDefault_wildcardAtBeginningStoredInWildcards() throws Exception {
        // Arrange
        DefaultValuesConfigSource source = createEmptySource();
        // Act
        source.addDefault("*-config.path", "/etc/config");
        // Assert
        Map<PropertyName, String> wcards = getWildcardsMap(source);
        assertTrue(wcards.containsKey(new PropertyName("*-config.path")));
        assertEquals("/etc/config", wcards.get(new PropertyName("*-config.path")));
        assertTrue(getPropertiesMap(source).isEmpty());
    }

    @Test
    void addDefault_nameOnlyAsteriskStoredInWildcards() throws Exception {
        // Arrange
        DefaultValuesConfigSource source = createEmptySource();
        // Act
        source.addDefault("*", "any");
        // Assert
        Map<PropertyName, String> wcards = getWildcardsMap(source);
        assertTrue(wcards.containsKey(new PropertyName("*")));
        assertEquals("any", wcards.get(new PropertyName("*")));
        assertTrue(getPropertiesMap(source).isEmpty());
    }

    @Test
    void addDefault_whitespaceOnlyNameTreatedAsProperty() throws Exception {
        // Arrange
        DefaultValuesConfigSource source = createEmptySource();
        // Act
        source.addDefault("   ", "whitespaceKey");
        // Assert
        Map<String, String> props = getPropertiesMap(source);
        assertTrue(props.containsKey("   "));
        assertEquals("whitespaceKey", props.get("   "));
        assertTrue(getWildcardsMap(source).isEmpty());
    }

    @Test
    void addDefault_escapedAsteriskTreatedAsWildcard() throws Exception {
        // Arrange
        DefaultValuesConfigSource source = createEmptySource();
        // Act
        source.addDefault("path\\*to\\*file", "/tmp/file");
        // Assert
        // The literal string contains '*' characters, so it goes to the wildcard map.
        Map<PropertyName, String> wcards = getWildcardsMap(source);
        assertTrue(wcards.containsKey(new PropertyName("path\\*to\\*file")));
        assertEquals("/tmp/file", wcards.get(new PropertyName("path\\*to\\*file")));
        assertTrue(getPropertiesMap(source).isEmpty());
    }

    @Test
    void addDefault_doesNotOverwriteExistingWildcardWithNullValue() throws Exception {
        // Arrange
        DefaultValuesConfigSource source = createEmptySource();
        // original non‑null value
        source.addDefault("cache.*.size", "512");
        // Act
        // attempt to replace with null
        source.addDefault("cache.*.size", null);
        // Assert
        Map<PropertyName, String> wcards = getWildcardsMap(source);
        assertEquals("512", wcards.get(new PropertyName("cache.*.size")), "Existing wildcard value must stay unchanged even when new value is null");
    }
}
