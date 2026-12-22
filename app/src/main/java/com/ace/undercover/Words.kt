package com.ace.undercover

object WordPacks {
    val food: List<Pair<String, String>> = listOf(
        "Pizza" to "Flatbread",
        "Burger" to "Sandwich",
        "Ice cream" to "Milkshake",
        "Coffee" to "Hot chocolate",
        "Tea" to "Herbal tea",
        "Chocolate" to "Caramel",
        "Pancakes" to "Waffles",
        "Popcorn" to "Chips",
        "Sushi" to "Rice bowl",
        "Pasta" to "Noodles",
        "Cake" to "Cupcake",
        "Mango" to "Peach",
        "Watermelon" to "Melon",
        "Fries" to "Onion rings",
        "Grilled chicken" to "Roast turkey",
        "Koshary" to "Lentil soup",
        "Falafel" to "Croquette",
        "Shawarma" to "Gyro",
        "Honey" to "Syrup",
        "Bread" to "Toast",
        "Iced tea" to "Soda",
        "Cheese" to "Butter"
    )

    val animals: List<Pair<String, String>> = listOf(
        "Lion" to "Tiger",
        "Dolphin" to "Shark",
        "Eagle" to "Falcon",
        "Cat" to "Lynx",
        "Dog" to "Wolf",
        "Elephant" to "Rhino",
        "Horse" to "Donkey",
        "Rabbit" to "Hare",
        "Penguin" to "Puffin",
        "Owl" to "Hawk",
        "Snake" to "Lizard",
        "Frog" to "Toad",
        "Bee" to "Wasp",
        "Butterfly" to "Moth",
        "Camel" to "Llama",
        "Turtle" to "Tortoise",
        "Monkey" to "Gorilla",
        "Sheep" to "Goat",
        "Bear" to "Panda",
        "Crab" to "Lobster",
        "Seal" to "Sea lion",
        "Parrot" to "Crow"
    )

    val places: List<Pair<String, String>> = listOf(
        "Beach" to "Pool",
        "Museum" to "Gallery",
        "Library" to "Bookstore",
        "Hospital" to "Clinic",
        "Airport" to "Train station",
        "School" to "University",
        "Park" to "Garden",
        "Restaurant" to "Cafe",
        "Cinema" to "Theatre",
        "Hotel" to "Hostel",
        "Mall" to "Market",
        "Stadium" to "Arena",
        "Island" to "Peninsula",
        "Desert" to "Savanna",
        "Mountain" to "Volcano",
        "Castle" to "Fortress",
        "Submarine" to "Boat",
        "Pyramid" to "Temple",
        "Bridge" to "Tunnel",
        "Farm" to "Ranch",
        "Lighthouse" to "Tower",
        "Cave" to "Mine"
    )

    val objects: List<Pair<String, String>> = listOf(
        "Umbrella" to "Parasol",
        "Backpack" to "Suitcase",
        "Clock" to "Watch",
        "Mirror" to "Window",
        "Pillow" to "Cushion",
        "Guitar" to "Violin",
        "Camera" to "Telescope",
        "Chair" to "Stool",
        "Lamp" to "Candle",
        "Key" to "Padlock",
        "Bicycle" to "Motorcycle",
        "Ladder" to "Stairs",
        "Blanket" to "Towel",
        "Pencil" to "Pen",
        "Phone" to "Tablet",
        "Headphones" to "Speaker",
        "Wallet" to "Purse",
        "Rope" to "Chain",
        "Helmet" to "Crown",
        "Whistle" to "Bell",
        "Kite" to "Balloon",
        "Dice" to "Domino"
    )

    val screen: List<Pair<String, String>> = listOf(
        "Superhero" to "Vigilante",
        "Wizard" to "Sorcerer",
        "Pirate" to "Thief",
        "Robot" to "Android",
        "Vampire" to "Werewolf",
        "Spaceship" to "Submarine",
        "Time travel" to "Teleport",
        "Dragon" to "Wyvern",
        "Detective" to "Spy",
        "Zombie" to "Mummy",
        "Ghost" to "Phantom",
        "Samurai" to "Knight",
        "Alien" to "Monster",
        "Ninja" to "Assassin",
        "King" to "Emperor",
        "Magician" to "Illusionist",
        "Cyberpunk" to "Steampunk",
        "Secret base" to "Hideout",
        "Sword" to "Katana",
        "Final boss" to "Rival",
        "Treasure map" to "Compass",
        "Portal" to "Wormhole"
    )

    val mixed: List<Pair<String, String>> = food + animals + places + objects + screen

    val totalPairs: Int = mixed.size
}

enum class Pack(val label: String) {
    FOOD("Food"),
    ANIMALS("Animals"),
    PLACES("Places"),
    OBJECTS("Objects"),
    SCREEN("Screen"),
    MIXED("Mixed"),
    MYWORDS("My Words");

    fun pairs(): List<Pair<String, String>> = when (this) {
        FOOD -> WordPacks.food
        ANIMALS -> WordPacks.animals
        PLACES -> WordPacks.places
        OBJECTS -> WordPacks.objects
        SCREEN -> WordPacks.screen
        MIXED -> WordPacks.mixed
        MYWORDS -> emptyList()
    }
}
