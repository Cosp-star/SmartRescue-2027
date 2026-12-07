# SmartRescue-2027

SmartRescue 2027 is a Smart City Emergency Response System designed to support the management of emergencies and hospital attendance.

## Roles

When the program starts, you choose who you are:

| Role               | What they can do                                                                                                                          |
| ------------------ | ----------------------------------------------------------------------------------------------------------------------------------------- |
| **Reporter**       | Report an emergency, then check on it with the report number                                                                              |
| **Operator**       | Verify tickets (closing exact duplicate reports), assign ambulances, change statuses, add or remove hospitals and ambulances, end the day |
| **Ambulance team** | View the assigned emergency, mark it Responding or On scene, update the ambulance's location                                              |
| **Hospital**       | Update beds and capacity, see incoming ambulances, admit patients                                                                         |

## How an emergency moves

`Reported → Verified → Responding → On_Scene → Resolved → Closed`

The reporter submits it, the operator verifies it and assigns an ambulance, and the ambulance team responds and arrives. The hospital admits the patients, which marks it Resolved and frees the ambulance. The operator then closes it. A status can only move forward.

## Running

Requires Java 8 or newer. From the project folder:

```bash
javac enums/*.java errors/*.java *.java
java Main
```

By default it reads `hospitals.csv`, `tickets.csv` and `ambulances.csv` from the current folder. To use other files:

```bash
java Main path/to/hospitals.csv path/to/tickets.csv path/to/ambulances.csv
```

## Data files

One record per line. Lines starting with `#` are comments.

**hospitals.csv**: `name,availableBeds,emergencyCapacity,medicalSpecialty`

```
Dar El Fouad,10,5,Cardiology
Kasr Al Ainy,50,20,General
```

**tickets.csv**: `location,type,severity,numOfPatients`

```
Maadi,Accident,High,2
```

**ambulances.csv**: `available,hospitals,location,ticketId`. Separate hospital names with `;`. The ticket ID is optional.

```
true,Dar El Fouad;Kasr Al Ainy,Nasr City,
false,Kasr Al Ainy,Maadi,2
```

IDs are given in the order records are loaded, starting from 0: hospitals first, then tickets. With 2 hospitals, the first ticket is ID 2.

## End of day

The operator's **End the day** option writes the current data back to the same three files, ready for the next day. Closed tickets are kept as `# CLOSED:` comment lines, so they stay on record but aren't loaded again. The files don't store ticket statuses or report times, so every loaded ticket starts as Reported.

## Project structure

- `Main`, `RoleUI` and the four role classes (`ReporterUI`, `OperatorUI`, `AmbulanceUI`, `HospitalUI`): the console menus
- `Management`: loads and exports the data, and applies the system's rules
- `EmergencyTicket`, `Ambulance`, `Hospital`: the data classes, all extending `Identifier` for unique IDs
- `enums/EmergencyStatus`, `errors/StatusChangeException`
