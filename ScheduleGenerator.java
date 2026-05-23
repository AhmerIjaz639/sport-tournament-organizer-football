package Football;

import java.util.*;

public class ScheduleGenerator {

    public static void generateSchedule(Tournament tournament) {
        List<Team> teams = tournament.getTeams();
        List<Venue> venues = tournament.getVenues();
        TournamentType type = tournament.getType();

        if (teams.size() < 2) {
            System.out.println("Not enough teams!");
            return;
        }

        Random rand = new Random();
        Date baseDate = new Date();
        long oneDay = 24 * 60 * 60 * 1000L;

        if (type == TournamentType.ROUND_ROBIN || type == TournamentType.DOUBLE_ROUND_ROBIN) {
            generateRoundRobinSchedule(tournament, teams, venues, baseDate, oneDay, rand, type == TournamentType.DOUBLE_ROUND_ROBIN);
        } else if (type == TournamentType.KNOCKOUT) {
            generateKnockoutSchedule(tournament, teams, venues, baseDate, rand);
        }
    }

    // ROUND ROBIN (Classic Algorithm with Rotation - Circular LinkedList Logic)
    private static void generateRoundRobinSchedule(Tournament tournament, List<Team> teams,
                                               List<Venue> venues, Date baseDate, long oneDay,
                                               Random rand, boolean doubleRR) {
        int n = teams.size();
        List<Team> workingList = new ArrayList<>(teams);


        if (n % 2 == 1) {
            workingList.add(null);
            n++;
        }

        List<Match> matches = new ArrayList<>();
        int totalRounds = n - 1;


        List<Team> rotated = new ArrayList<>(workingList);
        for (int round = 1; round <= totalRounds; round++) {
            Date matchDate = new Date(baseDate.getTime() + (round - 1) * oneDay);

            for (int i = 0; i < n / 2; i++) {
                Team home = rotated.get(i);
                Team away = rotated.get(n - 1 - i);

                if (home != null && away != null) {
                    Venue venue = venues.get(rand.nextInt(venues.size()));
                    matches.add(new Match(home, away, venue, matchDate));
                }
            }


            Team tmp = rotated.remove(rotated.size() - 1);
            rotated.add(1, tmp);
        }

        if (doubleRR) {

            rotated = new ArrayList<>(workingList);
            for (int round = 1; round <= totalRounds; round++) {
                Date matchDate = new Date(baseDate.getTime() + (totalRounds + round - 1) * oneDay);

                for (int i = 0; i < n / 2; i++) {
                    Team home = rotated.get(n - 1 - i);
                    Team away = rotated.get(i);

                    if (home != null && away != null) {
                        Venue venue = venues.get(rand.nextInt(venues.size()));
                        matches.add(new Match(home, away, venue, matchDate));
                    }
                }


                Team tmp = rotated.remove(rotated.size() - 1);
                rotated.add(1, tmp);
            }
        }

        tournament.getScheduledMatches().addAll(matches);
        System.out.println("Round Robin Schedule Generated: " + matches.size() + " matches");
    }

    private static void generateKnockoutSchedule(
            Tournament tournament,
            List<Team> teams,
            List<Venue> venues,
            Date baseDate,
            Random rand) {

        if (teams.size() < 2) return;

        Collections.shuffle(teams, rand);

        List<Match> allMatches = new ArrayList<>();
        Queue<Match> currentRound = new LinkedList<>();

        // ===== FIRST ROUND (Quarter / Round of 16) =====
        for (int i = 0; i < teams.size(); i += 2) {
            Venue venue = venues.get(rand.nextInt(venues.size()));
            Date date = new Date(baseDate.getTime() + i * 86400000L);

            Match match = new Match(teams.get(i), teams.get(i + 1), venue, date);
            match.setMatchName("Match  " + (i / 2 + 1));

            allMatches.add(match);
            currentRound.offer(match);
        }

        int round = 1;

        // ===== NEXT ROUNDS =====
        while (currentRound.size() > 1) {
            Queue<Match> nextRound = new LinkedList<>();
            int matchNo = 1;

            while (!currentRound.isEmpty()) {
                Match m1 = currentRound.poll();
                Match m2 = currentRound.poll();

                Venue venue = venues.get(rand.nextInt(venues.size()));
                Date date = new Date(baseDate.getTime() + (round + 5) * 86400000L);

                Match nextMatch = new Match(null, null, venue, date);

                if (round == 1)
                    nextMatch.setMatchName("Semi Final " + matchNo++);
                else
                    nextMatch.setMatchName("Final");

                m1.setWinnerGoesTo(nextMatch);
                m2.setWinnerGoesTo(nextMatch);

                allMatches.add(nextMatch);
                nextRound.offer(nextMatch);
            }

            currentRound = nextRound;
            round++;
        }

        tournament.getScheduledMatches().addAll(allMatches);
    }



}