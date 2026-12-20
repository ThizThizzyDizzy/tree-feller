package com.thizthizzydizzy.treefeller.platform.forge.backend.mojang;
import com.thizthizzydizzy.treefeller.core.config.structure.special.BlockDefinition;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
public class MojangBlockDefinition extends BlockDefinition{
    public MojangBlockDefinition(){}
    public MojangBlockDefinition(String value){
        material = Identifiers.resolve(IdentifierType.BLOCK, readMaterial(value));
        validate();
    }
    public Block block(){
        return material==null ? null : MojangMaterials.block(material).getBlock();
    }
    public boolean matches(BlockState state){
        Boolean actualPersistent = state.hasProperty(BlockStateProperties.PERSISTENT)
                ? state.getValue(BlockStateProperties.PERSISTENT) : null;
        return (material==null || MojangMaterials.name(MojangMaterials.block(material)).equals(MojangMaterials.name(state)))
                && matchesPersistent(actualPersistent);
    }
    @Override public void validate(){super.validate();block();}
    @Override public Object asSimplified(){return simplify(material);}
}
