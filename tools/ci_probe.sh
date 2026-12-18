#!/usr/bin/env bash
# Зонд API: печатает точные сигнатуры классов Minecraft/Forge из mavenized-джарника,
# чтобы править код по фактам, а не по догадкам.
set -uo pipefail

gradle help --no-daemon -q > /dev/null 2>&1 || true   # триггерит mavenizer (кэшируется)

echo "=================== МАВЕН-РЕПОЗИТОРИЙ ==================="
find .gradle/mavenizer/repo -name '*.pom' | head -20
echo "=================== ЗАВИСИМОСТИ ==================="
cat .gradle/mavenizer/dependencies/default.json 2>/dev/null | head -40

CP=$(find .gradle/mavenizer/repo -name '*.jar' | tr '\n' ':')
echo "=================== JAR-Ы В CLASSPATH ==================="
find .gradle/mavenizer/repo -name '*.jar' | head -20

probe() {
  echo "=================== javap $1 ==================="
  javap -cp "$CP" "$1" 2>&1 | head -60
}

probe net.minecraft.world.level.block.entity.BlockEntity
probe net.minecraft.client.model.Model
probe net.minecraft.client.model.geom.ModelPart
probe net.minecraft.world.entity.Entity
probe net.minecraft.world.InteractionResultHolder
probe 'net.minecraft.world.item.Item'
probe 'net.minecraft.world.entity.EntityType$Builder'
probe 'net.minecraft.world.level.block.entity.BlockEntityType$Builder'
probe net.minecraft.world.entity.Mob
probe 'net.minecraft.world.entity.ai.attributes.AttributeSupplier$Builder'
probe net.minecraftforge.event.entity.EntityAttributeCreationEvent
probe 'net.minecraftforge.event.TickEvent$PlayerTickEvent'
probe 'net.minecraftforge.client.event.EntityRenderersEvent$RegisterRenderers'
probe net.minecraftforge.registries.ForgeRegistries
probe net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
probe net.minecraft.client.renderer.entity.MobRenderer
probe net.minecraft.client.renderer.entity.ThrownItemRenderer
probe net.minecraft.world.entity.projectile.ThrowableItemProjectile
probe 'net.minecraft.client.model.geom.builders.CubeListBuilder'
probe 'net.minecraft.client.model.geom.builders.LayerDefinition'
probe 'net.minecraft.client.model.geom.builders.PartDefinition'
probe net.minecraft.world.item.CreativeModeTab
probe net.minecraft.world.entity.ai.goal.MeleeAttackGoal

echo "=================== SoundEvents (звучки) ==================="
javap -cp "$CP" net.minecraft.sounds.SoundEvents 2>&1 | grep -iE 'snowball|arrow|golem|witch|lightning|pling|note_block|firework' | head -25

echo "=================== Расположение классов ==================="
MAINJAR=$(find .gradle/mavenizer/repo -name '*.jar' ! -name '*sources*' ! -name '*javadoc*' | head -1)
unzip -l "$MAINJAR" 2>/dev/null | grep -iE 'LightningBolt\.class|AreaEffectCloud\.class|/Monster\.class|NearestAttackableTargetGoal|SoundType\.class|CubeDeformation|CuboidDeformation|ModelPartBuilder|ResourceLocation\.class|Identifier\.class|TooltipFlag|TooltipContext|RenderGui|TooltipComponent' | head -40

echo "=================== Клиентские события Forge ==================="
unzip -l "$MAINJAR" 2>/dev/null | grep -iE 'net/minecraftforge/client/event/.*\.class' | head -60

echo "=================== Конец зонда ==================="
