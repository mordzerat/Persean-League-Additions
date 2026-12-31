package data.missions.pla_07_culverin;

import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.mission.FleetSide;
import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import com.fs.starfarer.api.mission.MissionDefinitionPlugin;

public class MissionDefinition implements MissionDefinitionPlugin {
    public void defineMission(MissionDefinitionAPI api) {
        api.initFleet(FleetSide.PLAYER, "PLS", FleetGoal.ATTACK, false, 5);
        api.initFleet(FleetSide.ENEMY, "TTS", FleetGoal.ATTACK, true);
        api.setFleetTagline(FleetSide.PLAYER, "Culverin, Breaker fit");
        api.setFleetTagline(FleetSide.ENEMY, "Tri-Tachyon hunter group");
        api.addBriefingItem("Destroy the hunter group.");
        api.addBriefingItem("Expect the fast cruisers to go for your stern.");
        api.addBriefingItem("Two flak turrets and one small turret cover it. Your escorts have to do the rest.");
        api.addToFleet(FleetSide.PLAYER, "pl_culverin_Breaker", FleetMemberType.SHIP, "PLS Long Argument", true);
        api.addToFleet(FleetSide.PLAYER, "hammerhead_Balanced", FleetMemberType.SHIP, "PLS Longstop", false);
        api.addToFleet(FleetSide.PLAYER, "monitor_Escort", FleetMemberType.SHIP, "PLS Tidewall", false);
        api.addToFleet(FleetSide.ENEMY, "aurora_Balanced", FleetMemberType.SHIP, true);
        api.addToFleet(FleetSide.ENEMY, "fury_Attack", FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, "medusa_Attack", FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, "medusa_Attack", FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, "hyperion_Attack", FleetMemberType.SHIP, false);
        api.initMap(-9000f, 9000f, -7000f, 7000f);
        api.addNebula(-5200f, 900f, 1300f);
        api.addNebula(5400f, -700f, 1200f);
        api.addObjective(-3600f, 0f, "nav_buoy");
        api.addObjective(3600f, 0f, "sensor_array");
    }
}
