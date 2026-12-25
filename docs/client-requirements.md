# Client requirements

Requirements collected from users, on top of the basic requirements in the assignment brief.
Each one is traced to the class or pattern that implements it.

## Donations

| # | Requirement | Priority | Implemented by |
|---|---|---|---|
| R1 | Donors get an automatic receipt after each donation | High | `DonationReceiptObserver` (Observer) |
| R2 | Gift Aid (+25%) for UK donors | Medium | `GiftAidDecorator` (Decorator) |
| R3 | Corporate matching fund (amount doubled) | Medium | `MatchingFundDecorator` (Decorator) |
| R4 | Recurring monthly donations | High | `RecurringDecorator` calculates the full pledge as amount × months. It does not schedule charges. |
| R5 | Donation types can be changed without code changes | Medium | Admins edit the `DONATION_TYPE` list. `DonationFactory` treats types other than Check and In-Kind as online. |
| R6 | Year-end tax document | Low | **Tax Doc** uses `TaxDocument` to list and total donations for one donor and calendar year. |

## Volunteers and events

| # | Requirement | Priority | Implemented by |
|---|---|---|---|
| R7 | Volunteers state the days they are available | High | `Volunteer.availability` |
| R8 | Match volunteers to events by skill | High | `VolunteerService.matchBySkill`, `EventService.suggestVolunteers` |
| R9 | Track volunteer hours for certificates | Medium | `VolunteerService.addHours`, `Volunteer.addHours`, `VolunteerCertificateDocument`, `DocumentTemplate` (Template Method) — **Log Hours** and **Certificate** buttons in Volunteers tab |
| R10 | Event registration with tickets | High | `Registration`, `Ticket` |
| R11 | Check-in at the event | Medium | `Ticket.checkIn`, `EventService.markAttendance` |
| R12 | Volunteers are told when an event is created or updated | High | `EventUpdateObserver` (Observer) |

## Beneficiaries and communication

| # | Requirement | Priority | Implemented by |
|---|---|---|---|
| R13 | Several notification channels (email, SMS, social media) | High | Three `NotificationStrategy` implementations simulate delivery. |
| R14 | The user chooses the channel | Medium | Notifications tab, donor receipt channel |
| R15 | Record what help each beneficiary needs | High | `Beneficiary.need`, `NEED_TYPE` lookup |
| R16 | Manage skills, event types, donation types and need types | Medium | `LookupService` + `AdminLookupProxy` (Proxy — admin-only writes) |
| R17 | Graphical interface | High | `ControlPanelView` (Swing) |
| R18 | Track resources given to beneficiaries | Low | Out of scope / Future |

## Phase 2 Enhancements

| Feature | Pattern | Implemented by |
|---|---|---|
| Event lifecycle & check-in enforcement | State | `EventState` |
| Simulated Stripe and PayPal payments | Adapter | `PaymentProcessor`, `StripePaymentAdapter`, `PayPalPaymentAdapter`, `StripeApiClient`, `PayPalApiClient` |
| Undo and redo volunteer assignments and registrations | Command | `CommandHistory`, `AssignVolunteerCommand`, `RegisterVolunteerCommand`. An issued ticket blocks undoing its registration. |
| Staff and admin dashboards and notifications | Facade | `DashboardFacade`, `NotificationFacade` |
| Donation receipt document generation | Template Method | `DonationReceiptDocument`, `DocumentTemplate` |

## Roles and access

- **Staff** is the default role. Staff see active events, required skills and assigned volunteers. They can read lookup tables.
- **Admins** also see recent donations and all events. Only admins can change lookup entries or delete events and donations.
- In **Users**, admins can search for other accounts and change their roles. `UsersPanel` and `SupabaseAuthService` use Supabase functions that check the current role and block self-changes. The affected user signs in again to refresh the menus.
