package com.example.data

object CurriculumData {
    val classes: Map<Int, ClassCurriculum> = mapOf(
        9 to ClassCurriculum(
            classNumber = 9,
            subject = "Information Technology (402)",
            paperPattern = "Theory 50 marks (Employability 10, IT skills 40) and practical 50 marks.",
            units = listOf(
                SyllabusUnit("IT–ITeS industry", 4, "IT, ITeS, BPO, BPM"),
                SyllabusUnit("Data entry and keyboarding", 6, "Home row, touch typing, speed and accuracy"),
                SyllabusUnit("Digital documentation", 10, "Writer, formatting, tables, printing"),
                SyllabusUnit("Electronic spreadsheet", 10, "Calc, cells, formulas, functions"),
                SyllabusUnit("Digital presentation", 10, "Impress, slides, images, slide show")
            ),
            importantQa = listOf(
                QaItem("What is BPO?", "Business Process Outsourcing: giving a business task to an outside service provider."),
                QaItem("What is touch typing?", "Typing without looking at the keyboard, using fixed finger positions."),
                QaItem("Difference between a row and a column?", "Rows run across and are numbered. Columns run down and are lettered.")
            ),
            worksheets = listOf(
                QaItem("Fill in: The meeting point of a row and a column is a ___.", "Cell"),
                QaItem("True or false: Ctrl+S saves a file.", "True"),
                QaItem("Write the formula to add A1 to A5.", "=SUM(A1:A5)"),
                QaItem("Name two page orientations.", "Portrait and landscape")
            ),
            quickQuiz = listOf(
                Mcq("ITeS stands for", listOf("IT enabled Services", "Internet enabled System", "IT electronic Software", "Internal test Service")),
                Mcq("Home row keys for the left hand are", listOf("ASDF", "QWER", "ZXCV", "JKL;")),
                Mcq("A formula in Calc begins with", listOf("=", "#", "@", "?")),
                Mcq("File extension of Writer", listOf(".odt", ".ods", ".odp", ".exe")),
                Mcq("Key that starts a slide show in Impress", listOf("F5", "F1", "F2", "F12")),
                Mcq("BPM stands for", listOf("Business Process Management", "Basic Program Memory", "Binary Process Mode", "Business Print Media")),
                Mcq("A call centre is an example of", listOf("BPO", "LAN", "CPU", "RAM")),
                Mcq("Which is an input device?", listOf("Keyboard", "Monitor", "Speaker", "Printer")),
                Mcq("Typing speed is measured in", listOf("WPM", "DPI", "GHz", "RPM")),
                Mcq("Home row keys with a raised bump", listOf("F and J", "D and K", "A and L", "G and H")),
                Mcq("Shortcut to copy", listOf("Ctrl+C", "Ctrl+V", "Ctrl+X", "Ctrl+Z")),
                Mcq("Shortcut to undo", listOf("Ctrl+Z", "Ctrl+U", "Ctrl+Y", "Ctrl+A")),
                Mcq("Shortcut to make text bold", listOf("Ctrl+B", "Ctrl+I", "Ctrl+U", "Ctrl+D")),
                Mcq("Default text alignment in Writer (English)", listOf("Left", "Right", "Centre", "Justified")),
                Mcq("Cell in column C, row 5", listOf("C5", "5C", "R5C", "CC5")),
                Mcq("Function to find the mean", listOf("AVERAGE", "SUM", "COUNT", "MAX")),
                Mcq("=MAX(2,9,4) gives", listOf("9", "2", "4", "15")),
                Mcq("File extension of Calc", listOf(".ods", ".odt", ".odp", ".txt")),
                Mcq("Program used to make slides", listOf("Impress", "Writer", "Calc", "Base")),
                Mcq("A single page of a presentation", listOf("Slide", "Sheet", "Cell", "Record"))
            )
        ),
        10 to ClassCurriculum(
            classNumber = 10,
            subject = "Information Technology (402)",
            paperPattern = "Theory 50 marks, practical and viva 30, project and portfolio 20. Theory has 1, 2 and 4 mark questions.",
            units = listOf(
                SyllabusUnit("Advanced documentation", 8, "Styles, images, templates, table of contents"),
                SyllabusUnit("Advanced spreadsheet", 10, "Consolidate, scenarios, macros, linking"),
                SyllabusUnit("Database management", 12, "Base, tables, keys, forms, queries, reports"),
                SyllabusUnit("Health and safety", 10, "Hazards, emergencies, first aid")
            ),
            importantQa = listOf(
                QaItem("What is DBMS?", "Software used to create, store, manage and retrieve data in a database."),
                QaItem("What is a template?", "A ready layout with preset styles used to create new documents."),
                QaItem("Why use Goal Seek?", "It finds the input value needed to get a desired formula result.")
            ),
            worksheets = listOf(
                QaItem("A row in a table is called a ___.", "Record"),
                QaItem("A column in a table is called a ___.", "Field"),
                QaItem("Name the key that links two tables.", "Foreign key"),
                QaItem("Write two causes of workplace accidents.", "Carelessness and lack of training (any valid two)")
            ),
            quickQuiz = listOf(
                Mcq("A primary key must be", listOf("Unique and not empty", "Always text", "Repeated", "Optional")),
                Mcq("Which object is used to fetch chosen records?", listOf("Query", "Macro", "Style", "Template")),
                Mcq("Recorded set of actions in Calc", listOf("Macro", "Filter", "Chart", "Cell")),
                Mcq("Key that opens Styles in Writer", listOf("F11", "F5", "F1", "F9")),
                Mcq("Electrical fire should be put out with", listOf("CO2 extinguisher", "Water", "Wet cloth", "Oil")),
                Mcq("Shortcut for Find and Replace in Writer", listOf("Ctrl+H", "Ctrl+P", "Ctrl+N", "Ctrl+S")),
                Mcq("A table of contents is built from", listOf("Heading styles", "Page colour", "Footnotes", "Comments")),
                Mcq("File extension of a Writer template", listOf(".ott", ".odt", ".ods", ".pdf")),
                Mcq("Image wrap option puts text", listOf("Around the image", "Inside the file name", "On a new file", "In the footer only")),
                Mcq("Tool that combines data from many sheets", listOf("Consolidate", "Sort", "Freeze", "Merge cells")),
                Mcq("Tool to compare sets of input values", listOf("Scenarios", "Spelling", "Navigator", "AutoCorrect")),
                Mcq("Goal Seek is found in which menu of Calc?", listOf("Tools", "Insert", "Format", "Window")),
                Mcq("Reference to cell A1 of sheet Sales", listOf("\$Sales.A1", "Sales@A1", "A1#Sales", "Sales-A1")),
                Mcq("File extension of Base", listOf(".odb", ".ods", ".odg", ".odp")),
                Mcq("A table is made of rows and", listOf("Columns", "Slides", "Macros", "Margins")),
                Mcq("Key that uniquely identifies a record", listOf("Primary key", "Shift key", "Function key", "Tab key")),
                Mcq("Object used to enter data easily", listOf("Form", "Report", "Query", "Index")),
                Mcq("Object used to print formatted output", listOf("Report", "Form", "Field", "Key")),
                Mcq("First aid should be given", listOf("Immediately", "After a week", "Only after office hours", "Never")),
                Mcq("In the PASS method for a fire extinguisher, the first P means", listOf("Pull the pin", "Push the door", "Pour water", "Press alarm"))
            )
        ),
        11 to ClassCurriculum(
            classNumber = 11,
            subject = "Computer Science (083)",
            paperPattern = "Theory 70 marks (3 hours) and practical 30 marks. The school sets the paper.",
            units = listOf(
                SyllabusUnit("Computer systems and organisation", 10, "Memory, software, OS, logic gates, number systems"),
                SyllabusUnit("Computational thinking and programming I", 45, "Python, strings, lists, tuples, dictionaries"),
                SyllabusUnit("Society, law and ethics", 15, "Cyber safety, IPR, e-waste")
            ),
            importantQa = listOf(
                QaItem("Compiler vs interpreter?", "A compiler translates the whole program at once. An interpreter translates and runs it line by line."),
                QaItem("List vs tuple?", "A list can be changed. A tuple cannot."),
                QaItem("What is plagiarism?", "Presenting someone else’s work as your own without credit.")
            ),
            worksheets = listOf(
                QaItem("Output of 'Python'[0:3]", "Pyt"),
                QaItem("Output of len([1,[2,3],4])", "3"),
                QaItem("Convert binary 1111 to decimal.", "15"),
                QaItem("Write code to print even numbers from 2 to 10.", "for i in range(2,11,2): print(i)")
            ),
            quickQuiz = listOf(
                Mcq("Binary of decimal 10", listOf("1010", "1001", "1100", "0110")),
                Mcq("Which is immutable?", listOf("Tuple", "List", "Dictionary", "Set")),
                Mcq("Output of 7//2", listOf("3", "3.5", "4", "1")),
                Mcq("1 KB equals", listOf("1024 bytes", "1000 bits", "1024 bits", "100 bytes")),
                Mcq("Fake mail used to steal passwords", listOf("Phishing", "Caching", "Booting", "Debugging")),
                Mcq("Brain of the computer", listOf("CPU", "Monitor", "Keyboard", "Printer")),
                Mcq("Which memory is volatile?", listOf("RAM", "ROM", "Hard disk", "DVD")),
                Mcq("Which is system software?", listOf("Operating system", "Web game", "Photo editor", "Payroll app")),
                Mcq("Output of NOT 1", listOf("0", "1", "2", "Error")),
                Mcq("OR gate gives 0 when", listOf("Both inputs are 0", "Both are 1", "Any one is 1", "Inputs differ")),
                Mcq("Hexadecimal of decimal 15", listOf("F", "E", "10", "A")),
                Mcq("Output of 2**3", listOf("8", "6", "9", "5")),
                Mcq("Output of 10%3", listOf("1", "3", "0", "3.33")),
                Mcq("Type of input() result", listOf("str", "int", "float", "bool")),
                Mcq("Valid variable name", listOf("total_1", "1total", "total-1", "for")),
                Mcq("Keyword used to define a function", listOf("def", "func", "define", "function")),
                Mcq("Method to add an item at list end", listOf("append()", "add()", "push()", "insertend()")),
                Mcq("Output of \"ab\"*3", listOf("ababab", "ab3", "aaabbb", "Error")),
                Mcq("Dictionary stores data as", listOf("key and value pairs", "only numbers", "sorted list", "rows only")),
                Mcq("IPR protects", listOf("Creations of the mind", "Computer hardware only", "Internet speed", "Battery life"))
            )
        ),
        12 to ClassCurriculum(
            classNumber = 12,
            subject = "Computer Science (083)",
            paperPattern = "Theory 70 marks: 37 questions (21×1, 7×2, 3×3, 4×4, 2×5 marks). Practical 30 marks.",
            units = listOf(
                SyllabusUnit("Computational thinking and programming II", 40, "Functions, exceptions, files, stack"),
                SyllabusUnit("Computer networks", 10, "Topologies, devices, protocols, web"),
                SyllabusUnit("Database management", 20, "Relational model, SQL, Python connectivity")
            ),
            importantQa = listOf(
                QaItem("WHERE vs HAVING?", "WHERE filters rows before grouping. HAVING filters groups."),
                QaItem("Hub vs switch?", "A hub sends data to all devices. A switch sends it only to the intended device."),
                QaItem("read() vs readlines()?", "read() returns one string. readlines() returns a list of lines.")
            ),
            worksheets = listOf(
                QaItem("SQL: show all students with marks above 80 (table STUDENT).", "SELECT * FROM STUDENT WHERE marks>80;"),
                QaItem("Expand URL.", "Uniform Resource Locator"),
                QaItem("Which keyword handles an exception?", "except"),
                QaItem("Write a function returning the square of n.", "def sq(n): return n*n")
            ),
            quickQuiz = listOf(
                Mcq("A stack follows", listOf("LIFO", "FIFO", "Random order", "Sorted order")),
                Mcq("Module used for binary files", listOf("pickle", "math", "random", "csv")),
                Mcq("SQL clause to sort rows", listOf("ORDER BY", "GROUP BY", "SORT", "WHERE")),
                Mcq("Protocol to send email", listOf("SMTP", "FTP", "HTTP", "PPP")),
                Mcq("File mode to add at the end", listOf("a", "r", "w", "rb")),
                Mcq("Keyword to send a value back from a function", listOf("return", "break", "yield back", "send")),
                Mcq("Block that always runs", listOf("finally", "except", "else if", "catch")),
                Mcq("Error raised on dividing by zero", listOf("ZeroDivisionError", "ValueError", "TypeError", "NameError")),
                Mcq("Method to move the file pointer", listOf("seek()", "tell()", "move()", "jump()")),
                Mcq("Module for comma separated files", listOf("csv", "math", "time", "turtle")),
                Mcq("Stack operation that removes the top item", listOf("Pop", "Push", "Peek", "Append")),
                Mcq("Device that connects different networks", listOf("Router", "Hub", "Repeater", "Switch")),
                Mcq("LAN stands for", listOf("Local Area Network", "Large Access Node", "Long Area Net", "Local Array Name")),
                Mcq("Protocol for secure web pages", listOf("HTTPS", "FTP", "SMTP", "Telnet")),
                Mcq("Each device on a star topology connects to", listOf("A central device", "The next device only", "No device", "A single shared cable")),
                Mcq("SQL command to add a row", listOf("INSERT", "UPDATE", "ALTER", "CREATE")),
                Mcq("SQL command to change the table structure", listOf("ALTER", "UPDATE", "SELECT", "DELETE")),
                Mcq("Function that counts all rows", listOf("COUNT(*)", "SUM(*)", "TOTAL()", "MAX(*)")),
                Mcq("Operator for pattern matching in SQL", listOf("LIKE", "IN", "BETWEEN", "IS")),
                Mcq("A candidate key not chosen as primary key", listOf("Alternate key", "Foreign key", "Composite record", "Degree"))
            )
        ),
    )

