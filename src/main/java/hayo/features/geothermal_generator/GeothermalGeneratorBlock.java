package hayo.features.geothermal_generator;

import hayo.Hayo;
import hayo.energy.EnergyTexts;
import hayo.energy.block.EnergySender;
import hayo.features.config.HayoConfig;
import hayo.shared.block.HorizontalDirectionalElectricalBlock;
import hayo.shared.item.HayoBlockItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public class GeothermalGeneratorBlock extends HorizontalDirectionalElectricalBlock implements EnergySender, HayoBlockItem.TooltipProvider {
    public GeothermalGeneratorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GeothermalGeneratorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, Hayo.BlockEntityTypes.GEOTHERMAL_GENERATOR, world.isClientSide() ? null : GeothermalGeneratorBlockEntity::tickServer);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag tooltipFlag) {
        builder.accept(EnergyTexts.maxOutput(HayoConfig.instance().generation().generatorOutput()).withStyle(ChatFormatting.GRAY));
    }
}
