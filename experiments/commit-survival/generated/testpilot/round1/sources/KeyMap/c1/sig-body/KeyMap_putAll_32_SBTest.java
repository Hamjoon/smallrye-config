package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the {@code KeyMap#putAll(KeyMap)} implementation.
 *
 * The test verifies three aspects:
 * <ul>
 *   <li>Entries that are not present in the target map are added.</li>
 *   <li>When an entry already exists, the nested {@code KeyMap} is merged by delegating to its own {@code putAll}.</li>
 *   <li>The special {@code any} node is merged correctly (root value is copied and the whole subtree is merged).</li>
 * </ul>
 */
public class KeyMap_putAll_32_SBTest {

    @Test
    public void testPutAll() {
        // ---------- 1. Prepare the target map (the map that will receive the data) ----------
        // target contains a key "common" whose value is a nested KeyMap (childTarget)
        KeyMap<String> target = new KeyMap<>();
        KeyMap<String> childTarget = new KeyMap<>();
        // give the existing child a root value so we can see that it is preserved
        childTarget.putRootValue("targetRoot");
        // spy the child so we can verify that its putAll is invoked
        KeyMap<String> childTargetSpy = Mockito.spy(childTarget);
        target.put("common", childTargetSpy);

        // ---------- 2. Prepare the source map (the map that will be merged into the target) ----------
        KeyMap<String> source = new KeyMap<>();

        // a) a new entry that does NOT exist in the target
        KeyMap<String> newEntry = new KeyMap<>();
        newEntry.putRootValue("newRoot");
        source.put("newKey", newEntry);

        // b) an entry that collides with the existing "common" key
        KeyMap<String> childSource = new KeyMap<>();
        childSource.putRootValue("sourceRoot");
        source.put("common", childSource);

        // c) populate the special "any" node in the source
        source.getOrCreateAny().putRootValue("anyRoot");
        // also add a nested entry under the "any" node to ensure the whole subtree is merged
        source.getAny().put("inner", new KeyMap<String>());

        // ---------- 3. Execute the method under test ----------
        target.putAll(source);

        // ---------- 4. Verify that a brand‑new entry was added ----------
        assertTrue("Target should now contain the previously missing key 'newKey'",
                target.containsKey("newKey"));
        assertThat(target.get("newKey").getRootValue(), is("newRoot"));

        // ---------- 5. Verify that the existing nested map was merged ----------
        // The spy should have received a call to putAll with the source's child map
        Mockito.verify(childTargetSpy).putAll(childSource);
        // The original root value of the existing child must still be present
        assertThat(childTargetSpy.getRootValue(), is("targetRoot"));

        // ---------- 6. Verify that the special 'any' node was merged correctly ----------
        // After merging, the target must have a non‑null any node
        assertNotNull("Target's any node must be created", target.getAny());
        // Its root value must be the one from the source
        assertThat(target.getAny().getRootValue(), is("anyRoot"));
        // The inner entry added under the source's any node must also be present
        assertTrue("Inner entry under any must be merged",
                target.getAny().containsKey("inner"));
    }
}
