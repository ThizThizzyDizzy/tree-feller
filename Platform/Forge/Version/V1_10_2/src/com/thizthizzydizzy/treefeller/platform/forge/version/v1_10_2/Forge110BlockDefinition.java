package com.thizthizzydizzy.treefeller.platform.forge.version.v1_10_2;
import com.thizthizzydizzy.treefeller.core.config.structure.special.BlockDefinition;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import net.minecraft.block.Block;
public class Forge110BlockDefinition extends BlockDefinition{
    public Forge110BlockDefinition(){}
    public Forge110BlockDefinition(String value){
        material = Identifiers.resolve(IdentifierType.BLOCK, readMaterial(value));
        validate();
    }
    public Forge110Materials.BlockEntry entry(){
        return material==null ? null : Forge110Materials.block(material);
    }
    public boolean matches(Block block, int meta){
        if(material!=null){
            Forge110Materials.BlockEntry expected = entry();
            if(expected.block!=block)return false;
            if(expected.matchMeta){
                int mask = Forge110Materials.metaMask(block);
                if((meta & mask)!=(expected.meta & mask))return false;
            }
        }
        Boolean actualPersistent = Forge110Materials.isLeaves(block) ? ((meta & 4)!=0) : null;
        return matchesPersistent(actualPersistent);
    }
    @Override public void validate(){super.validate();entry();}
    @Override public Object asSimplified(){return simplify(material);}
}
