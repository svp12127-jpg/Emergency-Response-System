Emergency Response System – Assignment 3

Student Details

- Name: Srivaishnavi Paramatmuni
- Roll Number: 2025630

---

1. Compilation Instructions

The project is implemented using Java and can be compiled using a standard Java Development Kit (JDK). No IDE-specific configuration or external libraries are required.
The source files are organised inside the `src` directory, with individual packages stored in their respective subdirectories.
To compile the application, open PowerShell in the project root directory (the directory containing the `src` folder) and execute the following commands:

```powershell
$files = Get-ChildItem -Path .\src -Filter *.java -Recurse | ForEach-Object { $_.FullName }
New-Item -ItemType Directory -Force .\out
javac -d .\out $files
```

Explanation:
- The first command recursively collects all Java source files from the `src` directory, including files inside the package directories.
- The second command creates the `out` directory if it does not already exist.
- The third command compiles all the collected Java files and places the generated `.class` files in the `out` directory.

Compilation should complete without errors before proceeding to the next step.

2. Running the Application

After successful compilation, execute the following command from the project root directory:

```powershell
java -cp .\out EmergencyResponseGUI
```

This launches the Swing-based Emergency Response System graphical user interface.
`EmergencyResponseGUI` is the entry-point class for the graphical application. Its `main()` method uses `SwingUtilities.invokeLater()` to create and display the GUI on the Swing Event Dispatch Thread.
The application can be launched directly from the command line without opening an IDE.

Working directory: The project root directory, which contains the `src` folder and the generated `out` directory.

3. Project Organisation

The source code is divided into packages to separate different responsibilities and keep the application organised.

Packages
- dispatch: Contains `DispatchManager` and `DispatchPolicy`. `DispatchManager` manages the response units and incidents, performs dispatch operations, handles resource-related operations, generates reports and manages persistence. `DispatchPolicy` contains the policy used to evaluate and select suitable response units for incidents.
- units: Contains the response unit classes. These include `Ambulance`, `FireEngine`, `RepairVan`, `SearchDrone` and `FloodRescueBoat`, along with their common parent classes and related functionality.
- incidents: Contains the incident classes representing different emergency situations, including medical, fire, infrastructure, search and flood incidents. Each incident type stores information specific to that category.
- capabilities: Contains interfaces representing capabilities that response units may support, such as fuel-powered operation, patient transportation and other specialised functionalities.
- exceptions: Contains custom exception classes used to handle invalid operations and other application-specific errors.

Main application classes

- EmergencyResponseGUI.java: Implements the graphical user interface and provides the entry point for launching the application.
- StatusPanel.java: Implements a custom graphical component that displays the current number of available units, busy units and open incidents.
- Main.java: Contains the command-line interface from the earlier implementation.

The package structure separates the core application logic from the graphical interface and allows the same underlying model to be used by different interfaces.

4. Model-View-Controller Organisation
The application follows an MVC-style organisation to separate data management, graphical presentation and user interaction.

Model

The model consists of the response unit classes, incident classes, `DispatchManager` and `DispatchPolicy`.
It represents the application's data and implements the core operations. `DispatchManager` maintains the collections of response units and incidents and provides methods to add, remove, find, dispatch and resolve them.
The model also handles operations such as resource management, report generation and saving or loading application state.

View
The view is implemented primarily through `EmergencyResponseGUI` and `StatusPanel`.
`EmergencyResponseGUI` provides the graphical interface through which users can interact with the system. It displays information and provides controls for adding response units, reporting incidents, dispatching units, viewing reports and performing other operations.
`StatusPanel` provides a graphical summary of the system's current state through a custom-drawn bar chart.

Controller
The controller functionality is handled through event listeners and event-handling methods in `EmergencyResponseGUI`.
When a user performs an action, such as clicking an Add Unit or Dispatch button, the corresponding event handler retrieves the required input, validates or processes it, and invokes the appropriate method in `DispatchManager`.
The GUI then refreshes the relevant displayed information to reflect changes in the model.
This organisation keeps the core management logic separate from the graphical presentation and allows the existing model to be reused.

5. Swing Components and Layout Managers
The graphical interface is implemented using Java Swing. It uses different components to accept user input, display information and provide access to application operations.

Swing components used
- JFrame: Provides the main application window.
- JPanel: Groups related components into separate sections of the interface.
- JTabbedPane: Organises the different application sections into tabs.
- JButton: Allows users to perform actions such as adding units, reporting incidents, previewing dispatch candidates and resolving incidents.
- JLabel: Displays field descriptions and other information.
- JTextField: Accepts user input such as IDs, names, speeds, distances and other numeric values.
- JComboBox: Allows users to select response unit types, incident types and other predefined options.
- JTextArea: Displays reports, operation results and system information.
- JCheckBox: Accepts Boolean inputs for applicable incident attributes.
- JMenuBar, JMenu and JMenuItem: Provide menu-based access to application operations, including reports, saving, loading and exiting.
- JFileChooser: Allows users to select file locations when saving or loading application state.

Layout managers used
The application uses multiple layout managers to organise its components:
- BorderLayout: Organises the main interface and larger panels into different regions.
- BoxLayout: Arranges components vertically within sections of the interface.
- GridLayout: Organises related labels and input fields into rows and columns.
- FlowLayout: Arranges buttons and other components sequentially, particularly in button groups.
These layout managers help organise the interface into distinct sections and keep related controls together.

