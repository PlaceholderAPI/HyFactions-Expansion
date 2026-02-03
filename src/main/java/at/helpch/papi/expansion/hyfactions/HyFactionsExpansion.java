package at.helpch.papi.expansion.hyfactions;

import at.helpch.placeholderapi.PlaceholderAPI;
import at.helpch.placeholderapi.expansion.PlaceholderExpansion;
import at.helpch.placeholderapi.expansion.Relational;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.kaws.hyfaction.api.HyfactionApi;
import com.kaws.hyfaction.api.PlayerFactionInfo;
import com.kaws.hyfaction.claim.ClaimManager;
import com.kaws.hyfaction.claim.faction.FactionInfo;
import com.kaws.hyfaction.claim.party.PartyInfo;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.awt.*;
import java.text.DecimalFormat;
import java.util.Optional;
import java.util.UUID;

public class HyFactionsExpansion extends PlaceholderExpansion implements Relational {
    private static final DecimalFormat TWO_DECIMAL = new DecimalFormat("0.00");
    private static final ClaimManager CLAIM_MANAGER = ClaimManager.getInstance();

    @Override
    public @NotNull String getIdentifier() {
        return "factions";
    }

    @Override
    public @NotNull String getAuthor() {
        return "HelpChat";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0.0";
    }

    @Override
    public @Nullable String getRequiredPlugin() {
        return "Kaws:Hyfaction";
    }

    @Override
    public String onPlaceholderRequest(final PlayerRef one, final PlayerRef two, final String identifier) {
        final FactionInfo facOne = CLAIM_MANAGER.getFactionFromPlayer(one.getUuid());
        final FactionInfo facTwo = CLAIM_MANAGER.getFactionFromPlayer(two.getUuid());

        if (facOne == null || facTwo == null) {
            return null;
        }

        return switch (identifier) {
            case "relation" -> facOne.getRelation(facTwo.getId());
            case "relation_color" -> switch (facOne.getRelation(facTwo.getId())) {
                    case "ally" -> "green";
                    case "neutral" -> "white";
                    case "enemy" -> "red";
                    default -> null;
                };
            default -> null;
        };
    }

    @Override
    public @Nullable String onPlaceholderRequest(final PlayerRef player, @NotNull final String params) {
        final PlayerFactionInfo factionInfo = HyfactionApi.getPlayerAndFaction(player.getUuid());

        switch (params) {
            case "player_has_faction":
                return PlaceholderAPI.booleanValue(factionInfo.hasFaction());
            case "player_faction":
                return Optional.ofNullable(factionInfo.getFactionName()).orElse("");
            case "player_faction_id":
                return Optional.ofNullable(factionInfo.getFactionId()).map(UUID::toString).orElse("");
            case "player_faction_rank":
                return Optional.ofNullable(factionInfo.getRank()).orElse("");
            case "player_power":
                return String.valueOf(CLAIM_MANAGER.getPlayerNameTracker().getPlayerPower(player.getUuid()));
        }

        final PartyInfo party = CLAIM_MANAGER.getPartyFromPlayer(player.getUuid());

        if (party != null) {
            switch (params) {
                case "party_color":
                    return String.valueOf(party.getColor());
                case "party_name":
                    return party.getName();
                case "party_id":
                    return party.getId().toString();
                case "party_description":
                    return party.getDescription();
                case "party_created":
                    return party.getCreatedTracked().getDate();
                case "party_max_claims":
                    return String.valueOf(party.getMaxClaimAmount());
                case "party_claims":
                    return String.valueOf(CLAIM_MANAGER.getAmountOfClaims(party));
                case "party_members":
                    return String.valueOf(party.getMembers().length);
                case "party_owner_id":
                    return party.getOwner().toString();
                case "party_owner_name":
                    return CLAIM_MANAGER.getPlayerNameTracker().getPlayerName(party.getOwner());
            }
        }

        final FactionInfo faction = CLAIM_MANAGER.getFactionById(factionInfo.getFactionId());

        if (faction != null) {
            switch (params) {
                case "faction_home_dimension":
                    return faction.getHomeDimension();
                case "faction_home_x":
                    return twoDec(faction.getHomeX());
                case "faction_home_y":
                    return twoDec(faction.getHomeY());
                case "faction_home_z":
                    return twoDec(faction.getHomeZ());
                case "faction_home_coords":
                    return twoDec(faction.getHomeX()) + " " + twoDec(faction.getHomeY()) + " " + twoDec(faction.getHomeZ());
                case "faction_home_yaw":
                    return twoDec(faction.getHomeYaw());
                case "faction_home_pitch":
                    return twoDec(faction.getHomePitch());
                case "faction_color":
                    return String.valueOf(faction.getColor());
                case "faction_description":
                    return faction.getDescription();
                case "faction_max_claims":
                    return String.valueOf(faction.getMaxClaims());
                case "faction_owner_id":
                    return faction.getOwner().toString();
                case "faction_owner_name":
                    return CLAIM_MANAGER.getPlayerNameTracker().getPlayerName(faction.getOwner());
                case "faction_created":
                    return faction.getCreatedTracked().getDate();
                case "faction_members":
                    return String.valueOf(faction.getMembers().length);
                case "faction_relations":
                    return String.valueOf(faction.getRelations().size());
                case "faction_allies":
                    return String.valueOf(faction.getRelations().values().stream().filter("ally"::equals).count());
                case "faction_neutrals":
                    return String.valueOf(faction.getRelations().values().stream().filter("neutral"::equals).count());
                case "faction_enemies":
                    return String.valueOf(faction.getRelations().values().stream().filter("enemy"::equals).count());
                case "faction_claims":
                    return String.valueOf(CLAIM_MANAGER.getAmountOfClaims(faction));
                case "faction_total_power":
                    return String.valueOf(faction.getTotalPower());
            }
        }

        return null;
    }

    @NotNull
    private static String twoDec(final double num) {
        return TWO_DECIMAL.format(num);
    }
}
