package data.missions.pla_02_sallyport;

import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.mission.FleetSide;
import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import com.fs.starfarer.api.mission.MissionDefinitionPlugin;

public class MissionDefinition implements MissionDefinitionPlugin {
    public void defineMission(MissionDefinitionAPI api) {
        api.initFleet(FleetSide.PLAYER, "PLS", FleetGoal.ATTACK, false, 5);
        api.initFleet(FleetSide.ENEMY, "HSS", FleetGoal.ATTACK, true);
        api.setFleetTagline(FleetSide.PLAYER, "Sallyport and escorts");
        api.setFleetTagline(FleetSide.ENEMY, "Hegemony detachment");
        api.addBriefingItem("Destroy the Hegemony detachment.");
        api.addBriefingItem("Stay behind your escorts and let the wings do the work.");
        api.addBriefingItem("The lanes light up as each wing launches to port and starboard.");
        api.addBriefingItem("Reserve Deployment puts extra fighters into the air for a short time.");
        api.addToFleet(FleetSide.PLAYER, "pl_sallyport_Strike", FleetMemberType.SHIP, "PLS Kalypso", true);
        api.addToFleet(FleetSide.PLAYER, "hammerhead_Balanced", FleetMemberType.SHIP, "PLS Longstop", false);
        api.addToFleet(FleetSide.PLAYER, "hammerhead_Balanced", FleetMemberType.SHIP, "PLS Tidewall", false);
        api.addToFleet(FleetSide.PLAYER, "eagle_Balanced", FleetMemberType.SHIP, "PLS Harrow", false);
        api.addToFleet(FleetSide.ENEMY, "dominator_Assault", FleetMemberType.SHIP, true);
        api.addToFleet(FleetSide.ENEMY, "enforcer_Assault", FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, "enforcer_Balanced", FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, "enforcer_Assault", FleetMemberType.SHIP, false);
        api.initMap(-9000f, 9000f, -7000f, 7000f);
        api.addNebula(-5200f, 900f, 1300f);
        api.addNebula(5400f, -700f, 1200f);
        api.addObjective(-3600f, 0f, "nav_buoy");
        api.addObjective(3600f, 0f, "sensor_array");
    }
}
