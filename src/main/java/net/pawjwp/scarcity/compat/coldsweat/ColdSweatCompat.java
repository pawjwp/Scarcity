package net.pawjwp.scarcity.compat.coldsweat;

import com.momosoftworks.coldsweat.api.event.core.registry.LoadRegistriesEvent;
import com.momosoftworks.coldsweat.api.insulation.Insulation;
import com.momosoftworks.coldsweat.api.insulation.StaticInsulation;
import com.momosoftworks.coldsweat.data.ModRegistries;
import com.momosoftworks.coldsweat.data.codec.configuration.InsulatorData;
import com.momosoftworks.coldsweat.data.codec.requirement.EntityRequirement;
import com.momosoftworks.coldsweat.data.codec.requirement.ItemRequirement;
import com.momosoftworks.coldsweat.data.codec.requirement.NbtRequirement;
import com.momosoftworks.coldsweat.data.codec.util.AttributeModifierMap;
import com.momosoftworks.coldsweat.data.codec.util.IntegerBounds;
import com.momosoftworks.coldsweat.data.codec.util.NegatableList;
import com.momosoftworks.coldsweat.data.codec.util.ValueGetter;
import com.mojang.datafixers.util.Either;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.pawjwp.scarcity.compat.Mods;
import net.pawjwp.scarcity.compat.adastra.SpaceSuitModifiers;
import net.pawjwp.scarcity.compat.curios.InsulationItems;
import net.pawjwp.scarcity.compat.tinkers.TinkersCompat;
import net.pawjwp.scarcity.config.ScarcityConfig;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

// Apply Cold Sweat stats to items
public final class ColdSweatCompat {

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(ColdSweatCompat::registerInsulators);
    }

    // Run whenever Cold Sweat data is loaded
    private static void registerInsulators(LoadRegistriesEvent.Pre event) {
        if (Mods.CURIOS) {
            addInsulator(event, InsulationItems.STILLSUIT.get(), Insulation.Slot.CURIO, ScarcityConfig.stillsuitColdInsulation, ScarcityConfig.stillsuitHeatInsulation);
            addInsulator(event, InsulationItems.LEATHER_INSULATION.get(), Insulation.Slot.CURIO, ScarcityConfig.leatherInsulationCold, ScarcityConfig.leatherInsulationHeat);
            addInsulator(event, InsulationItems.WOOL_INSULATION.get(), Insulation.Slot.CURIO, ScarcityConfig.woolInsulationCold, ScarcityConfig.woolInsulationHeat);
        }

        addInsulator(event, InsulatingArmor.DESERT_CAP.get(), Insulation.Slot.ARMOR, ScarcityConfig.desertCapCold, ScarcityConfig.desertCapHeat);
        addInsulator(event, InsulatingArmor.DESERT_TUNIC.get(), Insulation.Slot.ARMOR, ScarcityConfig.desertTunicCold, ScarcityConfig.desertTunicHeat);
        addInsulator(event, InsulatingArmor.DESERT_PANTS.get(), Insulation.Slot.ARMOR, ScarcityConfig.desertPantsCold, ScarcityConfig.desertPantsHeat);
        addInsulator(event, InsulatingArmor.DESERT_SHOES.get(), Insulation.Slot.ARMOR, ScarcityConfig.desertShoesCold, ScarcityConfig.desertShoesHeat);
        addInsulator(event, InsulatingArmor.SNOW_HAT.get(), Insulation.Slot.ARMOR, ScarcityConfig.snowHatCold, ScarcityConfig.snowHatHeat);
        addInsulator(event, InsulatingArmor.SNOW_COAT.get(), Insulation.Slot.ARMOR, ScarcityConfig.snowCoatCold, ScarcityConfig.snowCoatHeat);
        addInsulator(event, InsulatingArmor.SNOW_PANTS.get(), Insulation.Slot.ARMOR, ScarcityConfig.snowPantsCold, ScarcityConfig.snowPantsHeat);
        addInsulator(event, InsulatingArmor.SNOW_BOOTS.get(), Insulation.Slot.ARMOR, ScarcityConfig.snowBootsCold, ScarcityConfig.snowBootsHeat);

        // Add insulation to Tinkers' armor with the Insulated modifier and part of the worn armor tag
        if (Mods.TINKERS && ScarcityConfig.enableInsulatedModifier) {
            addInsulator(event, tinkersArmor(TinkersCompat::isInsulated), Insulation.Slot.ARMOR, new NegatableList<>(), Optional.empty(),
                    ScarcityConfig.insulatedCold, ScarcityConfig.insulatedHeat);

            // Even more insulation with the thermal regulation modifier but requires it on all pieces of armor
            if (Mods.AD_ASTRA && ScarcityConfig.enableSpaceSuitModifiers) {
                addInsulator(event, tinkersArmor(SpaceSuitModifiers::hasThermalRegulation), Insulation.Slot.ARMOR,
                        new NegatableList<>(new EntityRequirement(SpaceSuitModifiers::hasFullSet)),
                        Optional.of(new InsulatorData.HintText(Optional.of("tooltip.hint.astra_space_suit"), Optional.empty())),
                        ScarcityConfig.thermalRegulationCold, ScarcityConfig.thermalRegulationHeat);
            }
        }
    }

    // Tinkers' armor that has the space suit modifiers
    private static ItemRequirement tinkersArmor(Predicate<ItemStack> check) {
        TagKey<Item> wornArmor = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("tconstruct", "modifiable/armor/worn"));
        return new ItemRequirement(new NegatableList<>(List.of(Either.left(wornArmor))), IntegerBounds.NONE, IntegerBounds.NONE,
                new NegatableList<>(), Optional.empty(), new NbtRequirement(), Optional.of(check));
    }

    private static void addInsulator(LoadRegistriesEvent.Pre event, Item item, Insulation.Slot slot, double cold, double heat) {
        addInsulator(event, new ItemRequirement(List.of(item), null), slot, new NegatableList<>(), Optional.empty(), cold, heat);
    }

    // Adds insulation to an equipped item, based on Cold Sweat's KubeJS addInsulator
    private static void addInsulator(LoadRegistriesEvent.Pre event, ItemRequirement item, Insulation.Slot slot,
                                     NegatableList<EntityRequirement> entity, Optional<InsulatorData.HintText> hint, double cold, double heat) {
        if (cold == 0 && heat == 0) {
            return;
        }
        // Hide insulation tooltip if they fail their item requirement (for Tinkers' armor without the modifier)
        ValueGetter<Boolean> hideIfUnmet = ValueGetter.of(sources -> !item.test((ItemStack) sources.get("item"), true));
        event.addRegistryEntry(ModRegistries.INSULATOR_DATA, new InsulatorData(
                new NegatableList<>(item), slot,
                List.of(new StaticInsulation(cold, heat)), entity, new AttributeModifierMap(),
                new HashMap<>(), ValueGetter.constant(true), hideIfUnmet, hint));
    }
}
