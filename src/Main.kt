fun main() {
    val scanner = java.util.Scanner(System.`in`)
    val manager = ContactManager()

    loop@ while (true) {
        println("\n=== КОНТАКТЫ ===")
        println("1. Все контакты")
        println("2. Добавить контакт")
        println("3. Поиск контакта")
        println("4. Управление группами")
        println("5. Экспорт группы")
        println("6. Импорт контактов")
        println("0. Выход")
        print("Выберите пункт: ")

        when (scanner.nextLine()) {
            "1" -> {
                if (manager.contacts.isEmpty()) println("Нет контактов.")
                else manager.contacts.forEach { println(it) }
            }
            "2" -> {
                println("Добавление нового контакта.")
                print("Имя: ")
                val name = scanner.nextLine()

                var phone: String
                while (true) {
                    print("Телефон (+код + номер): ")
                    phone = scanner.nextLine()
                    if (manager.isValidPhone(phone)) break else println("Некорректный формат номера.")
                }

                var email: String
                while (true) {
                    print("Email: ")
                    email = scanner.nextLine()
                    if (manager.isValidEmail(email)) break else println("Некорректный формат email.")
                }

                print("Группа: ")
                val groupName = scanner.nextLine()

                print("Заметки (опционально): ")
                val notes = scanner.nextLine()

                val success = manager.addContact(name, phone, email, groupName, notes)
                if (success) println("Контакт добавлен.")
                else println("Ошибка при добавлении контакта.")
            }
            "3" -> {
                print("Введите поисковый запрос: ")
                val query = scanner.nextLine()
                val results = manager.search(query)
                if (results.isEmpty()) println("Контакты не найдены.")
                else results.forEach { println(it) }
            }
            "4" -> {
                println("Управление группами.")
                println("1. Посмотреть все группы")
                println("2. Добавить группу")
                println("3. Удалить группу")
                print("Выберите: ")
                when (scanner.nextLine()) {
                    "1" -> {
                        if (manager.groups.isEmpty()) println("Нет групп.")
                        else manager.groups.forEach { println(it) }
                    }
                    "2" -> {
                        print("Название группы: ")
                        val name = scanner.nextLine()
                        print("Описание: ")
                        val desc = scanner.nextLine()
                        manager.createGroup(name, desc)
                        println("Группа добавлена.")
                    }
                    "3" -> {
                        print("Введите название группы для удаления: ")
                        val name = scanner.nextLine()
                        val removed = manager.deleteGroup(name)
                        if (removed) println("Группа и связанные контакты удалены.")
                        else println("Группа не найдена.")
                    }
                    else -> println("Некорректный выбор.")
                }
            }
            "5" -> {
                print("Введите название группы для экспорта: ")
                val groupName = scanner.nextLine()
                if (manager.groups.any { it.name == groupName }) {
                    print("Введите имя файла для экспорта: ")
                    val filename = scanner.nextLine()
                    val success = manager.exportGroup(groupName, filename)
                    if (success) println("Экспорт завершен.")
                    else println("Группа пуста.")
                } else println("Группа не найдена.")
            }
            "6" -> {
                println("Введите имя файла для импорта: ")
                val filename = scanner.nextLine()
                manager.loadContacts()
                println("Импорт завершен.")
            }
            "0" -> {
                manager.saveContacts()
                manager.saveGroups()
                println("Данные сохранены. Выход.")
                break@loop
            }
            else -> println("Некорректный ввод.")
        }
    }
}