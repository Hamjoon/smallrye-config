package io.smallrye.config;

import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigProvider;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappingContext_getStringBuilder_6_STest {

    /**
     * A minimal {@link ConfigMapping} implementation that satisfies the
     * expectations of {@link ConfigMappingContext}.  The only method that
     * {@code ConfigMappingContext} accesses during construction is {@code getNames()},
     * which must return a non‑null (possibly empty) map.
     */
    private static final ConfigMapping DUMMY_MAPPING = new ConfigMapping() {
        @Override
        public Class<?> getMappingClass() {
            // The actual class is irrelevant for this test.
            return Object.class;
        }

        @Override
        public String getPrefix() {
            // No prefix is needed.
            return "";
        }

        @Override
        public Map<String, ConfigMapping> getNames() {
            // Return an empty map to avoid a NullPointerException.
            return Collections.emptyMap();
        }

        // The remaining methods are default methods in the interface (as of
        // SmallRye Config 3.x) or are not used by ConfigMappingContext, so we
        // can leave them unimplemented. If the interface adds new abstract
        // methods in the future, they can be added here with similar stub
        // implementations.
    };

    @Test
    public void testGetStringBuilder() {
        // Use a real Config instance obtained from the MicroProfile Config
        // provider.  This avoids having to implement the large Config API
        // ourselves and is safe for a unit‑test that only exercises the
        // StringBuilder handling.
        Config config = ConfigProvider.getConfig();

        // Construct the context with the dummy mapping, a real config and no parent.
        ConfigMappingContext context = new ConfigMappingContext(DUMMY_MAPPING, config, null);

        // First call must return a non‑null, empty StringBuilder.
        StringBuilder sb1 = context.getStringBuilder();
        assertNotNull("StringBuilder should not be null", sb1);
        assertEquals("StringBuilder should be empty on first use", 0, sb1.length());

        // Subsequent calls must return the *same* instance (the context re‑uses it).
        StringBuilder sb2 = context.getStringBuilder();
        assertSame("Subsequent calls must return the same StringBuilder instance", sb1, sb2);

        // Mutating the builder should be visible on the next call.
        sb1.append("test");
        StringBuilder sb3 = context.getStringBuilder();
        assertSame("The builder instance must stay the same after mutation", sb1, sb3);
        assertEquals("Content appended to the builder must be retained", "test", sb3.toString());
    }
}
