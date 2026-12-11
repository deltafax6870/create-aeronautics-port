package portchecks;

import java.nio.file.*;
import java.util.*;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import dev.simulated_team.simulated.content.end_sea.EndSeaFadeTransformer;
import foundry.veil.api.client.render.shader.processor.*;
import io.github.ocelot.glslprocessor.api.GlslParser;
import io.github.ocelot.glslprocessor.api.node.GlslTree;
import net.minecraft.resources.Identifier;
import org.lwjgl.opengl.GLCapabilities;

/** Verifies native pipeline selection, real AST transformation and desktop GLSL validation. */
public final class EndSeaShaderChecks {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private record Context(String shaderInstance,int type) implements ShaderPreProcessor.MinecraftContext {
        @Override public GlslTree modifyInclude(Identifier name,String source) throws java.io.IOException,io.github.ocelot.glslprocessor.api.GlslSyntaxException,io.github.ocelot.glslprocessor.lib.anarres.cpp.LexerException {return GlslParser.preprocessParse(source,new HashMap<>());}
        @Override public Map<String,Object> customProgramData(){return Map.of();}
        @Override public Identifier name(){return Identifier.parse("minecraft:shaders/core/terrain.vsh");}
        @Override public boolean isSourceFile(){return true;}
        @Override public int activeBuffers(){return 0;}
        @Override public GLCapabilities glCapabilities(){return null;}
        @Override public ShaderImporter shaderImporter(){throw new AssertionError("This fixture has no imports");}
        @Override public Map<String,String> macros(){return Map.of();}
        @Override public VertexFormat vertexFormat(){return DefaultVertexFormat.BLOCK;}
    }
    private static final String SOURCE="""
        #version 330 core
        in vec3 Position;
        uniform mat4 ModelViewMat;
        out vec4 vertexColor;
        void main() {
            vec3 pos = Position;
            vertexColor = vec4(1.0);
            gl_Position = ModelViewMat * vec4(pos, 1.0);
        }
        """;
    public static void main(String[] args) throws Exception {
        var processor=new EndSeaFadeTransformer();var output=Path.of(".local/end-sea-shader-checks");Files.createDirectories(output);
        var ids=new LinkedHashSet<String>();
        for(var layer:net.minecraft.client.renderer.chunk.ChunkSectionLayer.values()){
            ids.add(layer.pipeline().getLocation().toString());
            ids.add(dev.ryanhcode.sable.port.SableBlockModels.renderType(layer).pipeline().getLocation().toString());
        }
        int index=0;
        for(var id:ids){
            var tree=GlslParser.preprocessParse(SOURCE,new HashMap<>());processor.modify(new Context(id,org.lwjgl.opengl.GL20C.GL_VERTEX_SHADER),tree);
            var generated=foundry.veil.port.GlslPrecedence.source(tree);
            check(generated.contains("uniform float EndSeaCameraY"),"Native terrain/moving-block pipeline must receive the fade uniform");
            check(generated.contains("vertexColor.rgb = mix"),"Native terrain/moving-block pipeline must receive the height fade");
            var file=output.resolve("native-"+index+++".vert");Files.writeString(file,generated);
            check(new ProcessBuilder("glslangValidator","-S","vert",file.toString()).inheritIO().start().waitFor()==0,"Generated shader must pass actual GLSL validation");
        }
        var ui=GlslParser.preprocessParse(SOURCE,new HashMap<>());processor.modify(new Context("minecraft:pipeline/gui",org.lwjgl.opengl.GL20C.GL_VERTEX_SHADER),ui);
        check(!ui.toSourceString().contains("EndSeaCameraY"),"Unrelated UI pipelines must remain untouched");
        var fragment=GlslParser.preprocessParse(SOURCE,new HashMap<>());processor.modify(new Context(ids.iterator().next(),org.lwjgl.opengl.GL20C.GL_FRAGMENT_SHADER),fragment);
        check(!fragment.toSourceString().contains("EndSeaCameraY"),"Fragment stages must not receive vertex-only variables");
        System.out.println(checks+" native End Sea shader selection, AST and GLSL validation assertions passed");
    }
}
