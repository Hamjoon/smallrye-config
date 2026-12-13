package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class KeyMap_find_13_SBTest {

    @Test
    public void testFind() {
        // Create a mock of the final KeyMap that calls real methods.
        @SuppressWarnings("unchecked")
        KeyMap<String> map = (KeyMap<String>) Mockito.mock(KeyMap.class, Mockito.CALLS_REAL_METHODS);

        // Mock NameIterator – its behaviour is irrelevant for this test.
        NameIterator mockNi = Mockito.mock(NameIterator.class);

        // Stub the two‑argument find method so we can inspect the StringBuilder that
        // the one‑argument overload passes to it.
        Mockito.when(map.find(Mockito.eq(mockNi), Mockito.any(StringBuilder.class)))
                .thenAnswer(invocation -> {
                    StringBuilder sb = invocation.getArgument(1);
                    // The builder must be freshly created and therefore empty.
                    assertEquals("StringBuilder passed to the two‑arg find must be empty", 0, sb.length());

                    // Mutate it to prove the same instance is used inside the call.
                    sb.append("used");

                    // Return the map itself so the test can verify the delegation.
                    return map;
                });

        // Call the method under test.
        KeyMap<String> result = map.find(mockNi);

        // Verify that the result is the one returned by the stubbed two‑arg method.
        assertSame(
                "find(NameIterator) should delegate to find(NameIterator, StringBuilder) and return its result",
                map,
                result);

        // Verify that the two‑argument overload was indeed invoked.
        Mockito.verify(map).find(Mockito.eq(mockNi), Mockito.any(StringBuilder.class));
    }
}
