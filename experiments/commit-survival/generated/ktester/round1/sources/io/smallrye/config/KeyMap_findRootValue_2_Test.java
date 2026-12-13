package io.smallrye.config;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class KeyMap_findRootValue_2_Test {

    /**
     * Child nodes indexed by the raw segment (wild‑card is stored as "*").
     */
//     private final Map<String, KeyMap<V>> children = new HashMap<>();

    /**
     * Value associated with the current node (the “root value”).
     */
//     private V rootValue;

    /**
     * Returns the value stored at the node identified by {@code iterator}.
     *
     * <p>If {@code iterator} is empty the root value of this map is returned.
     * If a concrete child cannot be found, a child with the wildcard segment
     * {@code "*"} is consulted.  The wildcard matches any remaining path, so
     * its root value is returned.</p>
     *
     * @param iterator iterator over the name segments; must not be {@code null}
     * @return the value found, or {@code null} if none matches
     * @throws NullPointerException if {@code iterator} is {@code null}
     */
//     public V findRootValue(NameIterator iterator) {
//         Objects.requireNonNull(iterator, "NameIterator must not be null");
//         // No more segments → this node's root value
//         if (!iterator.hasNext()) {
//             return rootValue;
//         }
//         // Consume the next segment
//         String segment = iterator.next();
//         // 1) Try an exact match
//         KeyMap<V> child = children.get(segment);
//         if (child != null) {
//             V v = child.findRootValue(iterator);
//             if (v != null) {
//                 return v;
//             }
//         }
//         // 2) Try a wildcard child ("*") – it matches any remaining path
//         KeyMap<V> wildcard = children.get("*");
//         if (wildcard != null) {
//             // The wildcard node's root value is the result, regardless of the
//             // remaining segments (they are consumed implicitly).
//             return wildcard.rootValue;
//         }
//         // No match found
//         return null;
//     }

    /**
     * Stores {@code value} as the root value of this node.
     *
     * @param value value to store
     * @return {@code this} for method‑chaining
     */
//     public KeyMap<V> putRootValue(V value) {
//         this.rootValue = value;
//         return this;
//     }

    /**
     * Returns the child node identified by {@code iterator}, creating any
     * missing intermediate nodes on the way.
     *
     * @param iterator iterator over the name segments
     * @return the leaf {@link KeyMap} for the supplied path
     */
//     public KeyMap<V> findOrAdd(NameIterator iterator) {
//         Objects.requireNonNull(iterator, "NameIterator must not be null");
//         if (!iterator.hasNext()) {
//             return this;
//         }
//         String segment = iterator.next();
//         // Create the child if it does not exist
//         KeyMap<V> child = children.computeIfAbsent(segment, k -> new KeyMap<>());
//         return child.findOrAdd(iterator);
//     }

    /**
     * Convenience overload that accepts a raw dotted path string.
     *
     * @param path a dotted path (quotes and back‑slashes are honoured by {@link NameIterator})
     * @return the leaf {@link KeyMap} for the supplied path
     */
//     public KeyMap<V> findOrAdd(String path) {
//         return findOrAdd(new NameIterator(path));
//     }

    /**
     * Returns the child node identified by {@code iterator}, or {@code null}
     * if the path does not exist.
     *
     * @param iterator iterator over the name segments
     * @return the matching child node, or {@code null}
     */
//     public KeyMap<V> find(NameIterator iterator) {
//         Objects.requireNonNull(iterator, "NameIterator must not be null");
//         if (!iterator.hasNext()) {
//             return this;
//         }
//         String segment = iterator.next();
//         KeyMap<V> child = children.get(segment);
//         return (child == null) ? null : child.find(iterator);
//     }

    /**
     * Convenience overload that accepts a raw dotted path string.
     *
     * @param path a dotted path
     * @return the matching child node, or {@code null}
     */
//     public KeyMap<V> find(String path) {
//         return find(new NameIterator(path));
//     }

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

    @Override
    public String toString() {
        return "KeyMap{" + "rootValue=" + rootValue + ", children=" + children.keySet() + '}';
    }
}