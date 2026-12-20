package com.thizthizzydizzy.treefeller.platform.forge.version.v1_8_9;
import com.thizthizzydizzy.treefeller.core.config.structure.special.BlockDefinition;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import net.minecraft.block.Block;
public class Forge18BlockDefinition extends BlockDefinition{
    public Forge18BlockDefinition(){}
    public Forge18BlockDefinition(String value){
        material = Identifiers.resolve(IdentifierType.BLOCK, readMaterial(value));
        validate();
    }
    public Forge18Materials.BlockEntry entry(){
        return material==null ? null : Forge18Materials.block(material);
    }
    public boolean matches(Block block, int meta){
        if(material!=null){
            Forge18Materials.BlockEntry expected = entry();
            if(expected.block!=block)return false;
            if(expected.matchMeta){
                int mask = Forge18Materials.metaMask(block);
                if((meta & mask)!=(expected.meta & mask))return false;
            }
        }
        Boolean actualPersistent = Forge18Materials.isLeaves(block) ? ((meta & 4)!=0) : null;
        return matchesPersistent(actualPersistent);
    }
    @Override public void validate(){super.validate();entry();}
    @Override public Object asSimplified(){return simplify(material);}
}
