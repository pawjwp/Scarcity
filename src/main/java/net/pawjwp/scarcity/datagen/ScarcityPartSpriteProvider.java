package net.pawjwp.scarcity.datagen;

import net.pawjwp.scarcity.Scarcity;
import slimeknights.tconstruct.library.client.data.material.AbstractPartSpriteProvider;
import slimeknights.tconstruct.tools.stats.HeadMaterialStats;
import slimeknights.tconstruct.tools.stats.PlatingMaterialStats;
import slimeknights.tconstruct.tools.stats.RepairStats;

import static slimeknights.tconstruct.tools.data.sprite.TinkerPartSpriteProvider.ARMOR_PLATING;
import static slimeknights.tconstruct.tools.data.sprite.TinkerPartSpriteProvider.SLIMESUIT_OVERLAY;

// Scarcity textures recolored by the item's material's palette
public class ScarcityPartSpriteProvider extends AbstractPartSpriteProvider {
    public ScarcityPartSpriteProvider() {
        super(Scarcity.MOD_ID);
    }

    @Override
    public String getName() {
        return "Scarcity Part Textures";
    }

    @Override
    protected void addAllSpites() { // this typo has apparently been in Tinkers' for years
        // Worn armor layers
        addTexture("tinker_armor/life_support_armor", ARMOR_PLATING, SLIMESUIT_OVERLAY).disallowAnimated();
        addTexture("tinker_armor/heat_shielding_armor", ARMOR_PLATING, SLIMESUIT_OVERLAY).disallowAnimated();
        addTexture("tinker_armor/heat_shielding_leggings", ARMOR_PLATING, RepairStats.SHELL.getId()).disallowAnimated();
        addTexture("tinker_armor/heat_shielding_glow_armor", ARMOR_PLATING, SLIMESUIT_OVERLAY).disallowAnimated();
        addTexture("tinker_armor/heat_shielding_glow_leggings", ARMOR_PLATING, RepairStats.SHELL.getId()).disallowAnimated();
        // The life support tank model
        addTexture("item/worn/life_support/chestplate", ARMOR_PLATING, SLIMESUIT_OVERLAY).disallowAnimated();

        // Item overlays
        addSprite("armor/modifiers/chestplate/life_support", PlatingMaterialStats.CHESTPLATE.getId()).disallowAnimated();
        addSprite("armor/modifiers/chestplate/heat_shielding", PlatingMaterialStats.CHESTPLATE.getId()).disallowAnimated();
        addSprite("armor/modifiers/leggings/heat_shielding", PlatingMaterialStats.LEGGINGS.getId(), RepairStats.SHELL.getId()).disallowAnimated();
        addSprite("armor/modifiers/boots/heat_shielding", PlatingMaterialStats.BOOTS.getId(), RepairStats.LACES.getId()).disallowAnimated();
        // Slime armor overlay overrides
        addSprite("armor/modifiers/slime/chestplate/life_support", RepairStats.RIBCAGE.getId()).disallowAnimated();
        addSprite("armor/modifiers/slime/chestplate/heat_shielding", RepairStats.RIBCAGE.getId()).disallowAnimated();

        // Tools
        buildTool("crook").addBreakableHead("head").addHandle("handle").addHandle("binding");
        buildTool("crushing_hammer").addBreakableHead("head").addHandle("handle").addBinding("binding");
        addSprite("crushing_hammer/modifiers/scarcity_heavy_hammering", HeadMaterialStats.ID);
    }
}
