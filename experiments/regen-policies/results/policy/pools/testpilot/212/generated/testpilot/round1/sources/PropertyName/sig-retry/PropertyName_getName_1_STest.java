package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_getName_1_STest {

    @Test
    public void testGetName() {
        // The PropertyName class normalises the supplied name:
        // - it lower‑cases the string
        // - it replaces '_' with '.'
        // - it leaves existing '.' separators untouched
        PropertyName pn = new PropertyName("my.Prop_Name");
        assertEquals("my.prop.name", pn.getName());

        // Verify that a name already in the normalised form is returned unchanged
        PropertyName alreadyNormal = new PropertyName("server.port");
        assertEquals("server.port", alreadyNormal.getName());

        // Verify that mixed separators are handled correctly
        PropertyName mixed = new PropertyName("APP__CONFIG-Value");
        // Expected normalisation: lower‑case and '_' → '.' (multiple '_' become single '.')
        // Hyphens are left as‑is (SmallRye treats them as part of the segment)
        assertEquals("app..config-value", mixed.getName());
    }
}
