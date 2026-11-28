# 🏠 FUTURE HOME - Smart Real Estate Platform

A modern full-stack real estate platform built with Vue 3, featuring smart customization and flexible installment payment options.

## 🎯 Features

### For Customers
- **Browse & Search Houses**: Filter by price, size, type, and location
- **House Details**: View comprehensive property information with image galleries
- **Smart Customization**: Add rooms, bathrooms, smart features, and interior upgrades
- **Dynamic Pricing**: Real-time price calculation based on customizations
- **Flexible Payments**: Choose between full payment or installment plans (50% down + 2% monthly)
- **Installment Tracking**: Monitor payment progress and make payments
- **Contact System**: Send inquiries to admins
- **Dark/Light Theme**: Toggle between themes

### For Admins
- **Dashboard**: Overview of statistics, revenue, and recent activity
- **House Management**: Add, edit, and delete property listings
- **Installment Management**: Approve/reject installment requests, track payments
- **Message System**: Respond to customer inquiries
- **Analytics**: View sales data and payment statistics

## 🛠 Tech Stack

### Frontend
- **Vue 3** - Progressive JavaScript framework
- **TypeScript** - Type-safe code
- **Pinia** - State management
- **Vue Router** - Client-side routing
- **Tailwind CSS** - Utility-first CSS framework
- **Vite** - Next-generation build tool

## 📦 Installation

### Prerequisites
- Node.js 18+ 
- npm or yarn

### Setup

1. **Install Dependencies**
   ```bash
   npm install
   ```

2. **Run Development Server**
   ```bash
   npm run dev
   ```
   The app will be available at `http://localhost:3000`

3. **Build for Production**
   ```bash
   npm run build
   ```

4. **Preview Production Build**
   ```bash
   npm run preview
   ```

## 🎨 Project Structure

```
src/
├── assets/           # CSS and static assets
├── components/       # Reusable Vue components
│   ├── layouts/     # Layout components (MainLayout, AdminLayout)
│   ├── HouseCard.vue
│   ├── NavBar.vue
│   └── AppFooter.vue
├── stores/          # Pinia state management
│   ├── auth.ts
│   ├── house.ts
│   ├── customization.ts
│   ├── installment.ts
│   └── theme.ts
├── types/           # TypeScript type definitions
│   ├── auth.ts
│   ├── house.ts
│   ├── customization.ts
│   ├── installment.ts
│   ├── message.ts
│   └── dashboard.ts
├── views/           # Page components
│   ├── auth/        # Login, Register
│   ├── customer/    # Houses, Details, Customize, Checkout, etc.
│   └── admin/       # Dashboard, Management pages
├── router/          # Vue Router configuration
├── App.vue          # Root component
└── main.ts          # Application entry point
```

## 🔐 Demo Accounts

### Customer Account
- **Email**: customer@demo.com
- **Password**: password

### Admin Account
- **Email**: admin@demo.com
- **Password**: password

## 🚀 Key Features Highlight

### 1. Smart Customization System
- Choose from 10+ customization options
- Categories: Rooms, Bathrooms, Outdoor, Smart Features, Interior
- Real-time price calculation
- Quantity controls for each feature
- Visual summary before checkout

### 2. Installment Payment System
- 50% down payment
- 2% monthly payment on remaining balance
- Progress tracking
- Payment history
- Admin approval workflow

### 3. Role-Based Access
- Customer and Admin roles
- Protected routes
- Different dashboards based on role
- JWT-ready architecture (mock for now)

### 4. Responsive Design
- Mobile-first approach
- Tailwind CSS utilities
- Dark mode support
- Modern UI/UX

## 🎯 Pages

### Public Pages
- `/` - Home page with featured properties
- `/houses` - Browse all houses with filters
- `/houses/:id` - House detail page
- `/contact` - Contact form
- `/login` - Login page
- `/register` - Registration page

### Customer Pages (Protected)
- `/houses/:id/customize` - Customize selected house
- `/houses/:id/checkout` - Checkout and payment
- `/my-installments` - View and manage installments

### Admin Pages (Protected)
- `/admin` - Admin dashboard
- `/admin/houses` - Manage house listings
- `/admin/installments` - Manage installment requests
- `/admin/messages` - Customer messages

## 💡 Mock Data

Currently, the app uses mock data for:
- Houses (4 sample properties)
- Customization features (10 options)
- User authentication (localStorage-based)
- Installments
- Messages

In production, these would be replaced with actual API calls to your backend.

## 🔄 Next Steps (Backend Integration)

To connect to a Spring Boot backend:

1. **Update API Base URL**
   - Create an axios instance in `src/api/client.ts`
   - Set base URL to your backend

2. **Replace Mock Functions**
   - Update store methods to use actual HTTP calls
   - Handle JWT tokens properly
   - Add error handling

3. **Environment Variables**
   ```env
   VITE_API_URL=http://localhost:8080/api
   ```

## 🎨 Customization

### Colors
Edit `tailwind.config.js` to change the primary color scheme:

```js
theme: {
  extend: {
    colors: {
      primary: {
        // Your custom colors
      }
    }
  }
}
```

### Features
Add new customization features in `src/stores/customization.ts`

## 📱 Responsive Breakpoints

- **sm**: 640px
- **md**: 768px
- **lg**: 1024px
- **xl**: 1280px
- **2xl**: 1536px

## 🌍 Future Enhancements

- [ ] Map integration (Google Maps / Leaflet)
- [ ] Email notifications
- [ ] Real-time updates (WebSocket)
- [ ] Wishlist feature
- [ ] Rating and review system
- [ ] PDF invoice generation
- [ ] Multi-language support
- [ ] Advanced analytics
- [ ] Image upload functionality

## 📄 License

This project is for educational purposes.

## 👨‍💻 Developer

Built with ❤️ for demonstrating modern web development practices.

---

**Happy Coding! 🚀**
