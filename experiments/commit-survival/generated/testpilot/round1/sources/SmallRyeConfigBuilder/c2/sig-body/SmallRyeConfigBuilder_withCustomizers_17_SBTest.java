package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilderCustomizer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.util.List;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigBuilder#withCustomizers(SmallRyeConfigBuilderCustomizer...)}.
 */
public class SmallRyeConfigBuilder_withCustomizers_17_SBTest {

    @Test
    public void testWithCustomizers() throws Exception {
        // Create a builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Create two mock customizers
        SmallRyeConfigBuilderCustomizer customizer1 = Mockito.mock(SmallRyeConfigBuilderCustomizer.class);
        SmallRyeConfigBuilderCustomizer customizer2 = Mockito.mock(SmallRyeConfigBuilderCustomizer.class);

        // Apply the customizers via the method under test
        builder.withCustomizers(customizer1, customizer2);

        // Use reflection to obtain the private 'customizers' collection inside the builder
        Field customizersField = SmallRyeConfigBuilder.class.getDeclaredField("customizers");
        customizersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SmallRyeConfigBuilderCustomizer> customizers = (List<SmallRyeConfigBuilderCustomizer>) customizersField.get(builder);

        // Verify that both customizers are present and in the order they were added
        assertThat(customizers, Matchers.contains(customizer1, customizer2));

        // Additionally verify that the builder returns itself (fluent API)
        SmallRyeConfigBuilder returned = builder.withCustomizers(customizer1);
        assertSame("withCustomizers should return the same builder instance", builder, returned);
    }
}
