package data.missions.pla_11_caracole;

import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.mission.FleetSide;
import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import com.fs.starfarer.api.mission.MissionDefinitionPlugin;

public class MissionDefinition implements MissionDefinitionPlugin {
    public void defineMission(MissionDefinitionAPI api) {
        api.initFleet(FleetSide.PLAYER, "PLS", FleetGoal.ATTACK, false, 5);
        api.initFleet(FleetSide.ENEMY, "", FleetGoal.ATTACK, true);
        api.setFleetTagline(FleetSide.PLAYER, "Caracole squadron");
        api.setFleetTagline(FleetSide.ENEMY, "Unknown contacts");
        api.addBriefingItem("Destroy all contacts.");
        api.addBriefingItem("The large ones are as fast as you but have a shorter reach. Use Wheel About to keep your distance.");
        api.addBriefingItem("The small ones are faster than you. Kill them first.");
        api.addBriefingItem("Put every gun on one target at a time, and watch the map edge behind you.");
        api.addToFleet(FleetSide.PLAYER, "pl_caracole_Skirmish", FleetMemberType.SHIP, "PLS Parthia", true);
        api.addToFleet(FleetSide.PLAYER, "pl_caracole_Harrier", FleetMemberType.SHIP, "PLS Longstop", false);
        api.addToFleet(FleetSide.PLAYER, "pl_caracole_Harrier", FleetMemberType.SHIP, "PLS Tidewall", false);
        api.addToFleet(FleetSide.ENEMY, "standoff_unit_Type300", FleetMemberType.SHIP, true);
        api.addToFleet(FleetSide.ENEMY, "standoff_unit_Type300", FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, "standoff_unit_Type300", FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, "standoff_unit_Type300", FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, "standoff_unit_Type300", FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, "assault_unit_Type200", FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, "assault_unit_Type201", FleetMemberType.SHIP, false);
        api.initMap(-9000f, 9000f, -7000f, 7000f);
        api.addNebula(-5200f, 900f, 1300f);
        api.addNebula(5400f, -700f, 1200f);
        api.addObjective(-3600f, 0f, "nav_buoy");
        api.addObjective(3600f, 0f, "sensor_array");
    }
}
