package local.viafixer.mixin;

import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.protocol.Protocol;
import com.viaversion.viaversion.protocol.ProtocolPipelineImpl;
import local.viafixer.FabricParticleProtocol;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ProtocolPipelineImpl.class, remap = false)
abstract class ProtocolPipelineMixin {
    @Shadow
    public abstract void add(Protocol<?, ?, ?, ?> protocol);

    @Inject(method = "<init>", at = @At("RETURN"))
    private void viaFixer$addParticleProtocol(UserConnection connection, CallbackInfo callback) {
        if (!connection.isClientSide()) {
            add(FabricParticleProtocol.INSTANCE);
        }
    }
}
