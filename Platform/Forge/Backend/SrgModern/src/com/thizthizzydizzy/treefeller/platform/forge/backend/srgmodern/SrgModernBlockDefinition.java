package com.thizthizzydizzy.treefeller.platform.forge.backend.srgmodern;
import com.thizthizzydizzy.treefeller.core.config.structure.special.BlockDefinition;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
public class SrgModernBlockDefinition extends BlockDefinition{
    public SrgModernBlockDefinition(){}
    public SrgModernBlockDefinition(String value){
        material = Identifiers.resolve(IdentifierType.BLOCK, readMaterial(value));
        validate();
    }
    public Block block(){
        return material==null ? null : SrgModernMaterials.block(material).m_60734_();
    }
    public boolean matches(BlockState state){
        Boolean actualPersistent = state.m_61138_(BlockStateProperties.f_61447_)
                ? state.m_61143_(BlockStateProperties.f_61447_) : null;
        return (material==null || SrgModernMaterials.name(SrgModernMaterials.block(material)).equals(SrgModernMaterials.name(state)))
                && matchesPersistent(actualPersistent);
    }
    @Override public void validate(){super.validate();block();}
    @Override public Object asSimplified(){return simplify(material);}
}
