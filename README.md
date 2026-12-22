# MissionOS

Non-profit management system (CSE336 Major Assessment Task). Java 11 Swing application with light/dark themes and Supabase persistence.

## Setup

1. Create a Supabase project and run `database/supabase-schema.sql` in its SQL editor.
2. Create a `.env` file in this folder with your project URL and public anon key (never the `service_role` key):

   ```env
   SUPABASE_URL=https://your-project.supabase.co
   SUPABASE_ANON_KEY=your-public-anon-key
   ```

   `.env` is git-ignored. System environment variables override it.
3. Launch the app and create an account from the login dialog.

## Events and admin access

- **State** — Select an event and click **Status** to move from `PLANNED` to `OPEN`, `ONGOING`, then `COMPLETED`. Register volunteers and issue tickets while open. Check them in while ongoing. You can cancel at any stage before completion. Both completed and cancelled events have a final status.
- **Proxy** — All signed-in users can read lookup tables. Only admins can add, rename or delete entries.

For existing projects, apply the event trigger and lookup policies in [the schema](database/supabase-schema.sql) to prevent stale status changes and replace the old full-access policy.

To grant admin access, replace the placeholder with the account's UUID in the Supabase SQL editor, run the following, then sign in again.

```sql
update auth.users
set raw_app_meta_data = coalesce(raw_app_meta_data, '{}'::jsonb) || '{"role":"admin"}'::jsonb
where id = '<user-uuid>';
```

## Run & Test

```powershell
.\run.ps1             # Start Swing control panel (run.bat does the same)
mvn clean package     # Compile and run all JUnit tests
```

Requires Java 11+ and Maven 3.9+.

## Project Layout

```text
src/nonprofit/
  model/          Entities, donation types, and Decorator add-ons
  observer/       Subject and Observer interfaces
  communication/  NotificationStrategy, concrete strategies, Notifier, Factory, Observers
  service/        Business logic services, DonationFactory, SupabaseAuthService
  controller/     7 Swing panel controllers (1 per tab)
  view/           ControlPanelView, TabPanel, 7 tab panels, login dialog, Theme, Ui
  repository/     DataStore (Singleton), Repository<T>, Supabase REST & JSON codec
database/         Supabase SQL schema and lookup seed data
docs/             Client requirements, SRS, and UML diagrams
test/             JUnit 5 unit and integration tests
```

Flow: `view -> controller -> service -> DataStore -> repository -> Supabase`.

## Diagrams

See `docs/diagrams/MissionOS-UML.drawio` for the UML Class Diagram and `docs/diagrams/MissionOS-ERD.drawio` for the Logical ERD.
