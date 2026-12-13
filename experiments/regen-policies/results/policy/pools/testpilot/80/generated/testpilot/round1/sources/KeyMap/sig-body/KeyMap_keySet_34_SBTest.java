package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;
import org.mockito.Mockito;

public class KeyMap_keySet_34_SBTest {

    @Test
    public void testKeySet() {
        // Create a spy of KeyMap so we can stub the protected find method
        KeyMap<String> map = Mockito.spy(new KeyMap<>());

        // Add a root entry – this makes hasRootValue(key) true for "parent"
        map.put("parent", "pvalue");

        // Prepare a child KeyMap that will be returned by find("parent")
        KeyMap<String> childMap = new KeyMap<>();
        childMap.put("child", "cvalue");   // normal child key
        childMap.put("[0]", "zero");       // bracket‑style child key

        // Stub the protected find method to return our child map for the key "parent"
        Mockito.doReturn(childMap).when(map).find("parent");

        // Invoke the method under test
        Set<String> actualKeys = map.keySet();

        // Build the expected set according to the concatenation rules in KeyMap#keySet()
        Set<String> expectedKeys = new HashSet<>(Arrays.asList(
                "parent",          // root value
                "parent.child",    // normal dot concatenation
                "parent[0]"        // bracket concatenation (no dot)
        ));

        // Verify the result
        assertEquals(expectedKeys, actualKeys);
    }
}
