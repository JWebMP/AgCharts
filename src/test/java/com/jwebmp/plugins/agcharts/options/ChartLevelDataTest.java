package com.jwebmp.plugins.agcharts.options;

import com.jwebmp.plugins.agcharts.AgChartsPageConfigurator;
import com.jwebmp.plugins.agcharts.options.data.AgChartDataOptions;
import com.jwebmp.core.base.angular.client.annotations.boot.NgBootConstructorBody;
import com.jwebmp.core.base.angular.client.annotations.boot.NgBootImportReference;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Regression guards found by the browser specs: AG Charts ignores a chart-level {@code data} that is not an array, and
 * {@code AgCharts.create} throws until modules are registered.
 */
class ChartLevelDataTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Test
    void chartLevelDataSerialisesAsTheArrayAgChartsExpects() {
        AgChartOptions<?> options = new AgChartOptions<>()
                .setData(new AgChartDataOptions<>().setValue(List.of(Map.of("month", "Jan", "revenue", 10), Map.of("month", "Feb", "revenue", 25))));

        JsonNode data = MAPPER.readTree(options.toJson()).path("data");
        assertTrue(data.isArray(), "data must be the array itself, not {\"value\": [...]}: " + data);
        assertEquals(2, data.size());
        assertEquals(25, data.get(1).path("revenue").asInt());
    }

    @Test
    void chartLevelDataWithoutValuesIsOmitted() {
        assertFalse(MAPPER.readTree(new AgChartOptions<>().toJson()).has("data"));
        assertFalse(MAPPER.readTree(new AgChartOptions<>().setData(new AgChartDataOptions<>()).toJson()).has("data"));
    }

    @Test
    void pageConfiguratorRegistersTheCommunityModulesAtBoot() {
        var imports = AgChartsPageConfigurator.class.getAnnotationsByType(NgBootImportReference.class);
        assertTrue(java.util.Arrays.stream(imports).anyMatch(i -> i.value().equals("AllCommunityModule as AgChartsAllCommunityModule") && i.reference().equals("ag-charts-community")));
        assertTrue(java.util.Arrays.stream(imports).anyMatch(i -> i.value().equals("ModuleRegistry as AgChartsModuleRegistry") && i.reference().equals("ag-charts-community")));
        var boot = AgChartsPageConfigurator.class.getAnnotationsByType(NgBootConstructorBody.class);
        assertEquals(1, boot.length);
        assertEquals("AgChartsModuleRegistry.registerModules([AgChartsAllCommunityModule]);", boot[0].value());
    }
}
