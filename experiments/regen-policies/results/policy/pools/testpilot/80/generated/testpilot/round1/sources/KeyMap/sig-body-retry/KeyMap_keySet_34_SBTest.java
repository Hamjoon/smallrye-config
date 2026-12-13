package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;
import org.mockito.Mockito;

public class KeyMap_keySet_34_SBTest {

    @Test
    public void testKeySet() {
        // Spy the KeyMap so we can stub the protected find method
        KeyMap<String> map = Mockito.spy(new KeyMap<>());

        // Prepare a child KeyMap that will be returned by find("parent")
        KeyMap<String> childMap = new KeyMap<>();
        // Set the root value for the key "parent"
        childMap.setValue("pvalue");
        // Add a normal child key
        childMap.putValue("child", "cvalue");
        // Add a bracket‑style child key
        childMap.putValue("[0]", "zero");

        // Stub the protected find method to return our child map for the key "parent"
        Mockito.doReturn(childMap).when(map).find("parent");

        // Invoke the method under test
        Set<String> actualKeys = map.keySet();

        // Expected keys according to the concatenation rules in KeyMap#keySet()
        Set<String> expectedKeys = new HashSet<>(Arrays.asList(
                "parent",          // root value
                "parent.child",    // normal dot concatenation
                "parent[0]"        // bracket concatenation (no dot)
        ));

        // Verify the result
        assertEquals(expectedKeys, actualKeys);
    }
}
