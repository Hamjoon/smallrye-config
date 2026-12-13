package io.smallrye.config;

import io.smallrye.config.common.Name;          // <-- corrected import
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link KeyMap#hasRootValue(String)}.
 */
public class KeyMap_hasRootValue_26_SBTest {

    @Test
    public void testHasRootValue() {
        // -----------------------------------------------------------------
        // Scenario 1: a root key is present together with a sub‑key.
        // -----------------------------------------------------------------
        KeyMap map = new KeyMap();
        ConfigValue rootValue = Mockito.mock(ConfigValue.class);
        ConfigValue subValue = Mockito.mock(ConfigValue.class);

        // put a root entry "foo" and a sub‑entry "foo.bar"
        map.put(Name.of("foo"), rootValue);
        map.put(Name.of("foo.bar"), subValue);

        // the root key should be reported as present
        assertTrue("Root key 'foo' should be recognised as having a value", map.hasRootValue("foo"));
        // a completely unrelated key must not be reported as present
        assertFalse("Non‑existent key 'baz' should not be recognised as having a value", map.hasRootValue("baz"));

        // -----------------------------------------------------------------
        // Scenario 2: only a sub‑key exists, no root key.
        // -----------------------------------------------------------------
        KeyMap map2 = new KeyMap();
        ConfigValue onlySubValue = Mockito.mock(ConfigValue.class);
        map2.put(Name.of("alpha.beta"), onlySubValue);

        // because there is no entry for the exact root "alpha", it must return false
        assertFalse("Root key 'alpha' should not be recognised when only a sub‑key exists", map2.hasRootValue("alpha"));
        // the full path that actually exists should be recognised as a root value for that exact path
        assertTrue("Exact key 'alpha.beta' should be recognised as having a value", map2.hasRootValue("alpha.beta"));
    }
}
