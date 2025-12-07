# ReserveEats Frontend Client

The frontend client for ReserveEats is a modern Single Page Application (SPA) built with Vue.js 3 and Vite. It delivers a responsive, user-friendly interface for restaurant discovery, reservation management, and administrative analytics.

## Technology Stack

- **Core**: Vue.js 3 (Composition API)
- **Build Tool**: Vite
- **Styling**: Bootstrap 5
- **HTTP Client**: Axios
- **Routing**: Vue Router 4
- **Visualization**: Chart.js (via vue-chartjs)

## Project Setup

### Prerequisites
- Node.js (LTS version recommended)
- NPM (included with Node.js)

### Installation

1. Navigate to the frontend directory:
   ```bash
   cd reservation-frontend
   ```

2. Install dependencies:
   ```bash
   npm install
   ```

### Development Server

Start the development server with hot-reload:

```bash
npm run dev
```

The application will be available at `http://localhost:5173`.

> **Note**: The Vite configuration includes a proxy that forwards `/api` requests to the backend at `http://localhost:8080` to avoid CORS issues during development.

## Project Structure

```text
src/
├── assets/          # Static assets (CSS, Images)
├── components/      # Reusable UI components
├── router/          # Route definitions and navigation guards
├── services/        # API service modules (Axios configuration)
├── views/           # Page-level components
│   ├── AdminDashboard.vue   # Admin analytics and user management
│   ├── CustomerDashboard.vue# User profile and history
│   ├── Login.vue            # Authentication view
│   ├── ReservationForm.vue  # Booking wizard
│   └── RestaurantList.vue   # Landing page
├── App.vue          # Root component
└── main.js          # Application entry point
```

## Key Features

### User Interface & Experience
-   **LA Restaurant Context**: The application now features a diverse range of restaurants located in Los Angeles, providing a localized experience.
-   **Interactive Restaurant Filters**: On the main restaurant list page, users can now interact with filter buttons (e.g., "Over 4.5 ★", "Under 30 min", "Price: $") to dynamically filter the displayed restaurants based on mocked data.
-   **Enriched Restaurant Data**: Restaurant cards display more engaging mock data including dynamic ratings, delivery times, and delivery fees, enhancing the browsing experience.
-   **Reactive Interfaces**: Utilizes Vue's Composition API for real-time form validation and state updates.
-   **Dynamic Navbar**: Context-aware navigation that adapts based on user login status and role.

### Authentication & Security
-   **JWT Handling**: Tokens are securely stored in `localStorage` and automatically attached to outgoing requests via an Axios interceptor.
-   **Navigation Guards**: Protected routes (e.g., Admin Dashboard) redirect unauthorized users to the login page.

### Core Functionality
-   **Restaurant Discovery**: Browse a list of available restaurants.
-   **Reservation Management**: Users can create, view, and cancel their reservations.
-   **Review Submission**: Customers can submit reviews for their completed reservations directly from their profile.

### Admin Dashboard
-   **Data Visualization**: Integrates Chart.js to render interactive bar charts for monthly reservation statistics.
-   **User Management**: Provides controls to view and manage registered customers.

## Production Build

To build the application for production:

```bash
npm run build
```

The output files will be generated in the `dist/` directory, ready for deployment to any static file server.
