package simplylegacy.companion;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Map;
import java.util.function.Consumer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.FabricServerConfigurationPacketListenerImpl;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents;
import net.fabricmc.fabric.impl.networking.server.ServerNetworkingImpl;
import net.fabricmc.fabric.impl.registry.sync.RegistrySyncManager;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.Identifier;
import net.minecraft.server.network.ConfigurationTask;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Companion implements ModInitializer {
   static final Logger LOGGER = LoggerFactory.getLogger("Legacy4J Companion");
   private static final Identifier LAST = Identifier.fromNamespaceAndPath("legacy4j_companion", "last");

   @Override
   public void onInitialize() {
      int skipped = LegacyMixinFilter.check();
      loadChangedClasses();
      VanillaText.load();

      ServerLifecycleEvents.SERVER_STARTING.register(server -> VanillaContent.prepare());
      ServerLifecycleEvents.SERVER_STARTED.register(SharedRules::apply);
      ServerConfigurationConnectionEvents.CONFIGURE.addPhaseOrdering(Event.DEFAULT_PHASE, LAST);
      ServerConfigurationConnectionEvents.CONFIGURE.register(
         LAST, (handler, server) -> ((FabricServerConfigurationPacketListenerImpl)handler).addTask(new Welcome(handler))
      );
      LOGGER.info("All {} hooks fit. {} parts of Legacy4J that change the world are switched off, including its water light.",
         CompanionMixinPlugin.targets().size(), skipped);
   }

   /** Finds out now whether every hook still fits, instead of crashing later when a class is first used. */
   private static void loadChangedClasses() {
      CompanionError failure = null;
      for (String name : CompanionMixinPlugin.targets()) {
         try {
            Class.forName(name, false, Companion.class.getClassLoader());
         } catch (ClassNotFoundException | LinkageError | RuntimeException error) {
            LOGGER.error("The hook in {} no longer fits", name, error);
            if (failure == null) {
               failure = new CompanionError("the hook in " + name + " no longer fits", error);
            }
         }
      }
      if (failure != null) {
         throw failure;
      }
   }

   /**
    * Takes the place of Fabric's check for missing content. It runs after Fabric has asked the client which channels it listens to,
    * which tells players with Legacy4J apart from all others.
    */
   private record Welcome(ServerConfigurationPacketListenerImpl handler) implements ConfigurationTask {
      @Override
      public void start(Consumer<Packet<?>> connection) {
         boolean legacy = ServerNetworkingImpl.getAddon(this.handler).getChannelInfoHolder()
            .fabric_getPendingChannelsNames(ConnectionProtocol.PLAY).stream().anyMatch(channel -> channel.getNamespace().equals("legacy"));
         Players.setHasLegacy(this.handler.connection, legacy);
         LOGGER.info("{} joins {} Legacy4J", this.handler.getOwner().name(), legacy ? "with" : "without");
         Map<Identifier, Object2IntMap<Identifier>> content = legacy ? RegistrySyncManager.createAndPopulateRegistryMap() : null;
         if (content != null) {
            new RegistrySyncManager.SyncConfigurationTask(this.handler, content).start(connection);
         } else {
            ((FabricServerConfigurationPacketListenerImpl)this.handler).completeTask(this.type());
         }
      }

      /** Fabric finishes the task under this name once the client has answered. */
      @Override
      public Type type() {
         return RegistrySyncManager.SyncConfigurationTask.KEY;
      }
   }
}
