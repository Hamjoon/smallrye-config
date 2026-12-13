package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class KeyMap_findRootValue_24_STest {

    @Test
    public void testFindRootValue() {
        // Create a KeyMap and populate it with hierarchical keys
        KeyMap<String> map = new KeyMap<>();
        map.putValue("database.url", "jdbc:h2:mem:test");
        map.putValue("database", "default-db");
        map.putValue("service.timeout", "30s");

        // The longest matching prefix for "database.url.host" is "database.url"
        assertThat(map.findRootValue("database.url.host"), is("jdbc:h2:mem:test"));

        // The longest matching prefix for "database.username" is "database"
        assertThat(map.findRootValue("database.username"), is("default-db"));

        // Exact match should also work
        assertThat(map.findRootValue("service.timeout"), is("30s"));

        // No matching prefix – should return null
        assertNull(map.findRootValue("non.existent.key"));
    }
}
