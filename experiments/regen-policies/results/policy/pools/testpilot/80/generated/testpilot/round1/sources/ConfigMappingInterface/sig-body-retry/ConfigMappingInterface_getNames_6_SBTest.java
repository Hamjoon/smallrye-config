package io.smallrye.config;

import java.util.Map;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getNames_6_SBTest {

    /**
     * A plain class without any {@code @ConfigMapping} annotation.
     * It is used only to exercise {@link ConfigMappingInterface#getNames(Class)}.
     */
    private static final class PlainClass {
        // No fields or methods – just a marker type.
    }

    @Test
    public void testGetNames() {
        // Call the static helper directly – the default instance method cannot be used
        // because {@code ConfigMappingInterface} is a final class with a non‑public constructor.
        Map<String, Map<String, Set<String>>> names = ConfigMappingInterface.getNames(PlainClass.class);

        // The result must never be null.
        assertNotNull("The returned map must not be null", names);
        // For a class without any @ConfigMapping metadata the map should be empty.
        assertTrue("The returned map should be empty for a plain implementation", names.isEmpty());
    }
}
