/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.dio.client.ClientAccess;
import dev.dio.client.render.BuiltinResourcePack;
import dev.dio.client.managers.ConfigurationManager;
import dev.dio.client.DioClient;
import java.io.FileInputStream;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.Resource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MultiPackResourceManager.class)
public class MultiPackResourceManagerMixin {
   @ModifyReturnValue(method = "getResource", at = @At("RETURN"))
   private Optional resolveClientResource(
      Optional originalResource, @Local(argsOnly = true) Identifier resourceId
   ) {
      if (resourceId.getNamespace().equals("dio-mount")) {
         return Optional.of(
            new Resource(
               new BuiltinResourcePack(),
               () -> new FileInputStream(
                  ConfigurationManager.ROOT_DIRECTORY
                     .resolve(resourceId.getPath())
                     .toFile()
               )
            )
         );
      } else if (originalResource.isEmpty()
         && (resourceId.getNamespace().equals("dio") || isBuiltinShaderResource(resourceId))
         && ClientAccess.hasBundledLanguageResource()) {
         String namespace = isBuiltinShaderResource(resourceId) ? "minecraft" : "dio";
         return Optional.of(
            new Resource(
               new BuiltinResourcePack(),
               () -> DioClient.class.getResourceAsStream(
                  "/assets/%s/%s".formatted(namespace, resourceId.getPath())
               )
            )
         );
      } else {
         return originalResource;
      }
   }

   private static boolean isBuiltinShaderResource(Identifier resourceId) {
      String path = resourceId.getPath();
      return path.contains("/blur_mask.") || path.contains("/bloom.");
   }
}
