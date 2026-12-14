package com.thizthizzydizzy.treefeller.platform.fabric.version.v26;
import com.thizthizzydizzy.treefeller.core.config.structure.special.BlockDefinition;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
public class FabricBlockDefinitionV26 extends BlockDefinition{
    public FabricBlockDefinitionV26(){}
    public FabricBlockDefinitionV26(String value){
        material = Identifiers.resolve(IdentifierType.BLOCK, readMaterial(value));
        validate();
    }
    public Block block(){
        return material==null ? null : FabricMaterialsV26.block(material).getBlock();
    }
    public boolean matches(BlockState state){
        Boolean actualPersistent = state.hasProperty(BlockStateProperties.PERSISTENT)
                ? state.getValue(BlockStateProperties.PERSISTENT) : null;
        return (material==null || FabricMaterialsV26.name(FabricMaterialsV26.block(material)).equals(FabricMaterialsV26.name(state)))
                && matchesPersistent(actualPersistent);
    }
    @Override public void validate(){super.validate();block();}
    @Override public Object asSimplified(){return simplify(material);}
}
