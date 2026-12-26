package com.macuguita.poppy_smp_tweaks.condition.type.entity

import com.macuguita.poppy_smp_tweaks.registry.ModEntityConditionTypes
import io.github.apace100.apoli.condition.ConditionConfiguration
import io.github.apace100.apoli.condition.context.EntityConditionContext
import io.github.apace100.apoli.condition.type.EntityConditionType
import net.minecraft.core.registries.Registries
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.Items
import net.minecraft.world.item.enchantment.EnchantmentHelper
import net.minecraft.world.item.enchantment.Enchantments

/**
 * Drowning rules applied to drying out: never true with Water Breathing, and each level of Respiration adds
 * a chance to be spared, so on average it is true 1 / (level + 1) of the time.
 * It's random, so test it once per drying step (in an action) rather than as a power's condition.
 */
class LosesMoistureEntityConditionType : EntityConditionType() {
	override fun test(context: EntityConditionContext): Boolean {
		val entity = context.entity() as? LivingEntity ?: return true
		if (hasWaterBreathing(entity)) return false
		// Not the oxygen_bonus attribute Respiration feeds: the whale's own lungs already raise it a lot.
		val respiration = entity.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.RESPIRATION)
		val level = EnchantmentHelper.getEnchantmentLevel(respiration, entity)
		return level <= 0 || entity.random.nextInt(level + 1) == 0
	}

	/** A turtle helmet refreshes a 10s effect for as long as you're on land, which would turn drying out off for good. */
	private fun hasWaterBreathing(entity: LivingEntity): Boolean {
		val effect = entity.getEffect(MobEffects.WATER_BREATHING) ?: return false
		return !entity.getItemBySlot(EquipmentSlot.HEAD).`is`(Items.TURTLE_HELMET) ||
			effect.isInfiniteDuration || effect.duration > TURTLE_HELMET_DURATION
	}

	override fun getConfig(): ConditionConfiguration<*> = ModEntityConditionTypes.LOSES_MOISTURE

	private companion object {
		const val TURTLE_HELMET_DURATION = 200
	}
}
