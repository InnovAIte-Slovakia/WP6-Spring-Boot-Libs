// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.model

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.interfaces.persistence.EnumFullCacheRepository
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/**
 * Base entity for enums. adds localized label name to identifier
 */
@Component
@CompileStatic
class ColorEnumEntity extends EntityModel {

    @Autowired
    EnumEntity enumEntity

    @Autowired(required = false)
    @Qualifier("colorPaletteRepository")
    EnumFullCacheRepository colorPaletteRepository

    @Override
    def init() {
        DslObject result = from ( enumEntity.model, object([
                colorId          : string()/*.required() - problems by migration, if it must be required then migration must add special handling for tables with this field*/
                        .name('Color Id')
                        .description('Color logical id which is referenced in code tables'),
                colorPalette          : string()
                        .name('Color Palette')
                        .description('Palette reference used in code tables. Colors can be organized optionally to groups named palettes.')
        ])).readRule( 'lookupColorCode', ctx->{
            if ( colorPaletteRepository == null || ctx.entityMap.colorCode || ctx.entityMap.colorId == null)
                return

            List found = colorPaletteRepository.findCache().lookup('colorPalette', [ colorId: ctx.entityMap.colorId, colorPalette: ctx.entityMap.colorPalette ])
            if ( !found)
                return

            ctx.entityMap.colorCode = found.first().code
        })

        //case when colors are not used on the project
        if ( colorPaletteRepository )
            result.properties( [
                    colorCode : string().ref(colorPaletteRepository).resolve().persistent(false)
            ])
        return result
    }
}