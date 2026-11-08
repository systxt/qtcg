# AutoTCG: Automobile Trading Card Game & Digital Garage

A physical-to-digital automotive trading card game (TCG) where physical car cards with unique QR codes are scanned, authenticated, and imported into a digital garage. Players inspect full vehicle specs, track scan timestamps, apply digital stage upgrades, engage in head-to-head stat comparisons, and remove cards from inventory to execute peer-to-peer trades or export listing details for third-party marketplaces (eBay/Amazon).

## User Review & Critical Decisions

> [!IMPORTANT]
> The following user preferences were confirmed during Phase 1 clarification:
> - **Core Gameplay**: Physical showoff and head-to-head stats comparison. Cards are physical artifacts primarily vaulted digitally; trading or selling requires explicit removal from inventory.
> - **Scanning Workflow**: Live camera scanner with manual alphanumeric code fallback, accompanied by a test card gallery for instant testing.
> - **Upgrades & Commerce**: Digital performance tuning (ECU, turbos, tires, aero), P2P card transfer exchanges via one-time QR transfer tokens, and third-party market export (eBay / Amazon) with unvaulting mechanics.

- **Confirmed Decision 1**: Physical cards are represented both front and back with interactive 3D tilt and holographic foil effects.
- **Confirmed Decision 2**: When a card is marked for selling or trading, it is locked/removed from active garage inventory to prevent duplicate digital ownership while the physical card changes hands.
- **Confirmed Decision 3**: CameraX + barcode scanning with manual code fallback enables frictionless card ingestion.

---

## 1. Overview & Core Concept

**AutoTCG** bridges the tactile joy of physical automobile card collecting with dynamic digital progression. Every physical card features automotive artwork, authentic vehicle specifications (HP, Top Speed, 0-60 mph, Handling G, Weight, Drivetrain), a unique serial number, and an embedded QR code.

### Key Value
- **Authentication & Scan Logging**: Scanning a card unboxes it digitally, logging the exact scan date, vehicle edition, and ownership provenance.
- **Physical Showoff & Tilt Sheen**: Gyro/touch-reactive holographic foil cards that flip between the front livery and the rear technical sheet with its QR badge.
- **Dyno Stat Comparisons**: Head-to-head vehicle matchups with telemetry bar comparisons and race simulations.
- **Digital Performance Tuning**: Upgrade engine, transmission, turbocharger, and suspension to boost digital stats.
- **Inventory Unvaulting (Trading & Selling)**: Removing a card from the garage transitions it into "Unvaulted / In Transit" state, producing a transfer QR code for P2P swapping and generating listing descriptions for eBay or Amazon.

---

## 2. User Experience & Visual Design

### Key User Flows

```
┌─────────────────┐      Scan / Code       ┌──────────────────┐
│  Physical Card  │ ─────────────────────> │  Opening Reveal  │
│  with Unique QR │                        │ & Scan Date Log  │
└─────────────────┘                        └────────┬─────────┘
                                                    │
                                                    ▼
┌─────────────────┐     Stage Mods         ┌──────────────────┐
│  Stat Matchup   │ <────────────────────  │  Digital Garage  │
│  & Card Showoff │                        │ (Owned Vehicles) │
└─────────────────┘                        └────────┬─────────┘
                                                    │
                               Unvault Card         ▼
                                           ┌──────────────────┐
                                           │ Remove for Sale  │
                                           │  & P2P Transfer  │
                                           └──────────────────┘
```

1. **Card Intake & Scanner**:
   - Live viewfinder with targeting reticle and torch toggle.
   - Manual code fallback sheet (e.g. `AUTOTCG-911-GT3RS-8821`).
   - "Physical Card Deck" simulator to view sample printed cards with real QR codes directly on screen.
2. **Card Reveal Ceremony**:
   - Unboxing celebration displaying the vehicle name, class (Supercar, Muscle, JDM, Hypercar, Prototype), rarity foil, initial stats, and formatted scan timestamp (`Nov 1, 2026, 1:12 PM`).
3. **Card Showoff & Inspection**:
   - Double-sided card flip with metallic gradient border, holographic sheen shifting on drag/tilt, and sound effects.
   - Exhaust note telemetry, horsepower curves, and technical specs.
4. **Garage & Digital Tuning**:
   - Browse owned cars by rarity, manufacturer, or rating.
   - Tuning Shop: Install Stage 1-3 ECU tunes, high-flow exhaust, aero kits, and compound tires with visual stat increments.
5. **Stats Comparison (Dyno Duel)**:
   - Select any two cars (or compete against challenger cars) to compare acceleration, top speed, quarter mile, and braking distance in an animated telemetry duel.
