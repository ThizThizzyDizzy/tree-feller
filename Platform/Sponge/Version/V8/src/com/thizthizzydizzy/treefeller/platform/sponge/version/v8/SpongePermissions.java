package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import com.thizthizzydizzy.treefeller.core.control.CommandPermission;
import org.spongepowered.api.Sponge;
import org.spongepowered.api.service.permission.PermissionDescription;
import org.spongepowered.api.service.permission.PermissionService;
import org.spongepowered.api.util.Tristate;
import java.util.Locale;
import net.kyori.adventure.text.Component;
final class SpongePermissions{
    static void register(TreeFellerSponge plugin){
        PermissionService service=Sponge.server().serviceProvider().permissionService();
        for(CommandPermission permission:CommandPermission.values()){
            PermissionDescription.Builder builder=service.newDescriptionBuilder(plugin.container).id(permission.node())
                    .description(Component.text("Use the TreeFeller "+permission.name().toLowerCase(Locale.ROOT)+" command"))
                    .assign(PermissionDescription.ROLE_ADMIN,true)
                    .defaultValue(permission.publicByDefault?Tristate.TRUE:Tristate.UNDEFINED);
            if(permission.publicByDefault)builder.assign(PermissionDescription.ROLE_USER,true);
            builder.register();
        }
    }
}
