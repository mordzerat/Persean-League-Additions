package data.missions.pla_08_triumvirate;

import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.mission.FleetSide;
import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import com.fs.starfarer.api.mission.MissionDefinitionPlugin;

public class MissionDefinition implements MissionDefinitionPlugin {
    public void defineMission(MissionDefinitionAPI api) {
        api.initFleet(FleetSide.PLAYER, "PLS", FleetGoal.ATTACK, false, 5);
        api.initFleet(FleetSide.ENEMY, "HSS", FleetGoal.ATTACK, true);
        api.setFleetTagline(FleetSide.PLAYER, "Triumvirate, Strike fit");
        api.setFleetTagline(FleetSide.ENEMY, "Hegemony assault group");
        api.addBriefingItem("Destroy the assault group.");
        api.addBriefingItem("Expect to lose an outer hull.");
        api.addBriefingItem("After a loss, turn the side that is still intact toward the enemy.");
        api.addToFleet(FleetSide.PLAYER, "pl_triumvirate_Strike", FleetMemberType.SHIP, "PLS Concord", true);
        api.addToFleet(FleetSide.PLAYER, "eagle_Assault", FleetMemberType.SHIP, "PLS Longstop", false);
        api.addToFleet(FleetSide.PLAYER, "hammerhead_Elite", FleetMemberType.SHIP, "PLS Tidewall", false);
        api.addToFleet(FleetSide.ENEMY, "onslaught_Elite", FleetMemberType.SHIP, true);
        api.addToFleet(FleetSide.ENEMY, "dominator_Assault", FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, "dominator_Assault", FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, "enforcer_Assault", FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, "enforcer_Assault", FleetMemberType.SHIP, false);
        api.initMap(-9000f, 9000f, -7000f, 7000f);
        api.addNebula(-5200f, 900f, 1300f);
        api.addNebula(5400f, -700f, 1200f);
        api.addObjective(-3600f, 0f, "nav_buoy");
        api.addObjective(3600f, 0f, "sensor_array");
    }
}
