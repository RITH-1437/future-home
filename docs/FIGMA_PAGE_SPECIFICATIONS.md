# 📱 Future Home - Page-by-Page Figma Design Specifications

## 🏠 Complete UI/UX Design Guide

This document provides detailed specifications for each page in the Future Home platform, including layouts, components, interactions, and responsive behavior.

---

## 📋 Table of Contents
1. [Authentication Pages](#authentication)
2. [Customer Pages](#customer-pages)
3. [Admin Pages](#admin-pages)
4. [3D & Interactive Features](#3d-features)
5. [Mobile Specific Designs](#mobile-designs)

---

## 🔐 Authentication Pages

### 1.1 Login Page (`/login`)

#### Desktop Layout (1440px)
```
┌────────────────────────────────────────────────────────────┐
│                    Navigation Bar                          │
├──────────────────────┬─────────────────────────────────────┤
│                      │                                     │
│   Left Panel         │           Right Panel               │
│   (Image/3D Scene)   │           (Login Form)              │
│                      │                                     │
│   Background:        │   ┌─────────────────────────────┐   │
│   - House 3D model   │   │     Welcome Back            │   │
│   - Rotating/        │   │                             │   │
│     animated         │   │   Email: [____________]     │   │
│   - Overlay text:    │   │   Password: [__________]    │   │
│     "Your Dream      │   │                             │   │
│      Home Awaits"    │   │   [ ] Remember me           │   │
│                      │   │                             │   │
│                      │   │   [    Login    ]           │   │
│                      │   │                             │   │
│                      │   │   ──── OR ────              │   │
│                      │   │                             │   │
│                      │   │   [G] [F] [Apple]           │   │
│                      │   │                             │   │
│                      │   │   Don't have account?       │   │
│                      │   │   Sign up                   │   │
│                      │   └─────────────────────────────┘   │
│                      │                                     │
└──────────────────────┴─────────────────────────────────────┘
```

#### Mobile Layout (375px)
```
┌─────────────────────────┐
│    Navigation Bar       │
├─────────────────────────┤
│                         │
│    Hero Section         │
│    (Compressed)         │
│   Background image      │
│   + Welcome text        │
│                         │
├─────────────────────────┤
│                         │
│      Login Form         │
│   (Full width card)     │
│                         │
│  Email: [___________]   │
│  Password: [________]   │
│                         │
│  [ ] Remember me        │
│                         │
│  [     Login     ]      │
│                         │
│  ──── OR ────          │
│                         │
│  [G] [F] [Apple]        │
│                         │
│  Don't have account?    │
│  Sign up                │
│                         │
└─────────────────────────┘
```

#### Design Elements
- **Colors**: Primary blue gradient background
- **Typography**: Large welcome heading (text-3xl), body text (text-base)
- **Animations**: Subtle 3D house rotation, form field focus effects
- **Interactions**: Social login hover effects, form validation

---

### 1.2 Register Page (`/register`)

#### Multi-Step Form Design
```
Step Indicator:
○ Personal Info → ○ Preferences → ○ Verification

Step 1: Personal Information
┌─────────────────────────────────┐
│    Create Your Account          │
│                                 │
│ First Name: [____________]      │
│ Last Name:  [____________]      │
│ Email:      [____________]      │
│ Phone:      [____________]      │
│ Password:   [____________]      │
│ Confirm:    [____________]      │
│                                 │
│ Password Strength: ▓▓▓▓▓ Strong │
│                                 │
│ [    Continue    ]              │
└─────────────────────────────────┘

Step 2: Preferences
┌─────────────────────────────────┐
│    Tell Us Your Preferences     │
│                                 │
│ Looking for:                    │
│ ○ New Home  ○ Used Home        │
│                                 │
│ Budget Range:                   │
│ [$100k ————●————— $500k]       │
│                                 │
│ Preferred Size:                 │
│ ○ 1-2 BR  ○ 3-4 BR  ○ 5+ BR    │
│                                 │
│ Interested in customization?    │
│ ○ Yes  ○ No  ○ Maybe           │
│                                 │
│ [Back]      [Create Account]    │
└─────────────────────────────────┘
```

---

## 🏡 Customer Pages

### 2.1 Home Page (`/`)

#### Hero Section
```
┌────────────────────────────────────────────────────────────┐
│                    Navigation Bar                          │
├────────────────────────────────────────────────────────────┤
│                                                            │
│                    Hero Section                            │
│               (Full viewport height)                       │
│                                                            │
│    Background: 3D animated house models or video          │
│                                                            │
│              Find Your Dream Home                          │
│            Customize. Purchase. Move In.                   │
│                                                            │
│         [Search Location or Property Type]                 │
│                                                            │
│    [🏠 Buy]  [🎨 Customize]  [📊 Estimate]               │
│                                                            │
│    ✓ 500+ Properties  ✓ AI Design  ✓ Flexible Payment     │
│                                                            │
└────────────────────────────────────────────────────────────┘
```

#### Features Section
```
┌────────────────────────────────────────────────────────────┐
│                   Why Choose Future Home?                  │
│                                                            │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐    │
│  │      🎨      │  │      🏗      │  │      💰      │    │
│  │  Customize   │  │    Quality   │  │  Affordable  │    │
│  │              │  │              │  │              │    │
│  │ Design your  │  │ Premium      │  │ Flexible     │    │
│  │ dream home   │  │ materials    │  │ payments     │    │
│  │ with AI      │  │ & builds     │  │ available    │    │
│  └──────────────┘  └──────────────┘  └──────────────┘    │
│                                                            │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐    │
│  │      🌍      │  │      📱      │  │      🔒      │    │
│  │ Smart Maps   │  │   3D Tours   │  │    Secure    │    │
│  │              │  │              │  │              │    │
│  │ Find perfect │  │ Virtual      │  │ Safe & secure│    │
│  │ locations    │  │ walkthroughs │  │ transactions │    │
│  └──────────────┘  └──────────────┘  └──────────────┘    │
└────────────────────────────────────────────────────────────┘
```

#### Featured Properties
```
┌────────────────────────────────────────────────────────────┐
│               🔥 Featured Properties                        │
│                                                            │
│  [< >] ┌────────┐ ┌────────┐ ┌────────┐ ┌────────┐      │
│        │ House1 │ │ House2 │ │ House3 │ │ House4 │      │
│        │ Image  │ │ Image  │ │ Image  │ │ Image  │      │
│        │        │ │        │ │        │ │        │      │
│        │$250k   │ │$180k   │ │$420k   │ │$320k   │      │
│        │3BR 2BA │ │2BR 1BA │ │4BR 3BA │ │3BR 2BA │      │
│        │        │ │        │ │        │ │        │      │
│        │[View]  │ │[View]  │ │[View]  │ │[View]  │      │
│        └────────┘ └────────┘ └────────┘ └────────┘      │
│                                                            │
│                    [View All Properties]                   │
└────────────────────────────────────────────────────────────┘
```

#### How It Works
```
┌────────────────────────────────────────────────────────────┐
│                     How It Works                           │
│                                                            │
│    1. Browse        2. Customize       3. Purchase         │
│   ┌─────────┐     ┌─────────┐       ┌─────────┐          │
│   │  🔍     │────▶│  🎨     │──────▶│  💳     │          │
│   │ Search  │     │ Design  │       │ Payment │          │
│   │ & Filter│     │ & Edit  │       │ & Move  │          │
│   └─────────┘     └─────────┘       └─────────┘          │
│                                                            │
│ Explore our        Add rooms,         Choose full          │
│ extensive          bathrooms, and     payment or           │
│ catalog of         features to        flexible            │
│ properties         personalize       installments         │
└────────────────────────────────────────────────────────────┘
```

---

### 2.2 Houses Listing Page (`/houses`)

#### Desktop Layout
```
┌────────────────────────────────────────────────────────────┐
│                    Navigation Bar                          │
├────────────────────────────────────────────────────────────┤
│                                                            │
│  [Search: "Modern villa in Austin"]    [🔍]     Sort: ▼   │
│                                                            │
├──────────────┬─────────────────────────────────────────────┤
│              │                                             │
│   Filters    │                Results (Grid)               │
│   ┌────────┐ │                                             │
│   │Location│ │  ┌────────┐ ┌────────┐ ┌────────┐          │
│   │  📍   │ │  │ House1 │ │ House2 │ │ House3 │          │
│   └────────┘ │  │ $250k  │ │ $180k  │ │ $420k  │          │
│   ┌────────┐ │  └────────┘ └────────┘ └────────┘          │
│   │ Price  │ │                                             │
│   │$50k-500│ │  ┌────────┐ ┌────────┐ ┌────────┐          │
│   │ ●──────│ │  │ House4 │ │ House5 │ │ House6 │          │
│   └────────┘ │  │ $320k  │ │ $290k  │ │ $450k  │          │
│   ┌────────┐ │  └────────┘ └────────┘ └────────┘          │
│   │Bedrooms│ │                                             │
│   │☐ 1-2   │ │              [Load More]                   │
│   │☑ 3-4   │ │                                             │
│   │☐ 5+    │ │                                             │
│   └────────┘ │                                             │
│   ┌────────┐ │                                             │
│   │Features│ │                                             │
│   │☑ Pool  │ │                                             │
│   │☐ Garage│ │                                             │
│   │☑ Garden│ │                                             │
│   └────────┘ │                                             │
│              │                                             │
│ [Clear All] │                                             │
└──────────────┴─────────────────────────────────────────────┘
```

#### Mobile Layout
```
┌─────────────────────────┐
│    Navigation Bar       │
├─────────────────────────┤
│                         │
│ Search: [___________] 🔍│
│                         │
│ [🔽 Filters] [Sort ▼]  │
│                         │
├─────────────────────────┤
│                         │
│    ┌─────────────────┐  │
│    │     House 1     │  │
│    │     Image       │  │
│    │                 │  │
│    │   $250,000      │  │
│    │   Modern Villa  │  │
│    │   Austin, TX    │  │
│    │   🛏 3 🚿 2 📐 1.5k │  │
│    │                 │  │
│    │ [❤] [View][Custom]│  │
│    └─────────────────┘  │
│                         │
│    ┌─────────────────┐  │
│    │     House 2     │  │
│    │     Image       │  │
│    └─────────────────┘  │
│                         │
│         [Load More]     │
└─────────────────────────┘
```

#### Enhanced House Card Design
```
┌─────────────────────────────────┐
│                           ❤ 💬  │
│         House Image             │
│                                 │
│    🔥 FEATURED    💎 PREMIUM     │
│                                 │
│  [360° Tour] [3D View] [AR]     │
└─────────────────────────────────┤
│ $250,000              +$2,100/mo│
│                                 │
│ Modern Prairie Villa            │
│ 📍 Austin, Texas                │
│                                 │
│ 🛏 3 bed • 🚿 2 bath • 📐 1,500 ft² │
│                                 │
│ ✓ Smart Home ✓ Solar ✓ Pool    │
│                                 │
│ ┌─────────────┐ ┌─────────────┐ │
│ │ Customize   │ │ View Details│ │
│ │ & Buy       │ │             │ │
│ └─────────────┘ └─────────────┘ │
└─────────────────────────────────┘
```

---

### 2.3 House Detail Page (`/houses/:id`)

#### Layout Structure
```
┌────────────────────────────────────────────────────────────┐
│                    Navigation Bar                          │
├────────────────────────────────────────────────────────────┤
│                                                            │
│                   Breadcrumbs                              │
│           Home > Houses > Austin > Modern Villa            │
│                                                            │
├──────────────────────┬─────────────────────────────────────┤
│                      │                                     │
│    Image Gallery     │         Property Info               │
│    ┌──────────────┐  │                                     │
│    │              │  │  $250,000  💰 Financing Available   │
│    │  Main Image  │  │                                     │
│    │              │  │  Modern Prairie Villa               │
│    │              │  │  📍 123 Oak Street, Austin, TX      │
│    └──────────────┘  │                                     │
│                      │  ⭐⭐⭐⭐⭐ 4.8 (124 reviews)        │
│ [🎥][360°][3D][AR] │                                     │
│                      │  ┌─────────────────────────────┐   │
│ ┌─┬─┬─┐ ┌─┬─┬─┐     │  │         Key Details         │   │
│ │ │ │ │ │ │ │ │     │  │ 🛏 3 bed    📐 1,500 ft²     │   │
│ └─┴─┴─┘ └─┴─┴─┘     │  │ 🚿 2 bath   🏗 Built 2020    │   │
│                      │  │ 🚗 2 garage  🌳 0.25 acre    │   │
│                      │  └─────────────────────────────┘   │
│                      │                                     │
│                      │  ┌─────────────────────────────┐   │
│                      │  │     Quick Actions           │   │
│                      │  │ [📱 Contact] [❤ Save]      │   │
│                      │  │ [📊 Compare] [📤 Share]     │   │
│                      │  └─────────────────────────────┘   │
│                      │                                     │
│                      │  ┌─────────────────────────────┐   │
│                      │  │  [🎨 Customize & Buy]      │   │
│                      │  │  [👀 Schedule Tour]        │   │
│                      │  │  [💬 Ask Question]         │   │
│                      │  └─────────────────────────────┘   │
└──────────────────────┴─────────────────────────────────────┘
```

#### Description Section
```
┌────────────────────────────────────────────────────────────┐
│                      Description                           │
│                                                            │
│ This stunning modern prairie villa combines contemporary   │
│ design with smart home technology. Features include...     │
│                                                            │
│ [Read More / Less]                                         │
│                                                            │
│ ┌──────────────┐ ┌──────────────┐ ┌──────────────┐       │
│ │   Interior   │ │   Features   │ │  Neighborhood │       │
│ │              │ │              │ │              │       │
│ │ ✓ Hardwood   │ │ ✓ Smart Home │ │ ✓ School 9/10│       │
│ │ ✓ Granite    │ │ ✓ Solar      │ │ ✓ Shopping   │       │
│ │ ✓ Stainless  │ │ ✓ Security   │ │ ✓ Transport  │       │
│ └──────────────┘ └──────────────┘ └──────────────┘       │
└────────────────────────────────────────────────────────────┘
```

#### Map & Location
```
┌────────────────────────────────────────────────────────────┐
│                   Location & Neighborhood                  │
│                                                            │
│ ┌─────────────────────┬──────────────────────────────────┐ │
│ │                     │          Nearby Places           │ │
│ │   Interactive Map   │                                  │ │
│ │                     │  🏫 Austin Elementary    0.3 mi  │ │
│ │    [House Marker]   │  🛒 Whole Foods         0.5 mi  │ │
│ │                     │  🏥 Dell Medical        2.1 mi  │ │
│ │   📍 Property       │  🚌 Bus Stop           0.1 mi  │ │
│ │   🏫 Schools        │  ⛽ Gas Station        0.4 mi  │ │
│ │   🛒 Shopping       │  🎭 Theater            1.8 mi  │ │
│ │   🏥 Healthcare     │                                  │ │
│ │                     │  Walk Score: 85/100             │ │
│ │                     │  Transit Score: 72/100          │ │
│ └─────────────────────┴──────────────────────────────────┘ │
└────────────────────────────────────────────────────────────┘
```

#### Customization Preview
```
┌────────────────────────────────────────────────────────────┐
│              🎨 Customize This Home                        │
│                                                            │
│  Make this house uniquely yours with our customization    │
│  options. Add rooms, upgrade features, and see the        │
│  price impact in real-time.                               │
│                                                            │
│ ┌────────────┐ ┌────────────┐ ┌────────────┐ ┌──────────┐ │
│ │   Rooms    │ │ Bathrooms  │ │  Outdoor   │ │  Smart   │ │
│ │            │ │            │ │            │ │          │ │
│ │ +$15k-50k  │ │ +$8k-25k   │ │ +$10k-80k  │ │ +$5k-30k │ │
│ │            │ │            │ │            │ │          │ │
│ │ Office     │ │ Luxury     │ │ Pool       │ │ Security │ │
│ │ Bedroom    │ │ Spa Bath   │ │ Garden     │ │ Climate  │ │
│ │ Game Room  │ │ Powder     │ │ Garage     │ │ Audio    │ │
│ └────────────┘ └────────────┘ └────────────┘ └──────────┘ │
│                                                            │
│              [Start Customizing - View 3D Model]          │
└────────────────────────────────────────────────────────────┘
```

---

### 2.4 Customization Page (`/houses/:id/customize`)

#### Main Layout
```
┌────────────────────────────────────────────────────────────┐
│                    Navigation Bar                          │
├────────────────────────────────────────────────────────────┤
│                                                            │
│                     Breadcrumbs                            │
│      Home > Houses > Villa > Customize Your Home          │
│                                                            │
├───────────────────────────┬────────────────────────────────┤
│                           │                                │
│        3D Viewer          │         Control Panel         │
│     ┌─────────────────┐   │                                │
│     │                 │   │  🏠 Customize Your Dream Home  │
│     │   [House Model] │   │                                │
│     │                 │   │  Base Price: $250,000          │
│     │   🏠🌳🚗         │   │  Customizations: +$45,000     │
│     │                 │   │  ───────────────────────────   │
│     │                 │   │  Total: $295,000               │
│     └─────────────────┘   │                                │
│                           │  ┌──────────────────────────┐  │
│  Controls:                │  │       Categories         │  │
│  🔄 Reset   👁 Views      │  │                          │  │
│  🔍 Zoom    📸 Screenshot │  │  🏠 Rooms        (3)     │  │
│  📐 Measure 🌐 Share      │  │  🚿 Bathrooms    (1)     │  │
│                           │  │  🌿 Outdoor      (2)     │  │
│                           │  │  🤖 Smart        (4)     │  │
│                           │  │  🎨 Interior     (0)     │  │
│                           │  │                          │  │
│                           │  │  [Expand All]            │  │
│                           │  └──────────────────────────┘  │
│                           │                                │
│                           │  Selected Features:            │
│                           │  ┌─────────────────────────┐   │
│                           │  │ • Office Room    +$15k  │   │
│                           │  │ • Luxury Bath    +$18k  │   │
│                           │  │ • Swimming Pool  +$35k  │   │
│                           │  │ • Security Sys   +$8k   │   │
│                           │  │                         │   │
│                           │  │ Total Added: +$76k      │   │
│                           │  └─────────────────────────┘   │
│                           │                                │
│                           │  [Continue to Checkout]        │
└───────────────────────────┴────────────────────────────────┘
```

#### Feature Selection Panel (Expandable)
```
┌────────────────────────────────────────┐
│            🏠 Rooms (3 selected)       │
├────────────────────────────────────────┤
│                                        │
│  ┌──────────────┐  ┌──────────────┐   │
│  │   📚 Office   │  │ 🛏 Bedroom    │   │
│  │   Room        │  │               │   │
│  │              │  │               │   │
│  │  +$15,000    │  │  +$12,000     │   │
│  │              │  │               │   │
│  │ [✓ Selected] │  │  [ Add + ]     │   │
│  └──────────────┘  └──────────────┘   │
│                                        │
│  ┌──────────────┐  ┌──────────────┐   │
│  │ 🎮 Game Room  │  │ 🏋 Gym       │   │
│  │              │  │               │   │
│  │  +$20,000    │  │  +$18,000     │   │
│  │              │  │               │   │
│  │  [ Add + ]   │  │  [ Add + ]     │   │
│  └──────────────┘  └──────────────┘   │
│                                        │
│  Quantity: Office Room [- 1 +]         │
│           (Max: 3)                     │
│                                        │
│  💡 Adding an office increases your    │
│      home value by 8-12%               │
└────────────────────────────────────────┘
```

---

### 2.5 Checkout Page (`/houses/:id/checkout`)

#### Layout
```
┌────────────────────────────────────────────────────────────┐
│                    Navigation Bar                          │
├────────────────────────────────────────────────────────────┤
│                                                            │
│               🛒 Checkout - Secure Purchase                │
│                                                            │
├─────────────────────────────┬──────────────────────────────┤
│                             │                              │
│        Order Summary        │        Payment Options       │
│                             │                              │
│  Modern Prairie Villa       │  💳 How would you like      │
│  📍 123 Oak St, Austin      │     to pay?                 │
│                             │                              │
│  Base Price:     $250,000   │  ○ Full Payment             │
│  Customizations: +$45,000   │    Pay $295,000 today       │
│  ─────────────────────────   │    ✓ No monthly payments   │
│  Subtotal:       $295,000   │    ✓ Own immediately        │
│  Taxes & Fees:   +$8,850    │                              │
│  ─────────────────────────   │  ● Installment Plan (⭐)    │
│  TOTAL:          $303,850   │    Down payment: $147,500   │
│                             │    Monthly: $3,147 (24 mo)  │
│  Features Added:            │    ✓ More manageable        │
│  ✓ Office Room    +$15k     │    ✓ Build equity           │
│  ✓ Luxury Bath    +$18k     │                              │
│  ✓ Swimming Pool  +$35k     │  ┌─────────────────────────┐ │
│  ✓ Security       +$8k      │  │    Payment Details      │ │
│                             │  │                         │ │
│  📞 Questions?              │  │  Card: [_______________] │ │
│      Call (512) 555-0123    │  │  Exp:  [__] / [__]     │ │
│                             │  │  CVV:  [___]           │ │
│                             │  │  Name: [_______________] │ │
│                             │  │  ZIP:  [_____]         │ │
│                             │  │                         │ │
│                             │  │  🔒 SSL Secured         │ │
│                             │  └─────────────────────────┘ │
│                             │                              │
│                             │  ☐ I agree to Terms         │
│                             │  ☐ Subscribe to updates     │
│                             │                              │
│                             │  [    Complete Purchase   ] │
│                             │                              │
│                             │  🔒 256-bit SSL encryption  │
└─────────────────────────────┴──────────────────────────────┘
```

---

## 👨‍💼 Admin Pages

### 3.1 Admin Dashboard (`/admin`)

#### Overview Layout
```
┌────────────────────────────────────────────────────────────┐
│              Admin Dashboard - Future Home                 │
│                                                     👤 Admin │
├──────────────┬─────────────────────────────────────────────┤
│              │                                             │
│   Sidebar    │               Main Dashboard                │
│              │                                             │
│ 📊 Dashboard │  ┌────────┐ ┌────────┐ ┌────────┐ ┌──────┐ │
│ 🏠 Houses    │  │ Total  │ │  Sold  │ │Available│ │Revenue│ │
│ 💰 Payments  │  │ Houses │ │Houses  │ │ Houses  │ │ This  │ │
│ 💬 Messages  │  │   150  │ │   89   │ │   61    │ │Month  │ │
│ 👥 Users     │  │        │ │        │ │        │ │$2.1M  │ │
│ 📈 Analytics │  └────────┘ └────────┘ └────────┘ └──────┘ │
│ ⚙️ Settings   │                                             │
│              │  ┌─────────────────────────────────────────┐ │
│              │  │           Revenue Chart                 │ │
│              │  │                                         │ │
│              │  │     📊 Monthly Sales Trend              │ │
│              │  │                                         │ │
│              │  │  $3M ┌─┐                                │ │
│              │  │  $2M │ │ ┌─┐                            │ │
│              │  │  $1M │ │ │ │ ┌─┐                        │ │
│              │  │  $0  └─┘ └─┘ └─┘                        │ │
│              │  │      Jan Feb Mar                        │ │
│              │  └─────────────────────────────────────────┘ │
│              │                                             │
│              │  ┌────────────────┐ ┌────────────────────┐ │
│              │  │ Recent Sales   │ │ Pending Actions    │ │
│              │  │                │ │                    │ │
│              │  │ Villa Austin   │ │ 🔴 3 Payment       │ │
│              │  │ $295k - SOLD   │ │    Reviews         │ │
│              │  │                │ │ 🟡 5 New Messages  │ │
│              │  │ Condo Dallas   │ │ 🟢 2 House         │ │
│              │  │ $180k - SOLD   │ │    Approvals       │ │
│              │  │                │ │                    │ │
│              │  │ [View All]     │ │ [Take Action]      │ │
│              │  └────────────────┘ └────────────────────┘ │
└──────────────┴─────────────────────────────────────────────┘
```

### 3.2 House Management (`/admin/houses`)

#### Layout
```
┌────────────────────────────────────────────────────────────┐
│                    House Management                        │
│                                                            │
│  [+ Add New House]    [📤 Import]    [📊 Export CSV]     │
│                                                            │
│  Search: [____________] Filters: [Location ▼][Status ▼]   │
│                                                            │
├────────────────────────────────────────────────────────────┤
│                                                            │
│                      Houses Table                          │
│                                                            │
│┌──┬────────┬───────────┬────────┬────────┬────────┬──────┐│
││☐ │ Image  │ Title     │ Price  │ Status │ Added  │Action││
│├──┼────────┼───────────┼────────┼────────┼────────┼──────┤│
││☐ │[IMG]   │Villa      │$250k   │🟢 Avail│ 2 days │ ⚙️  ││
││☐ │[IMG]   │Condo      │$180k   │🔴 Sold │ 5 days │ ⚙️  ││
││☐ │[IMG]   │Townhouse  │$320k   │🟡 Pend │ 1 week │ ⚙️  ││
│└──┴────────┴───────────┴────────┴────────┴────────┴──────┘│
│                                                            │
│  Showing 1-25 of 150 houses        [< 1 2 3 4 5 >]       │
│                                                            │
│  Bulk Actions: [Delete Selected] [Change Status]          │
└────────────────────────────────────────────────────────────┘
```

### 3.3 Add/Edit House Form

#### Form Layout
```
┌────────────────────────────────────────────────────────────┐
│                   📝 Add New House                         │
│                                                            │
│  ┌─────────────────┐    ┌─────────────────────────────┐   │
│  │   📷 Images     │    │        Basic Info           │   │
│  │                 │    │                             │   │
│  │  [Upload Zone]  │    │ Title: [________________]   │   │
│  │  Drag & Drop    │    │ Price: [$_______________]   │   │
│  │  or Click       │    │ Type:  [Villa      ▼]      │   │
│  │                 │    │ Status:[Available  ▼]      │   │
│  │  [+ Add More]   │    │                             │   │
│  └─────────────────┘    │ Bedrooms: [3]  [- +]       │   │
│                         │ Bathrooms:[2]  [- +]       │   │
│  ┌─────────────────────────────────┐ Size: [1500 ft²]   │   │
│  │         🗺 Location              │                     │   │
│  │                                 │ Built: [2020]      │   │
│  │    [Interactive Map]            │ Lot: [0.25 acre]   │   │
│  │                                 │                     │   │
│  │ Address: [___________________]  │                     │   │
│  │ City: [________] State: [__]    │                     │   │
│  │ ZIP: [_____]                    │                     │   │
│  └─────────────────────────────────┘                     │   │
│                                                          │   │
│  ┌───────────────────────────────────────────────────┐  │   │
│  │                  📝 Description                   │  │   │
│  │                                                   │  │   │
│  │  [Rich Text Editor]                               │  │   │
│  │  This beautiful modern villa features...          │  │   │
│  │                                                   │  │   │
│  └───────────────────────────────────────────────────┘  │   │
│                                                          │   │
│  ✅ Features:                                            │   │
│  ☐ Pool    ☐ Garage   ☐ Garden   ☐ Smart Home          │   │
│  ☐ Solar   ☐ Security ☐ Fireplace ☐ Basement           │   │
│                                                          │   │
│  [Cancel]                              [Save Draft]      │   │
│                                        [Publish]         │   │
└──────────────────────────────────────────────────────────┘
```

---

## 📱 Mobile-Specific Designs

### Mobile Navigation

#### Bottom Tab Bar
```
┌─────────────────────────┐
│                         │
│     Main Content        │
│                         │
│                         │
│                         │
├─────────────────────────┤
│ 🏠   🔍   ❤   💬   👤  │
│Home Search Saved Msg Me │
└─────────────────────────┘
```

#### Mobile House Card
```
┌─────────────────────────┐
│                   ❤ 💬  │
│    House Image          │
│                         │
│  🔥 FEATURED            │
│                         │
│ $250,000          +$2.1k│
│ /mo with financing      │
│                         │
│ Modern Prairie Villa    │
│ 📍 Austin, TX           │
│                         │
│ 🛏 3 bed • 🚿 2 bath     │
│ 📐 1,500 ft²           │
│                         │
│ ⭐⭐⭐⭐⭐ 4.8 (124)      │
│                         │
│ ┌─────────┐ ┌─────────┐ │
│ │Customize│ │  View   │ │
│ └─────────┘ └─────────┘ │
└─────────────────────────┘
```

### Mobile Filters (Bottom Sheet)

```
┌─────────────────────────┐
│          ──             │ ← Drag handle
│                         │
│       🔽 Filters        │
│                         │
│ Price Range             │
│ $50k ────●─────── $500k │
│                         │
│ Bedrooms                │
│ [1-2] [3-4] [5+]        │
│                         │
│ Property Type           │
│ ☑ House  ☐ Condo        │
│ ☐ Villa  ☐ Townhouse    │
│                         │
│ Features                │
│ ☑ Pool   ☐ Garage       │
│ ☑ Garden ☐ Smart        │
│                         │
│ ┌─────────┐ ┌─────────┐ │
│ │ Clear   │ │ Apply   │ │
│ │ All     │ │ (23)    │ │
│ └─────────┘ └─────────┘ │
└─────────────────────────┘
```

---

## 🎨 Design System Summary

### Color Usage Guidelines
- **Primary Blue (#3b82f6)**: CTAs, links, selected states
- **Success Green (#10b981)**: Available, completed, success
- **Warning Orange (#f59e0b)**: Pending, caution, highlights
- **Error Red (#ef4444)**: Sold, error, required
- **Purple (#8b5cf6)**: Premium features, special badges

### Typography Hierarchy
- **H1 (2.25rem)**: Page titles, hero headings
- **H2 (1.875rem)**: Section titles
- **H3 (1.5rem)**: Card titles, subsections
- **Body (1rem)**: Regular content
- **Caption (0.875rem)**: Metadata, helper text

### Spacing System
- **4px base unit**: All spacing should be multiples of 4px
- **8px**: Tight spacing (form elements)
- **16px**: Standard spacing (card padding)
- **24px**: Loose spacing (section gaps)
- **48px+**: Layout spacing (major sections)

### Interactive States
- **Hover**: Subtle scale (1.02x) + shadow
- **Active**: Slight scale down (0.98x)
- **Focus**: Blue ring outline
- **Disabled**: 50% opacity + no interactions

This comprehensive design guide provides everything needed to create a beautiful, modern, and user-friendly Future Home platform in Figma. The focus on mobile-first design, 3D capabilities, and innovative real estate features will set your platform apart from competitors.