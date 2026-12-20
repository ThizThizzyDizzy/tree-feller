package com.thizthizzydizzy.treefeller.platform.forge.version.v1_13_2;
import com.thizthizzydizzy.treefeller.core.config.structure.special.BlockDefinition;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
public class Forge113BlockDefinition extends BlockDefinition{
    public Forge113BlockDefinition(){}
    public Forge113BlockDefinition(String value){
        material = Identifiers.resolve(IdentifierType.BLOCK, readMaterial(value));
        validate();
    }
    public Block block(){
        return material==null ? null : Forge113Materials.block(material).func_177230_c();
    }
    public boolean matches(IBlockState state){
        Boolean actualPersistent = Forge113Ops.hasProperty(state, "persistent")
                ? Forge113Ops.getBooleanProperty(state, "persistent", false) : null;
        return (material==null || Forge113Materials.name(Forge113Materials.block(material)).equals(Forge113Materials.name(state)))
                && matchesPersistent(actualPersistent);
    }
    @Override public void validate(){super.validate();block();}
    @Override public Object asSimplified(){return simplify(material);}
}
