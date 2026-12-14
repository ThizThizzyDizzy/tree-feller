package com.thizthizzydizzy.treefeller.platform.fabric.version.v1_14;
import com.thizthizzydizzy.treefeller.core.config.structure.special.BlockDefinition;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import net.minecraft.class_2248;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
public class FabricBlockDefinitionV1_14 extends BlockDefinition{
    public FabricBlockDefinitionV1_14(){}
    public FabricBlockDefinitionV1_14(String value){
        material = Identifiers.resolve(IdentifierType.BLOCK, readMaterial(value));
        validate();
    }
    public class_2248 block(){
        return material==null ? null : IntermediaryVersions.world.blockOf(FabricMaterialsV1_14.block(material));
    }
    public boolean matches(class_2680 state){
        Boolean actualPersistent = FabricSnapshotV1_14.getPersistent(state);
        return (material==null || FabricMaterialsV1_14.name(FabricMaterialsV1_14.block(material)).equals(FabricMaterialsV1_14.name(state)))
                && matchesPersistent(actualPersistent);
    }
    @Override public void validate(){super.validate();block();}
    @Override public Object asSimplified(){return simplify(material);}
}
