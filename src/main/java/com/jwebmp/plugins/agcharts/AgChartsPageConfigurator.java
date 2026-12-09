package com.jwebmp.plugins.agcharts;

import com.jwebmp.core.base.angular.client.annotations.boot.NgBootConstructorBody;
import com.jwebmp.core.base.angular.client.annotations.boot.NgBootImportReference;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.plugins.PluginInformation;
import com.jwebmp.core.plugins.PluginStatus;
import com.jwebmp.core.services.IPage;
import com.jwebmp.core.services.IPageConfigurator;
import jakarta.validation.constraints.NotNull;

/**
 * AG Charts community configurator.
 *
 * <p>Contributes only the MIT-licensed community npm packages (<code>ag-charts-community</code>,
 * <code>ag-charts-angular</code>, <code>ag-charts-locale</code>). The commercial
 * <code>ag-charts-enterprise</code> package is contributed solely by the separate
 * <code>agcharts-enterprise</code> module, so applications that only use this module never install it.</p>
 *
 * <p>Since AG Charts 13 the library has no built-in features: <code>AgCharts.create</code> (which <code>ag-charts-angular</code>
 * calls for every <code>&lt;ag-charts&gt;</code>) throws "No modules have been registered" until modules are registered. The boot
 * statement below registers <code>AllCommunityModule</code> once at application start, so every chart type of this module works.</p>
 */
@PluginInformation(
        pluginName = "AG Charts",
        pluginUniqueName = "ag-charts",
        pluginDescription = "AG Charts is a powerful charting and data visualization library with Angular support.",
        pluginVersion = "14.3.0",
        pluginCategories = "charts, graphing, data-viz, web ui",
        pluginSubtitle = "Charting for the modern web",
        pluginSourceUrl = "https://www.ag-grid.com/charts/",
        pluginWikiUrl = "https://github.com/JWebMP/JWebMP-AgGrid/wiki",
        pluginGitUrl = "https://github.com/JWebMP/JWebMP",
        pluginIconUrl = "",
        pluginIconImageUrl = "",
        pluginOriginalHomepage = "https://www.ag-grid.com/charts/",
        pluginDownloadUrl = "https://mvnrepository.com/artifact/com.jwebmp.plugins/agcharts",
        pluginGroupId = "com.jwebmp.plugins",
        pluginArtifactId = "agcharts",
        pluginModuleName = "com.jwebmp.plugins.agcharts",
        pluginLastUpdatedDate = "2026-12-09",
        pluginStatus = PluginStatus.Released)
// aliased: AG Grid registers its own AllCommunityModule/ModuleRegistry from ag-grid-community in the same boot file
@NgBootImportReference(value = "AllCommunityModule as AgChartsAllCommunityModule", reference = "ag-charts-community")
@NgBootImportReference(value = "ModuleRegistry as AgChartsModuleRegistry", reference = "ag-charts-community")
@NgBootConstructorBody("AgChartsModuleRegistry.registerModules([AgChartsAllCommunityModule]);")
@TsDependency(value = "ag-charts-community", version = "^14.3.0")
@TsDependency(value = "ag-charts-angular", version = "^14.3.0")
@TsDependency(value = "ag-charts-locale", version = "^14.3.0")
public class AgChartsPageConfigurator
        implements IPageConfigurator<AgChartsPageConfigurator>,
                com.jwebmp.core.base.angular.client.services.TypescriptIndexPageConfigurator<AgChartsPageConfigurator> {
    private static boolean enabled = true;

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean mustEnable) {
        enabled = mustEnable;
    }

    @NotNull
    @Override
    public IPage<?> configure(IPage<?> page) {
        // Angular handles resource loading via dependencies
        return page;
    }

    @Override
    public boolean enabled() {
        return enabled;
    }
}
