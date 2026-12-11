package portchecks.resources;

import com.mojang.serialization.Codec;
import dev.simulated_team.simulated.api.SimpleResourceManager;
import dev.simulated_team.simulated.neoforge.service.SimpleResourceManagerRegistryService;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.*;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.*;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

@Mod("sim_resource_checks")
public final class ResourceReloadChecks {
    private static int checks;
    private static void check(boolean condition,String message) { checks++;if(!condition)throw new AssertionError(message); }
    private static Identifier id(String path) { return Identifier.fromNamespaceAndPath("sim_check",path); }
    public ResourceReloadChecks() { NeoForge.EVENT_BUS.addListener(ResourceReloadChecks::started); }
    private static void started(ServerStartedEvent event) {
        try {
            run(event.getServer().registryAccess());
            Files.writeString(Path.of("resource-checks.passed"),"passed");
        } catch(Exception failure) { throw new RuntimeException(failure); }
        finally {event.getServer().halt(false);}
    }
    private static void run(net.minecraft.core.HolderLookup.Provider registries) throws Exception {
        var stack = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BOOK, 7);
        stack.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal("Saved item fixture"));
        var tag = dev.simulated_team.simulated.port.SimNbt.writeItem(registries, stack);
        var ops = registries.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE);
        var decoded = net.minecraft.world.item.ItemStack.OPTIONAL_CODEC.parse(ops, tag).getOrThrow();
        check(decoded.is(net.minecraft.world.item.Items.BOOK), "Serialized held item must retain its item type");
        check(decoded.getCount() == 7, "Serialized held item must retain its count");
        check(Component.literal("Saved item fixture").equals(decoded.get(net.minecraft.core.component.DataComponents.CUSTOM_NAME)), "Serialized held item must retain component patches");
        check(stack.getCount() == 7, "Serialization must not mutate the source stack");
        var damaged = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_PICKAXE);
        damaged.setDamageValue(19);
        var damageTag = dev.simulated_team.simulated.port.SimNbt.writeItem(registries, damaged);
        check(net.minecraft.world.item.ItemStack.OPTIONAL_CODEC.parse(ops, damageTag).getOrThrow().getDamageValue() == 19, "Damage components must survive the native item codec");
        var emptyTag = dev.simulated_team.simulated.port.SimNbt.writeItem(registries, net.minecraft.world.item.ItemStack.EMPTY);
        check(emptyTag.isEmpty(), "Empty held items must retain the legacy empty compound format");
        check(net.minecraft.world.item.ItemStack.OPTIONAL_CODEC.parse(ops, emptyTag).getOrThrow().isEmpty(), "Legacy empty compounds must decode as empty stacks");
        check(dev.simulated_team.simulated.port.SimNbt.readItem(registries, tag).getCount() == 7, "Held-item reads must use the native registry-aware codec");
        check(dev.simulated_team.simulated.port.SimNbt.readItem(registries, emptyTag).isEmpty(), "Empty held-item reads must retain their fallback");
        check(dev.simulated_team.simulated.port.SimNbt.readItem(registries, damageTag).getDamageValue() == 19, "Held-item reads must preserve damage components");
        var invalid = new net.minecraft.nbt.CompoundTag(); invalid.putString("id", "sim_check:missing_item"); invalid.putInt("count", 1);
        check(dev.simulated_team.simulated.port.SimNbt.readItem(registries, invalid).isEmpty(), "Malformed held items must retain the legacy empty fallback");
        Path root=Files.createTempDirectory("sim-resource-check-");
        ExecutorService prepare=Executors.newFixedThreadPool(2);
        try {
            Path folder=root.resolve("data/sim_check/sim_check/values");Files.createDirectories(folder);
            Files.writeString(folder.resolve("first.json"),"\"zulu\"");
            Files.writeString(folder.resolve("second.json"),"\"alpha\"");
            Files.writeString(folder.resolve("bad.json"),"{bad-json");
            int previousListeners=SimpleResourceManagerRegistryService.LISTENERS.size();
            var manager=SimpleResourceManager.create(Codec.STRING,id("values")).sorted();
            check(SimpleResourceManagerRegistryService.LISTENERS.size()==previousListeners+1,"Production service registrar must receive each resource manager");
            check(SimpleResourceManagerRegistryService.LISTENERS.getLast()==manager,"Registered listener must be the actual production manager");
            var pack=new PathPackResources(new PackLocationInfo("resource-checks",Component.literal("Resource checks"),PackSource.BUILT_IN,Optional.empty()),root);
            try(var resources=new MultiPackResourceManager(PackType.SERVER_DATA,List.of(pack))) {
                CompletableFuture<Void> prepared=new CompletableFuture<>(),release=new CompletableFuture<>();
                var shared=new PreparableReloadListener.SharedState(resources);
                manager.prepareSharedState(shared);
                PreparableReloadListener.PreparationBarrier barrier=new PreparableReloadListener.PreparationBarrier() {
                    @Override public <T> CompletableFuture<T> wait(T value) {prepared.complete(null);return release.thenApply(ignored->value);}
                };
                var reload=manager.reload(shared,prepare,barrier,Runnable::run);
                prepared.get(10,TimeUnit.SECONDS);
                check(manager.entries().isEmpty(),"Preparation must not publish values before the barrier releases");
                check(!reload.isDone(),"Reload must wait for its native preparation barrier");
                release.complete(null);reload.get(10,TimeUnit.SECONDS);
                check(manager.entries().size()==2,"Malformed neighbor must not discard valid resources");
                check("zulu".equals(manager.get(id("first"))),"Resource identifiers and decoded strings must remain intact");
                check(id("second").equals(manager.getId("alpha")),"Reverse lookup must publish decoded identifiers");
                check(manager.sortedEntries().equals(List.of("alpha","zulu")),"Opt-in sorted resources must retain natural ordering");
                Files.delete(folder.resolve("first.json"));Files.writeString(folder.resolve("bad.json"),"\"beta\"");
                var next=new PreparableReloadListener.SharedState(resources);manager.prepareSharedState(next);
                manager.reload(next,prepare,CompletableFuture::completedFuture,Runnable::run).get(10,TimeUnit.SECONDS);
                check(manager.get(id("first"))==null,"Deleted resources must not survive reload");
                check(manager.getId("zulu")==null,"Reverse lookup must discard removed values");
                check("beta".equals(manager.get(id("bad"))),"Repaired files must appear in the next reload");
                check(manager.sortedEntries().equals(List.of("alpha","beta")),"Sorted entries must refresh after removals and repairs");
                check(manager.entries().size()==2,"Reload must replace the prior resource map");
            }
            System.out.println(checks+" native Simulated resource reload checks passed");
        } finally {
            prepare.shutdownNow();
            try(var files=Files.walk(root)) {for(var file:files.sorted(Comparator.reverseOrder()).toList())Files.delete(file);}
        }
    }
}
