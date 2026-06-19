package name.damaarm;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ArmorDamageHandler {

    public static boolean onDamage(LivingEntity entity, DamageSource source, float amount) {
        if (!(entity instanceof ServerPlayerEntity player)) return true;

        if (source == DamageSource.OUT_OF_WORLD) {
            breakAllArmor(player);
            return true;
        }

        List<ItemStack> equippedArmor = getEquippedArmor(player);

        if (equippedArmor.isEmpty()) {
            player.setHealth(1);
            return true;
        }

        int remainingDamage = Math.max(1, (int) amount);
        remainingDamage = consumeDurabilityChain(player, remainingDamage);

        return remainingDamage > 0;
    }

    private static int consumeDurabilityChain(ServerPlayerEntity player, int remainingDamage) {
        Random random = new Random();

        while (remainingDamage > 0) {
            List<ItemStack> available = getEquippedArmor(player);
            if (available.isEmpty()) break;

            ItemStack chosen = available.get(player.getRandom().nextInt(available.size()));

            int actualConsume = applyUnbreaking(chosen, remainingDamage, random);

            int currentDamage = chosen.getDamage();
            int maxDurability = chosen.getMaxDamage();
            int durabilityLeft = maxDurability - currentDamage;

            if (actualConsume == 0) {
                remainingDamage = 0;
            } else if (durabilityLeft > actualConsume) {
                chosen.setDamage(currentDamage + actualConsume);
                remainingDamage = 0;
            } else {
                remainingDamage -= durabilityLeft;
                breakItem(player, chosen);
            }
        }

        if(remainingDamage>0){
            player.setHealth(1);
            return 1;
        }else{
            return 0;
        }
    }


    private static int applyUnbreaking(ItemStack stack, int damage, Random random) {
        int level = EnchantmentHelper.getLevel(Enchantments.UNBREAKING, stack);
        if (level == 0) return damage;

        int actual = 0;
        for (int i = 0; i < damage; i++) {
            if (random.nextInt(level + 1) == 0) {
                actual++;
            }
        }
        return actual;
    }

    private static List<ItemStack> getEquippedArmor(ServerPlayerEntity player) {
        List<ItemStack> list = new ArrayList<>();
        for (EquipmentSlot slot : new EquipmentSlot[]{
                EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = player.getEquippedStack(slot);
            if (!stack.isEmpty() && stack.getMaxDamage() > 0) {
                list.add(stack);
            }
        }
        return list;
    }

    private static void breakItem(ServerPlayerEntity player, ItemStack stack) {
        player.getWorld().sendEntityStatus(player, (byte) 47);
        stack.setCount(0);
    }

    private static void breakAllArmor(ServerPlayerEntity player) {
        for (EquipmentSlot slot : new EquipmentSlot[]{
                EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = player.getEquippedStack(slot);
            if (!stack.isEmpty()) stack.setCount(0);
        }
    }
}