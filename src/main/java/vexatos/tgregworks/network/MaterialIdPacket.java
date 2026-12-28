package vexatos.tgregworks.network;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

import java.util.HashMap;
import java.util.Map;

public class MaterialIdPacket implements IMessage {
	private final Map<String, Integer> ids = new HashMap<>();

	public MaterialIdPacket() {}

	public MaterialIdPacket(Map<String, Integer> ids) {
		this.ids.putAll(ids);
	}

	public Integer getId(String name) {
		return ids.get(name);
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeShort(ids.size());
		ids.forEach((name, id) -> {
			ByteBufUtils.writeUTF8String(buf, name);
			buf.writeInt(id);
		});
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		int count = buf.readUnsignedShort();
		for(int i = 0; i < count; i++) {
			String name = ByteBufUtils.readUTF8String(buf);
			int id = buf.readInt();
			if(id <= 0 || ids.put(name, id) != null) {
				throw new IllegalArgumentException("Invalid TGregworks material mapping for " + name);
			}
		}
	}
}
