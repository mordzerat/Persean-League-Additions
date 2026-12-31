package data.scripts.campaign;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignClockAPI;
import com.fs.starfarer.api.campaign.FleetDataAPI;
import com.fs.starfarer.api.campaign.PlayerMarketTransaction;
import com.fs.starfarer.api.campaign.PlayerMarketTransaction.ShipSaleInfo;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.econ.SubmarketAPI;
import com.fs.starfarer.api.campaign.listeners.ColonyInteractionListener;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.Submarkets;
import com.fs.starfarer.api.util.Misc;
import java.util.Iterator;
import java.util.Random;

/**
 * Puts the Alcazar on sale. The hull is tagged no_sell, so the game never puts it on a market or offers it through a
 * contact or a mission. The only place to buy one is a League military market, while the player holds a League commission.
 * The game's own rule for capital ships there still applies on top (cooperative standing and a commission), and it blocks
 * the purchase if the commission ends while a hull is in stock. League fleets fly the ship, and its blueprint can be found.
 */
public class AlcazarOffer implements ColonyInteractionListener {
    public static final String HULL = "pl_alcazar";
    public static final String SOLD = "$pl_additions_alcazarSold";
    /** Chance per month, for each League military market. */
    public static final float CHANCE = 0.34f;
    /** Days before the same market offers another one. */
    public static final float RESTOCK_DAYS = 90f;

    public void reportPlayerOpenedMarketAndCargoUpdated(MarketAPI market) {
        if (market == null || !Factions.PERSEAN.equals(market.getFactionId())) return;
        if (!Factions.PERSEAN.equals(Misc.getCommissionFactionId())) return;
        SubmarketAPI military = market.getSubmarket(Submarkets.GENERIC_MILITARY);
        if (military == null || military.getCargo() == null) return;
        FleetDataAPI stock = military.getCargo().getMothballedShips();
        if (stock == null || market.getMemoryWithoutUpdate().getBoolean(SOLD) || !offered(market)) return;
        Iterator it = stock.getMembersListCopy().iterator();
        while (it.hasNext()) {
            if (isAlcazar((FleetMemberAPI) it.next())) return;
        }
        FleetMemberAPI ship = Global.getFactory().createFleetMember(FleetMemberType.SHIP, HULL + "_Hull");
        ship.getRepairTracker().setMothballed(true);
        ship.getRepairTracker().setCR(0.5f);
        stock.addFleetMember(ship);
    }

    /** The same answer all month, so that leaving and coming back does not roll again. */
    private boolean offered(MarketAPI market) {
        CampaignClockAPI clock = Global.getSector().getClock();
        String key = Global.getSector().getSeedString() + market.getId() + (clock.getCycle() * 12 + clock.getMonth());
        Random random = new Random(key.hashCode() * 2654435761L);
        random.nextInt();
        return random.nextFloat() < CHANCE;
    }

    private boolean isAlcazar(FleetMemberAPI member) {
        return HULL.equals(member.getHullSpec().getBaseHullId());
    }

    public void reportPlayerMarketTransaction(PlayerMarketTransaction transaction) {
        if (transaction == null || transaction.getMarket() == null || transaction.getSubmarket() == null) return;
        if (!Submarkets.GENERIC_MILITARY.equals(transaction.getSubmarket().getSpecId())) return;
        Iterator it = transaction.getShipsBought().iterator();
        while (it.hasNext()) {
            if (isAlcazar(((ShipSaleInfo) it.next()).getMember())) {
                transaction.getMarket().getMemoryWithoutUpdate().set(SOLD, Boolean.TRUE, RESTOCK_DAYS);
            }
        }
    }

    public void reportPlayerOpenedMarket(MarketAPI market) {}

    public void reportPlayerClosedMarket(MarketAPI market) {}
}
