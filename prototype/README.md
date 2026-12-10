# CrisisSync G10 - Prototype (Server + 3 Clients)

Skeleton that follows the ECB Class Diagram. Wiring is written; business logic is marked `TODO`.

## Before it compiles
1. **OCSF**: copy the course OCSF sources into `src/main/java/ocsf/server` and `src/main/java/ocsf/client`.
   If your OCSF packages have other names, fix the imports in `CrisisSyncServer` and `ClientConnectionController`.
2. **JDK**: Project SDK = BellSoft Liberica **Full** JDK 25 (it includes JavaFX).
3. **DB**: run `Assignment2/crisissync_proto.sql` in MySQL Workbench, then copy
   `src/main/resources/db.properties.example` to `db.properties` and fill in your password.
   Add `db.properties` to `.gitignore`.

## Run
- Server: `server.ServerApp`
- Client: `client.ClientApp` (run 3 times; type the server's IP)

## Order of TODOs (suggested)
1. `EquipmentDAO.findAll` -> `CrisisSyncServer` GET_EQUIPMENT -> client table shows data (READ demo)
2. `EquipmentController.updateEquipment` (SELECT ... FOR UPDATE + UPDATE in one transaction) -> UPDATE_EQUIPMENT + `sendToAllClients` (WRITE + live sync)
3. Conflict path + server log (Race Condition demo)
4. Server monitor: connected / disconnected clients
