import java.io.File
import java.util.regex.Pattern

class ContactManager(
    private val contactsFile: String = "contacts.txt",
    private val groupsFile: String = "groups.txt"
) {
    val contacts = mutableListOf<Contact>()
    val groups = mutableListOf<ContactGroup>()
    private var nextId = 1

    init {
        loadContacts()
        loadGroups()
        if (contacts.isNotEmpty()) {
            nextId = contacts.maxOf { it.id } + 1
        }
    }

     fun loadContacts() {
        val file = File(contactsFile)
        if (file.exists()) {
            file.forEachLine { line ->
                val parts = line.split("|")
                if (parts.size >= 6) {
                    val id = parts[0].toIntOrNull() ?: return@forEachLine
                    val name = parts[1]
                    val phone = parts[2]
                    val email = parts[3]
                    val group = parts[4]
                    val notes = parts[5]
                    contacts.add(Contact(id, name, phone, email, group, notes))
                }
            }
        }
    }

    fun saveContacts() {
        val file = File(contactsFile)
        file.printWriter().use { out ->
            contacts.forEach { contact ->
                out.println("${contact.id}|${contact.name}|${contact.phone}|${contact.email}|${contact.group}|${contact.notes}")
            }
        }
    }

    private fun loadGroups() {
        val file = File(groupsFile)
        if (file.exists()) {
            file.forEachLine { line ->
                val parts = line.split("|")
                if (parts.size >= 2) {
                    val name = parts[0]
                    val description = parts[1]
                    groups.add(ContactGroup(name, description))
                }
            }
        }
    }

    fun saveGroups() {
        val file = File(groupsFile)
        file.printWriter().use { out ->
            groups.forEach { group ->
                out.println("${group.name}|${group.description}")
            }
        }
    }

    fun addContact(name: String, phone: String, email: String, group: String, notes: String = ""): Boolean {
        if (!isValidPhone(phone) || !isValidEmail(email)) return false
        if (groups.none { it.name == group }) {
            groups.add(ContactGroup(group, ""))
            saveGroups()
        }
        val contact = Contact(nextId++, name, phone, email, group, notes)
        contacts.add(contact)
        saveContacts()
        return true
    }

    fun deleteContact(id: Int): Boolean {
        val removed = contacts.removeIf { it.id == id }
        if (removed) saveContacts()
        return removed
    }

    fun editContact(id: Int, newContact: Contact): Boolean {
        val index = contacts.indexOfFirst { it.id == id }
        if (index == -1) return false
        contacts[index] = newContact.copy(id = id)
        saveContacts()
        return true
    }

    fun createGroup(name: String, description: String) {
        if (groups.none { it.name == name }) {
            groups.add(ContactGroup(name, description))
            saveGroups()
        }
    }

    fun deleteGroup(name: String): Boolean {
        val removed = groups.removeIf { it.name == name }
        if (removed) {
            contacts.removeIf { it.group == name }
            saveGroups()
            saveContacts()
        }
        return removed
    }

    fun search(query: String): List<Contact> {
        val q = query.lowercase()
        return contacts.filter {
            it.name.lowercase().contains(q) ||
                    it.phone.contains(q) ||
                    it.group.lowercase().contains(q)
        }
    }

    fun exportGroup(groupName: String, filename: String): Boolean {
        val groupContacts = contacts.filter { it.group == groupName }
        if (groupContacts.isEmpty()) return false
        val file = File(filename)
        file.printWriter().use { out ->
            groupContacts.forEach { contact ->
                out.println("${contact.id}|${contact.name}|${contact.phone}|${contact.email}|${contact.group}|${contact.notes}")
            }
        }
        return true
    }

     fun isValidEmail(email: String): Boolean {
        val emailRegex = "^[A-Za-z](.*)([@]{1})(.+)(\\.)(.+)"
        return Pattern.compile(emailRegex).matcher(email).matches()
    }

     fun isValidPhone(phone: String): Boolean {
        val phoneRegex = "^\\+\\d{11,15}$"
        return Pattern.compile(phoneRegex).matcher(phone).matches()
    }
}