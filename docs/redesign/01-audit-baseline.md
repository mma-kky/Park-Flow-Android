# Park Flow redesign — Phase 1 audit and baseline

Snapshot taken before any redesign change (checkpoint: git commit `Baseline before redesign`
in the working copy, plus a full copy of the original project in the project's shared files).

## Stack and architecture
- UI: Jetpack Compose + Material 3 (Compose BOM 2024.09.00), Navigation Compose with string routes.
- Kotlin 2.4, AGP 9.1, minSdk 24, targetSdk 36, compileSdk 37. Package `com.example`, appId `com.aistudio.parkflow.kxmpzq`.
- Architecture: single `ParkFlowViewModel` (AndroidViewModel) exposing `StateFlow<ParkFlowUiState>`;
  UI collects with `collectAsStateWithLifecycle()` in `MainActivity.ParkFlowApp`.
- Data: `AuthRepository` + `ParkFlowRepository` -> `SupabaseAuthClient` / `SupabaseDataClient` (supabase-kt 3.9, Auth + Postgrest, Ktor).
- Session: owned by the Supabase SDK (`sessionStatus` flow). `SessionManager` keeps only the local avatar URI.
- Deep link: `parkflow://auth/callback` handled in `MainActivity.onCreate/onNewIntent` via `handleDeeplinks`.

## Design system before redesign
- Colors: `ui/theme/Color.kt` constants used directly in screens (not via colorScheme). Many gradients (navy -> sapphire -> electric blue).
- Type: Plus Jakarta Sans (headings), Inter (body), Space Grotesk (codes). Each font shipped as a single Regular file, so bold weights were synthesized.
- Shapes: radii 12–30 dp mixed per screen. No spacing tokens (raw dp everywhere).
- Shared components (`ui/components/ParkFlowComponents.kt`): logo, primary/secondary/text buttons, input field, top bar, status badge,
  vehicle icon badge, vehicle card, floor card, bottom nav bar, toast host, skeleton card, empty/error state, avatar, payment method card.

## Navigation flow (unchanged by redesign)
splash -> (logged in) home | (logged out) welcome -> register / login -> home.
Bottom tabs: home, ticket, history, profile. Focused flows: my_vehicles, add_vehicle?next=, edit_vehicle/{id},
select_vehicle, select_floor, parking_layout, booking_confirm, booking_success, booking_expired, transaction_detail,
edit_profile, change_email, change_password.

## Baseline behaviour per screen (what must keep working)
| Screen | Function | Data / callbacks |
|---|---|---|
| Splash | Waits for Supabase auth init, then ~1.45 s, then routes home or welcome | `isAuthenticated`, `isInitializing`, `onFinished(Boolean)` |
| Welcome | Entry; "Mulai Sekarang" -> register, link -> login | `onGetStarted`, `onNavigateToLogin` |
| Login | Email + password validation, calls `viewModel.login`, shows error or "email belum dikonfirmasi" | `AuthResult.Success/Error/EmailVerificationRequired` |
| Register | 6 fields + validation (email @, name >= 3, username >= 4 no space, phone >= 10 digits, password >= 6, confirm match), calls `viewModel.register`; verification-required message shown inline | Supabase signUp with metadata + redirect `parkflow://auth/callback` |
| Email verification | No dedicated screen exists; verification notice is shown on Register (and Login) | — |
| Home | Header (location, open/closed, greeting, avatar), active booking card or book CTA or mall-closed state, selected vehicle, floor availability rows | `uiState`, 8 callbacks; network error + skeleton states |
| My vehicles | List, select active vehicle, edit, delete with confirm dialog, add | CRUD via ViewModel |
| Add / edit vehicle | Type (mobil/motor) with DB rates, plate (required, >= 4 chars, uppercased), brand, model | `onSaveVehicle` suspend Result |
| Select vehicle | Pick vehicle then continue to floor | `onSelectVehicle`, `onContinue` |
| Select floor | Floor cards from `catalog.activeFloors` with counts from DB slots; continue disabled if closed/full | `onSelectFloor`, `onContinueToLayout` |
| Parking layout | Grid by DB `positionX/positionY`, slot status colors, zoom/pan, floor tabs, sticky summary; reserve disabled with active booking | `onSwitchFloor`, `onSelectSlot`, `onProceedToConfirm`; refresh every 30 s |
| Booking confirm | Summary, cash payment method, 30-minute notice, confirm -> `viewModel.confirmBooking()` (RPC `parkflow_create_booking`) | error state with retry / pick another slot |
| Booking success | Booking code from server, slot, deadline | `onViewTicket`, `onBackToHome` |
| Ticket tab | Empty / loading / error; RESERVED -> digital ticket (code, countdown, copy, view map, cancel sheet); PARKED -> active parking | `onCancelBooking` -> RPC cancel |
| Active parking | Live duration timer, estimated cost from DB rate, session details | timers driven by ViewModel |
| Booking expired | Shown when countdown hits zero | `onBookAgain`, `onBackHome` |
| History | Filter chips (Semua/Selesai/Dibatalkan/Kedaluwarsa), list, loading/error/empty | `onOpenTransaction` |
| Transaction detail | Receipt with payment status | `onBack`, `onBackToHome` |
| Profile | Identity, avatar picker, menu (photo, edit, email, vehicles, password, about), logout dialog | `onLogout` -> Supabase signOut |
| Edit profile / change email / change password | Forms with validation and Supabase Auth calls | suspend Result callbacks |

## Loading and error states before redesign
- Home: plain text + button on error; skeleton cards on loading.
- Ticket/History/Vehicles: lone `CircularProgressIndicator` on loading; red text + button on error.

## Testing baseline
- Unit tests: `ParkFlowViewModelTest` (5 state tests), `ExampleUnitTest`, `ExampleRobolectricTest` (brand name). No Compose UI tests.
- Build could not be run inside the redesign workspace (Google Maven blocked there); build and tests are run on the owner's PC.
