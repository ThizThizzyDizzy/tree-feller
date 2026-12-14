package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_7_10;
import com.thizthizzydizzy.treefeller.core.config.structure.special.BlockDefinition;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import net.minecraft.class_197;
public class FabricBlockDefinitionV1_7_10 extends BlockDefinition{
    public FabricBlockDefinitionV1_7_10(){}
    public FabricBlockDefinitionV1_7_10(String value){
        material = Identifiers.resolve(IdentifierType.BLOCK, readMaterial(value));
        validate();
    }
    public FabricMaterialsV1_7_10.BlockEntry entry(){
        return material==null ? null : FabricMaterialsV1_7_10.block(material);
    }
    public boolean matches(class_197 block, int meta){
        if(material!=null){
            FabricMaterialsV1_7_10.BlockEntry expected = entry();
            if(expected.block!=block)return false;
            if(expected.matchMeta){
                int mask = FabricMaterialsV1_7_10.metaMask(block);
                if((meta & mask)!=(expected.meta & mask))return false;
            }
        }
        Boolean actualPersistent = FabricMaterialsV1_7_10.isLeaves(block) ? ((meta & 4)!=0) : null;
        return matchesPersistent(actualPersistent);
    }
    @Override public void validate(){super.validate();entry();}
    @Override public Object asSimplified(){return simplify(material);}
}
