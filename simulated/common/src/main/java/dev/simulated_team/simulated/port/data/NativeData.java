package dev.simulated_team.simulated.port.data;

import com.google.gson.*;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import com.tterrag.registrate.util.nullness.NonNullConsumer;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.*;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.*;

/** Data-only model generation using current registered states and real pack output. */
public final class NativeData {
    private NativeData() {}
    public record Context<R,T extends R>(T entry, Identifier id) {
        public T get(){return entry;} public T getEntry(){return entry;}
        public String getName(){return id.getPath();}
        public Identifier getId(){return id;}
    }
    private record Registration(Identifier id, boolean recipe, Consumer<Provider> generate) {}
    private static final List<Registration> GENERATORS = new ArrayList<>();
    public static <T extends Block> NonNullConsumer<T> blockGenerator(NonNullBiConsumer<Context<Block,T>,Provider> generator) {
        return block -> {
            if (!net.neoforged.neoforge.data.loading.DatagenModLoader.isRunningDataGen()) return;
            var id=Objects.requireNonNull(BuiltInRegistries.BLOCK.getKey(block));
            GENERATORS.add(new Registration(id,false,p->generator.accept(new Context<>(block,id),p)));
        };
    }
    public static <T extends Item> NonNullConsumer<T> itemGenerator(NonNullBiConsumer<Context<Item,T>,Provider> generator) {
        return item -> {
            if (!net.neoforged.neoforge.data.loading.DatagenModLoader.isRunningDataGen()) return;
            var id=Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item));
            GENERATORS.add(new Registration(id,false,p->generator.accept(new Context<>(item,id),p)));
        };
    }
    public static <T extends net.minecraft.world.level.ItemLike> NonNullConsumer<T> recipeGenerator(NonNullBiConsumer<Context<T,T>,Provider> generator) {
        return value -> {
            if (!net.neoforged.neoforge.data.loading.DatagenModLoader.isRunningDataGen()) return;
            var id=value instanceof Block block?BuiltInRegistries.BLOCK.getKey(block):BuiltInRegistries.ITEM.getKey(value.asItem());
            GENERATORS.add(new Registration(Objects.requireNonNull(id),true,p->generator.accept(new Context<>(value,id),p)));
        };
    }
    public static void gather(net.neoforged.neoforge.data.event.GatherDataEvent.Client event) {
        event.createProvider((PackOutput output,CompletableFuture<net.minecraft.core.HolderLookup.Provider> lookup) -> new Provider(output,"simulated",lookup,true));
    }
    public static void gather(net.neoforged.neoforge.data.event.GatherDataEvent.Server event) {
        event.createProvider((PackOutput output,CompletableFuture<net.minecraft.core.HolderLookup.Provider> lookup) -> new Provider(output,"simulated",lookup,false));
    }
    public static class ModelFile {
        private final Identifier id;
        private final JsonObject json;
        ModelFile(Identifier id,JsonObject json){this.id=id;this.json=json;}
        public Identifier getLocation(){return id;}
        public ModelFile texture(String key,Identifier texture){return texture(key,texture.toString());}
        public ModelFile texture(String key,String texture){
            requireGenerated();var textures=json.has("textures")?json.getAsJsonObject("textures"):new JsonObject();
            textures.addProperty(key,texture);json.add("textures",textures);return this;
        }
        public ModelFile renderType(String type){requireGenerated();json.addProperty("render_type",type);return this;}
        public ModelFile renderType(Identifier type){return renderType(type.toString());}
        public ModelFile parent(ModelFile parent){requireGenerated();json.addProperty("parent",parent.id.toString());return this;}
        private void requireGenerated(){if(json==null)throw new IllegalStateException("Cannot modify referenced model "+id);}
    }
    public record ConfiguredModel(ModelFile model,int x,int y,boolean uvLock,int weight) {
        public ConfiguredModel(ModelFile model){this(model,0,0,false,1);}
        public JsonObject json(){
            var value=new JsonObject();value.addProperty("model",model.id.toString());
            if(x!=0)value.addProperty("x",x);if(y!=0)value.addProperty("y",y);if(uvLock)value.addProperty("uvlock",true);
            if(weight!=1)value.addProperty("weight",weight);return value;
        }
        public static Builder builder(){return new Builder(null);}
        public static final class Builder {
            private ModelFile model;private int x,y,weight=1;private boolean uv;
            private final Multipart.Part part;
            Builder(Multipart.Part part){this.part=part;}
            public Builder modelFile(ModelFile model){this.model=Objects.requireNonNull(model);return this;}
            public Builder rotationX(int value){x=rotation(value);return this;}
            public Builder rotationY(int value){y=rotation(value);return this;}
            public Builder uvLock(boolean value){uv=value;return this;}
            public Builder weight(int value){if(value<1)throw new IllegalArgumentException("Model weight must be positive");weight=value;return this;}
            private ConfiguredModel value(){return new ConfiguredModel(Objects.requireNonNull(model),x,y,uv,weight);}
            public ConfiguredModel[] build(){return new ConfiguredModel[]{value()};}
            public Multipart.Part addModel(){if(part==null)throw new IllegalStateException("addModel needs a multipart owner");part.models.add(value());return part;}
        }
    }
    private static int rotation(int value){if(value%90!=0)throw new IllegalArgumentException("Blockstate rotations must be quarter turns");return Math.floorMod(value,360);}
    private static JsonElement models(ConfiguredModel[] models){
        if(models.length==0)throw new IllegalArgumentException("A variant must contain a model");
        if(models.length==1)return models[0].json();var values=new JsonArray();for(var model:models)values.add(model.json());return values;
    }
    public static final class Variants {
        private final Block block;private final JsonObject variants=new JsonObject();
        Variants(Block block,JsonObject resource){this.block=block;resource.add("variants",variants);}
        public Variants forAllStates(Function<BlockState,ConfiguredModel[]> function){return forAllStatesExcept(function);}
        public Variants forAllStatesExcept(Function<BlockState,ConfiguredModel[]> function,Property<?>... ignored){
            var excluded=Set.of(ignored);
            for(var state:block.getStateDefinition().getPossibleStates()){
                var properties=new ArrayList<Property<?>>(state.getProperties());properties.sort(Comparator.comparing(Property::getName));
                var key=new StringJoiner(",");for(var property:properties)if(!excluded.contains(property))key.add(property.getName()+"="+propertyName(property,state));
                var value=models(function.apply(state));var previous=variants.get(key.toString());
                if(previous!=null&&!previous.equals(value))throw new IllegalStateException("Conflicting variants for "+block+":"+key);
                variants.add(key.toString(),value);
            }
            return this;
        }
    }
    @SuppressWarnings({"unchecked","rawtypes"}) private static String propertyName(Property property,BlockState state){return property.getName(state.getValue(property));}
    public static final class Multipart {
        private final JsonArray parts=new JsonArray();
        Multipart(JsonObject resource){resource.add("multipart",parts);}
        public ConfiguredModel.Builder part(){return new ConfiguredModel.Builder(new Part(this));}
        public static final class Part {
            private final Multipart owner;private final List<ConfiguredModel> models=new ArrayList<>();private final JsonObject when=new JsonObject();
            Part(Multipart owner){this.owner=owner;}
            @SafeVarargs public final <T extends Comparable<T>> Part condition(Property<T> property,T... allowed){
                if(allowed.length==0)throw new IllegalArgumentException("Empty multipart condition");
                var values=new StringJoiner("|");for(var value:allowed)values.add(property.getName(value));when.addProperty(property.getName(),values.toString());return this;
            }
            public Multipart end(){var part=new JsonObject();part.add("apply",NativeData.models(models.toArray(ConfiguredModel[]::new)));if(!when.isEmpty())part.add("when",when);owner.parts.add(part);return owner;}
        }
    }
    public static class Provider implements DataProvider, net.minecraft.data.recipes.RecipeOutput {
        private record RecipeRecord(net.minecraft.resources.ResourceKey<net.minecraft.world.item.crafting.Recipe<?>> id,
                net.minecraft.world.item.crafting.Recipe<?> recipe,net.minecraft.advancements.AdvancementHolder advancement,
                net.neoforged.neoforge.common.conditions.ICondition[] conditions) {}
        private final Map<Identifier,RecipeRecord> recipes=new LinkedHashMap<>();
        private final Map<Identifier,net.minecraft.advancements.AdvancementHolder> extraAdvancements=new LinkedHashMap<>();
        private final CompletableFuture<net.minecraft.core.HolderLookup.Provider> lookup;
        private final boolean client;
        private final PackOutput output;private String namespace;
        private final Map<Identifier,Variants> variantsCache=new HashMap<>();
        private final Map<Identifier,Multipart> multipartCache=new HashMap<>();
        private final Map<Identifier,JsonObject> blockstates=new LinkedHashMap<>(), modelFiles=new LinkedHashMap<>(), items=new LinkedHashMap<>();
        public Provider(PackOutput output,String namespace){this(output,namespace,CompletableFuture.completedFuture(net.minecraft.core.RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY)),true);}
        public Provider(PackOutput output,String namespace,CompletableFuture<net.minecraft.core.HolderLookup.Provider> lookup,boolean client){this.output=output;this.namespace=namespace;this.lookup=lookup;this.client=client;}
        @Override public void accept(net.minecraft.resources.ResourceKey<net.minecraft.world.item.crafting.Recipe<?>> id,net.minecraft.world.item.crafting.Recipe<?> recipe,net.minecraft.advancements.AdvancementHolder advancement,net.neoforged.neoforge.common.conditions.ICondition... conditions){
            if(recipes.putIfAbsent(id.identifier(),new RecipeRecord(id,recipe,advancement,conditions.clone()))!=null)throw new IllegalStateException("Duplicate recipe "+id.identifier());
        }
        @Override public net.minecraft.advancements.Advancement.Builder advancement(){return net.minecraft.advancements.Advancement.Builder.recipeAdvancement().parent(net.minecraft.data.recipes.RecipeBuilder.ROOT_RECIPE_ADVANCEMENT);}
        @Override public void includeRootAdvancement(){
            var root=net.minecraft.advancements.Advancement.Builder.recipeAdvancement().addCriterion("impossible",net.minecraft.advancements.CriteriaTriggers.IMPOSSIBLE.createCriterion(new net.minecraft.advancements.criterion.ImpossibleTrigger.TriggerInstance())).build(net.minecraft.data.recipes.RecipeBuilder.ROOT_RECIPE_ADVANCEMENT);
            extraAdvancements.put(root.id(),root);
        }
        public Identifier modLoc(String path){return Identifier.fromNamespaceAndPath(namespace,path);}
        public Identifier mcLoc(String path){return Identifier.withDefaultNamespace(path);}
        public Models models(){return new Models(this,"block");}
        public ModelFile withExistingParent(String name,Identifier parent){return new Models(this,"item").withExistingParent(name,parent);}
        public ModelFile getExistingFile(Identifier id){return new ModelFile(id,null);}
        public Variants getVariantBuilder(Block block){var id=BuiltInRegistries.BLOCK.getKey(block);var json=blockstates.computeIfAbsent(id,k->new JsonObject());return variantsCache.computeIfAbsent(id,key->new Variants(block,json));}
        public Multipart getMultipartBuilder(Block block){var id=BuiltInRegistries.BLOCK.getKey(block);var json=blockstates.computeIfAbsent(id,k->new JsonObject());return multipartCache.computeIfAbsent(id,key->new Multipart(json));}
        public void simpleBlock(Block block,ModelFile model){getVariantBuilder(block).forAllStates(state->new ConfiguredModel[]{new ConfiguredModel(model)});}
        public void simpleBlock(Block block){var id=BuiltInRegistries.BLOCK.getKey(block);simpleBlock(block,models().cubeAll(id.getPath(),id.withPrefix("block/")));}
        public void horizontalBlock(Block block,ModelFile model){horizontalBlock(block,s->model);}
        public void horizontalBlock(Block block,Function<BlockState,ModelFile> model){getVariantBuilder(block).forAllStates(s->ConfiguredModel.builder().modelFile(model.apply(s)).rotationY((int)s.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot()+180).build());}
        public void directionalBlock(Block block,ModelFile model){directionalBlock(block,s->model);}
        public void directionalBlock(Block block,Function<BlockState,ModelFile> model){getVariantBuilder(block).forAllStates(s->{var d=s.getValue(BlockStateProperties.FACING);return ConfiguredModel.builder().modelFile(model.apply(s)).rotationX(d==Direction.DOWN?180:d==Direction.UP?0:90).rotationY(d.getAxis().isVertical()?0:(int)d.toYRot()+180).build();});}
        public void horizontalFaceBlock(Block block,ModelFile model){getVariantBuilder(block).forAllStates(s->{var face=s.getValue(BlockStateProperties.ATTACH_FACE);return ConfiguredModel.builder().modelFile(model).rotationX(face==AttachFace.FLOOR?0:face==AttachFace.WALL?90:180).rotationY((int)s.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot()+180).build();});}
        public JsonObject blockstate(Block block){return blockstates.get(BuiltInRegistries.BLOCK.getKey(block));}
        public JsonObject model(Identifier id){return modelFiles.get(id);}
        @Override public String getName(){return "Native Simulated suite "+(client?"models and blockstates":"recipes");}
        @Override public CompletableFuture<?> run(CachedOutput cache){
            for(var registration:GENERATORS){if(registration.recipe==client)continue;namespace=registration.id.getNamespace();registration.generate.accept(this);}
            var writes=new ArrayList<CompletableFuture<?>>();
            blockstates.forEach((id,json)->writes.add(write(cache,"blockstates",id,json)));
            modelFiles.forEach((id,json)->writes.add(write(cache,"models",id,json)));
            items.forEach((id,json)->writes.add(write(cache,"items",id,json)));
            if(!recipes.isEmpty()||!extraAdvancements.isEmpty()){
                var registries=lookup.join();
                for(var recipe:recipes.values()){
                    var path=output.getOutputFolder(PackOutput.Target.DATA_PACK).resolve(recipe.id.identifier().getNamespace()).resolve("recipe").resolve(recipe.id.identifier().getPath()+".json");
                    writes.add(DataProvider.saveStable(cache,registries,net.minecraft.world.item.crafting.Recipe.CONDITIONAL_CODEC,Optional.of(new net.neoforged.neoforge.common.conditions.WithConditions<>(recipe.recipe,recipe.conditions)),path));
                    if(recipe.advancement!=null)writes.add(saveAdvancement(cache,registries,recipe.advancement,recipe.conditions));
                }
                for(var advancement:extraAdvancements.values())writes.add(saveAdvancement(cache,registries,advancement,new net.neoforged.neoforge.common.conditions.ICondition[0]));
            }
            return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
        }
        private CompletableFuture<?> saveAdvancement(CachedOutput cache,net.minecraft.core.HolderLookup.Provider registries,net.minecraft.advancements.AdvancementHolder value,net.neoforged.neoforge.common.conditions.ICondition[] conditions){
            var path=output.getOutputFolder(PackOutput.Target.DATA_PACK).resolve(value.id().getNamespace()).resolve("advancement").resolve(value.id().getPath()+".json");
            return DataProvider.saveStable(cache,registries,net.minecraft.advancements.Advancement.CONDITIONAL_CODEC,Optional.of(new net.neoforged.neoforge.common.conditions.WithConditions<>(value.value(),conditions)),path);
        }
        private CompletableFuture<?> write(CachedOutput cache,String folder,Identifier id,JsonObject json){
            Path file=output.getOutputFolder(PackOutput.Target.RESOURCE_PACK).resolve(id.getNamespace()).resolve(folder).resolve(id.getPath()+".json");
            return DataProvider.saveStable(cache,json,file);
        }
    }
    public static final class Models {
        private final Provider owner;private final String folder;
        Models(Provider owner,String folder){this.owner=owner;this.folder=folder;}
        public ModelFile getExistingFile(Identifier id){return owner.getExistingFile(id);}
        public ModelFile withExistingParent(String name,Identifier parent){
            var id=name.contains(":")?Identifier.parse(name):owner.modLoc(name.startsWith("block/")||name.startsWith("item/")?name:folder+"/"+name);
            var json=new JsonObject();json.addProperty("parent",parent.toString());owner.modelFiles.put(id,json);
            if(folder.equals("item")){
                var itemId=id.withPath(id.getPath().substring("item/".length()));
                var definition=new JsonObject();var model=new JsonObject();model.addProperty("type","minecraft:model");model.addProperty("model",id.toString());definition.add("model",model);
                try(var authored=NativeData.class.getClassLoader().getResourceAsStream("assets/"+itemId.getNamespace()+"/items/"+itemId.getPath()+".json")){
                    if(authored!=null)definition=JsonParser.parseReader(new java.io.InputStreamReader(authored,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
                }catch(java.io.IOException failure){throw new IllegalStateException("Unable to read authored item definition "+itemId,failure);}
                owner.items.put(itemId,definition);
            }
            return new ModelFile(id,json);
        }
        public ModelFile cubeAll(String name,Identifier texture){return withExistingParent(name,owner.mcLoc("block/cube_all")).texture("all",texture);}
        public ModelFile cubeColumn(String name,Identifier side,Identifier end){return withExistingParent(name,owner.mcLoc("block/cube_column")).texture("side",side).texture("end",end);}
    }
}
