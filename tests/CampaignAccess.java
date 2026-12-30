// Runs the mod's own sales script and the game's own military market rules. Only the campaign around them is simulated.
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.*;
import com.fs.starfarer.api.campaign.impl.items.ShipBlueprintItemPlugin;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.combat.ShipHullSpecAPI;
import com.fs.starfarer.api.fleet.*;
import com.fs.starfarer.api.impl.campaign.ids.*;
import com.fs.starfarer.api.impl.campaign.submarkets.MilitarySubmarketPlugin;
import data.scripts.campaign.AlcazarOffer;
import java.lang.reflect.Proxy;
import java.util.*;
import java.util.function.BiFunction;

class CampaignAccess {
    static String commission, owner, created;
    static RepLevel standing;
    static int month;
    static boolean military, sold;
    static final List<FleetMemberAPI> stock = new ArrayList<>();

    static <T> T mock(Class<T> type, BiFunction<String, Object[], Object> handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                (self, method, args) -> handler.apply(method.getName(), args)));
    }

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }

    static final List<ShipHullSpecAPI> hulls = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        ShipHullSpecAPI hull = mock(ShipHullSpecAPI.class, (k, a) -> switch (k) {
            case "getBaseHullId", "getHullId" -> AlcazarOffer.HULL;
            case "getHullSize" -> HullSize.valueOf(args[0]);
            default -> null;
        });
        RepairTrackerAPI repairs = mock(RepairTrackerAPI.class, (k, a) -> null);
        FleetMemberAPI ship = mock(FleetMemberAPI.class, (k, a) -> switch (k) {
            case "getHullSpec" -> hull;
            case "getRepairTracker" -> repairs;
            case "getFleetPointCost" -> Integer.parseInt(args[1]);
            default -> null;
        });
        MemoryAPI captain = mock(MemoryAPI.class, (k, a) -> k.equals("getString") && MemFlags.FCM_FACTION.equals(a[0]) ? commission : null);
        CharacterDataAPI player = mock(CharacterDataAPI.class, (k, a) -> k.equals("getMemoryWithoutUpdate") ? captain : null);
        FactionAPI league = mock(FactionAPI.class, (k, a) -> switch (k) {
            case "getId" -> Factions.PERSEAN;
            case "getCustomBoolean" -> Factions.CUSTOM_OFFERS_COMMISSIONS.equals(a[0]);
            case "getRelationshipLevel" -> standing;
            default -> null;
        });
        CampaignClockAPI clock = mock(CampaignClockAPI.class, (k, a) -> k.equals("getCycle") ? 206 + month / 12 : k.equals("getMonth") ? 1 + month % 12 : null);
        Global.setSettings(mock(SettingsAPI.class, (k, a) -> switch (k) {
            case "getBoolean" -> true;
            case "getFloat" -> 1f;
            case "getInt" -> 1;
            case "getAllShipHullSpecs" -> new ArrayList<>(hulls);
            case "getColor" -> java.awt.Color.WHITE;
            case "getCurrentState" -> GameState.CAMPAIGN;
            default -> null;
        }));
        Global.setFactory(mock(FactoryAPI.class, (k, a) -> { if (!k.equals("createFleetMember")) return null; created = (String) a[1]; return ship; }));
        Global.setSector(mock(SectorAPI.class, (k, a) -> switch (k) {
            case "getCharacterData" -> player;
            case "getClock" -> clock;
            case "getSeedString" -> "MN-6220161374455595110";
            case "isExtMode" -> false;
            case "getFaction" -> league;
            default -> null;
        }));
        FleetDataAPI hangar = mock(FleetDataAPI.class, (k, a) -> {
            if (k.equals("addFleetMember")) stock.add((FleetMemberAPI) a[0]);
            return k.equals("getMembersListCopy") ? new ArrayList<>(stock) : null;
        });
        CargoAPI cargo = mock(CargoAPI.class, (k, a) -> k.equals("getMothballedShips") ? hangar : null);
        SubmarketAPI desk = mock(SubmarketAPI.class, (k, a) -> switch (k) {
            case "getCargo" -> cargo;
            case "getFaction" -> league;
            case "getSpecId" -> Submarkets.GENERIC_MILITARY;
            default -> null;
        });
        MemoryAPI notes = mock(MemoryAPI.class, (k, a) -> {
            if (k.equals("set")) { check(a.length == 3 && (Float) a[2] == AlcazarOffer.RESTOCK_DAYS, "sale must expire"); sold = true; }
            return k.equals("getBoolean") ? (Object) sold : null;
        });
        AlcazarOffer offer = new AlcazarOffer();
        int offers = 0, visits = 0;
        for (String world : new String[]{"kazeron", "fikenhild", "laicaille_habitat"}) {
            MarketAPI market = mock(MarketAPI.class, (k, a) -> switch (k) {
                case "getId" -> world;
                case "getFactionId" -> owner;
                case "getSubmarket" -> military && Submarkets.GENERIC_MILITARY.equals(a[0]) ? desk : null;
                case "getMemoryWithoutUpdate" -> notes;
                default -> null;
            });
            for (String employer : new String[]{null, Factions.HEGEMONY, Factions.PERSEAN})
                for (String flag : new String[]{Factions.PERSEAN, Factions.INDEPENDENT, Factions.PIRATES})
                    for (int desks = 0; desks < 2; desks++)
                        for (month = 0; month < 600; month++) {
                            commission = employer; owner = flag; military = desks == 1; sold = false; stock.clear();
                            offer.reportPlayerOpenedMarketAndCargoUpdated(market);
                            boolean may = Factions.PERSEAN.equals(employer) && Factions.PERSEAN.equals(flag) && military;
                            int first = stock.size();
                            check(may || first == 0, "offered to the wrong captain or at the wrong market");
                            if (may) { visits++; offers += first; }
                            offer.reportPlayerOpenedMarketAndCargoUpdated(market);
                            check(stock.size() == first && first < 2, "a second visit changed the stock");
                            if (first == 0) continue;
                            check((AlcazarOffer.HULL + "_Hull").equals(created), "wrong hull");
                            var deal = new PlayerMarketTransaction(market, desk, CampaignUIAPI.CoreUITradeMode.OPEN);
                            deal.getShipsBought().add(new PlayerMarketTransaction.ShipSaleInfo(ship, 1f));
                            offer.reportPlayerMarketTransaction(deal);
                            stock.clear();
                            offer.reportPlayerOpenedMarketAndCargoUpdated(market);
                            check(sold && stock.isEmpty(), "offered again right after a sale");
                        }
        }
        float share = offers / (float) visits;
        check(Math.abs(share - AlcazarOffer.CHANCE) < 0.05f, "offer rate " + share);

        MilitarySubmarketPlugin counter = new MilitarySubmarketPlugin();
        counter.init(desk);
        int decisions = 0;
        for (String employer : new String[]{null, Factions.HEGEMONY, Factions.PERSEAN})
            for (RepLevel level : RepLevel.values()) {
                commission = employer; standing = level;
                boolean allowed = Factions.PERSEAN.equals(employer) && level.isAtWorst(RepLevel.COOPERATIVE);
                check(allowed != counter.isIllegalOnSubmarket(ship, SubmarketPlugin.TransferAction.PLAYER_BUY), employer + " " + level);
                decisions++;
            }
        int found = 0;
        for (int i = 3; i < args.length; i++) {
            String[] row = args[i].split("=");
            var tags = Set.of(row[1].split(",\\s*"));
            hulls.clear();
            hulls.add(mock(ShipHullSpecAPI.class, (k, a) -> k.equals("getHullId") ? row[0] : k.equals("hasTag") ? (Object) tags.contains(a[0]) : k.equals("getRarity") ? (Object) 1f : null));
            check(row[0].equals(new ShipBlueprintItemPlugin().resolveDropParamsToSpecificItemData(args[2], new Random(47))), row[0] + " has no blueprint drop");
            found++;
        }
        System.out.printf("PASS %d individual blueprints can be found%n", found);
        System.out.printf("PASS Alcazar offered in %d of %d months to commissioned captains and never to others, %d purchase decisions%n", offers, visits, decisions);
    }
}
