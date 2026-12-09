package com.jwebmp.plugins.agcharts;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.services.IPageConfigurator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AgChartsPageConfiguratorTest {

    @AfterEach
    void restoreEnabled() {
        AgChartsPageConfigurator.setEnabled(true);
    }

    private static Map<String, String> npmDependencies() {
        Map<String, String> deps = new LinkedHashMap<>();
        TsDependency[] direct = AgChartsPageConfigurator.class.getAnnotationsByType(TsDependency.class);
        for (TsDependency d : direct) {
            deps.put(d.value(), d.version());
        }
        return deps;
    }

    @Test
    void contributesCommunityNpmPackagesAtTheTargetedMajor() {
        Map<String, String> deps = npmDependencies();
        assertEquals("^14.3.0", deps.get("ag-charts-community"));
        assertEquals("^14.3.0", deps.get("ag-charts-angular"));
        assertEquals("^14.3.0", deps.get("ag-charts-locale"));
    }

    @Test
    void doesNotPullInTheCommercialEnterprisePackage() {
        // ag-charts-enterprise is contributed only by the agcharts-enterprise module, so the community-only
        // plugin must never add the proprietary package to an application's package.json.
        assertFalse(npmDependencies().containsKey("ag-charts-enterprise"), npmDependencies().toString());
        assertEquals(3, npmDependencies().size());
    }

    @Test
    void isRegisteredAsAServiceAndToggles() {
        String registration;
        try (var in = AgChartsPageConfigurator.class.getResourceAsStream(
                "/META-INF/services/" + IPageConfigurator.class.getName())) {
            assertNotNull(in, "service registration file missing");
            registration = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        } catch (java.io.IOException e) {
            throw new AssertionError(e);
        }
        assertTrue(registration.contains(AgChartsPageConfigurator.class.getName()), registration);

        AgChartsPageConfigurator configurator = new AgChartsPageConfigurator();
        assertTrue(configurator.enabled());
        AgChartsPageConfigurator.setEnabled(false);
        assertFalse(configurator.enabled());
        assertFalse(AgChartsPageConfigurator.isEnabled());
    }

    @Test
    void configureReturnsTheSamePageWithoutMutatingIt() {
        Page<?> page = new Page<>();
        int before = page.getHead().getChildren().size();
        assertSame(page, new AgChartsPageConfigurator().configure(page));
        assertEquals(before, page.getHead().getChildren().size());
    }

    @Test
    void pluginMetadataMatchesDeclaredUpstreamVersion() {
        var info = AgChartsPageConfigurator.class.getAnnotation(com.jwebmp.core.plugins.PluginInformation.class);
        assertNotNull(info);
        assertEquals("14.3.0", info.pluginVersion());
        assertTrue(Arrays.stream(AgChartsPageConfigurator.class.getAnnotationsByType(TsDependency.class))
                .allMatch(d -> d.version().startsWith("^14.")));
    }
}
