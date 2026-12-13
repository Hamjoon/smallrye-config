package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_17_SBTest {

    @Test
    public void testFindOrAdd() {
        // Create a root KeyMap instance (generic type is not important for this test)
        KeyMap<Object> root = new KeyMap<>();

        // First call should create the hierarchy "foo.bar" and return the leaf node
        KeyMap<Object> leafNodeFirst = root.findOrAdd("foo.bar");
        assertNotNull("The leaf node returned by the first call must not be null", leafNodeFirst);

        // A second call with the same path must return the exact same instance (no new nodes created)
        KeyMap<Object> leafNodeSecond = root.findOrAdd("foo.bar");
        assertSame("Repeated calls with the same path must return the same node instance",
                leafNodeFirst, leafNodeSecond);

        // The intermediate node "foo" must also be reachable and distinct from the leaf node
        KeyMap<Object> fooNode = root.findOrAdd("foo");
        assertNotNull("The intermediate node 'foo' must not be null", fooNode);
        assertNotSame("The intermediate node 'foo' must be a different instance from the leaf node",
                fooNode, leafNodeFirst);

        // Navigating from the intermediate node to its child must give back the original leaf node
        KeyMap<Object> leafFromFoo = fooNode.findOrAdd("bar");
        assertSame("Navigating from the intermediate node must return the same leaf node instance",
                leafNodeFirst, leafFromFoo);
    }
}
