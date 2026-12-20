package com.thizthizzydizzy.treefeller.platform.forge.version.v1_9;
import com.thizthizzydizzy.treefeller.core.config.structure.special.BlockDefinition;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import net.minecraft.block.Block;
public class Forge19BlockDefinition extends BlockDefinition{
    public Forge19BlockDefinition(){}
    public Forge19BlockDefinition(String value){
        material = Identifiers.resolve(IdentifierType.BLOCK, readMaterial(value));
        validate();
    }
    public Forge19Materials.BlockEntry entry(){
        return material==null ? null : Forge19Materials.block(material);
    }
    public boolean matches(Block block, int meta){
        if(material!=null){
            Forge19Materials.BlockEntry expected = entry();
            if(expected.block!=block)return false;
            if(expected.matchMeta){
                int mask = Forge19Materials.metaMask(block);
                if((meta & mask)!=(expected.meta & mask))return false;
            }
        }
        Boolean actualPersistent = Forge19Materials.isLeaves(block) ? ((meta & 4)!=0) : null;
        return matchesPersistent(actualPersistent);
    }
    @Override public void validate(){super.validate();entry();}
    @Override public Object asSimplified(){return simplify(material);}
}
