package com.example.data

val quizUnits802Class12: List<QuizChapter> = listOf(
    QuizChapter(
        title = "Database Concepts and SQL",
        weight = 6,
        questions = listOf(
    Mcq("DDL command", listOf("CREATE", "INSERT", "UPDATE", "SELECT")),
    Mcq("DML command", listOf("UPDATE", "CREATE", "DROP", "ALTER")),
    Mcq("Clause to filter groups", listOf("HAVING", "WHERE", "ORDER BY", "LIMIT")),
    Mcq("Clause to sort result", listOf("ORDER BY", "GROUP BY", "SORT BY", "HAVING")),
    Mcq("Command to view table structure", listOf("DESCRIBE", "SELECT", "VIEWALL", "OPEN")),
    Mcq("Function to find highest value", listOf("MAX()", "TOP()", "SUM()", "COUNT()")),
    Mcq("Removes all duplicate rows in output", listOf("DISTINCT", "UNIQUE ROWS", "ONLY", "SINGLE")),
    Mcq("Key referring to another table", listOf("Foreign key", "Primary key", "Candidate key", "Alternate key")),
    Mcq("COUNT(*) returns", listOf("Number of rows", "Sum of values", "Largest value", "Number of columns")),
    Mcq("AVG() ignores", listOf("NULL values", "Zero values", "Negative values", "All numbers")),
    Mcq("Clause that groups rows with the same value", listOf("GROUP BY", "ORDER BY", "WHERE", "LIKE")),
    Mcq("Sort marks from high to low", listOf("ORDER BY marks DESC", "ORDER BY marks", "GROUP BY marks DESC", "SORT marks HIGH")),
    Mcq("Test for a missing value", listOf("IS NULL", "= NULL", "== NULL", "LIKE NULL")),
    Mcq("A join with no condition gives", listOf("Cartesian product", "No rows always", "Only matching rows", "An error")),
    Mcq("Degree of a join of tables with 3 and 4 columns", listOf("7", "12", "4", "3")),
    Mcq("Cardinality of the product of 3 rows and 4 rows", listOf("12", "7", "4", "3")),
    Mcq("DELETE FROM emp; will", listOf("Remove all rows, keep table", "Remove the table", "Remove one column", "Do nothing")),
    Mcq("Constraint that stops duplicate values", listOf("UNIQUE", "DEFAULT", "NOT NULL", "CHAR")),
    Mcq("Constraint that supplies a value if none is given", listOf("DEFAULT", "UNIQUE", "FOREIGN KEY", "CHECK")),
    Mcq("Change a column type using", listOf("ALTER TABLE ... MODIFY", "UPDATE ... MODIFY", "CHANGE ROW", "SELECT ... MODIFY"))
        )
    ),
    QuizChapter(
        title = "Web Based Applications",
        weight = 4,
        questions = listOf(
    Mcq("HTTPS means the connection is", listOf("Encrypted", "Free", "Offline", "Faster only")),
    Mcq("One time password should be", listOf("Kept secret", "Posted online", "Told to callers", "Written publicly")),
    Mcq("Online booking of train tickets is", listOf("A web application", "A compiler", "A network cable", "An operating system")),
    Mcq("Paying taxes on a government portal is", listOf("E-governance", "E-learning", "Gaming", "Data mining")),
    Mcq("Online tutorials are a form of", listOf("E-learning", "E-banking", "E-ticketing", "Phishing")),
    Mcq("PNR is linked with", listOf("Railway reservation", "Online games", "Email setup", "Disk cleanup")),
    Mcq("Items are kept before payment in a", listOf("Shopping cart", "Recycle bin", "Cookie jar file", "Task bar")),
    Mcq("Card number entry should be on a site with", listOf("HTTPS", "Plain HTTP", "No address bar", "A pop-up link")),
    Mcq("CVV is found on a", listOf("Payment card", "Router", "Keyboard", "Printer")),
    Mcq("UPI is used for", listOf("Instant bank payments", "Writing programs", "Creating tables", "Printing")),
    Mcq("CAPTCHA checks that the user is", listOf("Human", "A printer", "An administrator", "Offline")),
    Mcq("First step in developing a web application", listOf("Understand requirements", "Publish it", "Fix bugs", "Advertise")),
    Mcq("Checking an application for errors is", listOf("Testing", "Hosting", "Billing", "Booking")),
    Mcq("In an online quiz, the score is worked out by", listOf("Matching answers with the key", "The printer", "The monitor", "The IP cable")),
    Mcq("An online bill calculator total is", listOf("Sum of price times quantity", "Only item count", "Highest price", "A random number")),
    Mcq("A fake email asking for bank details is", listOf("Phishing", "E-governance", "Netiquette", "Debugging")),
    Mcq("A web application is opened in a", listOf("Browser", "Compiler", "Spreadsheet", "BIOS")),
    Mcq("Proof of an online payment", listOf("Transaction ID", "Screen brightness", "Folder name", "Font size")),
    Mcq("Keeping a project on schedule is part of", listOf("Project management", "Disk management", "String handling", "Threading")),
    Mcq("Online reservation needs what first?", listOf("Journey details and availability", "A Java compiler", "A scanner", "A new database user"))
        )
    ),
    QuizChapter(
        title = "Java Programming",
        weight = 8,
        questions = listOf(
    Mcq("Keyword to create an object", listOf("new", "make", "create", "object")),
    Mcq("Index of first array element", listOf("0", "1", "-1", "10")),
    Mcq("Block that handles an exception", listOf("catch", "class", "import", "return")),
    Mcq("Wrapper class for int", listOf("Integer", "Int", "Number int", "Intg")),
    Mcq("Keyword for inheritance", listOf("extends", "inherits", "implement", "super class")),
    Mcq("String length method", listOf("length()", "size", "count()", "len()")),
    Mcq("Method where a thread's work is written", listOf("run()", "main only", "go()", "stop()")),
    Mcq("A constructor has the same name as the", listOf("Class", "Package", "Variable", "File path")),
    Mcq("Hiding data inside a class with its methods", listOf("Encapsulation", "Inheritance", "Compilation", "Iteration")),
    Mcq("Same method name with different parameters", listOf("Overloading", "Overriding", "Casting", "Looping")),
    Mcq("Subclass redefining a parent method", listOf("Overriding", "Overloading", "Importing", "Boxing")),
    Mcq("int[] a=new int[5]; last valid index", listOf("4", "5", "6", "0")),
    Mcq("Using index 5 in that array throws", listOf("ArrayIndexOutOfBoundsException", "ArithmeticException", "IOException", "NullValueError")),
    Mcq("Block that runs with or without an exception", listOf("finally", "catch only", "throw", "default")),
    Mcq("\"Hello\".charAt(1) gives", listOf("e", "H", "l", "o")),
    Mcq("\"Java\".toUpperCase() gives", listOf("JAVA", "java", "Java", "jAVA")),
    Mcq("Compare the text of two strings with", listOf("equals()", "==", "=", "compare")),
    Mcq("\"CBSE\".substring(1,3) gives", listOf("BS", "CB", "BSE", "SE")),
    Mcq("Keyword used in an assertion", listOf("assert", "check", "ensure", "verify")),
    Mcq("A class can create a thread by extending", listOf("Thread", "Process", "Runner", "Loop"))
        )
    ),
    QuizChapter(
        title = "Work Integrated Learning (DMA)",
        weight = 2,
        questions = listOf(
    Mcq("First helpdesk step", listOf("Understand and record the problem", "Reinstall everything", "Close the ticket", "Ignore the user")),
    Mcq("A helpdesk record of a user problem is a", listOf("Ticket", "Token ring", "Macro", "Query plan")),
    Mcq("While a user explains a problem you should", listOf("Listen carefully", "Interrupt often", "Leave", "Blame the user")),
    Mcq("A problem you cannot solve should be", listOf("Escalated", "Ignored", "Deleted", "Hidden")),
    Mcq("After fixing a problem you should", listOf("Confirm with the user", "Delete the record", "Say nothing", "Restart the network daily")),
    Mcq("A user forgot a password; first", listOf("Verify identity", "Share your password", "Ask it publicly", "Delete the account")),
    Mcq("A customer's data should be", listOf("Kept confidential", "Posted online", "Sold", "Shared with friends")),
    Mcq("Screen is blank; first check", listOf("Power and display cable", "Database keys", "Java version", "Printer ink")),
    Mcq("An SLA usually states", listOf("Time to respond and resolve", "Screen size", "Font style", "Keyboard type")),
    Mcq("Remote support means helping", listOf("Over a network", "Only in person", "By post only", "Without contact")),
    Mcq("FAQ stands for", listOf("Frequently Asked Questions", "File Access Query", "Fast Auto Queue", "Form And Quiz")),
    Mcq("Before major changes to a computer", listOf("Back up the data", "Empty the data", "Remove antivirus", "Unplug the router")),
    Mcq("A polite way to close a call", listOf("Summarise and thank the user", "Hang up suddenly", "Argue", "Stay silent")),
    Mcq("Documenting a solution helps", listOf("Solve it faster next time", "Slow the team", "Hide errors", "Waste storage")),
    Mcq("Internet down for one PC only; check", listOf("That PC's connection", "The power plant", "All user passwords", "The projector")),
    Mcq("Priority is highest when", listOf("Many users cannot work", "A wallpaper changed", "A font looks small", "One icon moved")),
    Mcq("Slow computer: a safe first step", listOf("Check running programs and disk space", "Format at once", "Replace monitor", "Delete system files")),
    Mcq("Work experience is best recorded in a", listOf("Daily work log", "Recycle bin", "Clipboard", "Cache")),
    Mcq("Work areas in IT support include", listOf("Hardware, software and network help", "Farming", "Printing currency", "Tailoring")),
    Mcq("A good email to a user is", listOf("Clear and polite", "All capitals", "Full of slang", "Blank"))
        )
    )
)
