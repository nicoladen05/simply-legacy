package stfu;

import com.mojang.blaze3d.audio.Channel;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.Map.Entry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess.ChannelHandle;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import stfu.config.Config;

public class Main implements ModInitializer {
   public static final Minecraft client = Minecraft.getInstance();
   public static final KeyMapping NARRATOR_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.stfu.narrator_hotkey", InputConstants.UNKNOWN.getType(), InputConstants.UNKNOWN.getValue(), Category.MISC));
   private static final KeyMapping SKIP_MUSIC_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.stfu.skip_music", InputConstants.UNKNOWN.getType(), InputConstants.UNKNOWN.getValue(), Category.MISC));
   private static final KeyMapping TOGGLE_MUSIC_KEY = KeyMappingHelper.registerKeyMapping(
      new KeyMapping("key.stfu.toggle_music", InputConstants.UNKNOWN.getType(), InputConstants.UNKNOWN.getValue(), Category.MISC)
   );
   public static boolean musicPaused = false;

   public void onInitialize() {
      Config.HANDLER.load();
      DebugScreenEntries.register(Identifier.fromNamespaceAndPath("stfu", "fps_history"), new DebugEntryFpsHistory());
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> {
         if (SKIP_MUSIC_KEY.consumeClick()) {
            client.player.sendOverlayMessage(Component.translatable("msg.stfu.skip_music"));
            client.getMusicManager().stopPlaying();
            client.getMusicManager().startPlaying(client.getSituationalMusic());
            musicPaused = false;
         }

         if (TOGGLE_MUSIC_KEY.consumeClick()) {
            musicPaused = !musicPaused;
            if (musicPaused) {
               for (Entry<SoundInstance, ChannelHandle> entry : client.getSoundManager().soundEngine.instanceToChannel.entrySet()) {
                  if (entry.getKey().getSource() == SoundSource.MUSIC) {
                     entry.getValue().execute(Channel::pause);
                  }
               }

               client.player.sendOverlayMessage(Component.translatable("msg.stfu.pause_music"));
            } else {
               for (Entry<SoundInstance, ChannelHandle> entryx : client.getSoundManager().soundEngine.instanceToChannel.entrySet()) {
                  if (entryx.getKey().getSource() == SoundSource.MUSIC) {
                     entryx.getValue().execute(Channel::unpause);
                  }
               }

               client.player.sendOverlayMessage(Component.translatable("msg.stfu.resume_music"));
            }
         }

         if (musicPaused) {
            client.getMusicManager().nextSongDelay++;
         }
      });
   }
}