    val it802Overview: Map<Int, It802ClassData> = mapOf(
        11 to It802ClassData(
            classNumber = 11,
            units = listOf(
                It802Unit("Computer Organisation", 5, "Block diagram, memory, operating system, troubleshooting", "A computer takes input, processes it in the CPU (ALU and control unit), stores it and gives output. RAM is temporary. ROM and disks keep data. The operating system manages hardware and programs."),
                It802Unit("Networking and Internet", 10, "Network types, topologies, devices, protocols", "A network joins computers to share data. LAN covers a small area, WAN a large one. Star topology uses a central device. A router connects networks. HTTP, FTP and SMTP are protocols."),
                It802Unit("Office Automation Tools", 10, "Word processing, spreadsheet, presentation", "Writer makes documents, Calc handles formulas and charts, Impress makes slide shows."),
                It802Unit("RDBMS", 10, "Tables, keys, MySQL", "Data is stored in tables. A tuple is a row and an attribute is a column. A primary key is unique. A foreign key links tables."),
                It802Unit("Fundamentals of Java", 15, "NetBeans, data types, operators, control flow", "Java code is compiled to bytecode and run by the JVM. Use int, double, char, boolean and String. if, switch, for and while control the flow.")
            ),
            quiz = listOf(
                Mcq("Which unit does arithmetic?", listOf("ALU", "Control unit", "Monitor", "ROM")),
                Mcq("Volatile memory is", listOf("RAM", "ROM", "DVD", "Hard disk")),
                Mcq("Which is an operating system?", listOf("Linux", "Calc", "MySQL", "NetBeans")),
                Mcq("1 byte equals", listOf("8 bits", "4 bits", "16 bits", "1024 bits")),
                Mcq("A network in one building is a", listOf("LAN", "WAN", "MAN", "PSTN")),
                Mcq("Device that connects different networks", listOf("Router", "Hub", "Repeater", "Scanner")),
                Mcq("Protocol for sending email", listOf("SMTP", "FTP", "HTTP", "USB")),
                Mcq("Topology with a central device", listOf("Star", "Bus", "Ring", "Line")),
                Mcq("File extension of Writer", listOf(".odt", ".ods", ".odp", ".odb")),
                Mcq("A formula in Calc starts with", listOf("=", "#", "&", "?")),
                Mcq("Program for slide shows", listOf("Impress", "Writer", "Calc", "Base")),
                Mcq("A row in a relation is called", listOf("Tuple", "Attribute", "Domain", "Degree")),
                Mcq("Number of columns is the", listOf("Degree", "Cardinality", "Tuple", "Key")),
                Mcq("A primary key cannot be", listOf("NULL", "a number", "unique", "one column")),
                Mcq("SQL command to show data", listOf("SELECT", "SHOWROW", "GET", "PRINT")),
                Mcq("JVM runs", listOf("Bytecode", "HTML only", "SQL tables", "Images")),
                Mcq("Java source file extension", listOf(".java", ".class", ".jv", ".exe")),
                Mcq("Which is a Java data type?", listOf("boolean", "real", "number", "text")),
                Mcq("Loop that runs at least once", listOf("do while", "for", "while", "if")),
                Mcq("Operator to compare equality", listOf("==", "=", ":=", "<>"))
            )
        ),
        12 to It802ClassData(
            classNumber = 12,
            units = listOf(
                It802Unit("Database Concepts: RDBMS", 15, "SQL, constraints, functions, joins, grouping", "DDL (CREATE, ALTER, DROP) defines tables. DML (INSERT, UPDATE, DELETE) changes rows. SELECT uses WHERE, ORDER BY, GROUP BY and HAVING. A join combines related tables."),
                It802Unit("Operating Web Based Applications", 10, "Online reservation, e-governance, shopping, learning", "Web applications run in a browser. Examples: ticket booking, bill payment, online shopping and e-learning. Use secure sites (HTTPS) and never share an OTP."),
                It802Unit("Fundamentals of Java", 20, "OOP, arrays, strings, exceptions, threads, wrapper classes", "A class is a blueprint and an object is its instance. Arrays hold values of one type, index starts at 0. try and catch handle exceptions. Integer and Character are wrapper classes."),
                It802Unit("Work Integrated Learning IT: DMA", 5, "IT helpdesk style workplace skills", "Record the problem, try basic checks, solve or pass it on, and confirm with the user. Speak politely and protect user data.")
            ),
            quiz = listOf(
                Mcq("DDL command", listOf("CREATE", "INSERT", "UPDATE", "SELECT")),
                Mcq("DML command", listOf("UPDATE", "CREATE", "DROP", "ALTER")),
                Mcq("Clause to filter groups", listOf("HAVING", "WHERE", "ORDER BY", "LIMIT")),
                Mcq("Clause to sort result", listOf("ORDER BY", "GROUP BY", "SORT BY", "HAVING")),
                Mcq("Command to view table structure", listOf("DESCRIBE", "SELECT", "VIEWALL", "OPEN")),
                Mcq("Function to find highest value", listOf("MAX()", "TOP()", "SUM()", "COUNT()")),
                Mcq("Removes all duplicate rows in output", listOf("DISTINCT", "UNIQUE ROWS", "ONLY", "SINGLE")),
                Mcq("Key referring to another table", listOf("Foreign key", "Primary key", "Candidate key", "Alternate key")),
                Mcq("HTTPS means the connection is", listOf("Encrypted", "Free", "Offline", "Faster only")),
                Mcq("One time password should be", listOf("Kept secret", "Posted online", "Told to callers", "Written publicly")),
                Mcq("Online booking of train tickets is", listOf("A web application", "A compiler", "A network cable", "An operating system")),
                Mcq("Keyword to create an object", listOf("new", "make", "create", "object")),
                Mcq("Index of first array element", listOf("0", "1", "-1", "10")),
                Mcq("Block that handles an exception", listOf("catch", "class", "import", "return")),
                Mcq("Wrapper class for int", listOf("Integer", "Int", "Number int", "Intg")),
                Mcq("Keyword for inheritance", listOf("extends", "inherits", "implement", "super class")),
                Mcq("String length method", listOf("length()", "size", "count()", "len()")),
                Mcq("Method where a thread's work is written", listOf("run()", "main only", "go()", "stop()")),
                Mcq("A constructor has the same name as the", listOf("Class", "Package", "Variable", "File path")),
                Mcq("First helpdesk step", listOf("Understand and record the problem", "Reinstall everything", "Close the ticket", "Ignore the user"))
            )
        ),
    )
}