6. Custom AWT Drawing Component
`StatusPanel` is a custom Swing component that uses Java AWT graphics for drawing.
It extends `JPanel` and overrides the `paintComponent(Graphics g)` method to draw a visual representation of the system's current status.
The component uses `Graphics2D` to draw three coloured bars:
1. Available Units: Displays the number of response units currently available.
2. Busy Units: Displays the number of response units currently assigned or occupied.
3. Open Incidents: Displays the number of incidents that are still open.

The height of each bar is calculated relative to the largest of the three values so that the bars can be compared visually.
The `update()` method updates the stored values and calls `repaint()` to request a redraw whenever the application state changes.
This component provides a graphical summary of the system rather than displaying all status information only as text.

7. Reuse of Assignment 2 Model and Collections
Assignment 3 builds upon the core Emergency Response System model developed in Assignment 2. Instead of implementing a separate model specifically for the graphical interface, the existing classes and their functionality are reused.

Reuse of model classes
The existing response unit classes are used to represent different types of emergency response resources. These include Ambulance, Fire Engine, Repair Van, Search Drone and Flood Rescue Boat.
Similarly, the existing incident hierarchy represents different emergency situations, including Medical, Fire, Infrastructure, Search and Flood incidents.
The GUI creates instances of these classes based on the information entered by the user and passes them to `DispatchManager` for management.

Reuse of dispatch functionality
`DispatchManager` is reused to perform the main operations of the system, including:
- Adding and removing response units.
- Reporting and removing incidents.
- Finding individual units and incidents.
- Retrieving available response units.
- Previewing dispatch candidates and dispatching suitable units.
- Resolving incidents.
- Refuelling, recharging, refilling and restocking resources.
- Generating system reports.
- Retrieving units and incidents according to different criteria.
The GUI therefore acts as an additional interface to the existing model rather than duplicating the business logic.

Reuse of Java collections
The application uses Java collections to manage and retrieve information.

- HashMap is used to maintain response units and incidents using their unique IDs as keys.
- ArrayList is used to retrieve and process collections of units and incidents, including available units and sorted results.
- HashSet is used to maintain distinct capabilities without duplicates.
These collections support efficient organisation, retrieval and processing of application data.

8. Persistence Format
The application supports saving and loading its state using CSV (Comma-Separated Values) files.
The state is stored in two separate files:
- `<prefix>_units.csv`: Stores response unit information.
- `<prefix>_incidents.csv`: Stores incident information.
The same filename prefix is used for both files so that the corresponding application state can be restored together.

Saving application state
When the user selects the Save option, a `JFileChooser` dialog is displayed. The user selects the desired file location and filename prefix.
`DispatchManager.saveState()` writes the unit and incident information into their respective CSV files.

Loading application state
When the user selects the Load option, a file chooser allows the user to select either the units CSV file or the incidents CSV file.
The application checks the selected filename, extracts the common prefix and passes it to `DispatchManager.loadState()`.
The manager reads both files and reconstructs the corresponding response unit and incident objects.
The loading operation also includes validation of stored information. If loading fails, the previous collections are restored rather than leaving the application with partially loaded state.

File handling
The persistence implementation uses standard Java file I/O classes, including:
- `FileReader`
- `FileWriter`
- `BufferedReader`
- `BufferedWriter`
No external persistence libraries or database systems are required.

9. Assumptions
The following assumptions apply to the application:
1. A standard JDK installation is available on the system used to compile and run the application.
2. Compilation and execution commands are run from the project root directory.
3. The application is launched using `EmergencyResponseGUI` as the main class.
4. A saved application state consists of two corresponding CSV files: one for response units and one for incidents.
5. Both CSV files must have the same filename prefix for the state to be loaded correctly.
6. When loading state through the GUI, the user selects either the `_units.csv` or `_incidents.csv` file belonging to the saved pair.
7. Input values must satisfy the validation rules implemented by the application. Invalid values and duplicate IDs are rejected with appropriate error messages.
8. The CSV files are expected to follow the format generated by the application's save operation.

10. Test Scenario

The application was tested using the command-line compilation and execution instructions provided in this README. The following test scenario covers the main GUI operations and system functionality.

Application Launch and Navigation
- Compiled all Java source files using the standard JDK compiler (`javac`).
- Launched the application using the documented command-line execution command.
- Verified that the graphical interface opened successfully.
- Navigated through the different sections of the application.

Response Unit and Incident Registration
- Added at least two different types of response units through the GUI, verifying that the subtype-specific input fields were handled correctly.
- Reported at least two different types of incidents using the incident registration form.
- Verified that the newly added units and incidents appeared in the system display.

Viewing and Filtering
- Displayed all registered response units and incidents.
- Displayed only the available response units.
- Used the incident-status radio buttons to filter incidents by OPEN, ASSIGNED and RESOLVED status.

Dispatch and Resolution
- Selected an incident and used Preview Dispatch to view suitable and rejected response-unit candidates.
- Dispatched an incident using the Dispatch operation.
- Verified that the incident status and response-unit availability were updated.
- Resolved an assigned incident and checked that the updated status was reflected in the GUI.

Custom AWT Status Component
- Observed the graphical status component before and after system operations.
- Verified that the bars representing available units, busy units and open incidents were updated when the system state changed.

Input Validation
- Tested the application with invalid inputs to verify that appropriate error messages were displayed without terminating the application.
- Tested empty IDs, invalid numeric input, negative distance values and duplicate IDs.

Persistence
- Saved the current application state using the File menu.
- Restarted the application and loaded the previously saved state.
- Verified that the saved response units and incidents were restored and displayed correctly.

Command-Line Verification
- Verified that the application could be compiled and launched using the commands documented in this README.
- Confirmed that the application does not require an IDE-specific configuration or external libraries.