package dev.simulated_team.simulated.port;

import java.util.Objects;
import java.util.function.Supplier;
import net.createmod.ponder.api.client.PonderIndex;
import net.createmod.ponder.api.client.registration.PonderTag;
import net.createmod.ponder.api.client.registration.PonderTagRegistrationHelper;
import net.createmod.ponder.impl.client.registration.PonderTagRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** Register tutorial metadata early; resolve real item icons only after native component binding. */
public final class SimPonderItemTags {
    private SimPonderItemTags() {}
    public static void register(PonderTagRegistrationHelper<Identifier> helper,Identifier id,
            Supplier<? extends ItemLike> item,String title,String description) {
        register(helper,id,item,title,description,false);
    }
    public static void register(PonderTagRegistrationHelper<Identifier> helper,Identifier id,
            Supplier<? extends ItemLike> item,String title,String description,boolean listed) {
        helper.registerTag(id).title(title).description(description).register();
        var registry=(PonderTagRegistry)PonderIndex.getTagAccess();
        var tag=new LazyItemTag(id,item);
        registry.registerTag(tag);
        if(listed)registry.listTag(tag);
    }
    private static final class LazyItemTag extends PonderTag {
        private final Supplier<? extends ItemLike> item;
        private PonderTag resolved;
        LazyItemTag(Identifier id,Supplier<? extends ItemLike> item) {
            super(id,null,ItemStack.EMPTY,ItemStack.EMPTY);this.item=Objects.requireNonNull(item);
        }
        private PonderTag resolve() {
            if(resolved==null) {
                var icon=new ItemStack(Objects.requireNonNull(item.get()));
                resolved=new PonderTag(getId(),null,icon,icon.copy());
            }
            return resolved;
        }
        @Override public ItemStack getMainItem() { return resolve().getMainItem(); }
        @Override public void render(GuiGraphicsExtractor graphics,int x,int y) { resolve().render(graphics,x,y); }
    }
}
