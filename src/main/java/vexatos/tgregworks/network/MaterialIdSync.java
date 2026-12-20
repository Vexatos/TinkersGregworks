package vexatos.tgregworks.network;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import gregtech.api.enums.Materials;
import tconstruct.library.TConstructRegistry;
import tconstruct.library.tools.ToolCore;
import vexatos.tgregworks.TGregworks;

import java.util.HashMap;
import java.util.Map;

public class MaterialIdSync {
	// Render mappings are registered once, before any server can change the live material IDs.
	private final Map<Materials, Integer> renderIds = new HashMap<>(TGregworks.registry.matIDs);
	private final BiMap<Integer, Integer> moves = HashBiMap.create();
	private boolean texturesOnly;

	public void apply(MaterialIdPacket packet) {
		restore();
		texturesOnly = !renderIds.equals(TGregworks.registry.matIDs);
		for(Map.Entry<Materials, Integer> entry : renderIds.entrySet()) {
			Materials material = entry.getKey();
			Integer remote = packet.getId(material.getName());
			Integer local = entry.getValue();
			if(remote == null || remote.equals(local)) continue;

			// Another integration may have already synchronized the material registries.
			if(texturesOnly && !remote.equals(TGregworks.registry.matIDs.get(material))) {
				TGregworks.log.warn("Unexpected material ID for {}", material.getName());
				moves.clear();
				return;
			}
			if(moves.containsValue(remote) || moves.containsKey(local)) {
				TGregworks.log.warn("Duplicate TGregworks material ID for {}", material.getName());
				moves.clear();
				return;
			}
			moves.put(local, remote);
		}
		if(moves.isEmpty()) return;

		if(!texturesOnly) {
			for(Integer id : moves.values()) {
				if(!moves.containsKey(id) && (TConstructRegistry.toolMaterials.containsKey(id)
					|| TConstructRegistry.bowMaterials.containsKey(id) || TConstructRegistry.arrowMaterials.containsKey(id))) {
					TGregworks.log.warn("Cannot synchronize TGregworks material IDs: slot {} is already occupied", id);
					moves.clear();
					return;
				}
			}
			remapMaterials(moves);
		}
		remapTextures(moves);
	}

	public void restore() {
		if(moves.isEmpty()) return;
		if(!texturesOnly) remapMaterials(moves.inverse());
		remapTextures(moves.inverse());
		moves.clear();
	}

	private static void remapMaterials(Map<Integer, Integer> mapping) {
		moveEntries(TConstructRegistry.toolMaterials, mapping);
		moveEntries(TConstructRegistry.bowMaterials, mapping);
		moveEntries(TConstructRegistry.arrowMaterials, mapping);
		moveEntries(TGregworks.registry.materialIDMap, mapping);
		TGregworks.registry.matIDs.replaceAll((material, id) -> mapping.getOrDefault(id, id));
	}

	private static void remapTextures(Map<Integer, Integer> mapping) {
		for(ToolCore tool : TConstructRegistry.getToolMapping()) {
			moveEntries(tool.headIcons, mapping);
			moveEntries(tool.brokenIcons, mapping);
			moveEntries(tool.handleIcons, mapping);
			moveEntries(tool.accessoryIcons, mapping);
			moveEntries(tool.extraIcons, mapping);
			moveEntries(tool.headStrings, mapping);
			moveEntries(tool.brokenPartStrings, mapping);
			moveEntries(tool.handleStrings, mapping);
			moveEntries(tool.accessoryStrings, mapping);
			moveEntries(tool.extraStrings, mapping);
		}
	}

	private static <T> void moveEntries(Map<Integer, T> registry, Map<Integer, Integer> mapping) {
		// Stage all values before writing to support swaps and overlapping ID ranges.
		if(registry.isEmpty()) return;
		Map<Integer, T> moved = new HashMap<>();
		mapping.forEach((source, target) -> {
			T value = registry.remove(source);
			if(value != null) moved.put(target, value);
		});
		registry.putAll(moved);
	}
}
