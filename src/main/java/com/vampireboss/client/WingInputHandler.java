package com.vampireboss.client;

import com.vampireboss.VampireBossMod;
import com.vampireboss.item.NightPrincessWingsItem;
import com.vampireboss.network.ModNetwork;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = VampireBossMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class WingInputHandler {
    @SubscribeEvent
    public static void onRightClickEmpty(PlayerInteractEvent.RightClickEmpty event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        Player player = event.getEntity();
        if (player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof NightPrincessWingsItem) {
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.WingFlapPacket());
        }
    }
}
