

How input validation was implemented (brief):

* Required fields: registration ID, participant name, department, contact number, email are checked for non-empty before insert/update.
* Email validation: regex pattern `^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$` to ensure a basic valid format.
* Contact number validation: digits-only pattern `\d{7,15}` (7 to 15 digits).
* File path for image: This is in the images folder
* All database operations use `PreparedStatement` to avoid SQL injection and ensure parameter binding.
* Exceptions caught and shown to user as error dialogs; code does not crash on SQL errors.

How data consistency between GUI and DB is ensured:

* Every user action that mutates data (Insert/Update/Delete) is immediately executed against the Access DB using JDBC PreparedStatements.

* After successful operations, the GUI either clears (after insert/delete) or keeps / refreshes the form (after update/search) so the displayed data reflects DB state.

* For search, the GUI reads directly from the DB and populates fields with values returned by the SELECT query.


* Use of transactions: UCanAccess auto-commits by default; for multi-step operations you can wrap in transaction if needed (not required for these single-statement ops).

