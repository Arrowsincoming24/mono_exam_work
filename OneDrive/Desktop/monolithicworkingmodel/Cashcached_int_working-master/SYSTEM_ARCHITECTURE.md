# FD Simulator System Architecture

## Application URLs

### Main Application URL
**Base URL**: `http://localhost:8080/fd-simulator`

### Key Routes

#### Public Routes
- **Home**: `http://localhost:8080/fd-simulator/` (redirects to cashcached)
- **Landing Page**: `http://localhost:8080/fd-simulator/cashcached`
- **Login**: `http://localhost:8080/fd-simulator/login`
- **Register**: `http://localhost:8080/fd-simulator/register`
- **FD Calculator**: `http://localhost:8080/fd-simulator/fd-calculator`

#### Admin Routes
- **Admin Dashboard**: `http://localhost:8080/fd-simulator/admin/dashboard`
- **Admin Products**: `http://localhost:8080/fd-simulator/admin/products`
- **Admin Users**: `http://localhost:8080/fd-simulator/admin/users`
- **Admin Analytics**: `http://localhost:8080/fd-simulator/admin/analytics`
- **Admin Reports**: `http://localhost:8080/fd-simulator/admin/reports`

#### Customer Routes
- **Customer Dashboard**: `http://localhost:8080/fd-simulator/customer/dashboard`
- **Customer Dashboard (Old)**: `http://localhost:8080/fd-simulator/customer/dashboard-old`

## Module Architecture

### 1. Customer Module vs Account Module

**There is NO separate Account Module** - the system uses a **Customer Module** only:

#### Customer Module Features:
- **Authentication**: Login/logout functionality
- **Dashboard**: Personal FD overview with statistics
- **FD Management**: Create, view, and manage fixed deposits
- **Calculator**: FD returns calculation
- **Multi-currency Support**: USD, INR, KWD with proper decimal precision
- **Multi-language Support**: English and Japanese
- **Settings**: User preferences management

#### Key Differences from Traditional Account Module:
- **Focused on FDs**: Specifically designed for Fixed Deposit management
- **No General Banking**: No account balance, transfers, or general banking features
- **Product-Centric**: Customers interact with FD products rather than generic accounts
- **Simulation Focus**: Emphasis on calculation and simulation rather than real transactions

### 2. Admin Module Features:
- **User Management**: View and manage all users
- **Product Management**: Create and manage FD products
- **FD Oversight**: Monitor all fixed deposits across customers
- **Analytics**: Dashboard with charts and statistics
- **Audit Logs**: Track all system activities
- **ER Diagram**: Visual database schema representation

## Database Schema

### Core Entities:
1. **Users** - Customer and admin user accounts
2. **FD Products** - Available fixed deposit products
3. **Fixed Deposits** - Individual FD instances
4. **Audit Logs** - System activity tracking
5. **Product Term Profiles** - Product-specific term configurations
6. **Rate Matrices** - Interest rate configurations
7. **Business Rules** - Product business logic

### Key Relationships:
- Users → Fixed Deposits (1:N)
- FD Products → Fixed Deposits (1:N)
- Users → Audit Logs (1:N)
- FD Products → Term Profiles, Rate Matrices, Business Rules (1:N each)

## API Endpoints

### Customer API (`/api/customer/`)
- `POST /fixed-deposits` - Create new FD
- `GET /fixed-deposits` - Get user's FDs
- `GET /dashboard/stats` - Dashboard statistics
- `POST /calculate` - Calculate FD returns
- `GET /products` - Available products

### Admin API (`/api/admin/`)
- `GET /dashboard/stats` - Admin statistics
- `GET /users/customers` - All customers
- `GET /fixed-deposits` - All FDs
- `POST /products` - Create FD product
- `GET /audit-logs` - System audit logs

### Public API (`/api/public/`)
- `GET /products/active` - Public product listings

## Technology Stack

### Backend:
- **Spring Boot** - Main framework
- **Spring Security** - Authentication & authorization
- **JWT** - Token-based authentication
- **MySQL** - Primary database
- **JPA/Hibernate** - ORM

### Frontend:
- **Thymeleaf** - Server-side templating
- **Bootstrap 5** - UI framework
- **Chart.js** - Data visualization
- **jQuery** - DOM manipulation
- **Vanilla JavaScript** - Custom functionality

### Key Features:
- **Multi-currency Support** - USD (2 decimals), INR (2 decimals), KWD (3 decimals), JPY (0 decimals)
- **Internationalization** - English and Japanese language support
- **Responsive Design** - Mobile-friendly interface
- **Real-time Calculations** - Instant FD return calculations
- **Audit Trail** - Complete activity logging

## Recent Fixes Applied

### 1. Create FD Modal Issue
- Added robust modal initialization with Bootstrap 5, jQuery, and manual fallbacks
- Fixed modal display and hiding functionality
- Added proper error handling and debugging

### 2. Japanese Translation Issue
- Completed all missing Japanese translations
- Fixed sidebar navigation translations
- Ensured all UI elements translate properly

### 3. Dashboard Refresh Issue
- Added automatic data refresh after FD creation
- Improved error handling in data loading functions
- Added sorting for recent FDs (newest first)
- Added debugging console logs for troubleshooting

### 4. Decimal Precision
- Implemented currency-specific decimal formatting
- Added proper validation for different currencies
- Enhanced form input constraints

## Usage Instructions

1. **Start Application**: Run `mvn spring-boot:run`
2. **Access Application**: Navigate to `http://localhost:8080/fd-simulator`
3. **Register/Login**: Create account or login with existing credentials
4. **Customer Features**: Create FDs, view dashboard, use calculator
5. **Admin Features**: Manage products, view analytics, monitor system

## Database Configuration

- **URL**: `jdbc:mysql://localhost:3306/fd_simulator`
- **Username**: `root`
- **Password**: `Aarav`
- **Auto-create**: Database created automatically if not exists
