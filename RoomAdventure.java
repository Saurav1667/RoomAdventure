/**
 * Name: Saurav Shah
 * Project: Room Adventure
 *
 * Additions:
 *  - Added Room 3 with items
 *  - Added Room 4 with items
 *  - Feature 1: Added "use" command
 *  - Feature 2: Added locked room system (Room 3 requires key)
 */

import java.util.Scanner;

class RoomAdventure {

    private static Room currentRoom;
    private static String[] inventory = {null, null, null, null, null};
    private static String status;

    private static boolean room3Locked = true;  // FEATURE: Locked room

    final private static String DEFAULT_STATUS =
        "Sorry, I do not understand. Try [verb] [noun]. Valid verbs include 'go', 'look', 'take', and 'use'.";

    public static void main(String[] args){

        setupGame();

        while (true){
            System.out.println(currentRoom.toString());
            System.out.print("Inventory: ");

            for (int i = 0; i < inventory.length; i++){
                System.out.print(inventory[i] + " ");
            }

            System.out.println("\nWhat would you like to do? ");

            Scanner s = new Scanner(System.in);
            String input = s.nextLine();
            String[] words = input.split(" ");

            if (words.length != 2){
                status = DEFAULT_STATUS;
                System.out.println(status);
                continue;
            }

            String verb = words[0];
            String noun = words[1];

            switch (verb){
                case "go":
                    handleGo(noun);
                    break;
                case "look":
                    handleLook(noun);
                    break;
                case "take":
                    handleTake(noun);
                    break;
                case "use":
                    handleUse(noun); // FEATURE
                    break;
                default:
                    status = DEFAULT_STATUS;
            }

            System.out.println(status);
        }
    }

    private static void handleGo(String noun){
        status = "I don't see that exit.";
        String[] directions = currentRoom.getExitDirections();
        Room[] rooms = currentRoom.getExitDestinations();

        for (int i = 0; i < directions.length; i++){
            if (noun.equals(directions[i])){

                // FEATURE: Room 3 locked
                if (rooms[i].getName().equals("Room 3") && room3Locked){
                    status = "Room 3 is locked. Use the key first.";
                    return;
                }

                currentRoom = rooms[i];
                status = "You moved to " + currentRoom.getName();
                return;
            }
        }
    }

    private static void handleLook(String noun){
        status = "I don't see that item.";
        String[] items = currentRoom.getItems();
        String[] descriptions = currentRoom.getItemDescriptions();

        for (int i=0; i < items.length; i++){
            if (noun.equals(items[i])){
                status = descriptions[i];
                return;
            }
        }
    }

    private static void handleTake(String noun){
        status = "I can't grab that.";
        String[] grabs = currentRoom.getGrabbables();

        for (int i = 0; i < grabs.length; i++){
            if (noun.equals(grabs[i])){
                for (int j = 0; j < inventory.length; j++){
                    if (inventory[j] == null){
                        inventory[j] = noun;
                        status = "You picked up the " + noun;
                        return;
                    }
                }
                status = "Your inventory is full.";
                return;
            }
        }
    }

    // FEATURE: USE COMMAND
    private static void handleUse(String noun){
        boolean hasItem = false;

        for (String item : inventory){
            if (noun.equals(item)){
                hasItem = true;
                break;
            }
        }

        if (!hasItem){
            status = "You don't have that item.";
            return;
        }

        if (noun.equals("key")){
            room3Locked = false;
            status = "You used the key. Room 3 is now unlocked!";
        }
        else if (noun.equals("coal")){
            status = "You rub the coal. Nothing happens.";
        }
        else {
            status = "You can't use that.";
        }
    }

    private static void setupGame(){
        Room room1 = new Room("Room 1");
        Room room2 = new Room("Room 2");
        Room room3 = new Room("Room 3");
        Room room4 = new Room("Room 4");

        // ---------------- ROOM 1 ----------------
        String[] room1ExitDirections = {"east"};
        Room[]   room1ExitDestinations = {room2};

        String[] room1Items = {"chair", "desk"};
        String[] room1Descriptions = {
            "It is a chair.",
            "It's a desk. There is a key on it."
        };
        String[] room1Grabbables = {"key"};

        room1.setExitDirections(room1ExitDirections);
        room1.setExitDestinations(room1ExitDestinations);
        room1.setItems(room1Items);
        room1.setItemDescriptions(room1Descriptions);
        room1.setGrabbables(room1Grabbables);

        // ---------------- ROOM 2 ----------------
        String[] room2ExitDirections = {"west", "south", "east"};
        Room[]   room2ExitDestinations = {room1, room3, room4};

        String[] room2Items = {"fireplace", "rug"};
        String[] room2Descriptions = {
            "The fire crackles warmly.",
            "There is a piece of coal on the rug."
        };
        String[] room2Grabbables = {"coal"};

        room2.setExitDirections(room2ExitDirections);
        room2.setExitDestinations(room2ExitDestinations);
        room2.setItems(room2Items);
        room2.setItemDescriptions(room2Descriptions);
        room2.setGrabbables(room2Grabbables);

        // ---------------- ROOM 3 (NEW) ----------------
        String[] room3ExitDirections = {"north"};
        Room[]   room3ExitDestinations = {room2};

        String[] room3Items = {"painting", "box"};
        String[] room3Descriptions = {
            "A beautiful painting of mountains.",
            "A locked box. You cannot open it."
        };
        String[] room3Grabbables = {};

        room3.setExitDirections(room3ExitDirections);
        room3.setExitDestinations(room3ExitDestinations);
        room3.setItems(room3Items);
        room3.setItemDescriptions(room3Descriptions);
        room3.setGrabbables(room3Grabbables);

        // ---------------- ROOM 4 (NEW) ----------------
        String[] room4ExitDirections = {"west"};
        Room[]   room4ExitDestinations = {room2};

        String[] room4Items = {"mirror", "statue"};
        String[] room4Descriptions = {
            "You see your reflection. You look great!",
            "A stone statue of a knight."
        };
        String[] room4Grabbables = {};

        room4.setExitDirections(room4ExitDirections);
        room4.setExitDestinations(room4ExitDestinations);
        room4.setItems(room4Items);
        room4.setItemDescriptions(room4Descriptions);
        room4.setGrabbables(room4Grabbables);

        currentRoom = room1;
    }
}

class Room {
    private String name;
    private String[] exitDirections;
    private Room[] exitDestinations;
    private String[] items;
    private String[] itemDescriptions;
    private String[] grabbables;

    public Room(String name){
        this.name = name;
    }

    public String getName(){
        return name;
    }

    public void setExitDirections(String[] exitDirections){
        this.exitDirections = exitDirections;
    }

    public String[] getExitDirections(){
        return exitDirections;
    }

    public void setExitDestinations(Room[] exitDestinations){
        this.exitDestinations = exitDestinations;
    }

    public Room[] getExitDestinations(){
        return exitDestinations;
    }

    public void setItems(String[] items){
        this.items = items;
    }

    public String[] getItems(){
        return items;
    }

    public void setItemDescriptions(String[] itemDescriptions){
        this.itemDescriptions = itemDescriptions;
    }

    public String[] getItemDescriptions(){
        return itemDescriptions;
    }

    public void setGrabbables(String[] grabbables){
        this.grabbables = grabbables;
    }

    public String[] getGrabbables(){
        return grabbables;
    }

    public String toString(){
        String result = "\nLocation: " + name;

        result += "\nYou See: ";
        for (String item : items){
            result += item + " ";
        }

        result += "\nExits: ";
        for (String direction : exitDirections){
            result += direction + " ";
        }

        return result + "\n";
    }
}
