#!/usr/bin/env bash
# Зонд API v2: точные сигнатуры нужных классов из mavenized-джарника.
set -uo pipefail

gradle help --no-daemon -q > /dev/null 2>&1 || true

CP=$(find .gradle/mavenizer/repo -name '*.jar' | tr '\n' ':')
MAINJAR=$(find .gradle/mavenizer/repo/net/minecraftforge -name '*.jar' ! -name '*sources*' | head -1)
echo "MAINJAR=$MAINJAR"

probe() {
  echo "=================== javap $1 ==================="
  javap -cp "$CP" "$1" 2>&1 | grep -E "$2" | head -40
}

echo "########## КЛЮЧЕВЫЕ ГЕТТЕРЫ Entity ##########"
probe net.minecraft.world.entity.Entity 'level|Level|moveTo|setPos|getEye|playSound|damageSources|getRandom|discard|distanceTo|getUUID|isAlive|getLookAngle|blockPosition|getPersistentData|saveAdditional|addAdditional|readAdditional|tickCount'

echo "########## Player ##########"
probe net.minecraft.world.entity.player.Player 'Cooldown|cooldown|displayClient|getPersistent|getEyeHeight|getEyePosition'

echo "########## LivingEntity ##########"
probe net.minecraft.world.entity.LivingEntity 'hurt\(|getEyeHeight|getEyePosition|isAlive|getTarget'

echo "########## DamageSources ##########"
probe net.minecraft.world.damagesource.DamageSources 'thrown|mobAttack|playerAttack|arrow|generic|fireball'

echo "########## AreaEffectCloud ##########"
probe net.minecraft.world.entity.AreaEffectCloud 'setRadius|setDuration|addEffect|<init>'

echo "########## NearestAttackableTargetGoal ##########"
probe net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal 'NearestAttackableTargetGoal\(|<init>'

echo "########## EntityRenderer ##########"
probe net.minecraft.client.renderer.entity.EntityRenderer 'render\(|getTextureLocation|shadowRadius|<init>'

echo "########## EntityModel ##########"
probe net.minecraft.client.model.EntityModel 'setupAnim|renderToBuffer|<init>|prepareMobModel'

echo "########## GuiGraphics ##########"
probe net.minecraft.client.gui.GuiGraphics 'fill\(|drawString|<init>'

echo "########## Minecraft ##########"
probe net.minecraft.client.Minecraft 'getWindow|player|font|getInstance'

echo "########## Window ##########"
probe net.minecraft.client.Window 'GuiScaled|getHeight|getWidth'

echo "########## Item\$Properties ##########"
probe 'net.minecraft.world.item.Item$Properties' 'stacksTo|<init>|fireResistant'

echo "########## Level ##########"
probe net.minecraft.world.level.Level 'clip\(|getEntitiesOfClass|addFreshEntity|playSound|isClientSide|random|damageSources'

echo "########## AABB ##########"
probe net.minecraft.world.phys.AABB '<init>'

echo "########## SoundSource ##########"
probe net.minecraft.sounds.SoundSource 'NEUTRAL|PLAYERS|BLOCKS|MASTER|VOICES'

echo "########## Registries ##########"
probe net.minecraft.core.registries.Registries 'CREATIVE|ITEM|BLOCK'

echo "########## CreativeModeTab\$Builder ##########"
probe 'net.minecraft.world.item.CreativeModeTab$Builder' 'icon|title|displayItems|build|<init>'

echo "########## SoundEvents (добивка) ##########"
javap -cp "$CP" net.minecraft.sounds.SoundEvents 2>&1 | grep -E 'SNOWBALL|WITCH|LIGHTNING|NOTE_BLOCK|PLING' | head -15

echo "########## События рендера оверлеев (в jar) ##########"
unzip -l "$MAINJAR" 2>/dev/null | grep -iE 'RenderGame|RenderGui|OverlayEvent|RegisterGuiOverlays|AddGuiOverlay' | head -15

echo "########## AddGuiOverlayLayersEvent API ##########"
probe net.minecraftforge.client.event.AddGuiOverlayLayersEvent '.*'
probe net.minecraftforge.client.event.AddGuiOverlayLayersEvent\$AddGuiOverlayLayersEvent  '.*' 2>/dev/null

echo "########## GUI-интерфейсы Forge ##########"
unzip -l "$MAINJAR" 2>/dev/null | grep -iE 'net/minecraftforge/client/gui/' | head -25
probe 'net.minecraft.client.gui.GuiGraphics' 'fill\(|drawString'
probe 'net.minecraft.client.gui.LayeredDraw' '.*' 2>/dev/null | head -15

echo "########## События клиента (добивка R*) ##########"
unzip -l "$MAINJAR" 2>/dev/null | grep -E 'net/minecraftforge/client/event/[RS]' | head -30

echo "=================== Конец зонда v2 ==================="
