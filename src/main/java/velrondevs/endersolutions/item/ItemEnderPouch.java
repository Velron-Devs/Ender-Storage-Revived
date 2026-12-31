package velrondevs.endersolutions.item;

import velrondevs.endersolutions.api.Frequency;
import velrondevs.endersolutions.config.EnderStorageConfig;
import velrondevs.endersolutions.manager.EnderStorageManager;
import velrondevs.endersolutions.storage.EnderItemStorage;
import velrondevs.endersolutions.tile.TileEnderChest;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.function.Consumer;

public class ItemEnderPouch extends Item {

    public ItemEnderPouch(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        Frequency frequency = Frequency.readFromStack(stack);
        frequency.ownerName().ifPresent(tooltip);
        tooltip.accept(frequency.getTooltip());
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level world = context.getLevel();
        if (world.isClientSide()) {
            return InteractionResult.PASS;
        }

        Player player = context.getPlayer();
        BlockEntity tile = world.getBlockEntity(context.getClickedPos());
        if (tile instanceof TileEnderChest chest && player != null && player.isCrouching()) {
            Frequency frequency = chest.getFrequency();
            if (EnderStorageConfig.anarchyMode && !(frequency.owner().isPresent() && frequency.owner().get().equals(player.getUUID()))) {
                frequency = frequency.withoutOwner();
            }

            frequency.writeToStack(stack);

            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isCrouching()) {
            return InteractionResult.PASS;
        }
        if (!world.isClientSide()) {
            Frequency frequency = Frequency.readFromStack(stack);
            EnderStorageManager.instance(false).getStorage(frequency, EnderItemStorage.TYPE).openContainer((ServerPlayer) player, Component.translatable(getDescriptionId()));
        }
        return InteractionResult.SUCCESS;
    }
}
