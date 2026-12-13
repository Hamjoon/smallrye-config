package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class KeyMap_findRootValue_2_Test {

    @Test
    void findRootValueSimplePath() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("root").findOrAdd("foo").putRootValue("fooVal");
        NameIterator ni = new NameIterator("root.foo");
        assertEquals("fooVal", map.findRootValue(ni));
    }

    @Test
    void findRootValueWildcard() {
        KeyMap<String> map = new KeyMap<>();
        // The wildcard entry should match any segment after "root.foo."
        map.findOrAdd("root.foo.*").putRootValue("wildcardVal");
        NameIterator ni1 = new NameIterator("root.foo.bar");
        NameIterator ni2 = new NameIterator("root.foo.baz.qux");
        assertEquals("wildcardVal", map.findRootValue(ni1));
        assertEquals("wildcardVal", map.findRootValue(ni2));
    }

    @Test
    void findRootValueQuotedSegment() {
        KeyMap<String> map = new KeyMap<>();
        // The key contains a quoted segment that itself includes a dot
        map.findOrAdd("foo.\"bar.bar\".baz").putRootValue("quotedVal");
        NameIterator ni = new NameIterator("foo.\"bar.bar\".baz");
        assertEquals("quotedVal", map.findRootValue(ni));
    }

    @Test
    void findRootValueEmptySegment() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("root.foo.*").putRootValue("value");
        // Path ends with a delimiter – should be treated as an empty segment and return null
        NameIterator ni = new NameIterator("root.foo.");
        assertNull(map.findRootValue(ni));
    }

    @Test
    void findRootValueNonExistingPath() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("existing.path").putRootValue("something");
        NameIterator ni = new NameIterator("non.existent.path");
        assertNull(map.findRootValue(ni));
    }

    @Test
    void findRootValueWhenRootValueMissing() {
        KeyMap<String> map = new KeyMap<>();
        // Create the hierarchy but do NOT set a root value at the leaf
        map.findOrAdd("a.b.c");
        NameIterator ni = new NameIterator("a.b.c");
        assertNull(map.findRootValue(ni));
    }

    /**
     * Group: findRootValue - result is null (path not present)
     */
    @Test
    void findRootValue_pathNotPresent_returnsNull() {
        KeyMap<String> map = new KeyMap<>();
        // No entries are added – the map is empty
        NameIterator ni = new NameIterator("non.existent.path");
        assertNull(map.findRootValue(ni), "Expected null when the path does not exist");
    }

    /**
     * Group: findRootValue - returns root value for existing leaf path
     */
    @Test
    void findRootValue_existingLeafPath_returnsRootValue() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("service").findOrAdd("database").findOrAdd("url").putRootValue("jdbc:mysql://localhost:3306/db");
        NameIterator ni = new NameIterator("service.database.url");
        assertEquals("jdbc:mysql://localhost:3306/db", map.findRootValue(ni));
    }

    /**
     * Group: findRootValue - returns null when path exists but leaf has no root value
     */
    @Test
    void findRootValue_existingPathNoRootValue_returnsNull() {
        KeyMap<String> map = new KeyMap<>();
        // Build the hierarchy but do NOT assign a root value to the leaf node
        map.findOrAdd("service").findOrAdd("cache");
        NameIterator ni = new NameIterator("service.cache");
        assertNull(map.findRootValue(ni));
    }

    /**
     * Group: findRootValue - returns root value of the map itself when iterator is empty
     */
    @Test
    void findRootValue_emptyIterator_returnsRootValueOfMap() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("globalRoot");
        NameIterator ni = new NameIterator("");
        assertEquals("globalRoot", map.findRootValue(ni));
    }

    /**
     * Group: findRootValue - single‑key path resolves correctly
     */
    @Test
    void findRootValue_singleKeyPath_returnsRootValue() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("hostname").putRootValue("myhost.example.com");
        NameIterator ni = new NameIterator("hostname");
        assertEquals("myhost.example.com", map.findRootValue(ni));
    }

    /**
     * Group: findRootValue - handles keys containing special characters
     */
    @Test
    void findRootValue_specialCharactersInKey_returnsRootValue() {
        KeyMap<String> map = new KeyMap<>();
        // The key contains a backslash and a hash character.
        map.findOrAdd("db\\#1").findOrAdd("password").putRootValue("s3cr3t!");
        NameIterator ni = new NameIterator("db\\#1.password");
        assertEquals("s3cr3t!", map.findRootValue(ni));
    }

    /**
     * Group: findRootValue - leading dot creates empty segment and results in null
     */
    @Test
    void findRootValue_leadingDot_createsEmptySegment_returnsNull() {
        KeyMap<String> map = new KeyMap<>();
        // Adding a normal entry to prove that the failure is due to the empty segment,
        // not because the map is empty.
        map.findOrAdd("valid").findOrAdd("path").putRootValue("val");
        NameIterator ni = new NameIterator(".invalid.path");
        assertNull(map.findRootValue(ni));
    }

    /**
     * Group: findRootValue - trailing dot creates empty final segment and returns null
     */
    @Test
    void findRootValue_trailingDot_createsEmptyFinalSegment_returnsNull() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("service").findOrAdd("logging").putRootValue("logRoot");
        NameIterator ni = new NameIterator("service.logging.");
        assertNull(map.findRootValue(ni));
    }

    /**
     * Group: findRootValue - intermediate node with root value is returned when deeper nodes are absent
     */
    @Test
    void findRootValue_intermediateNodeHasRootValue_returnsThatValue() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("app").findOrAdd("feature").putRootValue("enabled");
        // No deeper child is added under "feature"
        NameIterator ni = new NameIterator("app.feature");
        assertEquals("enabled", map.findRootValue(ni));
    }

    /**
     * Group: findRootValue - null NameIterator throws NullPointerException
     */
    @Test
    void findRootValue_nullNameIterator_throwsNPE() {
        KeyMap<String> map = new KeyMap<>();
        // Explicit cast to NameIterator resolves the overload ambiguity
        assertThrows(NullPointerException.class, () -> map.findRootValue((NameIterator) null));
    }
}
