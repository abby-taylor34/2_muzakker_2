package com.mimicry.Profile;

import java.time.LocalDate;

public class ProfileStatsDTO {

    private Stats stats;
    private Membership membership;

    public ProfileStatsDTO(Stats stats, Membership membership) {
        this.stats = stats;
        this.membership = membership;
    }

    public Stats getStats() { return stats; }
    public Membership getMembership() { return membership; }

    public static class Stats {
        private int totalKills;
        private int totalGamesWon;
        public Stats(int totalKills, int totalGamesWon) {
            this.totalKills = totalKills;
            this.totalGamesWon = totalGamesWon;
        }
        public int getTotalKills() { return totalKills; }
        public int getTotalGamesWon() { return totalGamesWon; }
    }

    public static class Membership {
        private int membershipDays;
        private String status;

        public Membership(int membershipDays, String status) {
            this.membershipDays = membershipDays;
            this.status = status;
        }

        public int getMembershipDays() { return membershipDays; }
        public String getStatus() { return status; }
    }
}
