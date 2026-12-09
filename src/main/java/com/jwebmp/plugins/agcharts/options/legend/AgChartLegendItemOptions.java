package com.jwebmp.plugins.agcharts.options.legend;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.jwebmp.core.htmlbuilder.javascript.JavaScriptPart;

/**
 * Legend item configuration (marker + label + optional line sample).
 *
 * <p>Since AG Charts 14 the spacing between legend items is a single <code>padding</code> option
 * (a number or per-side object); the former <code>paddingX</code>/<code>paddingY</code> options no
 * longer exist. {@link #setPaddingX(Integer)} and {@link #setPaddingY(Integer)} are retained for source
 * compatibility and are folded into the emitted <code>padding</code> object (left/right and top/bottom).
 *
 * @param <J> the self-referencing generic type
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AgChartLegendItemOptions<J extends AgChartLegendItemOptions<J>> extends JavaScriptPart<J> {
    private Integer maxWidth;
    @JsonIgnore
    private Integer paddingX;

    @JsonIgnore
    private Integer paddingY;

    private Object padding;
    private Boolean showSeriesStroke;

    private AgChartLegendItemMarkerOptions<?> marker;
    private AgChartLegendItemLabelOptions<?> label;
    private AgChartLegendItemLineOptions<?> line;

    public Integer getMaxWidth() {
        return maxWidth;
    }

    public @org.jspecify.annotations.NonNull J setMaxWidth(Integer maxWidth) {
        this.maxWidth = maxWidth;
        return (J) this;
    }

    /**
     * Returns the legacy horizontal item spacing.
     *
     * @return the value last given to {@link #setPaddingX(Integer)}, or null
     * @deprecated removed upstream in AG Charts 14; use {@link #setPadding(Integer)}
     */
    @Deprecated
    public Integer getPaddingX() {
        return paddingX;
    }

    /**
     * Sets the horizontal spacing between legend items by writing the left and right sides of the
     * emitted <code>padding</code> object (AG Charts 14 replaced paddingX with <code>padding</code>).
     *
     * @param paddingX the horizontal spacing in pixels
     * @return this object
     * @deprecated use {@link #setPadding(AgPadding)}
     */
    @Deprecated
    public @org.jspecify.annotations.NonNull J setPaddingX(Integer paddingX) {
        this.paddingX = paddingX;
        paddingBox().setLeft(paddingX).setRight(paddingX);
        return (J) this;
    }

    /**
     * Returns the legacy vertical item spacing.
     *
     * @return the value last given to {@link #setPaddingY(Integer)}, or null
     * @deprecated removed upstream in AG Charts 14; use {@link #setPadding(Integer)}
     */
    @Deprecated
    public Integer getPaddingY() {
        return paddingY;
    }

    /**
     * Sets the vertical spacing between legend items by writing the top and bottom sides of the
     * emitted <code>padding</code> object (AG Charts 14 replaced paddingY with <code>padding</code>).
     *
     * @param paddingY the vertical spacing in pixels
     * @return this object
     * @deprecated use {@link #setPadding(AgPadding)}
     */
    @Deprecated
    public @org.jspecify.annotations.NonNull J setPaddingY(Integer paddingY) {
        this.paddingY = paddingY;
        paddingBox().setTop(paddingY).setBottom(paddingY);
        return (J) this;
    }

    /**
     * Returns the spacing between legend items.
     *
     * @return an Integer (uniform) or {@link AgPadding} (per side), or null when unset
     */
    public Object getPadding() {
        return padding;
    }

    /**
     * Sets a uniform spacing in pixels between legend items (AG Charts 14 <code>legend.item.padding</code>).
     *
     * @param padding the uniform spacing in pixels
     * @return this object
     */
    public @org.jspecify.annotations.NonNull J setPadding(Integer padding) {
        this.padding = padding;
        return (J) this;
    }

    /**
     * Sets the per-side spacing between legend items (AG Charts 14 <code>legend.item.padding</code>).
     *
     * @param padding the per-side spacing
     * @return this object
     */
    public @org.jspecify.annotations.NonNull J setPadding(AgPadding<?> padding) {
        this.padding = padding;
        return (J) this;
    }

    private AgPadding<?> paddingBox() {
        if (!(padding instanceof AgPadding<?>)) {
            padding = new AgPadding<>();
        }
        return (AgPadding<?>) padding;
    }

    public Boolean getShowSeriesStroke() {
        return showSeriesStroke;
    }

    public @org.jspecify.annotations.NonNull J setShowSeriesStroke(Boolean showSeriesStroke) {
        this.showSeriesStroke = showSeriesStroke;
        return (J) this;
    }

    public AgChartLegendItemMarkerOptions<?> getMarker() {
        return marker;
    }

    public @org.jspecify.annotations.NonNull J setMarker(AgChartLegendItemMarkerOptions<?> marker) {
        this.marker = marker;
        return (J) this;
    }

    public AgChartLegendItemLabelOptions<?> getLabel() {
        return label;
    }

    public @org.jspecify.annotations.NonNull J setLabel(AgChartLegendItemLabelOptions<?> label) {
        this.label = label;
        return (J) this;
    }

    public AgChartLegendItemLineOptions<?> getLine() {
        return line;
    }

    public @org.jspecify.annotations.NonNull J setLine(AgChartLegendItemLineOptions<?> line) {
        this.line = line;
        return (J) this;
    }
}