6. **Marketplace & P2P Transfer**:
   - "Remove from Inventory": User confirms card unvaulting. The digital card is marked as locked/unvaulted.
   - Generates a P2P Handshake QR code for transferring ownership to another player's device.
   - Generates a pre-formatted eBay / Amazon seller listing template with exact card condition, specs, and serial ID.

### Visual Identity & Theme
- **Theme**: Luxury High-Performance Dark (`#0B0E14` asphalt backdrop, `#E11D48` crimson tachometer accent, `#06B6D4` electric cyan telemetry, `#F59E0B` gold foil rarity).
- **Surface Depth**: Frosted glassmorphism panels, carbon fiber weave texture canvas, and neon rev-limiter gauge accents.
- **Typography**: Clean, high-impact athletic monospace and sans-serif numbers for tachometer readouts, torque, and speed.

---

## 3. Key Product Decisions & Trade-Offs

- **Local-First SQLite/Room Architecture**:
  - *Chosen Approach*: Device-local Room database storing the player's garage, catalog templates, scan history, upgrade levels, and unvaulted trade tokens.
  - *Why*: Fast, offline-capable, zero latency for camera scanning, compliant with platform storage rules, and does not require complex remote auth for core collecting.
- **P2P Transfer Protocol via Signed Payload**:
  - *Chosen Approach*: When a card is unvaulted, the app signs an ephemeral trade transfer token into a QR code. The receiving player scans this QR code to claim ownership into their own digital garage.
  - *Why*: Enables real-world physical and digital card handoffs between players without requiring persistent central server infrastructure.
- **Physical Test Deck Tab**:
  - *Chosen Approach*: Built-in visual card generator that renders realistic printable cards with valid QR codes directly in the app.
  - *Why*: Allows instant testing and demonstration of the scanner workflow directly inside the streaming emulator or secondary device.

---

## 4. Technical Architecture & Data Strategy

### System Architecture Diagram

```
┌────────────────────────────────────────────────────────────────────────┐
│                        Jetpack Compose UI                              │
│                                                                        │
│  ┌──────────────┐  ┌──────────────┐  ┌─────────────┐  ┌─────────────┐  │
│  │ Garage Vault │  │  QR Scanner  │  │ Card Viewer │  │ Dyno Match  │  │
│  │   & Tuning   │  │   & Fallback │  │ & Holo Foil │  │   Compare   │  │
│  └──────┬───────┘  └──────┬───────┘  └──────┬──────┘  └──────┬──────┘  │
│         │                 │                 │                │         │
└─────────┼─────────────────┼─────────────────┼────────────────┼─────────┘
          │                 │                 │                │
          ▼                 ▼                 ▼                ▼
┌────────────────────────────────────────────────────────────────────────┐
│                          AutoTcgViewModel                              │
│  - StateFlow<GarageUiState>         - scanCard(qrPayload)              │
│  - StateFlow<ScannerState>          - upgradeVehicle(cardId, part)     │
│  - StateFlow<ComparisonState>       - unvaultForTrade(cardId)          │
│  - StateFlow<TradeState>            - claimTransfer(token)             │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│                          TcgRepository                                 │
│  - Validates QR formats (AUTOTCG://CARD?id=...&serial=...)             │
│  - Manages default vehicle registry and seed packs                     │
│  - Coordinates CardDao and UpgradeDao operations                       │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│                          Room Database                                 │
│  ┌──────────────────────┐              ┌───────────────────────────┐   │
│  │    UserCardEntity    │              │       CarModelEntity      │   │
│  │ - instanceId (UUID)  │              │ - modelId (e.g. 911-gt3)  │   │
│  │ - modelId (FK)       │              │ - make, model, year       │   │
│  │ - serialNumber       │              │ - baseHp, topSpeed, acc   │   │
│  │ - scannedAtTimestamp │              │ - handling, weight, drive │   │
│  │ - status (ACTIVE/    │              │ - rarity, badge, accent   │   │
│  │   UNVAULTED_TRADE)   │              └───────────────────────────┘   │
│  │ - upgradeStage       │                                              │
│  └──────────────────────┘                                              │
└────────────────────────────────────────────────────────────────────────┘
```

### Core Data Entities
- **CarModel**: Base catalog item containing manufacturer, model name, model year, horsepower, top speed (mph), 0-60 acceleration, lateral G handling, curb weight, drivetrain (AWD/RWD/FWD), car class, and rarity foil.
- **UserCard**: Instantiated card with unique serial number (e.g., `#0412/1000`), barcode string, scanned timestamp, upgrade levels (ECU, induction, chassis, tires), and status (`IN_GARAGE`, `UNVAULTED_FOR_SALE`, `TRADED`).
- **PerformancePart**: Upgradable components modifying stats with cost or tuning stage tiers.
- **TradeTransferRecord**: Exported transfer token containing card provenance, transfer timestamp, and verification hash.
