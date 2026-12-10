package tisiry;

import com.mojang.brigadier.context.CommandContext;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

public final class langs {
    private langs() {
    }

    private static String getLang() {
        return Minecraft.getInstance().options.languageCode;
    }

    public static Component getOffMessage() {
        if (getLang().equals("ru_ru")) {
            return Component.literal("§c[VupsClick] Автокликер ВЫКЛЮЧЕН!");
        }
        return Component.literal("§c[VupsClick] AutoClicker DISABLED!");
    }

    public static Component getOnMessage(String keyName, int delay) {
        if (getLang().equals("ru_ru")) {
            return Component.literal("§a[VupsClick] Запущен на: §f" + keyName + " §a(пауза: §f" + delay + " т.)");
        }
        return Component.literal("§a[VupsClick] Started on: §f" + keyName + " §a(delay: §f" + delay + " t.)");
    }

    public static Component getErrorMessage(String name) {
        if (getLang().equals("ru_ru")) {
            return Component.literal("§c[VupsClick] Клавиша §f" + name + " §cне найдена!");
        }
        return Component.literal("§c[VupsClick] Key §f" + name + " §cnot found!");
    }

    public static void sendHelp(CommandContext<CommandSourceStack> context) {
        if (getLang().equals("ru_ru")) {
            context.getSource().sendSystemMessage(Component.literal("§6--- [VupsClick Помощь] ---"));
            context.getSource().sendSystemMessage(Component.literal("§f/click attack <тики> §7- Атаковать"));
            context.getSource().sendSystemMessage(Component.literal("§f/click use <тики> §7- Использовать предмет"));
            context.getSource().sendSystemMessage(Component.literal("§f/click custom <клавиша> <тики> §7- Нажимать клавишу"));
            context.getSource().sendSystemMessage(Component.literal("§f/click off §7- Выключить"));
        } else {
            context.getSource().sendSystemMessage(Component.literal("§6--- [VupsClick Help] ---"));
            context.getSource().sendSystemMessage(Component.literal("§f/click attack <ticks> §7- Attack"));
            context.getSource().sendSystemMessage(Component.literal("§f/click use <ticks> §7- Use item"));
            context.getSource().sendSystemMessage(Component.literal("§f/click custom <key> <ticks> §7- Press a key"));
            context.getSource().sendSystemMessage(Component.literal("§f/click off §7- Turn off"));
        }
    }
}
