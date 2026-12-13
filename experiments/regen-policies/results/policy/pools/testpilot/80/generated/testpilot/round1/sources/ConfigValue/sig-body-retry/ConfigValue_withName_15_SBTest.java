package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigValue_withName_15_SBTest {

    @Test
    public void testWithName() {
        // Build an original ConfigValue with a full set of properties
        ConfigValue original = ConfigValue.builder()
                .withName("original.name")
                .withValue("someValue")
                .withRawValue("rawValue")
                // the builder in this version uses `withSource` for the source name
                .withSource("mySource")
                .withSourceOrdinal(200)
                .withProfile("dev")
                .build();

        // Change only the name
        ConfigValue renamed = original.withName("new.name");

        // The returned instance must be a different object
        assertNotSame("withName should return a new ConfigValue instance", original, renamed);

        // The name must be the one supplied to withName
        assertEquals("new.name", renamed.getName());

        // All other properties must stay unchanged
        assertEquals(original.getValue(), renamed.getValue());
        assertEquals(original.getRawValue(), renamed.getRawValue());
        assertEquals(original.getSourceName(), renamed.getSourceName());
        assertEquals(original.getSourceOrdinal(), renamed.getSourceOrdinal());
        assertEquals(original.getProfile(), renamed.getProfile());

        // Additionally, verify that the builder used by withName copies the original correctly
        // (the builder is internal, but we can infer correctness from the equality of fields)
        assertThat(renamed, allOf(
                hasProperty("value", equalTo("someValue")),
                hasProperty("rawValue", equalTo("rawValue")),
                hasProperty("sourceName", equalTo("mySource")),
                hasProperty("sourceOrdinal", equalTo(200)),
                hasProperty("profile", equalTo("dev"))
        ));
    }
}
