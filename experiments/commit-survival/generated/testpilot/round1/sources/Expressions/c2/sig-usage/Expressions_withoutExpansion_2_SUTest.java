package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Expressions_withoutExpansion_2_SUTest {

    @Test
    public void testWithoutExpansion() throws Exception {
        // Access the private ThreadLocal that holds the expansion‑disabled flag
        Field disabledField = Expressions.class.getDeclaredField("EXPANSION_DISABLED");
        disabledField.setAccessible(true);

        // Before calling withoutExpansion the flag must be absent (null)
        assertNull("Expansion flag should be null before the call", disabledField.get(null));

        // Execute the method under test
        Expressions.withoutExpansion(() -> {
            try {
                // Inside the runnable the flag must be set to Boolean.TRUE
                Object flag = disabledField.get(null);
                assertEquals("Expansion flag must be TRUE inside withoutExpansion",
                        Boolean.TRUE, flag);
            } catch (Exception e) {
                // Wrap any reflection exception so the lambda can compile
                throw new RuntimeException(e);
            }
        });

        // After the call the flag must be cleared again (null)
        assertNull("Expansion flag should be cleared after withoutExpansion", disabledField.get(null));
    }
}
