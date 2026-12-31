package data.missions.pla_01_petard;

import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.mission.FleetSide;
import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import com.fs.starfarer.api.mission.MissionDefinitionPlugin;

public class MissionDefinition implements MissionDefinitionPlugin {
    public void defineMission(MissionDefinitionAPI api) {
        api.initFleet(FleetSide.PLAYER, "PLS", FleetGoal.ATTACK, false, 5);
        api.initFleet(FleetSide.ENEMY, "HSS", FleetGoal.ATTACK, true);
        api.setFleetTagline(FleetSide.PLAYER, "Petard flight");
        api.setFleetTagline(FleetSide.ENEMY, "Hegemony cruiser patrol");
        api.addBriefingItem("Destroy the Hegemony patrol.");
        api.addBriefingItem("The torpedo flies straight and does not track. Point the ship, then fire.");
        api.addBriefingItem("Drive the target's shield down before you let go. The Vigilance and the Brawler are there to help.");
        api.addBriefingItem("The cradle is empty after launch. The next round takes 80 seconds.");
        api.addToFleet(FleetSide.PLAYER, "pl_petard_Breacher", FleetMemberType.SHIP, "PLS Salamander", true);
        api.addToFleet(FleetSide.PLAYER, "pl_petard_Escort", FleetMemberType.SHIP, "PLS Longstop", false);
        api.addToFleet(FleetSide.PLAYER, "vigilance_Support1", FleetMemberType.SHIP, "PLS Tidewall", false);
        api.addToFleet(FleetSide.PLAYER, "brawler_Support", FleetMemberType.SHIP, "PLS Harrow", false);
        api.addToFleet(FleetSide.ENEMY, "dominator_Assault", FleetMemberType.SHIP, true);
        api.addToFleet(FleetSide.ENEMY, "enforcer_Balanced", FleetMemberType.SHIP, false);
        api.initMap(-9000f, 9000f, -7000f, 7000f);
        api.addNebula(-5200f, 900f, 1300f);
        api.addNebula(5400f, -700f, 1200f);
        api.addObjective(-3600f, 0f, "nav_buoy");
        api.addObjective(3600f, 0f, "sensor_array");
    }
}
