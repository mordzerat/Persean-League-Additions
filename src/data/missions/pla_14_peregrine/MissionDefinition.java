package data.missions.pla_14_peregrine;

import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.mission.FleetSide;
import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import com.fs.starfarer.api.mission.MissionDefinitionPlugin;

public class MissionDefinition implements MissionDefinitionPlugin {
    public void defineMission(MissionDefinitionAPI api) {
        api.initFleet(FleetSide.PLAYER, "PLS", FleetGoal.ATTACK, false, 5);
        api.initFleet(FleetSide.ENEMY, "HSS", FleetGoal.ATTACK, true);
        api.setFleetTagline(FleetSide.PLAYER, "Peregrine pair and escort");
        api.setFleetTagline(FleetSide.ENEMY, "Hegemony patrol");
        api.addBriefingItem("Destroy the Hegemony patrol.");
        api.addBriefingItem("Your wings must be spread to fire the eight missiles on them.");
        api.addBriefingItem("Stoop folds the wings, throws you forward and loads the rails again.");
        api.addBriefingItem("Strike at the flanks. Dominators turn slowly.");
        api.addToFleet(FleetSide.PLAYER, "pl_peregrine_Breaker", FleetMemberType.SHIP, "PLS Bell and Jess", true);
        api.addToFleet(FleetSide.PLAYER, "pl_peregrine_Hunter", FleetMemberType.SHIP, "PLS Short Lure", false);
        api.addToFleet(FleetSide.PLAYER, "hammerhead_Balanced", FleetMemberType.SHIP, "PLS Tidewall", false);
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
