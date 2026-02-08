import java.util.*;

// ===== ENUMS =====
enum Item {
    POTION
}

// ===== ABSTRACT BASE CLASS =====
abstract class Character {
    protected String name;
    protected int health;
    protected int maxHealth;
    protected int attack;
    protected Random rand = new Random();

    public Character(String name, int health, int attack) {
        this.name = name;
        this.health = health;
        this.maxHealth = health;
        this.attack = attack;
    }

    public void takeDamage(int amount) {
        health = Math.max(0, health - amount);
    }

    protected int rollDamage() {
        return attack + rand.nextInt(5);
    }

    public boolean isAlive() {
        return health > 0;
    }

    public void displayStatus() {
        System.out.println(name + " HP: " + health + "/" + maxHealth);
    }

    public abstract void takeTurn(Character opponent);
}

// ===== PLAYER CLASS =====
abstract class Player extends Character {
    protected EnumMap<Item, Integer> inventory = new EnumMap<>(Item.class);
    protected int resource;
    protected int maxResource;

    public Player(String name, int health, int attack, int resource) {
        super(name, health, attack);
        this.resource = resource;
        this.maxResource = resource;
        inventory.put(Item.POTION, 2);
    }

    public void regenerateResource() {
        resource = Math.min(maxResource, resource + 2);
    }

    // Potions heal 50 for everyone
    public void heal() {
        int potions = inventory.get(Item.POTION);
        if (potions > 0) {
            health = Math.min(maxHealth, health + 50);
            inventory.put(Item.POTION, potions - 1);
            System.out.println(name + " uses a potion.");
        } else {
            System.out.println("No potions left.");
        }
    }

    public void displayResources() {
        System.out.println("Resource: " + resource + "/" + maxResource);
    }

    public abstract void specialAbility(Character enemy);
}

// ===== WARRIOR =====
class Warrior extends Player {
    public Warrior(String name) {
        super(name, 100, 13, 10); // Reduced HP and attack
    }

    @Override
    public void takeDamage(int amount) {
        int reduced = (int)(amount * 0.8); // Reduced armor effectiveness
        System.out.println("Armor reduces the damage.");
        super.takeDamage(reduced);
    }

    @Override
    public void takeTurn(Character enemy) {
        System.out.println(name + " slashes the enemy.");
        enemy.takeDamage(rollDamage() + 3); // Reduced bonus damage
    }

    @Override
    public void specialAbility(Character enemy) {
        if (resource >= 7) { // Increased cost
            resource -= 7;
            System.out.println(name + " uses Shield Bash!");
            enemy.takeDamage(attack + 8);
            if (enemy instanceof Enemy && rand.nextBoolean()) {
                System.out.println("The enemy is stunned!");
                ((Enemy)enemy).stunned = true;
            }
        } else {
            System.out.println("Not enough stamina.");
        }
    }
}

// ===== MAGE =====
class Mage extends Player {
    public Mage(String name) {
        super(name, 80, 25, 12);
    }

    @Override
    public void takeTurn(Character enemy) {
        System.out.println(name + " casts Fireball.");
        enemy.takeDamage(rollDamage());
    }

    @Override
    public void specialAbility(Character enemy) {
        if (resource >= 6) {
            resource -= 6;
            System.out.println(name + " unleashes Arcane Blast!");
            enemy.takeDamage(attack + rand.nextInt(15) + 5); // higher damage
        } else {
            System.out.println("Not enough mana.");
        }
    }
}

// ===== ENEMY =====
class Enemy extends Character {
    boolean stunned = false;

    public Enemy(String name, int health, int attack) {
        super(name, health, attack);
    }

    @Override
    public void takeTurn(Character player) {
        if (stunned) {
            System.out.println(name + " is stunned and cannot move!");
            stunned = false;
            return;
        }

        System.out.println(name + " attacks!");
        int damage = rollDamage();

        if (rand.nextDouble() < 0.15) {
            System.out.println("Critical hit!");
            damage *= 2;
        }

        player.takeDamage(damage);
    }
}

// ===== MAIN GAME =====
public class RPGGame {
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== LEGENDS OF THE CONSOLE ===");

        System.out.print("Enter your name: ");
        String name = scanner.nextLine();

        Player player = chooseClass(name);

        ArrayList<Enemy> enemies = new ArrayList<>();
        enemies.add(new Enemy("Slime", 40, 8));
        enemies.add(new Enemy("Goblin", 50, 10));
        enemies.add(new Enemy("Skeleton", 60, 12));
        enemies.add(new Enemy("Orc", 80, 15));
        enemies.add(new Enemy("Dark Knight", 95, 17));

        for (Enemy enemy : enemies) {
            System.out.println("\nA wild " + enemy.name + " appears!");

            while (player.isAlive() && enemy.isAlive()) {
                playerTurn(player, enemy);
                player.regenerateResource();

                if (enemy.isAlive()) {
                    enemy.takeTurn(player);
                }

                System.out.println();
                player.displayStatus();
                player.displayResources();
                enemy.displayStatus();
                System.out.println("----------------------");
            }

            if (!player.isAlive()) {
                System.out.println("You have fallen. Game Over.");
                return;
            }

            System.out.println("You defeated the " + enemy.name + "!");

            if (enemy != enemies.get(enemies.size() - 1)) {
                postFightReward(player);
            }
        }

        System.out.println("\nCongratulations! You beat all enemies!");
    }

    // ===== HELPERS =====
    private static Player chooseClass(String name) {
        System.out.println("Choose your class:");
        System.out.println("1. Warrior");
        System.out.println("2. Mage");
        return (getChoice(1, 2) == 1) ? new Warrior(name) : new Mage(name);
    }

    private static void playerTurn(Player player, Enemy enemy) {
        System.out.println("\nYour turn:");
        System.out.println("1. Attack");
        System.out.println("2. Heal");
        System.out.println("3. Special Ability");

        int action = getChoice(1, 3);
        if (action == 1) player.takeTurn(enemy);
        else if (action == 2) player.heal();
        else player.specialAbility(enemy);
    }

    private static void postFightReward(Player player) {
        System.out.println("\nChoose a reward:");
        System.out.println("1. +10 Max HP");
        System.out.println("2. +3 Attack");
        System.out.println("3. Gain a potion");

        int choice = getChoice(1, 3);
        if (choice == 1) {
            player.maxHealth += 10;
            player.health += 10;
        } else if (choice == 2) {
            player.attack += 3;
        } else {
            player.inventory.put(Item.POTION,
                player.inventory.get(Item.POTION) + 1);
        }
    }

    private static int getChoice(int min, int max) {
        while (true) {
            try {
                int choice = Integer.parseInt(scanner.nextLine());
                if (choice >= min && choice <= max) return choice;
            } catch (NumberFormatException ignored) {}
            System.out.print("Invalid choice. Try again: ");
        }
    }
}
