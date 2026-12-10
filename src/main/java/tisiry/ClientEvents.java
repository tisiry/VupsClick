package tisiry;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = click.MOD_ID, value = Dist.CLIENT)
public final class ClientEvents {
    private static boolean active;
    private static KeyMapping targetKey;
    private static int delay = 5;
    private static int tickCounter;

    private ClientEvents() {
    }

    @SubscribeEvent
    public static void registerClientCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("click")
                .executes(ctx -> {
                    langs.sendHelp(ctx);
                    return 1;
                })
                .then(Commands.literal("off").executes(ctx -> {
                    active = false;
                    targetKey = null;
                    ctx.getSource().sendSystemMessage(langs.getOffMessage());
                    return 1;
                }))
                .then(Commands.literal("attack")
                        .then(Commands.argument("delay", IntegerArgumentType.integer(1))
                                .executes(ctx -> start(Minecraft.getInstance().options.keyAttack,
                                        IntegerArgumentType.getInteger(ctx, "delay"), ctx))))
                .then(Commands.literal("use")
                        .then(Commands.argument("delay", IntegerArgumentType.integer(1))
                                .executes(ctx -> start(Minecraft.getInstance().options.keyUse,
                                        IntegerArgumentType.getInteger(ctx, "delay"), ctx))))
                .then(Commands.literal("custom")
                        .then(Commands.argument("keyName", StringArgumentType.word())
                                .suggests((ctx, builder) -> {
                                    for (KeyMapping key : Minecraft.getInstance().options.keyMappings) {
                                        builder.suggest(key.getName().replace("key.", ""));
                                    }
                                    return builder.buildFuture();
                                })
                                .then(Commands.argument("delay", IntegerArgumentType.integer(1))
                                        .executes(ctx -> {
                                            String name = StringArgumentType.getString(ctx, "keyName");
                                            KeyMapping key = findKey(name);
                                            if (key != null) {
                                                return start(key, IntegerArgumentType.getInteger(ctx, "delay"), ctx);
                                            }
                                            ctx.getSource().sendSystemMessage(langs.getErrorMessage(name));
                                            return 0;
                                        })))));
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent.Post event) {
        Minecraft client = Minecraft.getInstance();
        if (!active || targetKey == null || client.player == null || client.gui.screen() != null) {
            return;
        }
        if (targetKey == client.options.keyAttack && client.player.isUsingItem()) {
            return;
        }

        tickCounter++;
        if (tickCounter >= delay) {
            tisiry.mixin.MinecraftClientMixin accessor = (tisiry.mixin.MinecraftClientMixin) client;
            if (targetKey == client.options.keyAttack) {
                accessor.invokeDoAttack();
            } else if (targetKey == client.options.keyUse) {
                accessor.invokeDoItemUse();
            } else {
                KeyMapping.click(((tisiry.mixin.KeyMappingAccessor) targetKey).vupsclick$getKey());
            }
            tickCounter = 0;
        }
    }

    private static int start(KeyMapping key, int newDelay, CommandContext<CommandSourceStack> context) {
        targetKey = key;
        delay = newDelay;
        active = true;
        tickCounter = 0;
        String localizedName = key.getTranslatedKeyMessage().getString();
        context.getSource().sendSystemMessage(langs.getOnMessage(localizedName, newDelay));
        return 1;
    }

    private static KeyMapping findKey(String name) {
        for (KeyMapping key : Minecraft.getInstance().options.keyMappings) {
            if (key.getName().toLowerCase().contains(name.toLowerCase())) {
                return key;
            }
        }
        return null;
    }
}
