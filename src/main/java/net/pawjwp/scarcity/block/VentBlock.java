package net.pawjwp.scarcity.block;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

// A vent that the radioisotope heater can be placed inside
public class VentBlock extends Block {
    public static final BooleanProperty HEATER = BooleanProperty.create("heater");

    public VentBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(HEATER, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HEATER);
    }

    // Right-clicking a heater on a vent puts it inside, shift+right-clicking with an empty hand takes it back out
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        boolean hasHeater = state.getValue(HEATER);
        if (!hasHeater && held.is(ScarcityBlocks.HEATER.get().asItem())) {
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
        } else if (hasHeater && held.isEmpty() && player.isSecondaryUseActive()) {
            player.setItemInHand(hand, new ItemStack(ScarcityBlocks.HEATER.get()));
        } else {
            return InteractionResult.PASS;
        }
        level.setBlock(pos, state.setValue(HEATER, !hasHeater), Block.UPDATE_ALL);
        level.playSound(player, pos, SoundType.COPPER.getPlaceSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }
}
