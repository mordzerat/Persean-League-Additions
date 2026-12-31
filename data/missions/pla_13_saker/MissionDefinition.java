package data.missions.pla_13_saker;

import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.mission.FleetSide;
import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import com.fs.starfarer.api.mission.MissionDefinitionPlugin;

public class MissionDefinition implements MissionDefinitionPlugin {
    public void defineMission(MissionDefinitionAPI api) {
        api.initFleet(FleetSide.PLAYER, "PLS", FleetGoal.ATTACK, false, 5);
        api.initFleet(FleetSide.ENEMY, "HSS", FleetGoal.ATTACK, true);
        api.setFleetTagline(FleetSide.PLAYER, "Saker and escorts");
        api.setFleetTagline(FleetSide.ENEMY, "Hegemony battle group");
        api.addBriefingItem("Destroy the Hegemony battle group.");
        api.addBriefingItem("The twin guns are fixed forward and fire in turn. Hold the trigger to keep the beam rocking.");
        api.addBriefingItem("Accelerated Ammo Feeder doubles the pace of the guns.");
        api.addBriefingItem("The waist glows hotter as your flux climbs.");
        api.addToFleet(FleetSide.PLAYER, "pl_saker_Bombardier", FleetMemberType.SHIP, "PLS Hierofalcon", true);
        api.addToFleet(FleetSide.PLAYER, "hammerhead_Balanced", FleetMemberType.SHIP, "PLS Longstop", false);
        api.addToFleet(FleetSide.PLAYER, "sunder_Assault", FleetMemberType.SHIP, "PLS Tidewall", false);
        api.addToFleet(FleetSide.ENEMY, "dominator_Assault", FleetMemberType.SHIP, true);
        api.addToFleet(FleetSide.ENEMY, "enforcer_Assault", FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, "enforcer_Balanced", FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, "lasher_CS", FleetMemberType.SHIP, false);
        api.initMap(-9000f, 9000f, -7000f, 7000f);
        api.addNebula(-5200f, 900f, 1300f);
        api.addNebula(5400f, -700f, 1200f);
        api.addObjective(-3600f, 0f, "nav_buoy");
        api.addObjective(3600f, 0f, "sensor_array");
    }
}
