package madoku.craft.mixin.utility.smelting;

import madoku.craft.java.utility.smelting.SmeltingAPIManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class FurnaceCookTimeMixin {
	@Inject(
		method = "getTotalCookTime(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;)I",
		at = @At("RETURN"),
		cancellable = true
	)
	private static void madokuCraft$adjustCookTime(
		Level world,
		AbstractFurnaceBlockEntity furnace,
		CallbackInfoReturnable<Integer> cir
	) {
		if (!SmeltingAPIManager.isEnabled() || furnace == null) {
			return;
		}

		int original = cir.getReturnValue();
		int configured = SmeltingAPIManager.getCookTimeTicks(furnace, original);
		if (configured > 0 && configured != original) {
			cir.setReturnValue(configured);
		}
	}

	@Inject(method = "getBurnDuration", at = @At("RETURN"), cancellable = true)
	private void madokuCraft$adjustFuelDuration(
		ItemStack stack,
		CallbackInfoReturnable<Integer> cir
	) {
		if (!SmeltingAPIManager.isEnabled() || stack == null || stack.isEmpty()) {
			return;
		}

		int original = cir.getReturnValue();
		AbstractFurnaceBlockEntity furnace = (AbstractFurnaceBlockEntity) (Object) this;
		int adjusted = SmeltingAPIManager.getAdjustedFuelTicks(
			furnace,
			stack,
			SmeltingAPIManager.applyFuelAdapters(stack, original)
		);
		if (adjusted > 0 && adjusted != original) {
			cir.setReturnValue(adjusted);
		}
	}
}

