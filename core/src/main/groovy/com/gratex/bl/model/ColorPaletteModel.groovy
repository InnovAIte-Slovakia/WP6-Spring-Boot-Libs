package com.gratex.bl.model


import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
/**
 * Named color palette used by GkoEnumEntity-based code tables to define the visual styling of each row.
 * A palette contains a set of named color slots (keys); individual enum entries reference a palette
 * and select one key from it. Centralized palettes allow UI-wide color changes from a single place.
 *
 * Nice-to-have fields (darkColor, textColor, borderColor, backgroundColor, icon, opacity) are included
 * for future UI capabilities such as dark mode, badge styling, and icon mapping.
 */
class ColorPaletteModel extends EntityModel {

    @Autowired
    EnumEntity enumEntity

    @Override
    def init() {
        from(enumEntity.model,
                object([
                    colorId          : string().required()
                            .name('Color Id')
                            .description('Color logical id which is referenced in code tables'),
                    colorPalette          : string()
                            .name('Color Palette')
                            .description('Palette reference used in code tables. Colors can be organized optionally to groups named palettes.'),
                    color          : string().required().resolve(true)
                            .name('Color')
                            .description('Primary foreground color in hex format (e.g. #D32F2F) or a CSS custom property reference (e.g. var(--gko-priority-critical)).'),

                    // Nice to have: dark mode support
                    darkColor      : string()
                            .name('Dark Color')
                            .description('Variant of the primary color optimized for dark mode. When the UI operates in dark mode this value overrides color.'),

                    // Nice to have: text contrast
                    textColor      : string()
                            .name('Text Color')
                            .description('Foreground text color to use on top of the primary color background, pre-calculated for sufficient contrast ratio (WCAG AA).'),

                    // Nice to have: border/badge styling
                    borderColor    : string()
                            .name('Border Color')
                            .description('Border or outline color for badge and chip components that render with this palette slot.'),

                    // Nice to have: subtle background tint
                    backgroundColor: string()
                            .name('Background Color')
                            .description('Subtle background tint color distinct from the primary foreground color, used for row highlights or card backgrounds.'),

                    // Nice to have: icon mapping
                    icon           : string()
                            .name('Icon')
                            .description('Optional icon key associated with this color slot (e.g. warning, check, error). Maps to the icon set used by the UI framework.'),

                    // Nice to have: opacity for disabled/subtle states
                    opacity        : decimal().minimum(0).maximum(1)
                            .name('Opacity')
                            .description('Opacity multiplier (0.0–1.0) applied to the color. Useful for disabled or de-emphasized states without needing a separate color value.'),

                ]).name('Color Palette').description('Named set of color slots used to visually distinguish rows in GkoEnumEntity-based code tables. Each enum entry references a palette and selects one key from it.')
        ).json(false)
                .createIndex(index(['colorId', 'colorPalette']).name('colorPalette').cache(true).unique(true))
                .initRule('generateId', ctx -> {
            ctx.entity.code = ctx.repository.getNextSequence("CLP-%06d")
        })
    }
}
