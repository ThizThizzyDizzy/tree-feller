package com.thizthizzydizzy.treefeller.platform.forge.version.v1_9_4;
import com.thizthizzydizzy.treefeller.core.config.structure.special.BlockDefinition;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import net.minecraft.block.Block;
public class Forge194BlockDefinition extends BlockDefinition{
    public Forge194BlockDefinition(){}
    public Forge194BlockDefinition(String value){
        material = Identifiers.resolve(IdentifierType.BLOCK, readMaterial(value));
        validate();
    }
    public Forge194Materials.BlockEntry entry(){
        return material==null ? null : Forge194Materials.block(material);
    }
    public boolean matches(Block block, int meta){
        if(material!=null){
            Forge194Materials.BlockEntry expected = entry();
            if(expected.block!=block)return false;
            if(expected.matchMeta){
                int mask = Forge194Materials.metaMask(block);
                if((meta & mask)!=(expected.meta & mask))return false;
            }
        }
        Boolean actualPersistent = Forge194Materials.isLeaves(block) ? ((meta & 4)!=0) : null;
        return matchesPersistent(actualPersistent);
    }
    @Override public void validate(){super.validate();entry();}
    @Override public Object asSimplified(){return simplify(material);}
}
