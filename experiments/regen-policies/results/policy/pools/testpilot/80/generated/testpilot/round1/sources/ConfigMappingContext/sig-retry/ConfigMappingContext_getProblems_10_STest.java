package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.source.MapBasedConfigSource;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.spi.ConfigProviderResolver;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappingContext_getProblems_10_STest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        int value(); // expects an integer
    }

    @Test
    public void testGetProblems() {
        // 1. Create a config source that contains an invalid value for the mapping
        Map<String, String> map = new HashMap<>();
        map.put("my.value", "not-an-int"); // this cannot be converted to int

        // 2. Build a SmallRye Config instance with the above source
        Config config = ConfigProviderResolver.instance()
                .getBuilder()
                .withSources(new MapBasedConfigSource(map, "test-source", 100))
                .build();

        // 3. Obtain the mapping context for the interface that will trigger a validation problem
        ConfigMappingContext context = ConfigMappingContext.getConfigMappingContext(config, MyConfig.class);

        // 4. Retrieve the problems collected during mapping/validation
        List<ConfigValidationException.Problem> problems = context.getProblems();

        // 5. Verify that at least one problem is present and that it refers to the offending property
        assertThat("Problems list should not be empty", problems, is(not(empty())));
        assertThat("There should be exactly one problem", problems, hasSize(1));

        ConfigValidationException.Problem problem = problems.get(0);
        // The problem message is built by ConfigMessages; we check that it mentions the property name
        String message = problem.getMessage();
        assertThat(message, containsString("my.value"));
        // The problem should be of type CONVERSION (cannot convert "not-an-int" to int)
        assertThat(problem.getType(), is(ConfigValidationException.Problem.Type.CONVERSION));
    }
}
