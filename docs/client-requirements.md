# Client requirements

Requirements collected from users, on top of the basic requirements in the assignment brief.
Each one is traced to the class or pattern that implements it.

## Donations

| # | Requirement | Priority | Implemented by |
|---|---|---|---|
| R1 | Donors get an automatic receipt after each donation | High | `DonationReceiptObserver` (Observer) |
| R2 | Gift Aid (+25%) for UK donors | Medium | `GiftAidDecorator` (Decorator) |
| R3 | Corporate matching fund (amount doubled) | Medium | `MatchingFundDecorator` (Decorator) |
| R4 | Recurring monthly donations | High | `RecurringDecorator` (Decorator) |
| R5 | Donation types can be changed without code changes | Medium | `DonationFactory` (Simple Factory) + `DONATION_TYPE` lookup |
| R6 | Year-end tax document | Low | `TaxDocument`, `DocumentTemplate` (Template Method) — **Tax Doc** button in Donations tab |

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
| R13 | Several notification channels (email, SMS, social media) | High | `NotificationStrategy` and its three implementations (Strategy) |
| R14 | The user chooses the channel | Medium | Notifications tab, donor receipt channel |
| R15 | Record what help each beneficiary needs | High | `Beneficiary.need`, `NEED_TYPE` lookup |
| R16 | Manage skills, event types, donation types and need types | Medium | `LookupService` + `AdminLookupProxy` (Proxy — admin-only writes) |
| R17 | Graphical interface | High | `ControlPanelView` (Swing) |
| R18 | Track resources given to beneficiaries | Low | Out of scope / Future |

## Phase 2 Enhancements

| Feature | Pattern | Implemented by |
|---|---|---|
| Event lifecycle & check-in enforcement | State | `EventState` |
| Online payment processing (Stripe & PayPal) | Adapter | `PaymentProcessor`, `StripePaymentAdapter`, `PayPalPaymentAdapter`, `StripeApiClient`, `PayPalApiClient` |
| Undo volunteer assignment and registration | Command | `Command`, `CommandHistory`, `AssignVolunteerCommand`, `RegisterVolunteerCommand` |
| Simplified dashboard & notification orchestration | Facade | `DashboardFacade`, `NotificationFacade` |
| Donation receipt document generation | Template Method | `DonationReceiptDocument`, `DocumentTemplate` |
