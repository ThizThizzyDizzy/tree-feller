package com.thizthizzydizzy.treefeller.platform.sponge.version.v7;
import com.thizthizzydizzy.treefeller.core.control.CommandPermission;
import org.spongepowered.api.Sponge;
import org.spongepowered.api.service.permission.PermissionDescription;
import org.spongepowered.api.service.permission.PermissionService;
import org.spongepowered.api.util.Tristate;
import java.util.Locale;
import java.util.Collections;
import org.spongepowered.api.text.Text;
final class SpongePermissions{
    static void register(TreeFellerSponge plugin){
        Sponge.getServiceManager().provide(PermissionService.class).ifPresent(service -> {
            for(CommandPermission permission:CommandPermission.values()){
                PermissionDescription.Builder builder=service.newDescriptionBuilder(plugin).id(permission.node())
                        .description(Text.of("Use the TreeFeller "+permission.name().toLowerCase(Locale.ROOT)+" command"))
                        .assign(PermissionDescription.ROLE_ADMIN,true);
                if(permission.publicByDefault){
                    builder.assign(PermissionDescription.ROLE_USER,true);
                    if(service.getDefaults().getPermissionValue(Collections.emptySet(),permission.node())==Tristate.UNDEFINED)
                        service.getDefaults().getTransientSubjectData().setPermission(Collections.emptySet(),permission.node(),Tristate.TRUE).join();
                }
                builder.register();
            }
        });
    }
}
