package creepereater.l4jaddons.mixin.oakboat;

import creepereater.l4jaddons.features.oakboat.OakBoatFeature;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({AbstractBoat.class})
public abstract class BoatSteeringMixin extends VehicleEntity {
   @Unique
   private static final double ACCEL_STEP = 0.05;
   @Unique
   private static final float TURN_STEP = 0.5F;
   @Unique
   private static final float TURN_GAIN = 0.05F;
   @Unique
   private double l4jaddons$baseSpeed;
   @Shadow
   private float deltaRotation;
   @Shadow
   private boolean inputLeft;
   @Shadow
   private boolean inputRight;
   @Shadow
   private boolean inputUp;
   @Shadow
   private boolean inputDown;

   protected BoatSteeringMixin(EntityType<?> type, Level level) {
      super(type, level);
   }

   @Inject(
      method = {"tick"},
      at = {@At("HEAD")}
   )
   private void l4jaddons$captureBaseSpeed(CallbackInfo ci) {
      if (OakBoatFeature.isEnabled() && OakBoatFeature.isOakBoat((AbstractBoat)(Object)this)) {
         Vec3 velocity = this.getDeltaMovement();
         this.l4jaddons$baseSpeed = Math.hypot(velocity.x, velocity.z);
      }
   }

   @Inject(
      method = {"tick"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/vehicle/boat/AbstractBoat;move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V"
      )}
   )
   private void l4jaddons$handleSteering(CallbackInfo ci) {
      AbstractBoat boat = (AbstractBoat)(Object)this;
      if (OakBoatFeature.isEnabled() && OakBoatFeature.isOakBoat(boat)) {
         Vec3 velocity = this.getDeltaMovement();
         double speed = Math.hypot(velocity.x, velocity.z);
         if (boat.getControllingPassenger() instanceof Player player) {
            if (this.inputUp && !this.inputDown) {
               speed = this.l4jaddons$limitAcceleration(speed);
            }

            if (!this.inputUp && !this.inputDown && !(speed > 0.001)) {
               this.deltaRotation *= 0.45F;
            } else {
               speed = this.l4jaddons$aimToward(player, speed);
            }

            if (this.inputUp && !this.inputDown) {
               this.l4jaddons$setSpeed(speed);
            } else {
               this.l4jaddons$limitSpeed(speed);
            }
         } else {
            this.deltaRotation *= 0.45F;
            this.l4jaddons$limitSpeed(speed);
         }
      }
   }

   @Inject(
      method = {"setInput"},
      at = {@At("TAIL")}
   )
   private void l4jaddons$disableKeyboardTurning(boolean left, boolean right, boolean up, boolean down, CallbackInfo ci) {
      if (OakBoatFeature.isEnabled() && OakBoatFeature.isOakBoat((AbstractBoat)(Object)this)) {
         this.inputLeft = false;
         this.inputRight = false;
      }
   }

   @Unique
   private double l4jaddons$aimToward(Player player, double speed) {
      if (!this.inputUp && !this.inputDown && speed < 0.001) {
         this.deltaRotation *= 0.45F;
         return speed;
      } else {
         Vec3 look = player.getLookAngle();
         float targetYaw = (float)(Mth.atan2(-look.x, look.z) * 180.0 / Math.PI);
         float delta = Mth.wrapDegrees(targetYaw - this.getYRot());
         float turn = Mth.clamp(delta * 0.05F, -0.5F, 0.5F);
         this.setYRot(this.getYRot() + turn);
         this.deltaRotation = turn;
         return speed;
      }
   }

   @Unique
   private double l4jaddons$limitAcceleration(double speed) {
      return speed <= this.l4jaddons$baseSpeed ? speed : Math.min(speed, this.l4jaddons$baseSpeed + 0.05);
   }

   @Unique
   private void l4jaddons$limitSpeed(double speed) {
      if (!(speed <= 0.4)) {
         Vec3 velocity = this.getDeltaMovement();
         double scale = 0.4 / speed;
         this.setDeltaMovement(velocity.x * scale, velocity.y, velocity.z * scale);
      }
   }

   @Unique
   private void l4jaddons$setSpeed(double speed) {
      if (!(speed <= 0.0)) {
         double nextSpeed = Math.min(speed, 0.4);
         Vec3 velocity = this.getDeltaMovement();
         float yaw = this.getYRot() * (float) (Math.PI / 180.0);
         this.setDeltaMovement(Mth.sin(-yaw) * nextSpeed, velocity.y, Mth.cos(yaw) * nextSpeed);
      }
   }
}
