# MissionOS

Non-profit management system for the Design Patterns Major Assessment Task. Java 11 Swing application with light/dark themes and Supabase persistence.

## Setup

1. Create a Supabase project and run `database/supabase-schema.sql` in its SQL editor.
2. Create a `.env` file in this folder with your project URL and public anon key (never the `service_role` key):

   ```env
   SUPABASE_URL=https://your-project.supabase.co
   SUPABASE_ANON_KEY=your-public-anon-key
   ```

   `.env` is git-ignored. System environment variables override it.
3. Launch the app and create an account from the login dialog.

## Implemented Design Patterns

### Events and Admin Access
- **State** — Select an event and click **Status** to move from `PLANNED` to `OPEN`, `ONGOING`, then `COMPLETED`. Register volunteers and issue tickets while open. Check them in while ongoing. You can cancel at any stage before completion. Both completed and cancelled events have a final status.
- **Proxy** — All signed-in users can read lookup tables. Only admins can add, rename or delete entries (`AdminLookupProxy` wrapping `LookupOperations`). Only admins can delete events and donations. The services and Supabase policies enforce these deletion rules.

For existing Supabase projects, rerun [the schema](database/supabase-schema.sql) to apply the access policies and ticket constraint. If it warns about unmatched tickets, review the following rows, reconcile them with registration records and rerun the schema to validate the constraint. The upgrade preserves existing tickets.

```sql
select t.id, t.event_id, t.volunteer_id
from public.tickets t left join public.registrations r using (event_id, volunteer_id)
where r.id is null;
```

### Users and roles

The header shows the signed-in email and role. New accounts start as **Staff**. Admins can open **Users**, search by email, select another account and confirm **Make admin** or **Make staff**. You cannot change your own role. Database permissions change immediately. The affected user should sign in again to refresh the interface.

Rerun [the schema](database/supabase-schema.sql) to enable user management on an existing project. To set up the first admin, replace the placeholder with that account's UUID in the Supabase SQL editor, run the following statement and sign in again.

```sql
update auth.users
set raw_app_meta_data = coalesce(raw_app_meta_data, '{}'::jsonb) || '{"role":"admin"}'::jsonb
where id = '<user-uuid>';
```

### Online Payments (Adapter)
Online donations are charged through `PaymentProcessor` (`StripePaymentAdapter` or `PayPalPaymentAdapter`, wrapping offline stand-ins `StripeApiClient` and `PayPalApiClient`). Select **Stripe** or **PayPal** live in the **Donations → Make Donation** dialog (or set the default startup provider with `PAYMENT_PROVIDER=paypal`). The returned transaction ID (`pi_...` or `CAP-...`) is stored in `paymentReference`, shown in the **Payment Ref** column of the Donations table, and included on generated receipts.

### Undo and Redo (Command)
In **Events**, use **Undo** and **Redo** for volunteer assignments and registrations. Issuing a ticket blocks undoing its registration. A new successful assignment or registration clears the redo history.

### Official Documents (Template Method)
`DocumentTemplate` defines the shared document structure implemented by `DonationReceiptDocument` (**Receipt** button in Donations), `TaxDocument` (**Tax Doc** button in Donations), and `VolunteerCertificateDocument` (**Log Hours** and **Certificate** buttons in Volunteers).
For **Tax Doc**, select a donor and enter a calendar year. Only that donor's donations in that year appear in the statement and total.

### Dashboard and Notifications (Facade)
`DashboardFacade` and `NotificationFacade` aggregate multi-service queries and notification delivery behind single entry points for their tab controllers.
The **Staff Dashboard** shows active events, required skills and assigned volunteers. Admins start on the **Admin Dashboard** with recent donations and all events, and can switch to the staff view. Both views show the same summary totals.

## Run & Test

```powershell
.\run.ps1             # Start Swing control panel (run.bat does the same)
mvn clean package     # Compile and run all JUnit tests
```

Requires Java 11+ and Maven 3.9+.

## Project Layout

```text
src/nonprofit/
  model/          Entities, donation types, EventState, and Decorator add-ons
  observer/       Subject and Observer interfaces
  communication/  NotificationStrategy, concrete strategies, Notifier, Factory, Observers
  service/        Business logic services, DonationFactory, AdminLookupProxy, SupabaseAuthService
  facade/         DashboardFacade and NotificationFacade (Facade pattern)
  payment/        PaymentProcessor, Stripe/PayPal adapters and API clients (Adapter pattern)
  command/        Command interface, CommandHistory, Assign/Register commands (Command pattern)
  template/       DocumentTemplate, receipt, tax document, and volunteer certificate (Template Method)
  controller/     7 Swing panel controllers, including one shared by both dashboards
  view/           ControlPanelView, TabPanel, Swing panels, login dialog, Theme, Ui
  repository/     DataStore (Singleton), Repository<T>, Supabase REST & JSON codec
database/         Supabase SQL schema and lookup seed data
docs/             Client requirements, SRS, and UML/ERD diagrams
test/             JUnit 5 unit and integration tests
```

## Architecture Flow

- **Standard flow:** `view -> controller -> facade (Dashboard & Notifications) / command (Events) -> service -> DataStore -> repository -> Supabase`
- **Online payments:** `DonationService -> PaymentProcessor -> Stripe/PayPal adapter -> provider client`
- **Documents:** `DonationsPanel -> DocumentTemplate subclasses`

## Diagrams

See [MissionOS-UML.drawio](docs/diagrams/MissionOS-UML.drawio) for the UML Class Diagram and [MissionOS-ERD.drawio](docs/diagrams/MissionOS-ERD.drawio) for the Logical ERD.
