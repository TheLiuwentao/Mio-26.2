/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client;

import dev.dio.client.events.bus.EventBus;
import dev.dio.client.utils.inventory.ItemRegistryJsonAdapter;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public interface ClientAccess {
   Logger logger = LoggerFactory.getLogger(DioClient.NAME);
   Minecraft dioMinecraft = Minecraft.getInstance();
   Gson gson = new GsonBuilder()
      .registerTypeAdapter(Item.class, new ItemRegistryJsonAdapter.ItemAdapter())
      .registerTypeAdapter(BlockItem.class, new ItemRegistryJsonAdapter.BlockItemAdapter())
      .setPrettyPrinting()
      .create();
   EventBus eventBus = new EventBus();
   ExecutorService executorService = Executors.newCachedThreadPool();

   default boolean isWorldUnavailable() {
      return ClientAccess.dioMinecraft.player == null
         || ClientAccess.dioMinecraft.level == null;
   }

   static boolean hasBundledLanguageResource() {
      return ClientAccess.class.getResource("/assets/dio/lang/en_us.ini") != null;
   }

   static String getVersion() {
      return DioClient.VERSION;
   }

   static boolean isLocalPlayer(Object candidate) {
      return ClientAccess.dioMinecraft.player == candidate;
   }

}
