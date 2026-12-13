package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_23_STest {

    @Test
    public void testFindOrAdd() {
        // Create a root KeyMap instance
        KeyMap<String> root = new KeyMap<>();

        // Full key path we will work with
        String[] keys = {"alpha", "beta", "gamma"};

        // 1. Add a partial path (alpha -> beta)
        KeyMap<String> nodeAlphaBeta = root.findOrAdd(keys, 0, 2);
        assertNotNull("Node for alpha,beta should not be null", nodeAlphaBeta);

        // 2. Add the full path (alpha -> beta -> gamma)
        KeyMap<String> nodeAlphaBetaGamma = root.findOrAdd(keys, 0, 3);
        assertNotNull("Node for alpha,beta,gamma should not be null", nodeAlphaBetaGamma);
        // The full‑path node must be a distinct instance from the partial node
        assertNotSame("Full‑path node should be different from the partial node", nodeAlphaBeta, nodeAlphaBetaGamma);

        // 3. Re‑invoke with the same full path – should return the same instance
        KeyMap<String> nodeAlphaBetaGammaAgain = root.findOrAdd(keys, 0, 3);
        assertSame("Repeated findOrAdd must return the same instance for the full path",
                nodeAlphaBetaGamma, nodeAlphaBetaGammaAgain);

        // 4. Re‑invoke with the same partial path – should also return the same instance
        KeyMap<String> nodeAlphaBetaAgain = root.findOrAdd(keys, 0, 2);
        assertSame("Repeated findOrAdd must return the same instance for the partial path",
                nodeAlphaBeta, nodeAlphaBetaAgain);

        // 5. Use a different offset/length (starting at index 1 -> beta,gamma)
        String[] subKeys = {"beta", "gamma"};
        KeyMap<String> nodeBetaGamma = root.findOrAdd(subKeys, 0, 2);
        // This creates a separate branch under the root, so it must be a different instance
        assertNotSame("Different root branch must be distinct", nodeAlphaBetaGamma, nodeBetaGamma);

        // 6. Zero‑length request should return the map on which the method is invoked (the root)
        KeyMap<String> sameRoot = root.findOrAdd(keys, 0, 0);
        assertSame("Zero length should return the original map", root, sameRoot);
    }
}
