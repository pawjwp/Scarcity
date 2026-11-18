package net.pawjwp.scarcity.compat.adastra;

import earth.terrarium.adastra.api.systems.OxygenApi;
import earth.terrarium.adastra.common.tags.ModFluidTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import net.pawjwp.scarcity.config.ScarcityConfig;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.data.loadable.record.SingletonLoader;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.modifiers.modules.ModifierModule;
import slimeknights.tconstruct.library.module.HookProvider;
import slimeknights.tconstruct.library.module.ModuleHook;
import slimeknights.tconstruct.library.tools.capability.fluid.ToolTankHelper;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.List;

// Consumes oxygen from the tank of a chestplate with life support, based on Ad Astra's code
public enum LifeSupportModule implements ModifierModule, InventoryTickModifierHook {
    INSTANCE;

    private static final List<ModuleHook<?>> DEFAULT_HOOKS = HookProvider.<LifeSupportModule>defaultHooks(ModifierHooks.INVENTORY_TICK);
    public static final RecordLoadable<LifeSupportModule> LOADER = new SingletonLoader<>(INSTANCE);

    @Override
    public RecordLoadable<LifeSupportModule> getLoader() {
        return LOADER;
    }

    @Override
    public List<ModuleHook<?>> getDefaultHooks() {
        return DEFAULT_HOOKS;
    }

    // Based on Ad Astra's SpaceSuitItem
    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity holder, int itemSlot, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if (world.isClientSide()) return;
        if (!isCorrectSlot || tool.isBroken() || !ScarcityConfig.enableSpaceSuitModifiers) return;
        if (holder instanceof Player player && (player.isCreative() || player.isSpectator())) return;
        holder.setTicksFrozen(0);
        // Every 12 ticks = 10 minutes per 1,000 mB (1 bucket) oxygen
        if (holder.tickCount % ScarcityConfig.lifeSupportOxygenInterval == 0 && hasOxygen(tool)) {
            if (!OxygenApi.API.hasOxygen(holder)) {
                consumeOxygen(tool, 1);
            }
            // Allow the entity to breathe in water
            if (holder.isEyeInFluid(FluidTags.WATER)) {
                consumeOxygen(tool, 1);
                holder.setAirSupply(Math.min(holder.getMaxAirSupply(), holder.getAirSupply() + 4 * 10));
            }
        }
    }

    public static void consumeOxygen(IToolStackView tool, int amount) {
        FluidStack fluid = ToolTankHelper.TANK_HELPER.getFluid(tool);
        if (!fluid.isEmpty()) {
            fluid.shrink(amount);
            ToolTankHelper.TANK_HELPER.setFluid(tool, fluid);
        }
    }

    public static int getOxygenAmount(IToolStackView tool) {
        FluidStack fluid = ToolTankHelper.TANK_HELPER.getFluid(tool);
        // Only return the oxygen amount, other fluids return 0
        return fluid.getFluid().is(ModFluidTags.OXYGEN) ? fluid.getAmount() : 0;
    }

    public static boolean hasOxygen(IToolStackView tool) {
        return getOxygenAmount(tool) > 1;
    }
}
