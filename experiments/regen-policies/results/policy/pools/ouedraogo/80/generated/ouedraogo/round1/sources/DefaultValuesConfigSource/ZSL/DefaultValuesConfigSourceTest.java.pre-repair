package io.smallrye.config;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import io.smallrye.config.DefaultValuesConfigSource;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefaultValuesConfigSourceTest {

    @Test
    public void testDefaultConstructorInitialisesNameAndOrdinal() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("app.name", "test-app");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(defaults);

        // name and ordinal come from the superclass AbstractConfigSource
        assertEquals("DefaultValuesConfigSource", source.getName());
        assertEquals(Integer.MIN_VALUE, source.getOrdinal());

        // the property must be present
        assertEquals("test-app", source.getValue("app.name"));
        assertTrue(source.getPropertyNames().contains("app.name"));
    }

    @Test
    public void testCustomConstructorSetsNameAndOrdinal() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("server.port", "8080");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(defaults, "MySource", 123);

        assertEquals("MySource", source.getName());
        assertEquals(123, source.getOrdinal());

        assertEquals("8080", source.getValue("server.port"));
    }

    @Test
    public void testAddDefaultExactPropertyIsStoredAndRetrievable() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());

        // use the package‑private method directly (same package)
        source.addDefault("my.prop", "value1");
        source.addDefault("my.prop", "value2"); // should be ignored because of putIfAbsent

        assertEquals("value1", source.getValue("my.prop"));
        Set<String> names = source.getPropertyNames();
        assertThat(names, hasItem("my.prop"));
        assertThat(names, not(hasItem("my.prop*"))); // ensure only the exact key is stored
    }

    @Test
    public void testAddDefaultWildcardIsStoredAndUsedWhenExactKeyMissing() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());

        // wildcard property – the PropertyName implementation is expected to handle pattern matching
        source.addDefault("my.*.config", "wildcardValue");

        // exact key does not exist – wildcard should be applied
        assertEquals("wildcardValue", source.getValue("my.service.config"));
        assertEquals("wildcardValue", source.getValue("my.other.config"));

        // exact key present should take precedence over wildcard
        source.addDefault("my.service.config", "specificValue");
        assertEquals("specificValue", source.getValue("my.service.config"));
    }

    @Test
    public void testAddDefaultsBatchHandlesMixedEntries() {
        Map<String, String> batch = new HashMap<>();
        batch.put("a.b.c", "cValue");
        batch.put("x.*.y", "wildY");
        batch.put("simple", "simpleValue");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(batch);

        // exact entries
        assertEquals("cValue", source.getValue("a.b.c"));
        assertEquals("simpleValue", source.getValue("simple"));
        assertThat(source.getPropertyNames(), containsInAnyOrder("a.b.c", "simple"));

        // wildcard entry – should match a property that does not have an exact definition
        assertEquals("wildY", source.getValue("x.foo.y"));
        assertEquals("wildY", source.getValue("x.bar.y"));
    }

    @Test
    public void testGetPropertyNamesDoesNotExposeWildcardKeys() {
        Map<String, String> map = new HashMap<>();
        map.put("exact.key", "v1");
        map.put("wild.*.key", "v2");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(map);

        Set<String> names = source.getPropertyNames();
        assertThat(names, hasItem("exact.key"));
        assertThat(names, not(hasItem("wild.*.key")));
        assertEquals(1, names.size());
    }

    @Test
    public void testPutIfAbsentBehaviourForExactAndWildcard() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());

        // first insertion
        source.addDefault("dup.key", "first");
        source.addDefault("dup.*.key", "wildFirst");

        // attempt to overwrite – should be ignored
        source.addDefault("dup.key", "second");
        source.addDefault("dup.*.key", "wildSecond");

        // verify values are still the first ones
        assertEquals("first", source.getValue("dup.key"));
        assertEquals("wildFirst", source.getValue("something.dup.key"));
    }

    @Test
    public void testGetValueReturnsNullWhenNoExactOrWildcardMatch() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());

        source.addDefault("known.prop", "known");
        source.addDefault("wild.*.prop", "wild");

        // known exact
        assertEquals("known", source.getValue("known.prop"));

        // matches wildcard
        assertEquals("wild", source.getValue("any.wild.prop"));

        // no match at all
        assertNull(source.getValue("completely.unknown"));
    }
}
