package name.damaarm;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static net.minecraft.server.command.CommandManager.literal;

// DamaArm.java
public class DamaArm implements ModInitializer {
	private static void registerCommands(CommandDispatcher<ServerCommandSource> dispatcher) {
		dispatcher.register(
				literal("damaarm")
						.requires(src -> src.hasPermissionLevel(2))
						.executes(ctx -> {
							// /damaarm — 显示当前状态
							ctx.getSource().sendFeedback(Text.literal(
									"护甲抵消: " + (ModConfig.armorAbsorb ? "§a开" : "§c关") +
											" | 隐藏血条: " + (ModConfig.hideHealthBar ? "§a开" : "§c关")
							), false);
							return 1;
						})
						.then(literal("toggle")
								.then(literal("armor").executes(ctx -> {
									ModConfig.armorAbsorb = !ModConfig.armorAbsorb;
									ctx.getSource().sendFeedback(Text.literal(
											"护甲抵消已" + (ModConfig.armorAbsorb ? "§a开启" : "§c关闭")
									), true);
									return 1;
								}))
								.then(literal("healthbar").executes(ctx -> {
									ModConfig.hideHealthBar = !ModConfig.hideHealthBar;
									ctx.getSource().sendFeedback(Text.literal(
											"隐藏血条已" + (ModConfig.hideHealthBar ? "§a开启" : "§c关闭")
									), true);
									return 1;
								}))
						)
		);
	}
	public static final Logger LOGGER = LoggerFactory.getLogger("damaarm");
	@Override
	public void onInitialize() {
//		LOGGER.info("[DamaArm] Mod 正在初始化...");
		ServerLivingEntityEvents.ALLOW_DAMAGE.register(ArmorDamageHandler::onDamage);
		CommandRegistrationCallback.EVENT.register(
				(dispatcher, registryAccess, environment) -> registerCommands(dispatcher)
		);
//		LOGGER.info("[DamaArm] 伤害事件监听器注册完成");
	}


}