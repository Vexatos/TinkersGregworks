package vexatos.tgregworks.proxy;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import gregtech.api.enums.Materials;
import net.minecraft.client.Minecraft;
import net.minecraft.network.NetworkManager;
import tconstruct.library.client.TConstructClientRegistry;
import vexatos.tgregworks.TGregworks;
import vexatos.tgregworks.network.MaterialIdPacket;
import vexatos.tgregworks.network.MaterialIdSync;

/**
 * @author Vexatos
 */
public class ClientProxy extends CommonProxy {
	private MaterialIdSync materialIds;
	private NetworkManager connection;

	@Override
	protected IMessage handleMaterialIds(MaterialIdPacket packet, MessageContext context) {
		Minecraft client = Minecraft.getMinecraft();
		NetworkManager manager = context.getClientHandler().getNetworkManager();
		if(manager.isLocalChannel()) return null;
		client.func_152344_a(() -> {
			if(client.getNetHandler() != context.netHandler || !manager.isChannelOpen() || connection == manager) {
				return;
			}
			materialIds.apply(packet);
			connection = manager;
		});
		return null;
	}

	@SubscribeEvent
	public void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
		Minecraft.getMinecraft().func_152344_a(() -> {
			if(connection != event.manager) return;
			materialIds.restore();
			connection = null;
		});
	}

	@Override
	public void addToolRenderMappings() {
		materialIds = new MaterialIdSync();
		for(Materials m : TGregworks.registry.toolMaterials) {
			TConstructClientRegistry.addMaterialRenderMapping(TGregworks.registry.matIDs.get(m), "tgregworks", "", true);
		}
	}

	public void registerRenderers() {
		//RenderingRegistry.registerEntityRenderingHandler(TGregDaggerEntity.class, new DaggerRenderCustom());
	}
}
