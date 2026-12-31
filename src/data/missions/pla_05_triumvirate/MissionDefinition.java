package data.missions.pla_05_triumvirate;

import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.mission.FleetSide;
import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import com.fs.starfarer.api.mission.MissionDefinitionPlugin;

public class MissionDefinition implements MissionDefinitionPlugin {
    public void defineMission(MissionDefinitionAPI api) {
        api.initFleet(FleetSide.PLAYER, "PLS", FleetGoal.ATTACK, false, 5);
        api.initFleet(FleetSide.ENEMY, "HSS", FleetGoal.ATTACK, true);
        api.setFleetTagline(FleetSide.PLAYER, "Triumvirate and escorts");
        api.setFleetTagline(FleetSide.ENEMY, "Hegemony battle line");
        api.addBriefingItem("Destroy the Hegemony battle line.");
        api.addBriefingItem("You control the center hull. The outer hulls aim and fire by themselves.");
        api.addBriefingItem("The shield covers the outer hulls only on the side it faces.");
        api.addBriefingItem("An outer hull that is destroyed breaks off, taking its guns with it. The center hull fights on, but slower.");
        api.addToFleet(FleetSide.PLAYER, "pl_triumvirate_Line", FleetMemberType.SHIP, "PLS Concord", true);
        api.addToFleet(FleetSide.PLAYER, "hammerhead_Balanced", FleetMemberType.SHIP, "PLS Longstop", false);
        api.addToFleet(FleetSide.PLAYER, "hammerhead_Balanced", FleetMemberType.SHIP, "PLS Tidewall", false);
        api.addToFleet(FleetSide.PLAYER, "eagle_Balanced", FleetMemberType.SHIP, "PLS Harrow", false);
        api.addToFleet(FleetSide.ENEMY, "onslaught_Standard", FleetMemberType.SHIP, true);
        api.addToFleet(FleetSide.ENEMY, "dominator_Assault", FleetMemberType.SHIP, false);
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
