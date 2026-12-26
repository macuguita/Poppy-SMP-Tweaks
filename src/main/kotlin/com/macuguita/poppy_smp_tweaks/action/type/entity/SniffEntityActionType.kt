package com.macuguita.poppy_smp_tweaks.action.type.entity

import com.macuguita.poppy_smp_tweaks.networking.packet.s2c.SniffS2CPacket
import com.macuguita.poppy_smp_tweaks.registry.ModEntityActionTypes
import io.github.apace100.apoli.action.ActionConfiguration
import io.github.apace100.apoli.action.context.EntityActionContext
import io.github.apace100.apoli.action.type.EntityActionType
import io.github.apace100.apoli.condition.BiEntityCondition
import io.github.apace100.apoli.data.TypedDataObjectFactory
import io.github.apace100.calio.data.SerializableData
import io.github.apace100.calio.data.SerializableDataTypes
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import java.util.Optional

/**
 * Entity action: marks every living entity within [radius] (and matching [biEntityCondition]) so the acting player
 * sees them in the echolocation heat-cam for [duration] ticks. Nobody else sees anything (no glowing effect).
 * Sneaking players are only found within [sneakingRadius], if set.
 */
class SniffEntityActionType(
	private val radius: Double,
	private val sneakingRadius: Optional<Double>,
	private val duration: Int,
	private val biEntityCondition: Optional<BiEntityCondition>
) : EntityActionType() {

	override fun accept(context: EntityActionContext) {
		val player = context.entity() as? ServerPlayer ?: return
		val sneakingRadius = sneakingRadius.orElse(radius)
		val ids = player.level().getEntitiesOfClass(LivingEntity::class.java, player.boundingBox.inflate(radius)) { entity ->
			val range = if (entity is Player && entity.isShiftKeyDown) sneakingRadius else radius
			entity !== player &&
				entity.isAlive &&
				entity.distanceToSqr(player) <= range * range &&
				biEntityCondition.orElse(null)?.test(player, entity) != false
		}.map { it.id }
		ServerPlayNetworking.send(player, SniffS2CPacket(ids, duration))
	}

	override fun getConfig(): ActionConfiguration<*> = ModEntityActionTypes.SNIFF

	companion object {
		const val DEFAULT_RADIUS = 48.0
		const val DEFAULT_DURATION = 200

		val DATA_FACTORY: TypedDataObjectFactory<SniffEntityActionType> = TypedDataObjectFactory.simple(
			SerializableData()
				.add("radius", SerializableDataTypes.POSITIVE_DOUBLE, DEFAULT_RADIUS)
				.add("sneaking_radius", SerializableDataTypes.POSITIVE_DOUBLE.optional(), Optional.empty())
				.add("duration", SerializableDataTypes.POSITIVE_INT, DEFAULT_DURATION)
				.add("bientity_condition", BiEntityCondition.DATA_TYPE.optional(), Optional.empty()),
			{ data ->
				SniffEntityActionType(
					data.get("radius"),
					data.get("sneaking_radius"),
					data.get("duration"),
					data.get("bientity_condition")
				)
			},
			{ action, serializableData ->
				serializableData.instance()
					.set("radius", action.radius)
					.set("sneaking_radius", action.sneakingRadius)
					.set("duration", action.duration)
					.set("bientity_condition", action.biEntityCondition)
			}
		)
	}
}
