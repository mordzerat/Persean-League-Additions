package data.missions.pla_12_gyrfalcon;

import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.mission.FleetSide;
import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import com.fs.starfarer.api.mission.MissionDefinitionPlugin;

public class MissionDefinition implements MissionDefinitionPlugin {
    public void defineMission(MissionDefinitionAPI api) {
        api.initFleet(FleetSide.PLAYER, "PLS", FleetGoal.ATTACK, false, 5);
        api.initFleet(FleetSide.ENEMY, "HSS", FleetGoal.ATTACK, true);
        api.setFleetTagline(FleetSide.PLAYER, "Gyrfalcon pair and escorts");
        api.setFleetTagline(FleetSide.ENEMY, "Hegemony cruiser group");
        api.addBriefingItem("Destroy the Hegemony cruiser group.");
        api.addBriefingItem("Gazers strip the shield. Fire the Gorgons once it is down or the target is close to overload.");
        api.addBriefingItem("Use Maneuvering Jets to leave as soon as the missiles are away.");
        api.addBriefingItem("Your armor is thin. Do not trade shots with the cruiser.");
        api.addToFleet(FleetSide.PLAYER, "pl_gyrfalcon_Strike", FleetMemberType.SHIP, "PLS Merlin", true);
        api.addToFleet(FleetSide.PLAYER, "pl_gyrfalcon_Breaker", FleetMemberType.SHIP, "PLS Longstop", false);
        api.addToFleet(FleetSide.PLAYER, "hammerhead_Balanced", FleetMemberType.SHIP, "PLS Tidewall", false);
        api.addToFleet(FleetSide.PLAYER, "vigilance_Support1", FleetMemberType.SHIP, "PLS Harrow", false);
        api.addToFleet(FleetSide.ENEMY, "dominator_Assault", FleetMemberType.SHIP, true);
        api.addToFleet(FleetSide.ENEMY, "enforcer_Assault", FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, "enforcer_Balanced", FleetMemberType.SHIP, false);
        api.initMap(-9000f, 9000f, -7000f, 7000f);
        api.addNebula(-5200f, 900f, 1300f);
        api.addNebula(5400f, -700f, 1200f);
        api.addObjective(-3600f, 0f, "nav_buoy");
        api.addObjective(3600f, 0f, "sensor_array");
    }
}
