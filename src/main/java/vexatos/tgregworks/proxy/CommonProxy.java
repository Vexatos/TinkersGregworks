package vexatos.tgregworks.proxy;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.entity.player.EntityPlayerMP;
import vexatos.tgregworks.TGregworks;
import vexatos.tgregworks.network.MaterialIdPacket;
import vexatos.tgregworks.reference.Mods;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Vexatos
 */
public class CommonProxy {
	private SimpleNetworkWrapper network;
	private MaterialIdPacket serverIds;

	public void registerNetwork() {
		network = NetworkRegistry.INSTANCE.newSimpleChannel(Mods.TGregworks);
		network.registerMessage(this::handleMaterialIds, MaterialIdPacket.class, 0, Side.CLIENT);
		FMLCommonHandler.instance().bus().register(this);
	}

	@SubscribeEvent(priority = EventPriority.HIGH)
	public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
		if(!(event.player instanceof EntityPlayerMP)) return;
		EntityPlayerMP player = (EntityPlayerMP) event.player;
		if(player.playerNetServerHandler.netManager.isLocalChannel()) return;

		// Include late registrations from BartWorks and reuse the snapshot for subsequent logins.
		if(serverIds == null) {
			Map<String, Integer> ids = new HashMap<>();
			TGregworks.registry.matIDs.forEach((material, id) -> ids.put(material.getName(), id));
			serverIds = new MaterialIdPacket(ids);
		}
		network.sendTo(serverIds, player);
	}

	protected IMessage handleMaterialIds(MaterialIdPacket packet, MessageContext context) {
		return null;
	}

	public void addToolRenderMappings() {
		//NO-OP
	}

	public void registerRenderers() {
		//NO-OP
	}
}
