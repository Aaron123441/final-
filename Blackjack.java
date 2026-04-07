import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class Blackjack {
    private static final int STARTING_MONEY = 1000;
    private static final Random RANDOM = new Random();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int money = STARTING_MONEY;

        System.out.println("Welcome to Blackjack!");
        System.out.println("You start with $" + money + ". Try to beat the dealer!");

        while (money > 0) {
            System.out.println();
            System.out.println("Current money: $" + money);
            int bet = askForBet(scanner, money);

            List<String> deck = createShuffledDeck();
            List<String> playerHand = new ArrayList<>();
            List<String> dealerHand = new ArrayList<>();

            playerHand.add(drawCard(deck));
            dealerHand.add(drawCard(deck));
            playerHand.add(drawCard(deck));
            dealerHand.add(drawCard(deck));

            System.out.println("Dealer shows: " + dealerHand.get(0));
            System.out.println("Your hand: " + handToString(playerHand) + " (" + handValue(playerHand) + ")");

            if (handValue(playerHand) == 21) {
                System.out.println("Blackjack! You win 1.5x your bet.");
                money += (int) Math.round(bet * 1.5);
                System.out.println("New balance: $" + money);
                continue;
            }

            List<List<String>> playerHands = new ArrayList<>();
            List<Integer> handBets = new ArrayList<>();
            playerHands.add(playerHand);
            handBets.add(bet);

            // Check for split
            if (playerHand.size() == 2 && getRank(playerHand.get(0)).equals(getRank(playerHand.get(1))) && money >= bet) {
                System.out.print("Split? (y/n): ");
                String choice = scanner.nextLine().trim().toLowerCase();
                if (choice.equals("y") || choice.equals("yes")) {
                    List<String> hand2 = new ArrayList<>();
                    hand2.add(playerHand.remove(1));
                    playerHand.add(drawCard(deck));
                    hand2.add(drawCard(deck));
                    playerHands.add(hand2);
                    handBets.add(bet);
                    System.out.println("Hand 1: " + handToString(playerHands.get(0)) + " (" + handValue(playerHands.get(0)) + ")");
                    System.out.println("Hand 2: " + handToString(playerHands.get(1)) + " (" + handValue(playerHands.get(1)) + ")");
                }
            }

            // Play each hand
            for (int i = 0; i < playerHands.size(); i++) {
                List<String> currentHand = playerHands.get(i);
                int currentBet = handBets.get(i);
                System.out.println("\nPlaying Hand " + (i + 1) + ": " + handToString(currentHand) + " (" + handValue(currentHand) + ") Bet: $" + currentBet);

                while (true) {
                    if (handValue(currentHand) > 21) {
                        System.out.println("Bust! Hand " + (i + 1) + " loses.");
                        money -= currentBet;
                        break;
                    }
                    System.out.print("Hit, stand, or double down? (h/s/d): ");
                    String choice = scanner.nextLine().trim().toLowerCase();
                    if (choice.equals("h") || choice.equals("hit")) {
                        currentHand.add(drawCard(deck));
                        System.out.println("You draw: " + currentHand.get(currentHand.size() - 1));
                        System.out.println("Hand " + (i + 1) + ": " + handToString(currentHand) + " (" + handValue(currentHand) + ")");
                    } else if (choice.equals("s") || choice.equals("stand")) {
                        break;
                    } else if (choice.equals("d") || choice.equals("double")) {
                        if (money >= currentBet) {
                            handBets.set(i, currentBet * 2);
                            currentHand.add(drawCard(deck));
                            System.out.println("You double down and draw: " + currentHand.get(currentHand.size() - 1));
                            System.out.println("Hand " + (i + 1) + ": " + handToString(currentHand) + " (" + handValue(currentHand) + ")");
                            break;
                        } else {
                            System.out.println("Not enough money to double down.");
                        }
                    } else {
                        System.out.println("Please enter 'h' to hit, 's' to stand, or 'd' to double down.");
                    }
                }
            }

            if (handValue(playerHand) > 21) {
                System.out.println("New balance: $" + money);
                continue;
            }

            double difficulty = computeDifficulty(money);
            int dealerStandThreshold = computeDealerThreshold(difficulty);
            boolean dealerHitsSoft17 = difficulty > 1.2;
            System.out.println("Difficulty level: " + difficultyLabel(difficulty) + " (dealer stands at " + dealerStandThreshold + ")");

            System.out.println("Dealer hand: " + handToString(dealerHand) + " (" + handValue(dealerHand) + ")");
            while (true) {
                int dealerValue = handValue(dealerHand);
                if (dealerValue > 21) {
                    System.out.println("Dealer busts! You win.");
                    for (int i = 0; i < playerHands.size(); i++) {
                        if (handValue(playerHands.get(i)) <= 21) {
                            money += handBets.get(i);
                        }
                    }
                    break;
                }
                if (dealerValue >= dealerStandThreshold && !(dealerHitsSoft17 && dealerValue == 17 && hasSoft17(dealerHand))) {
                    break;
                }
                String card = drawCard(deck);
                dealerHand.add(card);
                System.out.println("Dealer draws: " + card + " -> " + handValue(dealerHand));
            }

            int dealerValue = handValue(dealerHand);
            System.out.println("Final dealer hand: " + handToString(dealerHand) + " (" + dealerValue + ")");

            for (int i = 0; i < playerHands.size(); i++) {
                List<String> hand = playerHands.get(i);
                int handBet = handBets.get(i);
                int playerValue = handValue(hand);
                System.out.println("Hand " + (i + 1) + ": " + handToString(hand) + " (" + playerValue + ")");

                if (playerValue > 21) {
                    // already handled
                    continue;
                }
                if (dealerValue > 21 || playerValue > dealerValue) {
                    System.out.println("Hand " + (i + 1) + " wins!");
                    money += handBet;
                } else if (playerValue < dealerValue) {
                    System.out.println("Hand " + (i + 1) + " loses.");
                    money -= handBet;
                } else {
                    System.out.println("Hand " + (i + 1) + " pushes.");
                }
            }

            System.out.println("New balance: $" + money);
            if (money <= 0) {
                System.out.println("You're out of money. Game over.");
                break;
            }

            System.out.print("Play another round? (y/n): ");
            String again = scanner.nextLine().trim().toLowerCase();
            if (!again.equals("y") && !again.equals("yes")) {
                break;
            }
        }

        System.out.println("Thanks for playing Blackjack!");
        scanner.close();
    }

    private static int askForBet(Scanner scanner, int money) {
        while (true) {
            System.out.print("Enter your bet amount: ");
            String line = scanner.nextLine().trim();
            try {
                int bet = Integer.parseInt(line);
                if (bet <= 0) {
                    System.out.println("Bet must be positive.");
                } else if (bet > money) {
                    System.out.println("You cannot bet more than you have.");
                } else {
                    return bet;
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static List<String> createShuffledDeck() {
        String[] ranks = {"2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K", "A"};
        String[] suits = {"♠", "♥", "♦", "♣"};
        List<String> deck = new ArrayList<>();
        for (String rank : ranks) {
            for (String suit : suits) {
                deck.add(rank + suit);
            }
        }
        Collections.shuffle(deck, RANDOM);
        return deck;
    }

    private static String drawCard(List<String> deck) {
        return deck.remove(deck.size() - 1);
    }

    private static int handValue(List<String> hand) {
        int sum = 0;
        int aces = 0;
        for (String card : hand) {
            String rank = card.substring(0, card.length() - 1);
            if (rank.equals("A")) {
                aces++;
                sum += 11;
            } else if (rank.equals("K") || rank.equals("Q") || rank.equals("J")) {
                sum += 10;
            } else {
                sum += Integer.parseInt(rank);
            }
        }
        while (sum > 21 && aces > 0) {
            sum -= 10;
            aces--;
        }
        return sum;
    }

    private static boolean hasSoft17(List<String> hand) {
        int sum = 0;
        int aces = 0;
        for (String card : hand) {
            String rank = card.substring(0, card.length() - 1);
            if (rank.equals("A")) {
                aces++;
                sum += 11;
            } else if (rank.equals("K") || rank.equals("Q") || rank.equals("J")) {
                sum += 10;
            } else {
                sum += Integer.parseInt(rank);
            }
        }
        return aces > 0 && sum == 17;
    }

    private static double computeDifficulty(int money) {
        double difficulty = 1.0 + (money - STARTING_MONEY) / 1000.0;
        return Math.max(0.5, Math.min(difficulty, 2.0));
    }

    private static int computeDealerThreshold(double difficulty) {
        int threshold = (int) Math.round(17 + (difficulty - 1) * 2);
        return Math.max(15, Math.min(threshold, 19));
    }

    private static String difficultyLabel(double difficulty) {
        if (difficulty <= 0.25) return "Very Easy";
        if (difficulty <= 0.50) return "Easy";
        if (difficulty <= 1.00) return "Normal";
        if (difficulty <= 1.25) return "Hard";
        if (difficulty <= 1.50) return "kinda Harder";
        if (difficulty <= 3.00) return "Super Hard";
        return "monster";
    }

    private static String handToString(List<String> hand) {
        return String.join(" ", hand);
    }

    private static String getRank(String card) {
        return card.substring(0, card.length() - 1);
    }
}
