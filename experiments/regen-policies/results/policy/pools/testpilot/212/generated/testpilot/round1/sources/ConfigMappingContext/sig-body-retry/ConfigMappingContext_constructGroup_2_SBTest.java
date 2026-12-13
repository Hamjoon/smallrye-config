package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link ConfigMappingContext#constructGroup(Class)}.
 */
public class ConfigMappingContext_constructGroup_2_SBTest {

    // a simple mapping interface used only for the test
    @ConfigMapping(prefix = "test")
    public interface MyConfigMapping {
        String value();
    }

    @Test
    public void testConstructGroup() throws Exception {
        // -------------------------------------------------
        // Arrange
        // -------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        ConfigMapping.NamingStrategy namingStrategy = ConfigMapping.NamingStrategy.KEBAB_CASE;
        boolean beanStyleGetters = true;

        // obtain the package‑private constructor via reflection
        Constructor<ConfigMappingContext> ctor = ConfigMappingContext.class
                .getDeclaredConstructor(SmallRyeConfig.class, SmallRyeConfigBuilder.MappingBuilder.class);
        ctor.setAccessible(true);
        // the MappingBuilder argument is not used by constructGroup, so we can safely pass null
        ConfigMappingContext realContext = ctor.newInstance(config, null);
        ConfigMappingContext context = Mockito.spy(realContext);

        // the object that the loader should return
        MyConfigMapping expectedMapping = Mockito.mock(MyConfigMapping.class);

        // mock the static loader method
        try (MockedStatic<ConfigMappingLoader> mockedLoader = Mockito.mockStatic(ConfigMappingLoader.class)) {
            mockedLoader.when(() -> ConfigMappingLoader.configMappingObject(MyConfigMapping.class, context))
                        .thenReturn(expectedMapping);

            // -------------------------------------------------
            // Act
            // -------------------------------------------------
            MyConfigMapping actual = context.constructGroup(MyConfigMapping.class);

            // -------------------------------------------------
            // Assert
            // -------------------------------------------------
            assertSame("constructGroup must return the object supplied by ConfigMappingLoader",
                       expectedMapping, actual);

            // verify that the context applied the naming strategy and bean‑style flag
            Mockito.verify(context).applyNamingStrategy(namingStrategy);
            Mockito.verify(context).applyBeanStyleGetters(beanStyleGetters);
        }
    }
}
