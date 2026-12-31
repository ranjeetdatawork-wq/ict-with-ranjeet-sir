package com.example.data

val quizChaptersClass10: List<QuizChapter> = listOf(
    QuizChapter(
        title = "Advanced documentation",
        weight = 0,
        questions = listOf(
    Mcq("Key that opens Styles in Writer", listOf("F11", "F5", "F1", "F9")),
    Mcq("Shortcut for Find and Replace in Writer", listOf("Ctrl+H", "Ctrl+P", "Ctrl+N", "Ctrl+S")),
    Mcq("A table of contents is built from", listOf("Heading styles", "Page colour", "Footnotes", "Comments")),
    Mcq("File extension of a Writer template", listOf(".ott", ".odt", ".ods", ".pdf")),
    Mcq("Image wrap option puts text", listOf("Around the image", "Inside the file name", "On a new file", "In the footer only")),
    Mcq("A saved set of formatting is a", listOf("Style", "Macro", "Query", "Record")),
    Mcq("Style category used for headings", listOf("Paragraph", "Frame", "List", "Page")),
    Mcq("Style category for selected words", listOf("Character", "Page", "Table of contents", "Frame")),
    Mcq("Creating a style from formatted text is called New Style from", listOf("Selection", "Printer", "Footer", "Clipboard file")),
    Mcq("Tool that copies formatting by clicking", listOf("Fill Format Mode", "Spell check", "Navigator", "Word count")),
    Mcq("A ready model for new documents", listOf("Template", "Index", "Macro", "Gallery")),
    Mcq("An image can be added from", listOf("Insert menu", "Table menu", "Window menu", "Help menu")),
    Mcq("To keep picture proportions while resizing, hold", listOf("Shift", "Tab", "Space", "Esc")),
    Mcq("Removing unwanted edges of a picture", listOf("Cropping", "Wrapping", "Anchoring", "Grouping")),
    Mcq("Fixing a picture to a paragraph or page is", listOf("Anchoring", "Cropping", "Sorting", "Merging")),
    Mcq("Joining several drawing objects is", listOf("Grouping", "Splitting", "Indexing", "Filtering")),
    Mcq("Table of contents is inserted from", listOf("Insert menu", "Edit menu", "Tools menu", "View menu")),
    Mcq("After headings change, the table of contents should be", listOf("Updated", "Deleted forever", "Printed twice", "Renamed")),
    Mcq("Shortcut to open a new file from templates", listOf("Ctrl+Shift+N", "Ctrl+Shift+P", "Alt+F4", "Ctrl+Q")),
    Mcq("A table of contents lists headings with", listOf("Page numbers", "Passwords", "Formulas", "File sizes"))
        )
    ),
    QuizChapter(
        title = "Advanced spreadsheet",
        weight = 0,
        questions = listOf(
    Mcq("Recorded set of actions in Calc", listOf("Macro", "Filter", "Chart", "Cell")),
    Mcq("Tool that combines data from many sheets", listOf("Consolidate", "Sort", "Freeze", "Merge cells")),
    Mcq("Tool to compare sets of input values", listOf("Scenarios", "Spelling", "Navigator", "AutoCorrect")),
    Mcq("Goal Seek is found in which menu of Calc?", listOf("Tools", "Insert", "Format", "Window")),
    Mcq("Reference to cell A1 of sheet Sales", listOf("\$Sales.A1", "Sales@A1", "A1#Sales", "Sales-A1")),
    Mcq("Consolidate is found in which menu?", listOf("Data", "Insert", "View", "Format")),
    Mcq("Default function in Consolidate", listOf("Sum", "Average", "Max", "Count")),
    Mcq("Subtotals tool works best on data that is", listOf("Sorted by group", "Blank", "Hidden", "Merged")),
    Mcq("Subtotals is found in which menu?", listOf("Data", "Tools", "Window", "Edit")),
    Mcq("Scenarios are created from which menu?", listOf("Tools", "File", "Help", "Insert")),
    Mcq("Tool that shows results for one or two changing inputs", listOf("Multiple Operations", "AutoCorrect", "Spelling", "Freeze")),
    Mcq("Goal Seek changes how many input cells?", listOf("One", "Two", "Five", "All")),
    Mcq("A macro is recorded from", listOf("Tools menu", "Data menu", "Slide menu", "Table menu")),
    Mcq("A macro name must begin with", listOf("A letter", "A number", "A space", "A symbol")),
    Mcq("Link to another sheet or file is added with", listOf("Hyperlink", "Wrap text", "Page break", "Header")),
    Mcq("Link showing the full path is", listOf("Absolute", "Relative", "Circular", "Hidden")),
    Mcq("Sharing a spreadsheet allows", listOf("Many users to edit", "Only printing", "No saving", "Only deleting")),
    Mcq("Record changes is found under", listOf("Edit menu", "Format menu", "Window menu", "Slide menu")),
    Mcq("A reviewer’s change can be", listOf("Accepted or rejected", "Only ignored", "Only printed", "Never seen")),
    Mcq("Short message attached to a cell", listOf("Comment", "Macro", "Range", "Filter"))
        )
    ),
    QuizChapter(
        title = "Database management",
        weight = 0,
        questions = listOf(
    Mcq("A primary key must be", listOf("Unique and not empty", "Always text", "Repeated", "Optional")),
    Mcq("Which object is used to fetch chosen records?", listOf("Query", "Macro", "Style", "Template")),
    Mcq("File extension of Base", listOf(".odb", ".ods", ".odg", ".odp")),
    Mcq("A table is made of rows and", listOf("Columns", "Slides", "Macros", "Margins")),
    Mcq("Key that uniquely identifies a record", listOf("Primary key", "Shift key", "Function key", "Tab key")),
    Mcq("Object used to enter data easily", listOf("Form", "Report", "Query", "Index")),
    Mcq("Object used to print formatted output", listOf("Report", "Form", "Field", "Key")),
    Mcq("DBMS stands for", listOf("Database Management System", "Data Binary Memory Store", "Digital Base Mail Service", "Data Board Management Sheet")),
    Mcq("A single complete row of data", listOf("Record", "Field", "Query", "Form")),
    Mcq("A single column of data", listOf("Field", "Record", "Report", "Table")),
    Mcq("A key that refers to another table’s primary key", listOf("Foreign key", "Candidate name", "Alternate row", "Index card")),
    Mcq("A key made of two or more fields", listOf("Composite key", "Single key", "Page key", "Form key")),
    Mcq("Data type for names", listOf("VARCHAR", "INTEGER", "BOOLEAN", "DATE")),
    Mcq("Data type for Yes or No", listOf("BOOLEAN", "VARCHAR", "DATE", "DECIMAL")),
    Mcq("Object that stores the actual data", listOf("Table", "Form", "Report", "Query")),
    Mcq("One student has one roll card. This relationship is", listOf("One to one", "One to many", "Many to many", "No relation")),
    Mcq("One class has many students. This relationship is", listOf("One to many", "One to one", "Many to one only file", "No relation")),
    Mcq("View used to set field names and types", listOf("Design View", "Slide Sorter", "Page Preview", "Print View")),
    Mcq("Easiest step by step way to create a form", listOf("Wizard", "Macro", "Scenario", "Gallery")),
    Mcq("Repeating the same data needlessly is", listOf("Redundancy", "Security", "Indexing", "Backup"))
        )
    ),
    QuizChapter(
        title = "Health and safety",
        weight = 0,
        questions = listOf(
    Mcq("Electrical fire should be put out with", listOf("CO2 extinguisher", "Water", "Wet cloth", "Oil")),
    Mcq("First aid should be given", listOf("Immediately", "After a week", "Only after office hours", "Never")),
    Mcq("In the PASS method for a fire extinguisher, the first P means", listOf("Pull the pin", "Push the door", "Pour water", "Press alarm")),
    Mcq("A hazard is", listOf("A possible source of harm", "A safety certificate", "A type of file", "A holiday")),
    Mcq("An accident is", listOf("An unplanned harmful event", "A planned drill", "A safety rule", "A training class")),
    Mcq("Ergonomics is about", listOf("Fitting work to the worker", "Saving electricity only", "Typing programs", "Buying land")),
    Mcq("In a fire you should use the", listOf("Stairs", "Lift", "Store room", "Basement")),
    Mcq("Practice of leaving a building safely", listOf("Evacuation drill", "Data backup", "Stock check", "Roll of honour")),
    Mcq("First thing on seeing a fire", listOf("Raise the alarm", "Finish your work", "Take photos", "Hide")),
    Mcq("In PASS, A stands for", listOf("Aim at the base", "Ask for help", "Add water", "Avoid the alarm")),
    Mcq("In PASS, the first S stands for", listOf("Squeeze the handle", "Shout loudly", "Sit down", "Save files")),
    Mcq("In PASS, the last S stands for", listOf("Sweep side to side", "Stop the alarm", "Switch on fans", "Stand on a chair")),
    Mcq("Before helping an electric shock victim", listOf("Switch off the power", "Touch them at once", "Pour water", "Move them by hand")),
    Mcq("A wet floor can cause", listOf("Slips and falls", "Faster typing", "Better light", "Lower noise")),
    Mcq("PPE means", listOf("Personal Protective Equipment", "Public Power Engine", "Private Print Error", "Personal Program Editor")),
    Mcq("Long screen use can cause", listOf("Eye strain", "Stronger eyesight", "Less fatigue", "Better posture")),
    Mcq("A blocked emergency exit is a", listOf("Hazard", "Safety aid", "Drill", "First aid kit")),
    Mcq("Workplace safety is the duty of", listOf("Everyone", "Only visitors", "Only the guard", "Nobody")),
    Mcq("A first aid box should be", listOf("Easy to reach", "Locked and hidden", "Kept at home", "Left empty")),
    Mcq("Emergency exit signs help people", listOf("Find the way out", "Charge phones", "Log in", "Print papers"))
        )
    )
)
