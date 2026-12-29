package dev.neko.nekosutils.feature;

import dev.neko.nekosutils.config.Settings;
import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class WorldLines {
	private static final Minecraft MC = Minecraft.getInstance();
	private static final int CIRCLE_PARTS = 72;

	private WorldLines() {
	}

	public static void hitRange(float partialTick) {
		if (MC.level == null || MC.player == null) {
			return;
		}
		for (Player player : MC.level.players()) {
			boolean self = player == MC.player;
			// Never gives away players who are invisible or behind a wall.
			boolean show = self ? Settings.RANGE_SELF.on()
					: Settings.RANGE_OTHERS.on() && !player.isInvisible() && MC.player.hasLineOfSight(player);
			if (show && !player.isSpectator() && player.isAlive()) {
				Vec3 feet = player.getPosition(partialTick).add(0, 0.02, 0);
				circle(feet, player.entityInteractionRange(), Settings.RANGE_COLOR.opaque(), Settings.RANGE_WIDTH.get() / 10F);
			}
		}
	}

	/** The game's own circle has only 20 corners, which shows at this size. */
	private static void circle(Vec3 center, double radius, int color, float width) {
		Vec3 last = center.add(radius, 0, 0);
		for (int i = 1; i <= CIRCLE_PARTS; i++) {
			double angle = Math.TAU * i / CIRCLE_PARTS;
			Vec3 next = center.add(radius * Math.cos(angle), 0, radius * Math.sin(angle));
			Gizmos.line(last, next, color, width);
			last = next;
		}
	}

	public static void hitbox(Entity entity, float partialTick) {
		boolean target = entity == MC.crosshairPickEntity;
		int color = (target ? Settings.HITBOX_TARGET : Settings.HITBOX_COLOR).opaque();
		float width = Settings.HITBOX_WIDTH.get() / 10F;
		Vec3 position = entity.getPosition(partialTick);
		AABB box = entity.getBoundingBox().move(position.subtract(entity.position()));
		Gizmos.cuboid(box, GizmoStyle.stroke(color, width));
		double eyes = box.minY + entity.getEyeHeight();
		if (Settings.HITBOX_EYES.on() && entity instanceof LivingEntity) {
			Gizmos.cuboid(new AABB(box.minX, eyes - 0.01, box.minZ, box.maxX, eyes + 0.01, box.maxZ), GizmoStyle.stroke(0xFFFF0000, width));
		}
		if (Settings.HITBOX_LOOK.on()) {
			Vec3 from = position.add(0, entity.getEyeHeight(), 0);
			Gizmos.arrow(from, from.add(entity.getViewVector(partialTick).scale(2)), 0xFF0000FF, width);
		}
	}
}
