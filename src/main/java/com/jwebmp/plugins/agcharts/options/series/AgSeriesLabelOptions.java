package com.jwebmp.plugins.agcharts.options.series;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonRawValue;
import com.jwebmp.core.htmlbuilder.javascript.JavaScriptPart;
import com.jwebmp.plugins.agcharts.options.AgBorderOptions;
import com.jwebmp.plugins.agcharts.options.legend.AgPadding;

/**
 * Label options for series with itemStyler support.
 * @param <J> the self-referencing generic type
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AgSeriesLabelOptions<J extends AgSeriesLabelOptions<J>> extends JavaScriptPart<J> {
    /** Whether labels are rendered. */
    private Boolean enabled;

    private Integer fontSize;
    private String fontFamily;
    private String fontWeight;
    private String color;

    /** Placement for labels where supported (e.g., bar/column): e.g., "inside-center". */
    private String placement;

    /** Background fill for the label box: CSS color string or fill object (gradient/pattern/image). */
    private Object fill;

    private Double fillOpacity;

    /** Padding can be a number (uniform) or an object with per-side values. */
    private Object padding;

    /** Border options for the label box. */
    private AgBorderOptions<?> border;

    /** Corner radius for the label box in pixels. */
    private Integer cornerRadius;

    /** Per-item label styler: function(params){ return { color: ..., fontSize: ... }; } */
    @JsonRawValue
    private String itemStyler;

    /** Formatter function: function(params){ return string; } */
    @JsonRawValue
    private String formatter;

    public Boolean getEnabled() {
        return enabled;
    }

    public @org.jspecify.annotations.NonNull J setEnabled(Boolean enabled) {
        this.enabled = enabled;
        return (J) this;
    }

    public Integer getFontSize() {
        return fontSize;
    }

    public @org.jspecify.annotations.NonNull J setFontSize(Integer fontSize) {
        this.fontSize = fontSize;
        return (J) this;
    }

    public String getFontFamily() {
        return fontFamily;
    }

    public @org.jspecify.annotations.NonNull J setFontFamily(String fontFamily) {
        this.fontFamily = fontFamily;
        return (J) this;
    }

    public String getFontWeight() {
        return fontWeight;
    }

    public @org.jspecify.annotations.NonNull J setFontWeight(String fontWeight) {
        this.fontWeight = fontWeight;
        return (J) this;
    }

    public String getColor() {
        return color;
    }

    public @org.jspecify.annotations.NonNull J setColor(String color) {
        this.color = color;
        return (J) this;
    }

    public String getPlacement() {
        return placement;
    }

    /** Set label placement string (e.g., "inside-center"). */
    public @org.jspecify.annotations.NonNull J setPlacement(String placement) {
        this.placement = placement;
        return (J) this;
    }

    public Object getPadding() {
        return padding;
    }

    /** Set uniform padding (pixels) for all sides. */
    public @org.jspecify.annotations.NonNull J setPadding(Integer padding) {
        this.padding = padding;
        return (J) this;
    }

    /** Set per-side padding box. */
    public @org.jspecify.annotations.NonNull J setPadding(AgPadding<?> padding) {
        this.padding = padding;
        return (J) this;
    }

    public AgBorderOptions<?> getBorder() {
        return border;
    }

    public @org.jspecify.annotations.NonNull J setBorder(AgBorderOptions<?> border) {
        this.border = border;
        return (J) this;
    }

    public String getItemStyler() {
        return itemStyler;
    }

    public @org.jspecify.annotations.NonNull J setItemStyler(String itemStyler) {
        this.itemStyler = itemStyler;
        return (J) this;
    }

    public String getFormatter() {
        return formatter;
    }

    /** Set raw JS formatter function string. Will be serialized as-is (unquoted). */
    public @org.jspecify.annotations.NonNull J setFormatter(String formatter) {
        this.formatter = formatter;
        return (J) this;
    }

    // --- Fills & Borders additions ---
    public Object getFill() {
        return fill;
    }

    /** Set fill using a CSS color string. */
    public @org.jspecify.annotations.NonNull J setFill(String fill) {
        this.fill = (Object) fill;
        return (J) this;
    }

    /** Set fill using a fill object (gradient/pattern/image). */
    public @org.jspecify.annotations.NonNull J setFill(Object fill) {
        this.fill = fill;
        return (J) this;
    }

    public Double getFillOpacity() {
        return fillOpacity;
    }

    public @org.jspecify.annotations.NonNull J setFillOpacity(Double fillOpacity) {
        this.fillOpacity = fillOpacity;
        return (J) this;
    }

    public Integer getCornerRadius() {
        return cornerRadius;
    }

    public @org.jspecify.annotations.NonNull J setCornerRadius(Integer cornerRadius) {
        this.cornerRadius = cornerRadius;
        return (J) this;
    }
}
