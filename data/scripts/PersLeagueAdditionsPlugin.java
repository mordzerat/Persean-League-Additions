package data.scripts;

import com.fs.starfarer.api.BaseModPlugin;
import com.fs.starfarer.api.Global;
import data.scripts.campaign.AlcazarOffer;

public class PersLeagueAdditionsPlugin extends BaseModPlugin {
    public void onGameLoad(boolean newGame) {
        // Transient, so nothing of this script is written into the save.
        Global.getSector().getListenerManager().addListener(new AlcazarOffer(), true);
    }
}
