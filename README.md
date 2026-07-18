# GymPro - Gym Membership Management System

A comprehensive Gym Membership Management System built with **Spring Boot 3.2.5**, **Java 17**, **Thymeleaf**, **H2 Database**, **Spring Data JPA**, and **Lombok**.

## Features

✅ **Member Management**
- Add, edit, view, and delete members
- Search members by name, email, or phone
- Filter members by status (Active, Inactive, Expired)
- Member profile with full details
- Membership history tracking

✅ **Membership Plans**
- Create and manage membership plans
- Flexible duration and pricing options
- Activate/deactivate plans
- Plan details display

✅ **Membership Renewal**
- Renew existing memberships
- Auto-calculate end dates based on plan duration
- Track payment methods and amounts
- Renewal summary dashboard

✅ **Reminders**
- Automatic reminder generation (7-day, 3-day, 1-day, expired)
- Pending reminder tracking
- Manual reminder sending via UI

✅ **Reporting**
- Monthly revenue breakdown
- Member registration statistics
- Expiring membership alerts
- Active member counts

✅ **Modern UI**
- Dark sidebar navigation
- Responsive design (mobile, tablet, desktop)
- Toast notifications
- Confirmation modals
- Progress bars for membership duration
- Interactive dashboard with stat cards

## Technology Stack

- **Framework**: Spring Boot 3.2.5
- **Language**: Java 17
- **View Engine**: Thymeleaf
- **Database**: H2 (in-memory)
- **ORM**: Spring Data JPA
- **Build Tool**: Maven
- **Frontend**: HTML5, CSS3, Vanilla JavaScript

## Project Setup

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher

### Installation & Running

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd gym-management
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

   Or using ./mvnw (on Windows):
   ```bash
   ./mvnw spring-boot:run
   ```

4. **Access the application**
   - Application: http://localhost:8080
   - H2 Console: http://localhost:8080/h2-console
   - JDBC URL: `jdbc:h2:mem:gym_management`
   - Username: `sa`
   - Password: (leave blank)

## Database Schema

### Tables
- **members**: Stores member information with status tracking
- **membership_plans**: Defines available membership plans
- **memberships**: Tracks member subscriptions
- **reminders**: Manages membership expiry reminders

### Sample Data
The application comes with pre-loaded sample data including:
- 5 members (some with active/expired memberships)
- 4 membership plans (Monthly, Quarterly, Half-Yearly, Annual)
- 7 membership records with various statuses

## API Endpoints

### Member Management
- `GET /members` - List all members with pagination
- `GET /members/{id}` - View member profile
- `GET /members/add` - Add member form
- `POST /members/add` - Create new member
- `GET /members/edit/{id}` - Edit member form
- `POST /members/edit/{id}` - Update member
- `DELETE /api/members/{id}` - Delete member

### Membership Management
- `GET /plans` - List all plans
- `GET /plans/add` - Add plan form
- `POST /plans/add` - Create new plan
- `GET /plans/edit/{id}` - Edit plan form
- `POST /plans/edit/{id}` - Update plan
- `POST /plans/{id}/deactivate` - Deactivate plan
- `DELETE /plans/{id}` - Delete plan

### Renewal & Reminders
- `GET /renew` - Membership renewal form
- `POST /renew` - Process renewal
- `GET /renew/api/plan/{id}` - Get plan details (AJAX)
- `GET /reminders` - List pending reminders
- `POST /reminders/api/send/{id}` - Mark reminder as sent
- `GET /reminders/api/count` - Get pending reminder count

### Reports & Dashboard
- `GET /` - Dashboard with statistics
- `GET /reports` - Reports page

## Key Features Implementation

### Scheduling
- **Daily Scheduler**: Runs at 8 AM daily to mark expired memberships and create reminders
- **Startup Task**: Runs once on application startup for demo purposes

### Validation
- Email uniqueness checking
- Phone number format validation (10-15 digits)
- Amount and price validation
- Required field validation

### Exception Handling
- `ResourceNotFoundException`: Returns 404 for missing resources
- `DuplicateResourceException`: Returns 409 for duplicate entries
- Global error handler with different responses for API vs HTML requests

### Enums
- **Gender**: Male, Female, Other
- **MemberStatus**: Active, Inactive, Expired
- **PaymentMethod**: Cash, Card, UPI, Online Transfer
- **MembershipStatus**: Active, Expired, Cancelled
- **ReminderType**: 7-Day, 3-Day, 1-Day, Expired

## Currency & Localization

- **Currency**: Indian Rupees (₹)
- **Date Format**: dd-MMM-yyyy (e.g., 15-Jul-2024)

## Configuration

All configuration is in `application.properties`:
- Database: H2 in-memory
- JPA: Hibernate with automatic DDL
- Thymeleaf: Cache disabled for development
- SQL initialization: Always run from `schema.sql` and `data.sql`

## Usage Examples

### Add a Member
1. Click "Add Member" in sidebar
2. Fill in member details
3. Optionally select a membership plan
4. Click "Add Member"

### Renew Membership
1. Go to "Renew Membership"
2. Select a member
3. Choose a plan
4. Select payment method and amount
5. Click "Renew Membership"

### View Reports
1. Click "Reports" in sidebar
2. View monthly revenue breakdown
3. Check expiring memberships
4. Monitor member statistics

### Manage Reminders
1. Click "Reminders" in sidebar
2. View all pending reminders
3. Click "Send Reminder" to mark as sent

## Troubleshooting

### Port Already in Use
If port 8080 is in use, modify `application.properties`:
```properties
server.port=8081
```

### Database Issues
- Delete the H2 database file (if persistent)
- Clear the `target` folder
- Rebuild: `mvn clean install`

### Compilation Errors
- Ensure Java 17 is installed: `java -version`
- Run `mvn clean compile`

## Future Enhancements

- User authentication and authorization
- Advanced reporting with charts
- Payment gateway integration
- Email notifications
- Member app for viewing membership status
- Batch membership renewal
- Attendance tracking
- Multi-gym support

## License

This project is provided as-is for educational purposes.

## Support

For issues or questions, please contact the development team.

---

**Made with ❤️ using Spring Boot**
