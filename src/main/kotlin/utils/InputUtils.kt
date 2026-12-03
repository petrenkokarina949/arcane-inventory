package ie.setu.utils

fun readName(prompt: String): String {
    print(prompt)
    var name = readln().trim()

    while (!isValidName(name)) {
        println("Invalid name. Name must contain at least one letter.")
        print(prompt)
        name = readln().trim()
    }

    return name
}

fun readQuantity(prompt: String = "Enter quantity: "): Int {
    print(prompt)
    var quantity = readln().toIntOrNull()

    while (quantity == null || !isValidQuantity(quantity)) {
        println("Invalid quantity. Enter a non-negative whole number.")
        print(prompt)
        quantity = readln().toIntOrNull()
    }

    return quantity
}

fun readPrice(): Double {
    print("Enter price: ")
    var price = readln().toDoubleOrNull()

    while (price == null || !isValidPrice(price)) {
        println("Invalid price. Enter a non-negative number.")
        print("Enter price: ")
        price = readln().toDoubleOrNull()
    }

    return price
}

fun selectOption(
    options: Array<String>,
    title: String,
    optionName: String,
): String {
    println(title)

    for (i in options.indices) {
        println("${i + 1}. ${options[i]}")
    }

    print("Enter $optionName number: ")
    var choice = readln().toIntOrNull()

    while (choice == null || choice !in 1..options.size) {
        println("Invalid $optionName. Please try again.")
        print("Enter $optionName number: ")
        choice = readln().toIntOrNull()
    }

    return options[choice - 1]
}
