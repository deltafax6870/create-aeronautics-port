package dev.simulated_team.simulated.port;

import net.createmod.catnip.api.lang.LangBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/** RGB styling for Simulated's tooltips using the current Catnip component builder. */
public final class SimLangBuilder extends LangBuilder {
    public SimLangBuilder(String namespace) { super(namespace); }
    public SimLangBuilder color(int color) { component().withStyle(style -> style.withColor(color)); return this; }
    public void sendStatus(net.minecraft.world.entity.player.Player player) { player.sendOverlayMessage(component()); }
    public void sendChat(net.minecraft.world.entity.player.Player player) { player.sendSystemMessage(component()); }
    @Override public SimLangBuilder text(String text) { super.text(text); return this; }
    @Override public SimLangBuilder text(ChatFormatting format, String text) { super.text(format,text); return this; }
    @Override public SimLangBuilder translate(String key, Object... args) { super.translate(key,args); return this; }
    @Override public SimLangBuilder space() { super.space(); return this; }
    @Override public SimLangBuilder add(Component component) { super.add(component); return this; }
    @Override public SimLangBuilder add(LangBuilder builder) { super.add(builder); return this; }
    @Override public SimLangBuilder style(ChatFormatting format) { super.style(format); return this; }
    @Override public SimLangBuilder style(ChatFormatting... formats) { super.style(formats); return this; }
}
