package com.thizthizzydizzy.treefeller.platform.forge.backend.srgflattened;
import com.thizthizzydizzy.treefeller.core.config.structure.special.BlockDefinition;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
public class SrgFlattenedBlockDefinition extends BlockDefinition{
    public SrgFlattenedBlockDefinition(){}
    public SrgFlattenedBlockDefinition(String value){
        material = Identifiers.resolve(IdentifierType.BLOCK, readMaterial(value));
        validate();
    }
    public Block block(){
        return material==null ? null : SrgFlattenedMaterials.block(material).func_177230_c();
    }
    public boolean matches(BlockState state){
        Boolean actualPersistent = SrgFlattenedVersions.world.hasProperty(state, "persistent")
                ? SrgFlattenedVersions.world.getBooleanProperty(state, "persistent", false) : null;
        return (material==null || SrgFlattenedMaterials.name(SrgFlattenedMaterials.block(material)).equals(SrgFlattenedMaterials.name(state)))
                && matchesPersistent(actualPersistent);
    }
    @Override public void validate(){super.validate();block();}
    @Override public Object asSimplified(){return simplify(material);}
}
